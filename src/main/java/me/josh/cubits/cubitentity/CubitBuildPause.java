package me.josh.cubits.cubitentity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * "Build pause": while a player is placing or breaking blocks, their Cubit stops
 * following and waits behind them, so it does not wander into the build.
 * Runtime only, nothing here is saved.
 */
public final class CubitBuildPause {

    /** How long the Cubit keeps waiting after the player's last block place/break. */
    public static final long PAUSE_MILLIS = 6_000L;

    private static final Map<UUID, Long> PAUSED_UNTIL = new ConcurrentHashMap<>();

    private CubitBuildPause() {
    }

    public static void markBuilding(UUID playerUuid) {
        if (playerUuid != null) {
            PAUSED_UNTIL.put(playerUuid, System.currentTimeMillis() + PAUSE_MILLIS);
        }
    }

    public static boolean isPaused(UUID playerUuid) {
        if (playerUuid == null) {
            return false;
        }

        Long until = PAUSED_UNTIL.get(playerUuid);

        if (until == null) {
            return false;
        }

        if (until < System.currentTimeMillis()) {
            PAUSED_UNTIL.remove(playerUuid);
            return false;
        }

        return true;
    }

    public static void clear(UUID playerUuid) {
        if (playerUuid != null) {
            PAUSED_UNTIL.remove(playerUuid);
        }
    }
}
