package me.josh.cubits.menus.shopkeepers;

import me.josh.cubits.Main;
import org.bukkit.Bukkit;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public final class HourlyShopStockRefreshTask {
    private static final long ONE_HOUR_TICKS = 20L * 60L * 60L;

    private HourlyShopStockRefreshTask() {
    }

    public static void schedule(Main plugin) {
        if (plugin == null) {
            return;
        }

        long delayTicks = getTicksUntilNextHour();

        Bukkit.getScheduler().runTaskTimer(
                plugin,
                () -> refreshStocks(plugin),
                delayTicks,
                ONE_HOUR_TICKS
        );

        plugin.getLogger().info(
                "Hourly shop stock refresh scheduled in "
                        + delayTicks
                        + " ticks."
        );
    }

    private static void refreshStocks(Main plugin) {
        new SetDailyShopStock();

        plugin.getLogger().info("Shopkeeper stocks refreshed for the new hour.");
    }

    private static long getTicksUntilNextHour() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextHour = now.truncatedTo(ChronoUnit.HOURS).plusHours(1);

        long millis = Duration.between(now, nextHour).toMillis();
        long ticks = millis / 50L;

        return Math.max(1L, ticks);
    }
}
