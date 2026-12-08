package me.josh.cubits.minigame.rally;

import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.minigame.rally.ability.RallyAbility;
import org.bukkit.Location;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ItemDisplay;

import java.util.UUID;

/** One player's state during a race. Nothing here is saved. */
public final class RallyRacer {

    final UUID uuid;
    final String name;
    final Cubit cubit;
    final RallyStats stats;
    final RallyAbility ability;
    final int startIndex;

    int lap = 0;
    int nextCheckpoint = 0;
    Location respawnPoint;
    boolean finished;
    long finishMillis;
    int place;

    double meter;
    long abilityReadyTick;
    RallyItems.CrateItem crateItem;
    int crateUses;
    int shieldCharges;
    long shieldUntilTick;

    long boostUntilTick;
    long abilityBoostUntilTick;
    long slowUntilTick;
    long rootUntilTick;
    long frozenUntilTick;
    boolean skipNextRespawnFreeze;
    long lastShoveTick;
    long lastBounceTick;
    int wallPushTicks;
    double abilityBoostAmount;
    long pollenUntilTick;

    // Which timed modifiers are currently on the player, so they are only set or removed on change.
    boolean holdOn;
    boolean slowOn;
    boolean boostOn;
    boolean abilityBoostOn;

    BossBar bossBar;
    ItemDisplay headDisplay;

    RallyRacer(UUID uuid, String name, Cubit cubit, int startIndex) {
        this.uuid = uuid;
        this.name = name;
        this.cubit = cubit;
        this.stats = RallyStats.of(cubit);
        this.ability = RallyAbility.of(cubit == null ? null : cubit.getCubitBase());
        this.startIndex = startIndex;
        this.meter = maxMeter();
    }

    double maxMeter() {
        return 100.0D * stats.staminaMultiplier();
    }

    double meterRegenPerTick() {
        return (8.0D / 20.0D) * stats.staminaMultiplier();
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }
}
