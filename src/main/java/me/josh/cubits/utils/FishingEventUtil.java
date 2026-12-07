package me.josh.cubits.utils;

import org.bukkit.entity.Item;
import org.bukkit.event.player.PlayerFishEvent;

public final class FishingEventUtil {
    private FishingEventUtil() {
    }

    public static boolean isActualFishingCatch(PlayerFishEvent event) {
        if (event == null) {
            return false;
        }

        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return false;
        }

        return event.getCaught() instanceof Item;
    }
}
