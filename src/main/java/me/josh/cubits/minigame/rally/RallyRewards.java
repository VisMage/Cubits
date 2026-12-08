package me.josh.cubits.minigame.rally;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.cubitdata.CubitStatDisplay;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/** Gives race rewards: stat XP to the Cubit that raced, plus random pool rewards. Never vanilla items. */
final class RallyRewards {

    private final Main plugin;

    RallyRewards(Main plugin) {
        this.plugin = plugin;
    }

    List<String> give(Player player, RallyRacer racer, RallyTrack track, int place) {
        List<String> lines = new ArrayList<>();

        StringBuilder xp = new StringBuilder();

        for (CubitStat stat : CubitStat.values()) {
            int amount = RallySession.statXp(track, stat, place);

            if (amount <= 0 || racer.cubit == null) {
                continue;
            }

            racer.cubit.addStat(stat, amount);

            if (!xp.isEmpty()) {
                xp.append(ChatColor.GRAY).append(", ");
            }

            xp.append(ChatColor.WHITE).append("+").append(amount).append(" ").append(CubitStatDisplay.getDisplayName(stat));
        }

        if (!xp.isEmpty()) {
            lines.add(ChatColor.LIGHT_PURPLE + "Stat XP: " + xp);
        }

        lines.addAll(track.getPool("finish").give(plugin, player));

        String placePool = switch (place) {
            case 1 -> "first";
            case 2 -> "second";
            case 3 -> "third";
            default -> null;
        };

        if (placePool != null) {
            lines.addAll(track.getPool(placePool).give(plugin, player));
        }

        return lines;
    }
}
