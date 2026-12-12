package me.josh.cubits.cubitentity;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;

public class Animator {
    private final Main plugin;

    private static int ticker = 0;

    public Animator(Main plugin) {
        this.plugin = plugin;
    }

    public void runGlobalAnimation() {
        if (plugin == null || plugin.getPlayerProfileManager() == null) {
            return;
        }

        double bobOffset = getBobOffset();

        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerProfile profile = plugin.getPlayerProfileManager()
                    .getProfileOf(player.getUniqueId());

            if (profile == null) {
                continue;
            }

            CubitEntity cubitEntity = profile.getActiveCubitEntity();

            if (cubitEntity == null || !cubitEntity.isActive()) {
                continue;
            }

            Wolf wolf = cubitEntity.getWolf();
            ArmorStand armorStand = cubitEntity.getArmorStand();
            Cubit cubit = cubitEntity.getCubit();

            if (wolf == null || armorStand == null || cubit == null) {
                continue;
            }

            if (wolf.isDead() || armorStand.isDead()) {
                continue;
            }

            if (!wolf.getWorld().equals(player.getWorld())) {
                continue;
            }

            animateArmorStand(armorStand, wolf, bobOffset);
            cubitEntity.moveInteractionToArmorStand(armorStand.getLocation());
            cubitEntity.setClickableFor(plugin, player, CubitBuildPause.isClickable(player));
            spawnAmbientParticles(player, cubitEntity, cubit);
            keepWolfPassive(wolf);
        }
    }

    private double getBobOffset() {
        /*
         * GameManager currently runs Animator every 2 ticks.
         * This creates a soft up/down bob over about 40 animation ticks.
         */
        double bobOffset;

        if (ticker > 20) {
            bobOffset = -(ticker - 40) / 100.0D;

            if (ticker > 40) {
                ticker = 0;
            }
        } else {
            bobOffset = ticker / 100.0D;
        }

        ticker++;
        return bobOffset;
    }

    private void animateArmorStand(ArmorStand armorStand, Wolf wolf, double bobOffset) {
        Location wolfLocation = wolf.getLocation();

        Location armorStandLocation = wolfLocation.clone().add(
                0.0D,
                -0.5D + bobOffset,
                0.0D
        );

        armorStandLocation.setYaw(wolfLocation.getYaw());
        armorStandLocation.setPitch(0.0F);

        armorStand.teleport(armorStandLocation);
    }

    private void spawnAmbientParticles(
            Player player,
            CubitEntity cubitEntity,
            Cubit cubit
    ) {
        Location visualLocation = cubitEntity.getVisualLocation();

        if (visualLocation == null) {
            return;
        }

        World world = player.getWorld();

        /*
         * Small normal Cubit sparkle.
         * Reduced from the older 15 particles every animation tick so it is
         * less visually noisy and easier on the server.
         */
        world.spawnParticle(
                Particle.DUST,
                visualLocation.clone().add(0.0D, 0.1D, 0.0D),
                3,
                0.18D,
                0.18D,
                0.18D,
                0.0D,
                new Particle.DustOptions(Color.AQUA, 0.9F)
        );

        if (cubit.getShiny() == 1) {
            world.spawnParticle(
                    Particle.ELECTRIC_SPARK,
                    visualLocation.clone().add(0.0D, 0.15D, 0.0D),
                    4,
                    0.25D,
                    0.35D,
                    0.25D,
                    0.05D
            );
        }
    }

    private void keepWolfPassive(Wolf wolf) {
        wolf.setTarget(null);
        wolf.setSitting(false);
    }
}