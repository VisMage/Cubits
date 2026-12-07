package me.josh.cubits.cubitentity;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.scheduler.BukkitRunnable;

public class WolfTeleportRadius extends BukkitRunnable {
    private final Main plugin;

    public WolfTeleportRadius(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        if (plugin.getPlayerProfileManager() == null) {
            return;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerProfile profile = plugin.getPlayerProfileManager()
                    .getProfileOf(player.getUniqueId());

            if (profile == null || profile.getActiveCubitEntity() == null) {
                continue;
            }

            if (ParkourCubitLockManager.isLocked(player.getUniqueId())) {
                continue;
            }

            CubitEntity activeCubitEntity = profile.getActiveCubitEntity();

            Cubit activeCubit = activeCubitEntity.getCubit();

            if (activeCubit == null) {
                activeCubit = profile.getLastEquippedCubit();
            }

            if (activeCubit == null) {
                continue;
            }

            if (!CubitEntityWorldRules.canSpawnCubitEntity(player.getWorld())) {
                activeCubitEntity.DespawnCubit();
                continue;
            }

            if (!activeCubitEntity.isActive()) {
                activeCubitEntity.EquipCubit(plugin, player, activeCubit);
                continue;
            }

            Wolf wolf = activeCubitEntity.getWolf();

            if (wolf == null || wolf.isDead()) {
                activeCubitEntity.EquipCubit(plugin, player, activeCubit);
                continue;
            }

            boolean differentWorld = !wolf.getWorld().equals(player.getWorld());

            boolean tooFar = false;

            if (!differentWorld) {
                // 12 blocks: the same range vanilla wolves teleport at (that vanilla teleport is now
                // disabled because it often put the Cubit right in front of the player).
                tooFar = wolf.getLocation().distanceSquared(player.getLocation()) > 144.0D;
            }

            if (!differentWorld && !tooFar) {
                wolf.setTarget(null);
                wolf.setSitting(false);
                activeCubitEntity.setClickableFor(plugin, player, !CubitBuildPause.isPaused(player.getUniqueId()));
                continue;
            }

            if (!differentWorld) {
                wolf.getWorld().spawnParticle(
                        Particle.PORTAL,
                        wolf.getLocation().add(0.0D, 0.8D, 0.0D),
                        20,
                        0.3D,
                        0.4D,
                        0.3D,
                        0.1D
                );
            }

            activeCubitEntity.teleportBehind(player);

            if (activeCubitEntity.getVisualLocation() != null) {
                player.getWorld().spawnParticle(
                        Particle.PORTAL,
                        activeCubitEntity.getVisualLocation(),
                        20,
                        0.3D,
                        0.4D,
                        0.3D,
                        0.1D
                );
            }

            CubitReactionManager.playTeleport(plugin, player, profile);

            if (activeCubitEntity.getWolf() != null) {
                activeCubitEntity.getWolf().setTarget(null);
                activeCubitEntity.getWolf().setSitting(false);
            }
        }
    }
}