package me.josh.cubits.minigame.rally;

import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.minigame.common.RewardPool;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

/**
 * One race track, loaded from plugins/Cubits/races.yml.
 *
 * A track can be in the survival world or in its own world; the race protections are the same.
 */
public final class RallyTrack {

    /** A position without a world; the track's world is applied when it is used, so tracks load before their world. */
    public record Pos(double x, double y, double z, float yaw, float pitch) {
        public static Pos of(Location location) {
            return new Pos(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        }

        public static Pos parse(String text) {
            if (text == null) {
                return null;
            }

            String[] parts = text.split(",");

            if (parts.length < 3) {
                return null;
            }

            try {
                return new Pos(
                        Double.parseDouble(parts[0].trim()),
                        Double.parseDouble(parts[1].trim()),
                        Double.parseDouble(parts[2].trim()),
                        parts.length > 3 ? Float.parseFloat(parts[3].trim()) : 0F,
                        parts.length > 4 ? Float.parseFloat(parts[4].trim()) : 0F);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        public String format() {
            return String.format(Locale.ROOT, "%.2f,%.2f,%.2f,%.1f,%.1f", x, y, z, yaw, pitch);
        }

        public Location in(World world) {
            return new Location(world, x, y, z, yaw, pitch);
        }
    }

    public record Checkpoint(Pos pos, double radius) {
        public boolean contains(Location location) {
            Pos center = pos;

            double dx = location.getX() - center.x();
            double dz = location.getZ() - center.z();
            double dy = location.getY() - center.y();

            return dx * dx + dz * dz <= radius * radius && dy >= -2.0D && dy <= 4.0D;
        }
    }

    public static final String[] POOL_NAMES = {"finish", "first", "second", "third"};

    private final String id;
    private String displayName;
    private String worldName;
    private Pos pos1;
    private Pos pos2;
    private final List<Pos> starts = new ArrayList<>();
    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<Pos> crates = new ArrayList<>();
    private Pos cubitPark;
    private int laps = 1;
    private int minPlayers = 2;
    private int maxPlayers = 8;
    private final Map<CubitStat, Integer> statXp = new EnumMap<>(CubitStat.class);
    private final Map<String, RewardPool> pools = new HashMap<>();

    private RallyTrack(String id) {
        this.id = id;
    }

    public static RallyTrack load(String id, ConfigurationSection section, ConfigurationSection defaultRewards,
                                  ConfigurationSection defaultStatXp, Logger logger) {
        RallyTrack track = new RallyTrack(id);

        track.displayName = section.getString("display-name", id);
        track.worldName = section.getString("world");
        track.pos1 = Pos.parse(section.getString("region.pos1"));
        track.pos2 = Pos.parse(section.getString("region.pos2"));
        track.cubitPark = Pos.parse(section.getString("cubit-park"));
        track.laps = Math.max(1, section.getInt("laps", 1));
        track.minPlayers = Math.max(2, section.getInt("min-players", 2));
        track.maxPlayers = Math.max(track.minPlayers, section.getInt("max-players", 8));

        for (String text : section.getStringList("starts")) {
            Pos pos = Pos.parse(text);

            if (pos != null) {
                track.starts.add(pos);
            }
        }

        for (String text : section.getStringList("checkpoints")) {
            // "x,y,z,yaw,pitch|radius"
            String[] parts = text.split("\\|");
            Pos pos = Pos.parse(parts[0]);
            double radius = 3.0D;

            if (parts.length > 1) {
                try {
                    radius = Double.parseDouble(parts[1].trim());
                } catch (NumberFormatException ignored) {
                }
            }

            if (pos != null) {
                track.checkpoints.add(new Checkpoint(pos, Math.max(1.0D, radius)));
            }
        }

        for (String text : section.getStringList("crates")) {
            Pos pos = Pos.parse(text);

            if (pos != null) {
                track.crates.add(pos);
            }
        }

        ConfigurationSection xp = section.isConfigurationSection("stat-xp")
                ? section.getConfigurationSection("stat-xp")
                : defaultStatXp;

        if (xp != null) {
            for (String key : xp.getKeys(false)) {
                try {
                    track.statXp.put(CubitStat.valueOf(key.toUpperCase(Locale.ROOT)), Math.max(0, xp.getInt(key)));
                } catch (IllegalArgumentException e) {
                    logger.warning("Track " + id + ": unknown stat '" + key + "' in stat-xp.");
                }
            }
        }

        ConfigurationSection rewards = section.isConfigurationSection("rewards")
                ? section.getConfigurationSection("rewards")
                : defaultRewards;

        for (String pool : POOL_NAMES) {
            track.pools.put(pool, RewardPool.load(
                    rewards == null ? null : rewards.getConfigurationSection(pool), logger, "track " + id + " rewards." + pool));
        }

        return track;
    }

    /** Null when the track is ready to race; otherwise what is missing. */
    public String getProblem() {
        if (getWorld() == null) {
            return "its world '" + worldName + "' is not loaded";
        }

        if (pos1 == null || pos2 == null) {
            return "its region is not set (pos1 and pos2)";
        }

        if (starts.isEmpty()) {
            return "it has no start positions";
        }

        if (checkpoints.isEmpty()) {
            return "it has no checkpoints (the last one is the finish)";
        }

        return null;
    }

    public boolean isInRegion(Location location) {
        if (pos1 == null || pos2 == null || location == null || location.getWorld() == null) {
            return false;
        }

        World world = getWorld();

        if (world == null || !world.equals(location.getWorld())) {
            return false;
        }

        double minX = Math.floor(Math.min(pos1.x(), pos2.x()));
        double maxX = Math.floor(Math.max(pos1.x(), pos2.x())) + 1;
        double minY = Math.floor(Math.min(pos1.y(), pos2.y()));
        double maxY = Math.floor(Math.max(pos1.y(), pos2.y())) + 1;
        double minZ = Math.floor(Math.min(pos1.z(), pos2.z()));
        double maxZ = Math.floor(Math.max(pos1.z(), pos2.z())) + 1;

        return location.getX() >= minX && location.getX() < maxX
                && location.getY() >= minY && location.getY() < maxY
                && location.getZ() >= minZ && location.getZ() < maxZ;
    }

    public double getMinY() {
        return pos1 == null || pos2 == null ? -64 : Math.floor(Math.min(pos1.y(), pos2.y()));
    }

    public World getWorld() {
        return worldName == null ? null : Bukkit.getWorld(worldName);
    }

    public Location getCubitParkOrDefault() {
        World world = getWorld();

        if (world == null) {
            return null;
        }

        if (cubitPark != null) {
            return cubitPark.in(world);
        }

        return starts.isEmpty() ? null : starts.get(0).in(world).add(0, -10, 0);
    }

    public Location getStart(int index) {
        World world = getWorld();
        return world == null || starts.isEmpty() ? null : starts.get(index % starts.size()).in(world);
    }

    public Location getCheckpointLocation(int index) {
        World world = getWorld();
        return world == null ? null : checkpoints.get(index).pos().in(world);
    }

    public String getWorldName() {
        return worldName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<Pos> getStarts() {
        return starts;
    }

    public List<Checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public List<Pos> getCrates() {
        return crates;
    }

    public int getLaps() {
        return laps;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public int getMaxPlayers() {
        return Math.min(maxPlayers, Math.max(1, starts.size()));
    }

    public Map<CubitStat, Integer> getStatXp() {
        return statXp;
    }

    public RewardPool getPool(String name) {
        return pools.getOrDefault(name, RewardPool.empty());
    }
}
