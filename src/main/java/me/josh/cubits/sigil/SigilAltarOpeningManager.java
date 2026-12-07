package me.josh.cubits.sigil;

import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SigilAltarOpeningManager {
    private static final Set<UUID> SUMMONING_PLAYERS = ConcurrentHashMap.newKeySet();

    private SigilAltarOpeningManager() {
    }

    public static boolean isSummoning(Player player) {
        return player != null && SUMMONING_PLAYERS.contains(player.getUniqueId());
    }

    public static boolean beginSummoning(Player player) {
        return player != null && SUMMONING_PLAYERS.add(player.getUniqueId());
    }

    public static void finishSummoning(Player player) {
        if (player != null) {
            SUMMONING_PLAYERS.remove(player.getUniqueId());
        }
    }
}