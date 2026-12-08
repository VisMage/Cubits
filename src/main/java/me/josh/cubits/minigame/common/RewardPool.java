package me.josh.cubits.minigame.common;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

/**
 * A weighted random reward pool, configured the same way as Cubits Parkour's pools.
 *
 * Only Cubits rewards exist here: CURRENCY (coins, gems and other tokens), ITEM (a Cubits bag
 * item such as a treat, by its identifier) and CUBIT. There is deliberately no vanilla
 * Minecraft item type, so a minigame can never hand out real items.
 */
public final class RewardPool {

    public enum Type { CURRENCY, ITEM, CUBIT }

    private final int rolls;
    private final boolean allowDuplicates;
    private final List<Entry> entries;

    private RewardPool(int rolls, boolean allowDuplicates, List<Entry> entries) {
        this.rolls = Math.max(0, rolls);
        this.allowDuplicates = allowDuplicates;
        this.entries = entries;
    }

    public static RewardPool empty() {
        return new RewardPool(0, false, new ArrayList<>());
    }

    public boolean isEmpty() {
        return rolls == 0 || entries.isEmpty();
    }

    public static RewardPool load(ConfigurationSection section, Logger logger, String where) {
        if (section == null) {
            return empty();
        }

        List<Entry> entries = new ArrayList<>();

        for (Map<?, ?> map : section.getMapList("rewards")) {
            Entry entry = Entry.parse(map, logger, where);

            if (entry != null) {
                entries.add(entry);
            }
        }

        return new RewardPool(section.getInt("rolls", 1), section.getBoolean("allow-duplicates", false), entries);
    }

    /** Rolls the pool and gives the rewards. Returns a line per reward for the result message. */
    public List<String> give(Main plugin, Player player) {
        List<String> given = new ArrayList<>();

        if (isEmpty()) {
            return given;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());

        if (profile == null) {
            return given;
        }

        List<Entry> available = new ArrayList<>(entries);

        for (int i = 0; i < rolls && !available.isEmpty(); i++) {
            Entry entry = pick(available);

            if (entry == null) {
                break;
            }

            if (!allowDuplicates) {
                available.remove(entry);
            }

            String line = entry.give(profile);

            if (line != null) {
                given.add(line);
            }
        }

        return given;
    }

    private static Entry pick(List<Entry> available) {
        double total = 0;

        for (Entry entry : available) {
            total += entry.weight;
        }

        if (total <= 0) {
            return null;
        }

        double roll = ThreadLocalRandom.current().nextDouble(total);

        for (Entry entry : available) {
            roll -= entry.weight;

            if (roll < 0) {
                return entry;
            }
        }

        return available.get(available.size() - 1);
    }

    private static final class Entry {
        private final Type type;
        private final MiniGameToken currency;
        private final ItemBase item;
        private final CubitBase cubit;
        private final int min;
        private final int max;
        private final double weight;

        private Entry(Type type, MiniGameToken currency, ItemBase item, CubitBase cubit, int min, int max, double weight) {
            this.type = type;
            this.currency = currency;
            this.item = item;
            this.cubit = cubit;
            this.min = min;
            this.max = max;
            this.weight = weight;
        }

        static Entry parse(Map<?, ?> map, Logger logger, String where) {
            String typeText = String.valueOf(map.get("type")).toUpperCase(Locale.ROOT);
            Type type;

            try {
                type = Type.valueOf(typeText);
            } catch (IllegalArgumentException e) {
                logger.warning("Skipped reward of type '" + typeText + "' in " + where
                        + ". Only CURRENCY, ITEM (Cubits items) and CUBIT are allowed.");
                return null;
            }

            int min = toInt(map.get("min"), toInt(map.get("amount"), 1));
            int max = Math.max(min, toInt(map.get("max"), min));
            double weight = toDouble(map.get("weight"), 1.0D);

            switch (type) {
                case CURRENCY -> {
                    try {
                        MiniGameToken token = MiniGameToken.valueOf(String.valueOf(map.get("currency")).toUpperCase(Locale.ROOT));
                        return new Entry(type, token, null, null, min, max, weight);
                    } catch (IllegalArgumentException e) {
                        logger.warning("Skipped reward with unknown currency '" + map.get("currency") + "' in " + where + ".");
                        return null;
                    }
                }
                case ITEM -> {
                    ItemBase item = CubitDatabase.getAllItem(String.valueOf(map.get("item")));

                    if (item == null) {
                        logger.warning("Skipped reward with unknown Cubits item '" + map.get("item") + "' in " + where + ".");
                        return null;
                    }

                    return new Entry(type, null, item, null, min, max, weight);
                }
                case CUBIT -> {
                    CubitBase base = findCubitBase(String.valueOf(map.get("cubit")));

                    if (base == null) {
                        logger.warning("Skipped reward with unknown Cubit '" + map.get("cubit") + "' in " + where + ".");
                        return null;
                    }

                    return new Entry(type, null, null, base, min, max, weight);
                }
                default -> {
                    return null;
                }
            }
        }

        String give(PlayerProfile profile) {
            int amount = min >= max ? min : ThreadLocalRandom.current().nextInt(min, max + 1);

            if (amount <= 0) {
                return null;
            }

            switch (type) {
                case CURRENCY -> {
                    profile.addMiniGameTokens(currency, amount);
                    return ChatColor.WHITE + "" + amount + " " + pretty(currency.name());
                }
                case ITEM -> {
                    profile.addCubitItem(item, amount);
                    return ChatColor.WHITE + "" + amount + "x " + item.getName();
                }
                case CUBIT -> {
                    for (int i = 0; i < amount; i++) {
                        profile.addCubit(cubit);
                    }
                    return ChatColor.LIGHT_PURPLE + "" + amount + "x " + cubit.getName() + " Cubit!";
                }
                default -> {
                    return null;
                }
            }
        }
    }

    /** Finds a Cubit by display name ("Pancake Crabby") or field name ("CRABBY_PANCAKE"). */
    public static CubitBase findCubitBase(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }

        CubitBase direct = CubitDatabase.getCubitBase(input);

        if (direct != null) {
            return direct;
        }

        try {
            for (Field field : CubitBase.class.getFields()) {
                if (field.getType().equals(CubitBase.class) && field.getName().equalsIgnoreCase(input)) {
                    return (CubitBase) field.get(null);
                }
            }
        } catch (IllegalAccessException ignored) {
        }

        return null;
    }

    private static String pretty(String enumName) {
        String[] words = enumName.toLowerCase(Locale.ROOT).split("_");
        StringBuilder builder = new StringBuilder();

        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }

            if (!builder.isEmpty()) {
                builder.append(' ');
            }

            builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }

        return builder.toString();
    }

    private static int toInt(Object value, int fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return (int) Math.round(Double.parseDouble(String.valueOf(value)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double toDouble(Object value, double fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
