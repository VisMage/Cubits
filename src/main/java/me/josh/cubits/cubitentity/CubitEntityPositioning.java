package me.josh.cubits.cubitentity;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class CubitEntityPositioning {
    /** How far behind the player a following Cubit likes to stay. */
    public static final double FOLLOW_DISTANCE = 2.5D;

    private CubitEntityPositioning() {
    }

    public static Location getBehindPlayer(Player player) {
        return getBehindPlayer(player, 1.25D);
    }

    public static Location getBehindPlayer(Player player, double distance) {
        Location location = player.getLocation().clone();

        Vector direction = getFlatFacing(player);

        Location behind = location.subtract(direction.multiply(distance));
        behind.setPitch(0.0F);

        return behind;
    }

    public static Location getInFrontOfPlayer(Player player) {
        return getInFrontOfPlayer(player, 1.15D);
    }

    public static Location getInFrontOfPlayer(Player player, double distance) {
        Location location = player.getLocation().clone();

        Vector direction = getFlatFacing(player);

        Location inFront = location.add(direction.multiply(distance));
        inFront.setPitch(0.0F);

        return inFront;
    }

    /** Horizontal unit vector of where the player is looking. */
    public static Vector getFlatFacing(Player player) {
        Vector direction = player.getLocation().getDirection();
        direction.setY(0);

        if (direction.lengthSquared() <= 0.0001D) {
            direction = new Vector(0, 0, 1);
        }

        return direction.normalize();
    }

    /**
     * True when {@code location} is in front of the player (inside their field of view,
     * roughly a 120 degree cone) and closer than {@code maxDistance}.
     */
    public static boolean isInFrontOf(Player player, Location location, double maxDistance) {
        if (location == null || !player.getWorld().equals(location.getWorld())) {
            return false;
        }

        Vector toLocation = location.toVector().subtract(player.getLocation().toVector());
        toLocation.setY(0);

        double distance = toLocation.length();

        if (distance > maxDistance) {
            return false;
        }

        if (distance < 0.0001D) {
            return true;
        }

        return getFlatFacing(player).dot(toLocation.normalize()) > 0.5D;
    }

    /**
     * A spot behind the player where a Cubit can stand: free space for its body and solid
     * ground underneath. Never returns a spot in front of the player. Falls back to the
     * player's own position (Cubits have no collision, so overlapping is harmless).
     */
    public static Location findSafeSpotBehind(Player player, double distance) {
        Location base = player.getLocation();
        Vector back = getFlatFacing(player).multiply(-1);
        Vector side = new Vector(-back.getZ(), 0, back.getX());

        Vector[] offsets = {
                back.clone().multiply(distance),
                back.clone().multiply(distance).add(side.clone().multiply(1.0D)),
                back.clone().multiply(distance).subtract(side.clone().multiply(1.0D)),
                back.clone().multiply(distance * 0.6D),
                back.clone().multiply(distance + 1.0D),
                side.clone().multiply(1.5D),
                side.clone().multiply(-1.5D),
        };

        for (Vector offset : offsets) {
            Location candidate = base.clone().add(offset);

            for (int dy : new int[]{0, 1, -1, 2, -2}) {
                Location spot = candidate.clone().add(0, dy, 0);

                if (isStandable(spot)) {
                    Location result = spot.getBlock().getLocation().add(
                            spot.getX() - spot.getBlockX(),
                            0,
                            spot.getZ() - spot.getBlockZ()
                    );
                    result.setYaw(base.getYaw());
                    result.setPitch(0.0F);
                    return result;
                }
            }
        }

        Location fallback = base.clone();
        fallback.setPitch(0.0F);
        return fallback;
    }

    private static boolean isStandable(Location feet) {
        World world = feet.getWorld();

        if (world == null) {
            return false;
        }

        Block feetBlock = feet.getBlock();
        Block headBlock = feetBlock.getRelative(0, 1, 0);
        Block ground = feetBlock.getRelative(0, -1, 0);

        return feetBlock.isPassable()
                && !feetBlock.isLiquid()
                && headBlock.isPassable()
                && ground.getType().isSolid();
    }
}
