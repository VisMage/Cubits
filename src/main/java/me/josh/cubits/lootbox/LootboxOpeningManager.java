package me.josh.cubits.lootbox;

import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LootboxOpeningManager {
    private static final Set<UUID> OPENING_PLAYERS = ConcurrentHashMap.newKeySet();

    private LootboxOpeningManager() {
    }

    public static boolean isOpening(Player player) {
        return player != null && isOpening(player.getUniqueId());
    }

    public static boolean isOpening(UUID uuid) {
        return uuid != null && OPENING_PLAYERS.contains(uuid);
    }

    public static boolean beginOpening(Player player) {
        if (player == null) {
            return false;
        }

        return OPENING_PLAYERS.add(player.getUniqueId());
    }

    public static void finishOpening(Player player) {
        if (player == null) {
            return;
        }

        OPENING_PLAYERS.remove(player.getUniqueId());
    }
}
