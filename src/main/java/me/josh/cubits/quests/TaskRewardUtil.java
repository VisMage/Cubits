package me.josh.cubits.quests;

import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class TaskRewardUtil {
    private static final double MOSSY_KEY_CHANCE = 1.0D / 3.0D;

    private TaskRewardUtil() {
    }

    public static void notifyFishingTaskComplete(Player player) {
        if (player == null) {
            return;
        }

        player.sendMessage(
                ChatColor.AQUA + "Fishing Task Complete! "
                        + ChatColor.GRAY + "Return to the Fisherman to claim your reward."
        );

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9F, 1.2F);
    }

    public static void notifySlayerTaskComplete(Player player) {
        if (player == null) {
            return;
        }

        player.sendMessage(
                ChatColor.RED + "Slayer Task Complete! "
                        + ChatColor.GRAY + "Return to the Slayer menu to claim your reward."
        );

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9F, 1.1F);
    }

    public static void giveFishingTaskHandInReward(
            Player player,
            PlayerProfile profile,
            int tokenReward
    ) {
        if (player == null || profile == null) {
            return;
        }

        int safeReward = Math.max(0, tokenReward);

        if (safeReward > 0) {
            /*
             * Important:
             * Your Fishing Token shop uses MiniGameToken.FISHING.
             * Your older task code used MiniGameToken.FISHING.
             * This change makes task rewards match the shop currency.
             */
            profile.addMiniGameTokens(MiniGameToken.FISHING, safeReward);
        }

        player.sendMessage(
                ChatColor.AQUA + "Fishing task claimed! "
                        + ChatColor.GRAY + "You received "
                        + ChatColor.AQUA + safeReward
                        + ChatColor.GRAY + " Fishing Tokens."
        );

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.9F, 1.35F);

        tryGiveMossyKey(player, profile);
    }

    public static void giveSlayerTaskHandInReward(
            Player player,
            PlayerProfile profile,
            int tokenReward
    ) {
        if (player == null || profile == null) {
            return;
        }

        int safeReward = Math.max(0, tokenReward);

        if (safeReward > 0) {
            profile.addMiniGameTokens(MiniGameToken.SLAYER_TOKENS, safeReward);
        }

        player.sendMessage(
                ChatColor.RED + "Slayer task claimed! "
                        + ChatColor.GRAY + "You received "
                        + ChatColor.RED + safeReward
                        + ChatColor.GRAY + " Slayer Tokens."
        );

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.9F, 1.15F);

        tryGiveMossyKey(player, profile);
    }

    private static void tryGiveMossyKey(Player player, PlayerProfile profile) {
        if (ThreadLocalRandom.current().nextDouble() >= MOSSY_KEY_CHANCE) {
            return;
        }

        profile.addCubitItem(ItemBase.KEY_MOSSY, 1);

        player.sendMessage(
                ChatColor.GREEN + "Bonus reward! "
                        + ChatColor.GRAY + "You also received a "
                        + ChatColor.GOLD + ItemBase.KEY_MOSSY.getName()
                        + ChatColor.GRAY + "."
        );

        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.9F, 1.4F);
    }
}