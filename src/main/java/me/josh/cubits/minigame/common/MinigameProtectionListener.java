package me.josh.cubits.minigame.common;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Protections shared by every Cubits minigame, so games are safe in the survival world.
 *
 * While a player is in a game they cannot place or break blocks, use buckets, open
 * containers, drop, pick up or move items, starve, die with drops, or run commands
 * (other than leaving the game). While a game is running, nobody else can edit its area.
 */
public final class MinigameProtectionListener implements Listener {

    public static final String BUILD_BYPASS_PERMISSION = "cubits.minigame.build";

    private final JavaPlugin plugin;
    private final RecoveryService recovery;
    private final List<MinigameHost> hosts = new ArrayList<>();
    private final Set<UUID> restoreOnRespawn = new HashSet<>();

    public MinigameProtectionListener(JavaPlugin plugin, RecoveryService recovery) {
        this.plugin = plugin;
        this.recovery = recovery;
    }

    public void addHost(MinigameHost host) {
        hosts.add(host);
    }

    private MinigameHost hostOf(Player player) {
        if (player == null) {
            return null;
        }

        for (MinigameHost host : hosts) {
            if (host.isParticipant(player)) {
                return host;
            }
        }

        return null;
    }

    private boolean isProtected(Location location) {
        for (MinigameHost host : hosts) {
            if (host.isProtected(location)) {
                return true;
            }
        }

        return false;
    }

    private boolean keepsOutsiders(Location location) {
        for (MinigameHost host : hosts) {
            if (host.keepsOutsiders(location)) {
                return true;
            }
        }

        return false;
    }

    private boolean blockedEdit(Player player, Block block) {
        if (hostOf(player) != null) {
            return true;
        }

        return block != null && isProtected(block.getLocation()) && !player.hasPermission(BUILD_BYPASS_PERMISSION);
    }

    // ------------------------------------------------------------- blocks

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (blockedEdit(event.getPlayer(), event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (blockedEdit(event.getPlayer(), event.getBlockPlaced())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        if (blockedEdit(event.getPlayer(), event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        if (blockedEdit(event.getPlayer(), event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        if (hostOf(event.getPlayer()) == null) {
            return;
        }

        // Game items still work (handled by the game); blocks (chests, doors, levers, plates) never react.
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK || event.getAction() == Action.PHYSICAL) {
            event.setUseInteractedBlock(Event.Result.DENY);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (hostOf(event.getPlayer()) != null) {
            event.setCancelled(true);
        }
    }

    // ------------------------------------------------------------- items

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (hostOf(event.getPlayer()) != null || RecoveryService.isMinigameItem(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && hostOf(player) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        Item item = event.getEntity();

        if (RecoveryService.isMinigameItem(item.getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player && hostOf(player) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player && hostOf(player) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (event.getPlayer() instanceof Player player
                && hostOf(player) != null
                && event.getInventory().getType() != InventoryType.CRAFTING
                && event.getInventory().getType() != InventoryType.PLAYER) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        if (hostOf(event.getPlayer()) != null) {
            event.setCancelled(true);
        }
    }

    // ------------------------------------------------------------- body

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onFood(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player && hostOf(player) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onGlide(EntityToggleGlideEvent event) {
        if (event.isGliding() && event.getEntity() instanceof Player player && hostOf(player) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onTarget(EntityTargetLivingEntityEvent event) {
        if (event.getTarget() instanceof Player player && hostOf(player) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDamage(EntityDamageEvent event) {
        if (event instanceof EntityDamageByEntityEvent byEntity) {
            Entity damager = byEntity.getDamager();

            if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter) {
                damager = shooter;
            }

            if (damager instanceof Player attacker) {
                MinigameHost attackerHost = hostOf(attacker);

                if (attackerHost != null) {
                    event.setCancelled(true);
                    attackerHost.onParticipantAttack(attacker, event.getEntity());
                    return;
                }
            }
        }

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        MinigameHost host = hostOf(player);

        if (host == null) {
            return;
        }

        event.setCancelled(true);
        host.onParticipantDamaged(player, event);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        MinigameHost host = hostOf(player);

        if (host == null && !recovery.hasRecovery(player.getUniqueId())) {
            return;
        }

        // Nothing a player carries in a game is theirs to drop; their real items are in the recovery file.
        event.setKeepInventory(true);
        event.getDrops().clear();
        event.setKeepLevel(true);
        event.setDroppedExp(0);

        restoreOnRespawn.add(player.getUniqueId());

        if (host != null) {
            host.removeAfterDeath(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if (!restoreOnRespawn.remove(player.getUniqueId())) {
            return;
        }

        Location saved = recovery.getSavedLocation(player.getUniqueId());

        if (saved != null) {
            event.setRespawnLocation(saved);
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                recovery.restore(player, false);
            }
        });
    }

    // ------------------------------------------------------------- leaving

    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        MinigameHost host = hostOf(event.getPlayer());

        if (host != null) {
            host.removeAndRestore(event.getPlayer(), "quit");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKick(PlayerKickEvent event) {
        MinigameHost host = hostOf(event.getPlayer());

        if (host != null) {
            host.removeAndRestore(event.getPlayer(), "kicked");
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent event) {
        if (hostOf(event.getPlayer()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        MinigameHost host = hostOf(player);

        if (host == null || host.isOwnTeleport(player, event)) {
            return;
        }

        switch (event.getCause()) {
            case ENDER_PEARL, CHORUS_FRUIT, SPECTATE, END_GATEWAY, NETHER_PORTAL, END_PORTAL, CONSUMABLE_EFFECT -> {
                event.setCancelled(true);
                return;
            }
            default -> {
            }
        }

        // Someone else (a command, another plugin) moved them: end their game first so nothing is skipped.
        host.removeAndRestore(player, "teleported away");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        MinigameHost host = hostOf(event.getPlayer());

        if (host != null) {
            host.removeAndRestore(event.getPlayer(), "changed world");
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        MinigameHost host = hostOf(player);

        if (host == null || player.hasPermission("cubits.admin")) {
            return;
        }

        String line = event.getMessage().startsWith("/") ? event.getMessage().substring(1) : event.getMessage();

        if (!host.isCommandAllowed(player, line.toLowerCase(java.util.Locale.ROOT).trim())) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You can't use commands during a minigame. Use /cb race leave to leave.");
        }
    }

    // ------------------------------------------------------------- outsiders

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Location from = event.getFrom();

        if (to == null
                || (from.getBlockX() == to.getBlockX() && from.getBlockY() == to.getBlockY() && from.getBlockZ() == to.getBlockZ())) {
            return;
        }

        Player player = event.getPlayer();

        if (hostOf(player) != null || player.hasPermission(BUILD_BYPASS_PERMISSION)) {
            return;
        }

        if (keepsOutsiders(to) && !keepsOutsiders(from)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.YELLOW + "A race is running on this track. Please wait for it to finish.");
        }
    }
}
