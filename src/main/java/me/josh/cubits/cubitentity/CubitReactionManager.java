package me.josh.cubits.cubitentity;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.ThreadLocalRandom;

public final class CubitReactionManager {
    private static final double EMOTE_HEIGHT_ABOVE_CUBIT = 1.25D;

    private CubitReactionManager() {
    }

    public static void playPet(Main plugin, Player player, PlayerProfile profile) {
        CubitEntity cubitEntity = getActiveCubitEntity(profile);

        if (cubitEntity == null) {
            return;
        }

        Location location = cubitEntity.getVisualLocation();

        if (location == null) {
            return;
        }

        player.getWorld().spawnParticle(
                Particle.HEART,
                location,
                6,
                0.25D,
                0.35D,
                0.25D,
                0.0D
        );

        player.playSound(player.getLocation(), Sound.ENTITY_WOLF_AMBIENT, 0.7F, 1.35F);

        spawnTemporaryText(plugin, getEmoteLocation(cubitEntity), "❤", 35L);
        playHopParticles(plugin, location);
    }

    public static void playFeed(Main plugin, Player player, PlayerProfile profile) {
        CubitEntity cubitEntity = getActiveCubitEntity(profile);

        if (cubitEntity == null) {
            return;
        }

        Location location = cubitEntity.getVisualLocation();

        if (location == null) {
            return;
        }

        player.getWorld().spawnParticle(
                Particle.HEART,
                location,
                10,
                0.35D,
                0.45D,
                0.35D,
                0.0D
        );

        player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EAT, 0.8F, 1.2F);
        player.playSound(player.getLocation(), Sound.ENTITY_WOLF_AMBIENT, 0.5F, 1.5F);

        spawnTemporaryText(plugin, getEmoteLocation(cubitEntity), "❤", 40L);
        playHopParticles(plugin, location);
    }

    public static void playItemFind(Main plugin, Player player, PlayerProfile profile) {
        CubitEntity cubitEntity = getActiveCubitEntity(profile);

        if (cubitEntity == null) {
            return;
        }

        Location location = cubitEntity.getVisualLocation();

        if (location == null) {
            return;
        }

        player.getWorld().spawnParticle(
                Particle.ENCHANT,
                location,
                18,
                0.35D,
                0.4D,
                0.35D,
                0.15D
        );

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.45F, 1.45F);
        spawnTemporaryText(plugin, getEmoteLocation(cubitEntity), "!", 30L);
    }

    public static void playCubitFound(Main plugin, Player player, PlayerProfile profile) {
        CubitEntity cubitEntity = getActiveCubitEntity(profile);

        if (cubitEntity == null) {
            return;
        }

        Location location = cubitEntity.getVisualLocation();

        if (location == null) {
            return;
        }

        player.getWorld().spawnParticle(
                Particle.TOTEM_OF_UNDYING,
                location,
                35,
                0.45D,
                0.55D,
                0.45D,
                0.08D
        );

        player.getWorld().spawnParticle(
                Particle.FIREWORK,
                location,
                20,
                0.35D,
                0.35D,
                0.35D,
                0.08D
        );

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.6F, 1.35F);
        spawnTemporaryText(plugin, getEmoteLocation(cubitEntity), "✦", 45L);
    }

    public static void playFishingCatch(Main plugin, Player player, PlayerProfile profile) {
        CubitEntity cubitEntity = getActiveCubitEntity(profile);

        if (cubitEntity == null) {
            return;
        }

        Location location = cubitEntity.getVisualLocation();

        if (location == null) {
            return;
        }

        player.getWorld().spawnParticle(
                Particle.SPLASH,
                location,
                12,
                0.3D,
                0.35D,
                0.3D,
                0.05D
        );

        player.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_SPLASH, 0.5F, 1.4F);
        spawnTemporaryText(plugin, getEmoteLocation(cubitEntity), "♪", 30L);
    }

    public static void playTeleport(Main plugin, Player player, PlayerProfile profile) {
        CubitEntity cubitEntity = getActiveCubitEntity(profile);

        if (cubitEntity == null) {
            return;
        }

        Location location = cubitEntity.getVisualLocation();

        if (location == null) {
            return;
        }

        player.getWorld().spawnParticle(
                Particle.PORTAL,
                location,
                20,
                0.35D,
                0.35D,
                0.35D,
                0.1D
        );

        spawnTemporaryText(plugin, getEmoteLocation(cubitEntity), "?", 25L);
    }

    public static void playIdleEmote(Main plugin, Player player, PlayerProfile profile) {
        CubitEntity cubitEntity = getActiveCubitEntity(profile);

        if (cubitEntity == null) {
            return;
        }

        Location location = cubitEntity.getVisualLocation();

        if (location == null) {
            return;
        }

        String[] emotes = {"?", "!", "♪", "❤", "✦"};
        String emote = emotes[ThreadLocalRandom.current().nextInt(emotes.length)];

        spawnTemporaryText(plugin, getEmoteLocation(cubitEntity), emote, 35L);

        if (ThreadLocalRandom.current().nextDouble() < 0.25D) {
            player.getWorld().spawnParticle(
                    Particle.ENCHANT,
                    location,
                    8,
                    0.25D,
                    0.25D,
                    0.25D,
                    0.1D
            );
        }
    }

    private static CubitEntity getActiveCubitEntity(PlayerProfile profile) {
        if (profile == null) {
            return null;
        }

        CubitEntity cubitEntity = profile.getActiveCubitEntity();

        if (cubitEntity == null || !cubitEntity.isActive()) {
            return null;
        }

        return cubitEntity;
    }

    private static void spawnTemporaryText(
            Main plugin,
            Location location,
            String text,
            long lifetimeTicks
    ) {
        if (plugin == null || location == null || location.getWorld() == null || text == null) {
            return;
        }

        TextDisplay display = location.getWorld().spawn(location, TextDisplay.class);

        display.setText(text);
        display.setBillboard(Display.Billboard.CENTER);
        display.setPersistent(false);
        display.setGravity(false);
        display.setSeeThrough(true);
        display.setShadowed(false);
        display.setDefaultBackground(false);

        Bukkit.getScheduler().runTaskLater(plugin, display::remove, lifetimeTicks);
    }

    private static void playHopParticles(Main plugin, Location baseLocation) {
        if (plugin == null || baseLocation == null || baseLocation.getWorld() == null) {
            return;
        }

        new BukkitRunnable() {
            private int ticks = 0;

            @Override
            public void run() {
                if (ticks >= 8) {
                    cancel();
                    return;
                }

                double yOffset = Math.sin(ticks / 8.0D * Math.PI) * 0.35D;

                baseLocation.getWorld().spawnParticle(
                        Particle.DUST,
                        baseLocation.clone().add(0.0D, yOffset, 0.0D),
                        4,
                        0.15D,
                        0.08D,
                        0.15D,
                        0.0D,
                        new Particle.DustOptions(Color.AQUA, 1.1F)
                );

                ticks += 2;
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private static Location getEmoteLocation(CubitEntity cubitEntity) {
        if (cubitEntity == null) {
            return null;
        }

        Location visualLocation = cubitEntity.getVisualLocation();

        if (visualLocation == null) {
            return null;
        }

        double sizeBonus = 0.0D;

        if (cubitEntity.getCubit() != null) {
            int size = Math.max(1, cubitEntity.getCubit().getSize());
            sizeBonus = (size - 1) * 0.55D;
        }

        return visualLocation.clone().add(
                0.0D,
                EMOTE_HEIGHT_ABOVE_CUBIT + sizeBonus,
                0.0D
        );
    }

}