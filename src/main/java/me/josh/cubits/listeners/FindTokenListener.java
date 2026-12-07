package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.utils.FishingEventUtil;
import me.josh.cubits.utils.SoundUtil;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;

import java.util.concurrent.ThreadLocalRandom;

public class FindTokenListener implements Listener {
    private final Main plugin;

    public FindTokenListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (!FishingEventUtil.isActualFishingCatch(event)) {
            return;
        }

        if (!(event.getCaught() instanceof Item)) {
            return;
        }

        Player player = event.getPlayer();

        if (roll(0.013333334D)) {
            giveToken(player, MiniGameToken.FISHING, "You gained a Fishing Token!");
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        if (!player.isDead()) {
            return;
        }

        if (player.getKiller() == null) {
            return;
        }

        if (!player.getWorld().getName().equalsIgnoreCase("SG_World")) {
            return;
        }

        if (roll(1.0D)) {
            giveToken(player, MiniGameToken.COMBAT, "You gained a Combat Token!");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!player.getWorld().getName().equalsIgnoreCase("Minegame_World")) {
            return;
        }

        if (!(event.getDamager() instanceof Arrow)) {
            return;
        }

        if (roll(0.33D)) {
            giveToken(player, MiniGameToken.COMBAT, "You gained a Combat Token!");
        }
    }

    private void giveToken(Player player, MiniGameToken token, String message) {
        if (player == null || token == null || plugin.getPlayerProfileManager() == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        player.sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + message);
        profile.addMiniGameTokens(token, 1);

        SoundUtil.playToPlayer(player, Sound.BLOCK_BEEHIVE_ENTER, 1, 1);
    }

    private boolean roll(double chance) {
        return ThreadLocalRandom.current().nextDouble() < chance;
    }
}