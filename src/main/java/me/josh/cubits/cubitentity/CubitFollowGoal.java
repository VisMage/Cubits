package me.josh.cubits.cubitentity;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import me.josh.cubits.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Replaces the vanilla wolf AI for a Cubit's (invisible) wolf.
 *
 * The Cubit is a loose companion: it wanders to spots a few blocks around the player,
 * idles there for a few seconds looking around, then picks another spot. It can be in
 * front of the player, so they can turn and see it and shift-right-click it.
 *
 * It keeps out of the way of building:
 * - while the player is building (placed/broke a block recently, see CubitBuildPause) or
 *   holds a block without sneaking, it never stands in front of them or in their
 *   crosshair; if it is there it steps aside (to the side or behind),
 * - while building it otherwise stays where it is instead of wandering,
 * - while the player sneaks it stops and looks at them, so it is easy to click.
 *
 * It never teleports in front of the player (the vanilla wolf teleport goal is removed).
 * Long-distance catch-up is handled by WolfTeleportRadius (teleports behind the player).
 */
public class CubitFollowGoal implements Goal<Wolf> {

    /** Wander spots are picked this far from the player. */
    private static final double WANDER_MIN = 2.0D;
    private static final double WANDER_MAX = 4.5D;
    /** A wander spot further than this from the (moving) player is dropped. */
    private static final double TARGET_MAX_FROM_OWNER = 5.5D;
    /** Further than this, the Cubit hurries back towards the player. */
    private static final double CATCH_UP_DISTANCE = 6.5D;
    private static final double TOO_CLOSE = 1.3D;
    /** While building, the Cubit keeps out of this distance in front of the player. */
    private static final double BUILD_ZONE = 4.5D;
    /** Reach used for the crosshair check (survival reach is 4.5, plus a little margin). */
    private static final double CROSSHAIR_REACH = 5.5D;
    private static final double CROSSHAIR_RADIUS = 0.9D;
    private static final double ARRIVED = 1.0D;
    private static final int REPATH_TICKS = 10;
    private static final int IDLE_MIN_TICKS = 40;
    private static final int IDLE_MAX_TICKS = 140;

    private final GoalKey<Wolf> key;
    private final Wolf wolf;
    private final UUID ownerUuid;

    private Location currentTarget;
    private int repathCooldown;
    private int idleTicks;
    private int lookTicks;
    private Location lookSpot;

    public CubitFollowGoal(Main plugin, Wolf wolf, UUID ownerUuid) {
        this.key = key(plugin);
        this.wolf = wolf;
        this.ownerUuid = ownerUuid;
    }

    public static GoalKey<Wolf> key(Main plugin) {
        return GoalKey.of(Wolf.class, new NamespacedKey(plugin, "cubit_follow"));
    }

    @Override
    public boolean shouldActivate() {
        Player owner = Bukkit.getPlayer(ownerUuid);
        return owner != null && owner.isOnline() && owner.getWorld().equals(wolf.getWorld());
    }

    @Override
    public boolean shouldStayActive() {
        return shouldActivate();
    }

    @Override
    public void start() {
        repathCooldown = 0;
        idleTicks = 0;
        currentTarget = null;
        lookSpot = null;
    }

    @Override
    public void stop() {
        wolf.getPathfinder().stopPathfinding();
        currentTarget = null;
    }

    @Override
    public void tick() {
        Player owner = Bukkit.getPlayer(ownerUuid);

        if (owner == null) {
            return;
        }

        Location wolfLocation = wolf.getLocation();
        Location ownerLocation = owner.getLocation();
        double distanceToOwner = wolfLocation.distance(ownerLocation);

        boolean wantsSpace = CubitBuildPause.wantsSpace(owner);
        boolean building = CubitBuildPause.isPaused(ownerUuid);
        repathCooldown--;

        // 1. In the way of building (or standing inside the player): step aside, quickly.
        if ((wantsSpace && isInTheWay(owner, wolfLocation)) || distanceToOwner < TOO_CLOSE) {
            if (repathCooldown <= 0 && (currentTarget == null || !wolf.getPathfinder().hasPath()
                    || !isGoodSpot(owner, currentTarget, wantsSpace))) {
                moveTo(pickSpot(owner, WANDER_MIN + 0.5D, WANDER_MAX, true), 1.25D);
            }
            idleTicks = 0;
            return;
        }

        // 2. Fell behind: hurry back to a spot near the player.
        if (distanceToOwner > CATCH_UP_DISTANCE) {
            if (repathCooldown <= 0) {
                double speed = distanceToOwner > 9.0D ? 1.5D : 1.2D;
                moveTo(pickSpot(owner, WANDER_MIN, WANDER_MAX - 1.0D, wantsSpace), speed);
            }
            idleTicks = 0;
            return;
        }

        // 3. Player is building, or sneaking (probably to shift-right-click us): hold still.
        if (building || owner.isSneaking()) {
            stopMoving();
            wolf.lookAt(owner);
            return;
        }

        // 4. Wandering around the player.
        if (currentTarget != null) {
            boolean arrived = wolfLocation.distance(currentTarget) <= ARRIVED;

            if (!isGoodSpot(owner, currentTarget, wantsSpace)) {
                // The player moved off (or started holding a block): choose a new spot.
                if (repathCooldown <= 0) {
                    moveTo(pickSpot(owner, WANDER_MIN, WANDER_MAX, wantsSpace), 1.0D);
                }
                return;
            }

            if (!arrived && wolf.getPathfinder().hasPath()) {
                return;
            }

            stopMoving();
            idleTicks = ThreadLocalRandom.current().nextInt(IDLE_MIN_TICKS, IDLE_MAX_TICKS + 1);
            lookTicks = 0;
        }

        if (idleTicks > 0) {
            idleTicks--;
            idleLookAround(owner);
            return;
        }

        moveTo(pickSpot(owner, WANDER_MIN, WANDER_MAX, wantsSpace), 0.8D);
    }

