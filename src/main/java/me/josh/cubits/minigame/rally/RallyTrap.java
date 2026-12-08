package me.josh.cubits.minigame.rally;

import org.bukkit.Location;
import org.bukkit.entity.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** A trap, pad or trail point on the track. Display entities are never saved to the world. */
final class RallyTrap {

    enum Kind { SPIKE_MINE, GOO, FROST, FAKE_CRATE, BOUNCE_PAD, POLLEN }

    final Kind kind;
    final Location location;
    final UUID owner;
    final long expiresTick;
    final double ownerDebuffMultiplier;
    final Entity display;
    final Map<UUID, Long> lastHit = new HashMap<>();
    boolean used;

    RallyTrap(Kind kind, Location location, UUID owner, long expiresTick, double ownerDebuffMultiplier, Entity display) {
        this.kind = kind;
        this.location = location;
        this.owner = owner;
        this.expiresTick = expiresTick;
        this.ownerDebuffMultiplier = ownerDebuffMultiplier;
        this.display = display;
    }

    boolean isMultiUse() {
        return kind == Kind.BOUNCE_PAD || kind == Kind.POLLEN;
    }

    /** Bounce pads launch their owner too; traps never hit their owner. */
    boolean affectsOwner() {
        return kind == Kind.BOUNCE_PAD;
    }

    double radius() {
        return kind == Kind.POLLEN ? 1.6D : 1.3D;
    }

    void removeDisplay() {
        if (display != null && display.isValid()) {
            display.remove();
        }
    }
}
