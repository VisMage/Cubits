package me.josh.cubits.utils;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class PermissionUtil {
    private PermissionUtil() {
    }

    public static boolean require(Player player, String permission) {
        if (player == null) {
            return false;
        }

        if (player.hasPermission(permission)) {
            return true;
        }

        player.sendMessage(ChatColor.RED + "You do not have permission to use that command.");
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);

        return false;
    }
}
