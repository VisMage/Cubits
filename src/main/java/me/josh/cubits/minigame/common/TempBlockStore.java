package me.josh.cubits.minigame.common;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Temporary blocks placed by minigame abilities (for example a Blockbug wall).
 *
 * A temporary block may only replace air. Every one is written to disk before it is placed,
 * so if the server crashes the blocks are still removed on the next startup.
 */
public final class TempBlockStore {

    private final JavaPlugin plugin;
    private final File file;
    private final Map<String, Entry> blocks = new LinkedHashMap<>();

    public TempBlockStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(new File(plugin.getDataFolder(), "minigame-recovery"), "temp-blocks.yml");
    }

    /** Places a temporary block if the spot is air. Returns true if placed. */
    public boolean place(Block block, Material material, String owner) {
        if (block == null || material == null || !block.getType().isAir()) {
            return false;
        }

        Entry entry = new Entry(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ(),
                block.getBlockData().getAsString(), material, owner);

        blocks.put(entry.id(), entry);

        if (!save()) {
            blocks.remove(entry.id());
            return false;
        }

        block.setType(material, false);
        return true;
    }

    public boolean isTemp(Block block) {
        return block != null && blocks.containsKey(id(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ()));
    }

    /** Removes one temporary block, putting back what was there. */
    public void remove(Block block) {
        Entry entry = blocks.remove(id(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ()));

        if (entry != null) {
            revert(entry);
            save();
        }
    }

    /** Removes every temporary block placed by an owner (e.g. one race). */
    public void removeOwnedBy(String owner) {
        List<Entry> owned = new ArrayList<>();

        for (Entry entry : blocks.values()) {
            if (Objects.equals(entry.owner, owner)) {
                owned.add(entry);
            }
        }

        for (Entry entry : owned) {
            blocks.remove(entry.id());
            revert(entry);
        }

        if (!owned.isEmpty()) {
            save();
        }
    }

    /** Startup / shutdown cleanup of everything, including blocks left over from a crash. */
    public void removeAll() {
        load();

        for (Entry entry : new ArrayList<>(blocks.values())) {
            revert(entry);
        }

        blocks.clear();
        save();
    }

    private void revert(Entry entry) {
        World world = Bukkit.getWorld(entry.world);

        if (world == null) {
            return;
        }

        Block block = world.getBlockAt(entry.x, entry.y, entry.z);

        // Only revert if the block is still the one we placed; never overwrite anything else.
        if (block.getType() != entry.placed) {
            return;
        }

        try {
            BlockData original = Bukkit.createBlockData(entry.original);
            block.setBlockData(original, false);
        } catch (IllegalArgumentException e) {
            block.setType(Material.AIR, false);
        }
    }

    private void load() {
        blocks.clear();

        if (!file.exists()) {
            return;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);

        for (Map<?, ?> map : yaml.getMapList("blocks")) {
            try {
                Entry entry = new Entry(
                        UUID.fromString(String.valueOf(map.get("world"))),
                        Integer.parseInt(String.valueOf(map.get("x"))),
                        Integer.parseInt(String.valueOf(map.get("y"))),
                        Integer.parseInt(String.valueOf(map.get("z"))),
                        String.valueOf(map.get("original")),
                        Material.valueOf(String.valueOf(map.get("placed"))),
                        String.valueOf(map.get("owner"))
                );
                blocks.put(entry.id(), entry);
            } catch (Exception e) {
                plugin.getLogger().warning("Skipped a bad temporary block entry: " + map);
            }
        }
    }

    private boolean save() {
        YamlConfiguration yaml = new YamlConfiguration();
        List<Map<String, Object>> list = new ArrayList<>();

        for (Entry entry : blocks.values()) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("world", entry.world.toString());
            map.put("x", entry.x);
            map.put("y", entry.y);
            map.put("z", entry.z);
            map.put("original", entry.original);
            map.put("placed", entry.placed.name());
            map.put("owner", entry.owner);
            list.add(map);
        }

        yaml.set("blocks", list);

        try {
            File parent = file.getParentFile();

            if (!parent.exists() && !parent.mkdirs()) {
                throw new IOException("Could not create " + parent.getPath());
            }

            yaml.save(file);
            return true;
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save temporary minigame blocks.", e);
            return false;
        }
    }

    private static String id(UUID world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    private record Entry(UUID world, int x, int y, int z, String original, Material placed, String owner) {
        String id() {
            return TempBlockStore.id(world, x, y, z);
        }
    }
}
