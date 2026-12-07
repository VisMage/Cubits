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
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Replaces the vanilla wolf AI for a Cubit's (invisible) wolf.
 *
 * - Follows a couple of blocks BEHIND the player instead of running up to them.
 * - Never teleports in front of the player (vanilla wolves teleport to a random spot
 *   around the owner; that goal is removed). Long-distance catch-up is handled by
 *   WolfTeleportRadius, which teleports to a safe spot behind the player.
 * - While the player is building (see CubitBuildPause) it stays where it is, only
 *   stepping back if it is right in front of the player.
 */
public class CubitFollowGoal implements Goal<Wolf> {

    private static final double TOO_CLOSE = 1.6D;
    private static final double CLOSE_ENOUGH_TO_TARGET = 1.1D;
    private static final double IN_THE_WAY_DISTANCE = 3.0D;
    private static final int REPATH_TICKS = 10;

    private final GoalKey<Wolf> key;
    private final Wolf wolf;
    private final UUID ownerUuid;

    private int repathCooldown;
    private Location currentTarget;

    public CubitFollowGoal(Main plugin, Wolf wolf, UUID ownerUuid) {
        this.key = GoalKey.of(Wolf.class, new NamespacedKey(plugin, "cubit_follow"));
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
        currentTarget = null;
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

        boolean inTheWay = CubitEntityPositioning.isInFrontOf(owner, wolfLocation, IN_THE_WAY_DISTANCE)
                || distanceToOwner < TOO_CLOSE;

        if (CubitBuildPause.isPaused(ownerUuid) && !inTheWay) {
            // Player is building: wait quietly where we are and watch them.
            if (currentTarget != null) {
                wolf.getPathfinder().stopPathfinding();
                currentTarget = null;
            }

            wolf.lookAt(owner);
            return;
        }

        Location target = CubitEntityPositioning.getBehindPlayer(owner, CubitEntityPositioning.FOLLOW_DISTANCE);
        double distanceToTarget = wolfLocation.distance(target);

        if (distanceToTarget <= CLOSE_ENOUGH_TO_TARGET && !inTheWay) {
            if (currentTarget != null) {
                wolf.getPathfinder().stopPathfinding();
                currentTarget = null;
            }

            wolf.lookAt(owner);
            return;
        }

        if (repathCooldown-- > 0
                && currentTarget != null
                && currentTarget.distanceSquared(target) < 1.0D
                && wolf.getPathfinder().hasPath()) {
            return;
        }

        repathCooldown = REPATH_TICKS;
        currentTarget = target;

        double speed = distanceToOwner > 8.0D ? 1.5D : (distanceToOwner > 4.0D ? 1.2D : 1.0D);
        wolf.getPathfinder().moveTo(target, speed);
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
