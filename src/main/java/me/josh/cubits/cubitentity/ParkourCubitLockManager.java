package me.josh.cubits.cubitentity;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class ParkourCubitLockManager {

    private static final Map<UUID, Location> LOCKS = new HashMap<>();
    private static BukkitTask task;

    private ParkourCubitLockManager() {
    }

    public static void start(Main plugin) {
        if (task != null) {
            task.cancel();
        }

        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> tick(plugin), 1L, 1L);
    }

    public static void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        LOCKS.clear();
    }

    public static boolean isLocked(UUID uuid) {
        return LOCKS.containsKey(uuid);
    }

    public static void lock(Main plugin, Player player, Location location) {
        if (player == null || location == null || location.getWorld() == null) {
            return;
        }

        LOCKS.put(player.getUniqueId(), location.clone());
        teleportAndFreeze(plugin, player, location.clone());
    }

    public static void unlock(Main plugin, Player player) {
        if (player == null) {
            return;
        }

        LOCKS.remove(player.getUniqueId());
        restoreActiveCubit(plugin, player);
    }

    private static void tick(Main plugin) {
        Iterator<Map.Entry<UUID, Location>> iterator = LOCKS.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<UUID, Location> entry = iterator.next();

            Player player = Bukkit.getPlayer(entry.getKey());

            if (player == null || !player.isOnline()) {
                iterator.remove();
                continue;
            }

            teleportAndFreeze(plugin, player, entry.getValue().clone());
        }
    }

    private static CubitEntity getActiveCubitEntity(Main plugin, Player player) {
        if (plugin.getPlayerProfileManager() == null) {
            return null;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());

        if (profile == null) {
            return null;
        }

        CubitEntity entity = profile.getActiveCubitEntity();

        if (entity == null || !entity.isActive()) {
            return null;
        }

        return entity;
    }

    private static void teleportAndFreeze(Main plugin, Player player, Location location) {
        CubitEntity entity = getActiveCubitEntity(plugin, player);

        if (entity == null) {
            return;
        }

        Wolf wolf = entity.getWolf();

        if (wolf != null && !wolf.isDead()) {
            wolf.setAI(false);
            wolf.setGravity(false);
            wolf.setCollidable(false);
            wolf.setTarget(null);
            wolf.teleport(location);
        }

        ArmorStand armorStand = entity.getArmorStand();

        if (armorStand != null && !armorStand.isDead()) {
            armorStand.setGravity(false);
            armorStand.teleport(location.clone().add(0, -0.5, 0));
        }
    }

    private static void restoreActiveCubit(Main plugin, Player player) {
        CubitEntity entity = getActiveCubitEntity(plugin, player);

        if (entity == null) {
            return;
        }

        Wolf wolf = entity.getWolf();

        if (wolf != null && !wolf.isDead()) {
            wolf.setAI(true);
            wolf.setGravity(true);
            wolf.setCollidable(false); // Cubits never collide with players
            wolf.setTarget(null);
            wolf.teleport(player.getLocation());
        }

        ArmorStand armorStand = entity.getArmorStand();

        if (armorStand != null && !armorStand.isDead()) {
            armorStand.setGravity(false);
            armorStand.teleport(player.getLocation().clone().add(0, -0.5, 0));
        }
    }
}
