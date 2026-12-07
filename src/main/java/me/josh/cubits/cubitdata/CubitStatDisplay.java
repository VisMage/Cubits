package me.josh.cubits.cubitdata;

import org.bukkit.ChatColor;

import java.util.List;

public final class CubitStatDisplay {
    private static final List<CubitStat> VISIBLE_STATS = List.of(
            CubitStat.STAMINA,
            CubitStat.POWER,
            CubitStat.SWIM,
            CubitStat.RUN,
            CubitStat.FLY,
            CubitStat.MYSTIC
    );

    private CubitStatDisplay() {
    }

    public static List<CubitStat> getVisibleStats() {
        return VISIBLE_STATS;
    }

    public static boolean isVisible(CubitStat stat) {
        return VISIBLE_STATS.contains(stat);
    }

    public static String getDisplayName(CubitStat stat) {
        if (stat == null) {
            return "Unknown";
        }

        return switch (stat) {
            case STAMINA -> "Stamina";
            case POWER -> "Power";
            case SWIM -> "Swim";
            case RUN -> "Run";
            case FLY -> "Fly";

            /*
             * ChatColor.MAGIC is Minecraft's obfuscated/random-character effect.
             * The RESET at the end prevents later lore text from also becoming obfuscated.
             */
            case MYSTIC -> ChatColor.MAGIC + "Mystic" + ChatColor.RESET;

            case DARK_MAGIC -> "Dark Magic";
            case LUCK -> "Luck";
        };
    }

    public static ChatColor getColor(CubitStat stat) {
        if (stat == null) {
            return ChatColor.WHITE;
        }

        return switch (stat) {
            case STAMINA -> ChatColor.GOLD;
            case POWER -> ChatColor.RED;
            case SWIM -> ChatColor.DARK_AQUA;
            case RUN -> ChatColor.GREEN;
            case FLY -> ChatColor.LIGHT_PURPLE;
            case MYSTIC -> ChatColor.DARK_PURPLE;
            case DARK_MAGIC -> ChatColor.DARK_GRAY;
            case LUCK -> ChatColor.AQUA;
        };
    }
}
