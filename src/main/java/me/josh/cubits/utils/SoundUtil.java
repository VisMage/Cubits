package me.josh.cubits.utils;

import me.josh.cubits.Main;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class SoundUtil {
    private SoundUtil() {
    }

    public static void playToPlayer(Player player, Sound sound, float volume, float pitch) {
        if (player == null || sound == null) {
            return;
        }

        player.playSound(player.getLocation(), sound, volume, pitch);
    }

    public static void playToPlayer(Player player, Sound sound, int volume, int pitch) {
        playToPlayer(player, sound, (float) volume, (float) pitch);
    }

    public static void playToAll(Sound sound, float volume, float pitch) {
        if (Main.getInstance() == null || sound == null) {
            return;
        }

        for (Player player : Main.getInstance().getServer().getOnlinePlayers()) {
            playToPlayer(player, sound, volume, pitch);
        }
    }

    public static void playToAll(Sound sound, int volume, int pitch) {
        playToAll(sound, (float) volume, (float) pitch);
    }

    /**
     * Legacy method. Keep this for truly global sounds only.
     */
    @Deprecated
    public static void PlaySoundAll(Sound sound, int volume, int pitch) {
        playToAll(sound, volume, pitch);
    }
}