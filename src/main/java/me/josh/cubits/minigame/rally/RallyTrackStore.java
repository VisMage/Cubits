package me.josh.cubits.minigame.rally;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/** Loads and edits plugins/Cubits/races.yml (tracks and settings) and rally-times.yml (best times). */
public final class RallyTrackStore {

    private final JavaPlugin plugin;
    private final File file;
    private final File timesFile;
    private YamlConfiguration yaml;
    private YamlConfiguration times;
    private final Map<String, RallyTrack> tracks = new LinkedHashMap<>();

    public RallyTrackStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "races.yml");
        this.timesFile = new File(plugin.getDataFolder(), "rally-times.yml");
    }

    public void reload() {
        if (!file.exists()) {
            plugin.saveResource("races.yml", false);
        }

        yaml = YamlConfiguration.loadConfiguration(file);
        times = YamlConfiguration.loadConfiguration(timesFile);
        tracks.clear();

        ConfigurationSection section = yaml.getConfigurationSection("tracks");

        if (section == null) {
            return;
        }

        for (String id : section.getKeys(false)) {
            ConfigurationSection trackSection = section.getConfigurationSection(id);

            if (trackSection == null) {
                continue;
            }

            try {
                tracks.put(id.toLowerCase(Locale.ROOT), RallyTrack.load(id.toLowerCase(Locale.ROOT), trackSection,
                        yaml.getConfigurationSection("default-rewards"),
                        yaml.getConfigurationSection("default-stat-xp"),
                        plugin.getLogger()));
            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Could not load race track '" + id + "'.", e);
            }
        }
    }

    public RallyTrack get(String id) {
        return id == null ? null : tracks.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<RallyTrack> all() {
        return tracks.values();
    }

    // ------------------------------------------------------------- settings

    public int setting(String key, int fallback) {
        return yaml.getInt("settings." + key, fallback);
    }

    public double settingDouble(String key, double fallback) {
        return yaml.getDouble("settings." + key, fallback);
    }

    public boolean settingBoolean(String key, boolean fallback) {
        return yaml.getBoolean("settings." + key, fallback);
    }

    // ------------------------------------------------------------- editing (setup commands)

    /** The raw section of a track for setup commands; created if missing. */
    public ConfigurationSection edit(String id) {
        String key = "tracks." + id.toLowerCase(Locale.ROOT);
        ConfigurationSection section = yaml.getConfigurationSection(key);
        return section != null ? section : yaml.createSection(key);
    }

    public boolean exists(String id) {
        return yaml.isConfigurationSection("tracks." + id.toLowerCase(Locale.ROOT));
    }

    public void delete(String id) {
        yaml.set("tracks." + id.toLowerCase(Locale.ROOT), null);
    }

    public void appendToList(ConfigurationSection section, String path, String value) {
        List<String> list = new ArrayList<>(section.getStringList(path));
        list.add(value);
        section.set(path, list);
    }

    /** Saves edits and reloads every track. */
    public boolean saveAndReload() {
        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save races.yml.", e);
            return false;
        }

        reload();
        return true;
    }

    // ------------------------------------------------------------- best times

    public long getBestTime(String trackId, UUID player) {
        return times.getLong(trackId + "." + player, -1L);
    }

    /** Records a time; returns true if it is a new personal best. */
    public boolean recordTime(String trackId, UUID player, String name, long millis) {
        long best = getBestTime(trackId, player);

        if (best >= 0 && best <= millis) {
            return false;
        }

        times.set(trackId + "." + player, millis);
        times.set("names." + player, name);

        try {
            times.save(timesFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Could not save rally-times.yml.", e);
        }

        return true;
    }
}