    /** Glance at the player most of the time, sometimes at something nearby. */
    private void idleLookAround(Player owner) {
        if (lookTicks-- <= 0) {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            lookTicks = random.nextInt(20, 60);

            if (random.nextInt(3) == 0) {
                double angle = random.nextDouble(Math.PI * 2.0D);
                lookSpot = wolf.getLocation().add(Math.cos(angle) * 3.0D, random.nextDouble(-0.5D, 1.0D), Math.sin(angle) * 3.0D);
            } else {
                lookSpot = null;
            }
        }

        if (lookSpot != null) {
            wolf.lookAt(lookSpot);
        } else {
            wolf.lookAt(owner);
        }
    }

    private void moveTo(Location target, double speed) {
        repathCooldown = REPATH_TICKS;
        currentTarget = target;

        if (target == null || !wolf.getPathfinder().moveTo(target, speed)) {
            // No path (e.g. walled in): wait a moment and try another spot.
            currentTarget = null;
            idleTicks = 20;
        }
    }

    private void stopMoving() {
        if (currentTarget != null) {
            wolf.getPathfinder().stopPathfinding();
            currentTarget = null;
        }
    }

    private boolean isGoodSpot(Player owner, Location spot, boolean wantsSpace) {
        if (!spot.getWorld().equals(owner.getWorld())) {
            return false;
        }

        double distance = spot.distance(owner.getLocation());

        if (distance > TARGET_MAX_FROM_OWNER || distance < TOO_CLOSE) {
            return false;
        }

        return !wantsSpace || !isInTheWay(owner, spot);
    }

    /** In front of a building player, or anywhere along their crosshair. */
    private static boolean isInTheWay(Player owner, Location spot) {
        return CubitEntityPositioning.isInFrontOf(owner, spot, BUILD_ZONE)
                || isInCrosshair(owner, spot);
    }

    /**
     * True when the player's look ray (within reach) passes close to the Cubit's body,
     * which stands at {@code feet} and is about two blocks tall (wolf + floating head).
     */
    static boolean isInCrosshair(Player owner, Location feet) {
        if (!feet.getWorld().equals(owner.getWorld())) {
            return false;
        }

        Location eye = owner.getEyeLocation();
        Vector origin = eye.toVector();
        Vector direction = eye.getDirection().normalize();

        for (double height : new double[]{0.3D, 1.0D, 1.7D}) {
            Vector point = feet.toVector().add(new Vector(0.0D, height, 0.0D));
            Vector toPoint = point.clone().subtract(origin);
            double along = toPoint.dot(direction);

            if (along < 0.0D || along > CROSSHAIR_REACH) {
                continue;
            }

            Vector closest = origin.clone().add(direction.clone().multiply(along));

            if (closest.distance(point) < CROSSHAIR_RADIUS) {
                return true;
            }
        }

        return false;
    }

    /**
     * A random standable spot {@code minRadius}..{@code maxRadius} around the player. With
     * {@code avoidBuildZone} it is never in front of the player or in their crosshair.
     */
    private Location pickSpot(Player owner, double minRadius, double maxRadius, boolean avoidBuildZone) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Location base = owner.getLocation();

        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = random.nextDouble(Math.PI * 2.0D);
            double radius = random.nextDouble(minRadius, maxRadius);
            Location candidate = base.clone().add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);

            if (avoidBuildZone && isInTheWay(owner, candidate)) {
                continue;
            }

            for (int dy : new int[]{0, 1, -1, 2, -2}) {
                Location spot = candidate.clone().add(0.0D, dy, 0.0D);

                if (CubitEntityPositioning.isStandable(spot)) {
                    Location result = spot.getBlock().getLocation().add(0.5D, 0.0D, 0.5D);

                    if (avoidBuildZone && isInTheWay(owner, result)) {
                        break;
                    }

                    return result;
                }
            }
        }

        return CubitEntityPositioning.findSafeSpotBehind(owner, CubitEntityPositioning.FOLLOW_DISTANCE);
    }

    @Override
    public @NotNull GoalKey<Wolf> getKey() {
        return key;
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.of(GoalType.MOVE, GoalType.LOOK);
    }
}
