package me.josh.cubits.minigame.common;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Makes sure a player always leaves a minigame exactly as they entered it.
 *
 * Before a game changes anything, {@link #begin} writes the player's full state to
 * plugins/Cubits/minigame-recovery/&lt;uuid&gt;.yml, reads it back, and checks it. Only then
 * may the game clear the inventory. {@link #restore} puts everything back and deletes the
 * file only after the restore succeeded. If the server crashes mid-game, the file is still
 * there and the player is restored on their next join.
 *
 * Recovery files are separate from the Cubits SavedData file and never touch it.
 */
public final class RecoveryService implements Listener {

    private final JavaPlugin plugin;
    private final File folder;
    private final Map<UUID, PlayerSnapshot> cache = new HashMap<>();

    public RecoveryService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.folder = new File(plugin.getDataFolder(), "minigame-recovery");
    }

    public boolean hasRecovery(UUID uuid) {
        return cache.containsKey(uuid) || fileOf(uuid).exists();
    }

    /**
     * Captures and safely stores the player's state. Returns false (and changes nothing)
     * if the state could not be written and verified.
     */
    public boolean begin(Player player, String gameId) {
        UUID uuid = player.getUniqueId();

        if (hasRecovery(uuid)) {
            plugin.getLogger().warning(player.getName() + " still has an unrestored minigame recovery file. Restoring it first.");

            if (!restore(player, false)) {
                return false;
            }
        }

        PlayerSnapshot snapshot = PlayerSnapshot.capture(player, gameId);

        try {
            writeAtomically(fileOf(uuid), snapshot.toYaml().saveToString());

            PlayerSnapshot readBack = read(uuid);

            if (readBack == null || !snapshot.sameItemsAs(readBack) || snapshot.countItems() != readBack.countItems()) {
                throw new IOException("Recovery file did not match the player's inventory after writing.");
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save minigame recovery data for " + player.getName()
                    + ". They were not allowed to join, and nothing was changed.", e);
            fileOf(uuid).delete();
            return false;
        }

        cache.put(uuid, snapshot);
        player.getPersistentDataContainer().set(MinigameKeys.minigameMarker(), PersistentDataType.STRING, gameId);
        return true;
    }

    /**
     * Strips minigame modifiers and items and restores the saved state.
     * Returns true when the player is fully restored (or had nothing to restore).
     */
    public boolean restore(Player player, boolean teleport) {
        UUID uuid = player.getUniqueId();

        MinigameModifiers.removeAll(player);

        PlayerSnapshot snapshot = cache.get(uuid);

        try {
            if (snapshot == null) {
                snapshot = read(uuid);
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Could not read the minigame recovery file for " + player.getName()
                    + ". The file is kept for staff to restore by hand: " + fileOf(uuid).getPath(), e);
            alertStaff(player.getName());
            removeMinigameItems(player);
            return false;
        }

        if (snapshot == null) {
            removeMinigameItems(player);
            player.getPersistentDataContainer().remove(MinigameKeys.minigameMarker());
            return true;
        }

        try {
            snapshot.apply(player, teleport);
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Restoring " + player.getName()
                    + " after a minigame failed. The recovery file is kept: " + fileOf(uuid).getPath(), e);
            alertStaff(player.getName());
            return false;
        }

        cache.remove(uuid);
        player.getPersistentDataContainer().remove(MinigameKeys.minigameMarker());

        if (!fileOf(uuid).delete() && fileOf(uuid).exists()) {
            plugin.getLogger().warning("Restored " + player.getName() + " but could not delete their recovery file.");
        }

        return true;
    }

    /** Where a pending restore would send the player (used for respawn after a death). */
    public org.bukkit.Location getSavedLocation(UUID uuid) {
        PlayerSnapshot snapshot = cache.get(uuid);

        try {
            if (snapshot == null) {
                snapshot = read(uuid);
            }
        } catch (Exception ignored) {
            return null;
        }

        return snapshot == null ? null : snapshot.getLocation();
    }

    /** Safety net for crashes, reloads and anything missed: runs one tick after every join. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> recoverIfNeeded(player));
    }

    public void recoverIfNeeded(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }

        boolean hadFile = hasRecovery(player.getUniqueId());
        boolean hadMarker = player.getPersistentDataContainer().has(MinigameKeys.minigameMarker(), PersistentDataType.STRING);
        int removedModifiers = MinigameModifiers.removeAll(player);
        boolean removedItems = removeMinigameItems(player);

        if (hadFile) {
            if (restore(player, true)) {
                player.sendMessage(ChatColor.YELLOW + "Your last minigame didn't finish properly, so your items, "
                        + "location and stats were restored.");
            } else {
                player.sendMessage(ChatColor.RED + "We couldn't restore your state from your last minigame. "
                        + "Your saved items are safe; please tell staff.");
            }
            return;
        }

        if (hadMarker || removedModifiers > 0 || removedItems) {
            player.getPersistentDataContainer().remove(MinigameKeys.minigameMarker());
            plugin.getLogger().warning("Cleaned leftover minigame effects from " + player.getName()
                    + " (modifiers: " + removedModifiers + ", items: " + removedItems + ").");
        }
    }

    /** Removes every item tagged as a minigame item. Returns true if any were removed. */
    public static boolean removeMinigameItems(Player player) {
        boolean removed = false;
        ItemStack[] contents = player.getInventory().getContents();

        for (int i = 0; i < contents.length; i++) {
            if (isMinigameItem(contents[i])) {
                contents[i] = null;
                removed = true;
            }
        }

        if (removed) {
            player.getInventory().setContents(contents);
        }

        if (isMinigameItem(player.getItemOnCursor())) {
            player.setItemOnCursor(null);
            removed = true;
        }

        return removed;
    }

    public static boolean isMinigameItem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(MinigameKeys.minigameItem(), PersistentDataType.STRING);
    }

    // ---------------------------------------------------------------- files

    private File fileOf(UUID uuid) {
        return new File(folder, uuid + ".yml");
    }

    private PlayerSnapshot read(UUID uuid) throws Exception {
        File file = fileOf(uuid);

        if (!file.exists()) {
            return null;
        }

        YamlConfiguration yaml = new YamlConfiguration();
        yaml.load(file);
        return PlayerSnapshot.fromYaml(yaml);
    }

    private void writeAtomically(File target, String content) throws IOException {
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create " + folder.getPath());
        }

        File temp = new File(folder, target.getName() + ".tmp");

        try (FileOutputStream out = new FileOutputStream(temp);
             Writer writer = new OutputStreamWriter(out, StandardCharsets.UTF_8)) {
            writer.write(content);
            writer.flush();
            out.getFD().sync();
        }

        try {
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void alertStaff(String playerName) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission("cubits.admin")) {
                online.sendMessage(ChatColor.RED + "[Cubits] Minigame restore failed for " + playerName
                        + ". Their recovery file is kept in plugins/Cubits/minigame-recovery.");
            }
        }
    }
}
