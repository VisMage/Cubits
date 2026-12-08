package me.josh.cubits.minigame.rally;

import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitStat;

import java.util.EnumMap;
import java.util.Map;

/**
 * Turns a Cubit's stats into race strength.
 *
 * Effective value = stat level (1 to 99) x grade multiplier (E 0.8, D 0.9, C 1.0, B 1.1, A 1.2, S 1.3).
 * Strength = effective value / 130, clamped to 0..1, so level 99 S is about 0.99 and nothing goes past 1.
 * Every race bonus is strength x that stat's cap, so very high values can never break movement.
 */
public final class RallyStats {

    public static final double EFFECTIVE_FULL = 130.0D;

    // Caps at full strength.
    public static final double RUN_SPEED_CAP = 0.50D;            // +50% movement speed
    public static final double SWIM_EFFICIENCY_CAP = 1.0D;        // water movement efficiency (vanilla max is 1)
    public static final double SWIM_OXYGEN_CAP = 3.0D;            // oxygen bonus (breath lasts up to 4x)
    public static final double FLY_JUMP_CAP = 0.50D;             // +50% jump strength (about 2.6 blocks)
    public static final double FLY_SAFE_FALL_CAP = 6.0D;          // +6 blocks safe fall
    public static final double POWER_KNOCKBACK_RES_CAP = 0.75D;   // 75% knockback resistance
    public static final double STAMINA_METER_CAP = 1.5D;          // up to 2.5x meter size and recharge
    public static final double MYSTIC_COOLDOWN_CAP = 0.45D;       // up to 45% shorter cooldowns
    public static final double DARK_MAGIC_DURATION_CAP = 0.75D;   // up to +75% debuff duration
    public static final double LUCK_RARITY_CAP = 2.0D;            // rare crate items up to 3x as likely

    private final Map<CubitStat, Double> strength = new EnumMap<>(CubitStat.class);

    private RallyStats() {
    }

    public static RallyStats of(Cubit cubit) {
        RallyStats stats = new RallyStats();

        for (CubitStat stat : CubitStat.values()) {
            int level = cubit == null ? 1 : cubit.getCubitLevel(stat);
            int grade = cubit == null ? 0 : cubit.getGrades().getOrDefault(stat, 0);
            stats.strength.put(stat, strength(level, grade));
        }

        return stats;
    }

    public static double gradeMultiplier(int grade) {
        return switch (Math.max(0, grade)) {
            case 0 -> 0.8D;
            case 1 -> 0.9D;
            case 2 -> 1.0D;
            case 3 -> 1.1D;
            case 4 -> 1.2D;
            default -> 1.3D;
        };
    }

    public static double strength(int level, int grade) {
        double effective = Math.max(0, level) * gradeMultiplier(grade);
        return Math.max(0.0D, Math.min(1.0D, effective / EFFECTIVE_FULL));
    }

    public double get(CubitStat stat) {
        return strength.getOrDefault(stat, 0.0D);
    }

    public double runSpeedBonus() {
        return get(CubitStat.RUN) * RUN_SPEED_CAP;
    }

    public double swimEfficiency() {
        return get(CubitStat.SWIM) * SWIM_EFFICIENCY_CAP;
    }

    public double swimOxygen() {
        return get(CubitStat.SWIM) * SWIM_OXYGEN_CAP;
    }

    public double jumpBonus() {
        return get(CubitStat.FLY) * FLY_JUMP_CAP;
    }

    public double safeFallBonus() {
        return get(CubitStat.FLY) * FLY_SAFE_FALL_CAP;
    }

    public double knockbackResistance() {
        return get(CubitStat.POWER) * POWER_KNOCKBACK_RES_CAP;
    }

    /** 1.0 to 2.5. */
    public double staminaMultiplier() {
        return 1.0D + get(CubitStat.STAMINA) * STAMINA_METER_CAP;
    }

    /** 1.0 down to 0.55. */
    public double cooldownMultiplier() {
        return 1.0D - get(CubitStat.MYSTIC) * MYSTIC_COOLDOWN_CAP;
    }

    /** 1.0 up to 1.75. */
    public double debuffMultiplier() {
        return 1.0D + get(CubitStat.DARK_MAGIC) * DARK_MAGIC_DURATION_CAP;
    }

    /** 1.0 up to 3.0. */
    public double luckMultiplier() {
        return 1.0D + get(CubitStat.LUCK) * LUCK_RARITY_CAP;
    }

    /** Ticks a racer must push against a wall block to break it: 30 down to 8. */
    public int wallPushTicks() {
        return (int) Math.round(30 - 22 * get(CubitStat.POWER));
    }

    /** Shove strength when hitting another racer: 0.5 to 1.3. */
    public double shoveStrength() {
        return 0.5D + 0.8D * get(CubitStat.POWER);
    }
}
