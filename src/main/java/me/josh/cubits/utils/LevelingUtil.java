package me.josh.cubits.utils;

public final class LevelingUtil {
    private static final int MIN_LEVEL = 1;
    private static final int MAX_LEVEL = 99;

    private LevelingUtil() {
    }

    public static int getLevelFromExp(int exp) {
        exp = Math.max(0, exp);

        int level = MIN_LEVEL;

        while (level < MAX_LEVEL && exp >= getTotalExpForLevel(level + 1)) {
            level++;
        }

        return level;
    }

    public static int getTotalExpForLevel(int level) {
        if (level <= MIN_LEVEL) {
            return 0;
        }

        level = Math.min(level, MAX_LEVEL);

        int points = 0;
        int output = 0;

        for (int currentLevel = 1; currentLevel < level; currentLevel++) {
            points += Math.floor(
                    currentLevel + 300.0D * Math.pow(2.0D, currentLevel / 7.0D)
            );

            output = points / 4;
        }

        return output;
    }

    public static int getExpIntoCurrentLevel(int exp) {
        exp = Math.max(0, exp);

        int level = getLevelFromExp(exp);
        int currentLevelStartExp = getTotalExpForLevel(level);

        return Math.max(0, exp - currentLevelStartExp);
    }

    public static int getExpRequiredForCurrentLevelProgress(int exp) {
        exp = Math.max(0, exp);

        int level = getLevelFromExp(exp);

        if (level >= MAX_LEVEL) {
            return 0;
        }

        int currentLevelStartExp = getTotalExpForLevel(level);
        int nextLevelStartExp = getTotalExpForLevel(level + 1);

        return Math.max(0, nextLevelStartExp - currentLevelStartExp);
    }

    public static int getExpRemainingUntilNextLevel(int exp) {
        exp = Math.max(0, exp);

        int level = getLevelFromExp(exp);

        if (level >= MAX_LEVEL) {
            return 0;
        }

        return Math.max(0, getTotalExpForLevel(level + 1) - exp);
    }

    public static int getMaxLevel() {
        return MAX_LEVEL;
    }
}