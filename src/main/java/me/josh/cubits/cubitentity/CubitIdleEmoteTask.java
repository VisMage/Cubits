package me.josh.cubits.cubitentity;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.concurrent.ThreadLocalRandom;

public class CubitIdleEmoteTask extends BukkitRunnable {
    /*
     * This is the chance each time the task checks.
     *
     * 0.10D = 10%
     * 0.20D = 20%
     * 0.35D = 35%
     */
    private static final double IDLE_EMOTE_CHANCE = 0.10D;

    private final Main plugin;

    public CubitIdleEmoteTask(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        if (plugin == null || plugin.getPlayerProfileManager() == null) {
            return;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (ThreadLocalRandom.current().nextDouble() >= IDLE_EMOTE_CHANCE) {
                continue;
            }

            PlayerProfile profile = plugin.getPlayerProfileManager()
                    .getProfileOf(player.getUniqueId());

            if (profile == null) {
                continue;
            }

            CubitReactionManager.playIdleEmote(plugin, player, profile);
        }
    }
}