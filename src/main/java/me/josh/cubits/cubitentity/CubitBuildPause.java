package me.josh.cubits.cubitentity;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * "Build pause": while a player is placing or breaking blocks, their Cubit stops
 * wandering, keeps out of their crosshair and waits, so it does not get into the build.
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

    /** True when the player holds something they could place (main or off hand). */
    public static boolean isHoldingBlock(Player player) {
        return isPlaceable(player.getInventory().getItemInMainHand())
                || isPlaceable(player.getInventory().getItemInOffHand());
    }

    private static boolean isPlaceable(ItemStack item) {
        return item != null && !item.getType().isAir() && item.getType().isBlock();
    }

    /**
     * The player is (or is about to be) building, so the Cubit should keep out of their
     * crosshair: they placed/broke a block recently, or they are holding a block
     * without sneaking.
     */
    public static boolean wantsSpace(Player player) {
        return isPaused(player.getUniqueId()) || (isHoldingBlock(player) && !player.isSneaking());
    }

    /**
     * Whether the Cubit's click box should catch the player's right clicks.
     * Sneaking means "I want my Cubit" (shift-right-click opens its menu), so the box is
     * shown then, unless the player is mid-build with a block in hand. Holding a block
     * without sneaking hides it so clicks go to the block behind.
     */
    public static boolean isClickable(Player player) {
        boolean paused = isPaused(player.getUniqueId());

        if (isHoldingBlock(player)) {
            return player.isSneaking() && !paused;
        }

        return player.isSneaking() || !paused;
    }

    public static void clear(UUID playerUuid) {
        if (playerUuid != null) {
            PAUSED_UNTIL.remove(playerUuid);
        }
    }
}
