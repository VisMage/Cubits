package me.josh.cubits.cubitentity;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class CubitEntityPositioning {
    private CubitEntityPositioning() {
    }

    public static Location getBehindPlayer(Player player) {
        return getBehindPlayer(player, 1.25D);
    }

    public static Location getBehindPlayer(Player player, double distance) {
        Location location = player.getLocation().clone();

        Vector direction = location.getDirection();
        direction.setY(0);

        if (direction.lengthSquared() <= 0.0001D) {
            direction = new Vector(0, 0, 1);
        }

        direction.normalize();

        Location behind = location.subtract(direction.multiply(distance));
        behind.setPitch(0.0F);

        return behind;
    }

    public static Location getInFrontOfPlayer(Player player) {
        return getInFrontOfPlayer(player, 1.15D);
    }

    public static Location getInFrontOfPlayer(Player player, double distance) {
        Location location = player.getLocation().clone();

        Vector direction = location.getDirection();
        direction.setY(0);

        if (direction.lengthSquared() <= 0.0001D) {
            direction = new Vector(0, 0, 1);
        }

        direction.normalize();

        Location inFront = location.add(direction.multiply(distance));
        inFront.setPitch(0.0F);

        return inFront;
    }
}