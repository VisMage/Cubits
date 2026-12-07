package me.josh.cubits.enchants;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class EnchantManager {
    public static final int MAX_ENCHANT_SLOTS = 5;

    private static final double LUCKY_CUBIT_FIND_BONUS_PER_BOOK = 0.03D;
    private static final double PLUNDER_TREASURE_BONUS_PER_BOOK = 0.03D;

    private static final double GRACEFUL_ONE_STAT_CHANCE_PER_BOOK = 0.05D;
    private static final double GRACEFUL_ALL_STATS_CHANCE_PER_BOOK = 0.01D;
    private static final int GRACEFUL_EXP_AMOUNT = 100;

    private static final List<ItemBase> SPELLBOOKS = List.of(
            ItemBase.SPELLBOOK_LUCKY1,
            ItemBase.SPELLBOOK_GRACEFUL,
            ItemBase.SPELLBOOK_PLUNDER1
    );

    private static final CubitStat[] GRACEFUL_STATS = {
            CubitStat.POWER,
            CubitStat.RUN,
            CubitStat.SWIM,
            CubitStat.FLY
    };

    private EnchantManager() {
    }

    public static List<ItemBase> getSpellbooks() {
        return SPELLBOOKS;
    }

    public static boolean isSpellbook(ItemBase itemBase) {
        if (itemBase == null || itemBase.getIdentifier() == null) {
            return false;
        }

        return getSpellbookByIdentifier(itemBase.getIdentifier()) != null;
    }

    public static ItemBase getSpellbookByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        for (ItemBase spellbook : SPELLBOOKS) {
            if (spellbook == null || spellbook.getIdentifier() == null) {
                continue;
            }

            if (spellbook.getIdentifier().equalsIgnoreCase(identifier)) {
                return spellbook;
            }
        }

        return null;
    }

    public static List<CubitItemStack> getOwnedSpellbookStacks(PlayerProfile profile) {
        List<CubitItemStack> ownedSpellbooks = new ArrayList<>();

        if (profile == null) {
            return ownedSpellbooks;
        }

        for (ItemBase spellbook : SPELLBOOKS) {
            CubitItemStack stack = profile.getCubitItemByIdentifier(spellbook.getIdentifier());

            if (stack != null && stack.getAmount() > 0) {
                ownedSpellbooks.add(stack);
            }
        }

        return ownedSpellbooks;
    }

    public static int getUnlockedSlots(PlayerProfile profile) {
        if (profile == null) {
            return 1;
        }

        return Math.max(1, Math.min(MAX_ENCHANT_SLOTS, profile.getUnlockedEnchantSlots()));
    }

    public static int countEquipped(PlayerProfile profile, ItemBase spellbook) {
        if (profile == null || spellbook == null || spellbook.getIdentifier() == null) {
            return 0;
        }

        profile.ensureEnchantData();

        int unlockedSlots = getUnlockedSlots(profile);
        int count = 0;

        for (int slot = 0; slot < unlockedSlots; slot++) {
            String equippedIdentifier = profile.getEquippedEnchantIdentifier(slot);

            if (equippedIdentifier == null) {
                continue;
            }

            if (equippedIdentifier.equalsIgnoreCase(spellbook.getIdentifier())) {
                count++;
            }
        }

        return count;
    }

    public static double applyLuckyCubitFindChance(PlayerProfile profile, double baseChance) {
        if (baseChance <= 0.0D || profile == null) {
            return Math.max(0.0D, baseChance);
        }

        int luckyBooks = countEquipped(profile, ItemBase.SPELLBOOK_LUCKY1);

        if (luckyBooks <= 0) {
            return baseChance;
        }

        return Math.min(1.0D, baseChance * (1.0D + (LUCKY_CUBIT_FIND_BONUS_PER_BOOK * luckyBooks)));
    }

    public static double applyPlunderTreasureChance(PlayerProfile profile, double baseChance) {
        if (baseChance <= 0.0D || profile == null) {
            return Math.max(0.0D, baseChance);
        }

        int plunderBooks = countEquipped(profile, ItemBase.SPELLBOOK_PLUNDER1);

        if (plunderBooks <= 0) {
            return baseChance;
        }

        return Math.min(1.0D, baseChance * (1.0D + (PLUNDER_TREASURE_BONUS_PER_BOOK * plunderBooks)));
    }

    public static void tryApplyGracefulParkourReward(Main plugin, Player player) {
        if (plugin == null || player == null || plugin.getPlayerProfileManager() == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        int gracefulBooks = countEquipped(profile, ItemBase.SPELLBOOK_GRACEFUL);

        if (gracefulBooks <= 0) {
            return;
        }

        Cubit cubit = getEquippedCubit(profile);

        if (cubit == null) {
            return;
        }

        double allStatsChance = GRACEFUL_ALL_STATS_CHANCE_PER_BOOK * gracefulBooks;
        double oneStatChance = GRACEFUL_ONE_STAT_CHANCE_PER_BOOK * gracefulBooks;

        if (roll(allStatsChance)) {
            for (CubitStat stat : GRACEFUL_STATS) {
                cubit.addStat(stat, GRACEFUL_EXP_AMOUNT);
            }

            player.sendMessage(
                    ChatColor.LIGHT_PURPLE + "Graceful "
                            + ChatColor.GRAY + "gave "
                            + ChatColor.AQUA + cubit.getName()
                            + ChatColor.GRAY + " "
                            + ChatColor.AQUA + GRACEFUL_EXP_AMOUNT
                            + ChatColor.GRAY + " EXP in Power, Run, Swim, and Fly!"
            );

            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8F, 1.4F);
            return;
        }

        if (!roll(oneStatChance)) {
            return;
        }

        CubitStat randomStat = GRACEFUL_STATS[ThreadLocalRandom.current().nextInt(GRACEFUL_STATS.length)];
        cubit.addStat(randomStat, GRACEFUL_EXP_AMOUNT);

        player.sendMessage(
                ChatColor.LIGHT_PURPLE + "Graceful "
                        + ChatColor.GRAY + "gave "
                        + ChatColor.AQUA + cubit.getName()
                        + ChatColor.GRAY + " "
                        + ChatColor.AQUA + GRACEFUL_EXP_AMOUNT
                        + ChatColor.GRAY + " "
                        + ChatColor.AQUA + formatStatName(randomStat)
                        + ChatColor.GRAY + " EXP!"
        );

        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.8F, 1.25F);
    }

    private static Cubit getEquippedCubit(PlayerProfile profile) {
        if (profile == null) {
            return null;
        }

        if (profile.getActiveCubitEntity() != null
                && profile.getActiveCubitEntity().getCubit() != null) {
            return profile.getActiveCubitEntity().getCubit();
        }

        return profile.getLastEquippedCubit();
    }

    private static boolean roll(double chance) {
        return ThreadLocalRandom.current().nextDouble() < Math.min(1.0D, Math.max(0.0D, chance));
    }

    private static String formatStatName(CubitStat stat) {
        if (stat == null) {
            return "Stat";
        }

        return switch (stat) {
            case POWER -> "Power";
            case RUN -> "Run";
            case SWIM -> "Swim";
            case FLY -> "Fly";
            case STAMINA -> "Stamina";
            case MYSTIC -> "Mystic";
            case DARK_MAGIC -> "Dark Magic";
            case LUCK -> "Luck";
        };
    }
}