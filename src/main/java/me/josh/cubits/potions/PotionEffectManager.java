package me.josh.cubits.potions;

import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.cubitdata.CubitStatDisplay;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerVariables;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class PotionEffectManager {
    private static final double BOUNTIFUL_DOUBLE_CHANCE = 0.20D;

    private static final double LUCKY_EXTRA_ROLL_CHANCE = 0.30D;
    private static final int LUCKY_EXTRA_ROLLS = 1;

    private static final double MIDUS_COINS_CHANCE = 0.20D;
    private static final int MIDUS_MIN_COINS = 5;
    private static final int MIDUS_MAX_COINS = 20;

    private static final double CHEF_DOUBLE_EXP_CHANCE = 0.25D;

    /**
     * Your existing shiny chance is roughly:
     * (500 + shinyCharmBonus) / 100000 = 0.5% base.
     *
     * This adds +1.5% while Shiny Potion is active.
     */
    private static final double SHINY_POTION_BONUS_CHANCE = 0.015D;

    private static final double CRUSADER_EXTRA_KILL_CHANCE = 0.25D;

    private static final double PROSPECTOR_STAT_EXP_CHANCE = 0.12D;
    private static final int PROSPECTOR_MIN_EXP = 10;
    private static final int PROSPECTOR_MAX_EXP = 30;

    private static final double ANGLER_FISH_CHANCE_MULTIPLIER = 1.5D;

    private PotionEffectManager() {
    }

    public static int applyBountifulPotion(
            Player player,
            PlayerProfile profile,
            ItemBase itemBase,
            int baseAmount
    ) {
        int amount = Math.max(0, baseAmount);

        if (amount <= 0) {
            return 0;
        }

        if (!hasPotion(profile, PlayerVariables.BOUNTIFUL_POTION)) {
            return amount;
        }

        if (!roll(BOUNTIFUL_DOUBLE_CHANCE)) {
            return amount;
        }

        if (player != null && itemBase != null) {
            player.sendMessage(
                    ChatColor.LIGHT_PURPLE + "Bountiful Potion "
                            + ChatColor.GRAY + "doubled your "
                            + ChatColor.AQUA + itemBase.getName()
                            + ChatColor.GRAY + " reward!"
            );

            player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.8F, 1.45F);
        }

        return amount * 2;
    }

    public static void tryGiveMidusCoins(Player player, PlayerProfile profile) {
        if (profile == null || !hasPotion(profile, PlayerVariables.MIDUS_POTION)) {
            return;
        }

        if (!roll(MIDUS_COINS_CHANCE)) {
            return;
        }

        int coins = randomInt(MIDUS_MIN_COINS, MIDUS_MAX_COINS);

        profile.addMiniGameTokens(MiniGameToken.COINS, coins);

        if (player != null) {
            player.sendMessage(
                    ChatColor.GOLD + "Midus Potion "
                            + ChatColor.GRAY + "gave you "
                            + ChatColor.GOLD + coins
                            + ChatColor.GRAY + " coins!"
            );

            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8F, 1.2F);
        }
    }

    public static void tryGiveProspectorStatExp(Player player, PlayerProfile profile) {
        if (profile == null || !hasPotion(profile, PlayerVariables.PROSPECTOR_POTION)) {
            return;
        }

        if (!roll(PROSPECTOR_STAT_EXP_CHANCE)) {
            return;
        }

        Cubit activeCubit = getActiveCubit(profile);

        if (activeCubit == null) {
            return;
        }

        List<CubitStat> stats = CubitStatDisplay.getVisibleStats();

        if (stats.isEmpty()) {
            return;
        }

        CubitStat randomStat = stats.get(ThreadLocalRandom.current().nextInt(stats.size()));

        int expAmount = randomInt(PROSPECTOR_MIN_EXP, PROSPECTOR_MAX_EXP);

        activeCubit.addStat(randomStat, expAmount);

        if (player != null) {
            player.sendMessage(
                    ChatColor.DARK_AQUA + "Prospector Potion "
                            + ChatColor.GRAY + "gave "
                            + ChatColor.LIGHT_PURPLE + activeCubit.getName()
                            + ChatColor.GRAY + " "
                            + ChatColor.AQUA + expAmount
                            + ChatColor.GRAY + " "
                            + ChatColor.AQUA + formatEnumName(randomStat.name())
                            + ChatColor.GRAY + " EXP!"
            );

            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8F, 1.35F);
        }
    }

    public static int getCubitFindSuccesses(
            Player player,
            PlayerProfile profile,
            double baseChance
    ) {
        if (profile == null || baseChance <= 0.0D) {
            return 0;
        }

        int rolls = 1;

        if (hasPotion(profile, PlayerVariables.LUCKY_POTION)
                && roll(LUCKY_EXTRA_ROLL_CHANCE)) {
            rolls += LUCKY_EXTRA_ROLLS;
        }

        int successes = 0;

        for (int i = 0; i < rolls; i++) {
            if (roll(baseChance)) {
                successes++;
            }
        }

        return successes;
    }

    public static boolean rollShiny(
            Player player,
            PlayerProfile profile,
            int shinyCharmBonus
    ) {
        double shinyChance = (500.0D + Math.max(0, shinyCharmBonus)) / 100000.0D;

        boolean shinyPotionActive = hasPotion(profile, PlayerVariables.SHINY_POTION);

        if (shinyPotionActive) {
            shinyChance += SHINY_POTION_BONUS_CHANCE;
        }

        boolean shiny = roll(shinyChance);

        if (shiny && shinyPotionActive && player != null) {
            player.sendMessage(
                    ChatColor.LIGHT_PURPLE + "Shiny Potion "
                            + ChatColor.GRAY + "boosted your shiny odds!"
            );
        }

        return shiny;
    }

    public static int getChefStatExpMultiplier(Player player, PlayerProfile profile) {
        if (!hasPotion(profile, PlayerVariables.CHEF_POTION)) {
            return 1;
        }

        if (!roll(CHEF_DOUBLE_EXP_CHANCE)) {
            return 1;
        }

        if (player != null) {
            player.sendMessage(
                    ChatColor.YELLOW + "Chef Potion "
                            + ChatColor.GRAY + "doubled the exp from your tasty treat!"
            );

            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8F, 1.4F);
        }

        return 2;
    }

    public static int getCrusaderKillCredit(Player player, PlayerProfile profile) {
        if (!hasPotion(profile, PlayerVariables.CRUSADER_POTION)) {
            return 1;
        }

        if (!roll(CRUSADER_EXTRA_KILL_CHANCE)) {
            return 1;
        }

        if (player != null) {
            player.sendMessage(
                    ChatColor.RED + "Crusader Potion "
                            + ChatColor.GRAY + "gave you an extra slayer kill!"
            );

            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 0.8F, 1.25F);
        }

        return 2;
    }

    public static boolean rollAnglerFish(PlayerProfile profile, double baseChance) {
        if (baseChance <= 0.0D) {
            return false;
        }

        double finalChance = baseChance;

        if (hasPotion(profile, PlayerVariables.ANGLER_POTION)) {
            finalChance *= ANGLER_FISH_CHANCE_MULTIPLIER;
        }

        finalChance = Math.min(1.0D, finalChance);

        return roll(finalChance);
    }

    public static boolean isCubitFishItem(ItemBase itemBase) {
        return itemBase == ItemBase.FISH_CARP
                || itemBase == ItemBase.FISH_CHUB
                || itemBase == ItemBase.FISH_CHUB_TITANIC
                || itemBase == ItemBase.FISH_SUNFISH
                || itemBase == ItemBase.FISH_MOONFISH
                || itemBase == ItemBase.FISH_SHROOMA_RED
                || itemBase == ItemBase.FISH_SHROOMA_BROWN
                || itemBase == ItemBase.FISH_BATFISH
                || itemBase == ItemBase.FISH_CATFISH
                || itemBase == ItemBase.FISH_BEASTFIN
                || itemBase == ItemBase.FISH_TETRAMINO
                || itemBase == ItemBase.FISH_SNAD
                || itemBase == ItemBase.FISH_SANDSNAPPER
                || itemBase == ItemBase.FISH_CROWNFISH
                || itemBase == ItemBase.FISH_BLOBFISH
                || itemBase == ItemBase.FISH_FLYING_MAKKO
                || itemBase == ItemBase.FISH_ABYSS_SNAPPER
                || itemBase == ItemBase.FISH_VOID_SQUID
                || itemBase == ItemBase.FISH_PHOENIX_FISH
                || itemBase == ItemBase.FISH_COMMON_BLUBHORSE
                || itemBase == ItemBase.FISH_PETITE_BLUBHORSE
                || itemBase == ItemBase.FISH_TIDAL_SHELLFISH;



    }

    private static boolean hasPotion(PlayerProfile profile, PlayerVariables variable) {
        if (profile == null || variable == null || profile.getPlayerVariables() == null) {
            return false;
        }

        Integer remainingMinutes = profile.getPlayerVariables().get(variable);

        return remainingMinutes != null && remainingMinutes > 0;
    }

    private static Cubit getActiveCubit(PlayerProfile profile) {
        if (profile == null) {
            return null;
        }

        CubitEntity activeCubitEntity = profile.getActiveCubitEntity();

        if (activeCubitEntity == null) {
            return null;
        }

        return activeCubitEntity.getCubit();
    }

    private static boolean roll(double chance) {
        return ThreadLocalRandom.current().nextDouble() < chance;
    }

    private static int randomInt(int minInclusive, int maxInclusive) {
        if (maxInclusive <= minInclusive) {
            return minInclusive;
        }

        return ThreadLocalRandom.current().nextInt(minInclusive, maxInclusive + 1);
    }

    private static String formatEnumName(String enumName) {
        if (enumName == null || enumName.isBlank()) {
            return "";
        }

        String[] words = enumName.toLowerCase(Locale.ROOT).split("_");
        StringBuilder formattedName = new StringBuilder();

        for (String word : words) {
            if (word.isBlank()) {
                continue;
            }

            if (formattedName.length() > 0) {
                formattedName.append(" ");
            }

            formattedName
                    .append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1));
        }

        return formattedName.toString();
    }
}
