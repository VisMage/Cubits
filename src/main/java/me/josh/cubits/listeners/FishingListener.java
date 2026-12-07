package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.cubitentity.CubitReactionManager;
import me.josh.cubits.fishing.FishingBaitManager;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.items.ObtainTreat;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerUpgrades;
import me.josh.cubits.playerdata.PlayerVariables;
import me.josh.cubits.potions.PotionEffectManager;
import me.josh.cubits.utils.FishingEventUtil;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

import java.util.concurrent.ThreadLocalRandom;

public class FishingListener implements Listener {
    private static final double QUEST_FISH_BONUS_CHANCE = 0.35D;

    private static final double COMMON_FISH_CHANCE = 1.0D / 6.0D;
    private static final double CROWNFISH_CHANCE = 1.0D / 20.0D;

    private final Main plugin;

    public FishingListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (!FishingEventUtil.isActualFishingCatch(event)) {
            return;
        }

        Player player = event.getPlayer();

        if (plugin.getPlayerProfileManager() == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        CubitReactionManager.playFishingCatch(plugin, player, profile);
        rollFishingUtilityUpgrades(profile);

        Biome biome = player.getLocation().getBlock().getBiome();
        World world = player.getWorld();

        /*
         * Quest fish priority roll.
         * This now supports the new fish and respects their biome, time,
         * bait, and Cubit stat requirements.
         */
        if (tryGiveQuestFish(player, profile, biome, world)) {
            return;
        }

        /*
         * New fish.
         * More restrictive/special fish are rolled first.
         */

        // Phoenix Fish: Desert, day, equipped Cubit has at least 1,000,000 SWIM.
        if (isDesert(biome)
                && isDay(world)
                && hasEquippedCubitStat(profile, CubitStat.SWIM, 1_000_000)
                && tryGiveFish(player, profile, ItemBase.FISH_PHOENIX_FISH, COMMON_FISH_CHANCE)) {
            return;
        }

        // Abyss Snapper: Deep Dark, requires Deepsea Bait.
        if (isDeepDark(biome)
                && hasEquippedBait(profile, ItemBase.BAIT_DEEPSEA)
                && tryGiveFish(player, profile, ItemBase.FISH_ABYSS_SNAPPER, COMMON_FISH_CHANCE)) {
            return;
        }

        // Blobfish: Cold ocean, 20,000 SWIM, requires Deepsea Bait.
        if (isColdOceanLike(biome)
                && hasEquippedCubitStat(profile, CubitStat.SWIM, 20_000)
                && hasEquippedBait(profile, ItemBase.BAIT_DEEPSEA)
                && tryGiveFish(player, profile, ItemBase.FISH_BLOBFISH, COMMON_FISH_CHANCE)) {
            return;
        }

        // Void Squid: Cold ocean, requires Deepsea Bait.
        if (isColdOceanLike(biome)
                && hasEquippedBait(profile, ItemBase.BAIT_DEEPSEA)
                && tryGiveFish(player, profile, ItemBase.FISH_VOID_SQUID, COMMON_FISH_CHANCE)) {
            return;
        }

        // Flying Makko: Warm ocean, 15,000 SWIM and 15,000 FLY.
        if (isWarmOcean(biome)
                && hasEquippedCubitStat(profile, CubitStat.SWIM, 15_000)
                && hasEquippedCubitStat(profile, CubitStat.FLY, 15_000)
                && tryGiveFish(player, profile, ItemBase.FISH_FLYING_MAKKO, COMMON_FISH_CHANCE)) {
            return;
        }

        // Tidal Shellfish: Warm ocean, requires Tropical Bait.
        if (isWarmOcean(biome)
                && hasEquippedBait(profile, ItemBase.BAIT_TROPICAL)
                && tryGiveFish(player, profile, ItemBase.FISH_TIDAL_SHELLFISH, COMMON_FISH_CHANCE)) {
            return;
        }

        // Crownfish: Jungle, requires Tropical Bait, 1/20.
        if (isJungle(biome)
                && hasEquippedBait(profile, ItemBase.BAIT_TROPICAL)
                && tryGiveFish(player, profile, ItemBase.FISH_CROWNFISH, CROWNFISH_CHANCE)) {
            return;
        }

        // Petit Blubhorse: Coral reef/warm ocean, day, clear weather, requires Tropical Bait.
        if (isCoralReefLike(biome)
                && isDay(world)
                && isClearWeather(world)
                && hasEquippedBait(profile, ItemBase.BAIT_TROPICAL)
                && tryGiveFish(player, profile, ItemBase.FISH_PETITE_BLUBHORSE, COMMON_FISH_CHANCE)) {
            return;
        }

        // Common Blubhorse: Coral reef/warm ocean, day, clear weather.
        if (isCoralReefLike(biome)
                && isDay(world)
                && isClearWeather(world)
                && tryGiveFish(player, profile, ItemBase.FISH_COMMON_BLUBHORSE, COMMON_FISH_CHANCE)) {
            return;
        }

        // Beastfin: Stony Shore, equipped Cubit has at least 10,000 POWER.
        if (isStonyShore(biome)
                && hasEquippedCubitStat(profile, CubitStat.POWER, 10_000)
                && tryGiveFish(player, profile, ItemBase.FISH_BEASTFIN, COMMON_FISH_CHANCE)) {
            return;
        }

        // Batfish: Plains/forest-like biome, night, equipped Cubit has at least 10,000 FLY.
        if (isPlainsOrForestLike(biome)
                && isNight(world)
                && hasEquippedCubitStat(profile, CubitStat.FLY, 10_000)
                && tryGiveFish(player, profile, ItemBase.FISH_BATFISH, COMMON_FISH_CHANCE)) {
            return;
        }

        // Sandsnapper: Underground in desert.
        if (isDesert(biome)
                && isUnderground(player)
                && tryGiveFish(player, profile, ItemBase.FISH_SANDSNAPPER, COMMON_FISH_CHANCE)) {
            return;
        }

        // Snad: Desert.
        if (isDesert(biome)
                && tryGiveFish(player, profile, ItemBase.FISH_SNAD, COMMON_FISH_CHANCE)) {
            return;
        }

        // Catfish: River biome.
        if (isRiver(biome)
                && tryGiveFish(player, profile, ItemBase.FISH_CATFISH, COMMON_FISH_CHANCE)) {
            return;
        }

        // Tetramino: Swamp or Mangrove Swamp.
        if (isSwampLike(biome)
                && tryGiveFish(player, profile, ItemBase.FISH_TETRAMINO, COMMON_FISH_CHANCE)) {
            return;
        }

        /*
         * Existing fish.
         */

        // Sunfish: Jungle, day only.
        if (isJungle(biome)
                && isDay(world)
                && tryGiveFish(player, profile, ItemBase.FISH_SUNFISH, 0.20D)) {
            return;
        }

        // Moonfish: Jungle, night only.
        if (isJungle(biome)
                && isNight(world)
                && tryGiveFish(player, profile, ItemBase.FISH_MOONFISH, 0.20D)) {
            return;
        }

        if (isDarkForest(biome)
                && tryGiveFish(player, profile, ItemBase.FISH_SHROOMA_RED, 1.0D / 6.0D)) {
            return;
        }

        if (isDarkForest(biome)
                && tryGiveFish(player, profile, ItemBase.FISH_SHROOMA_BROWN, 1.0D / 8.0D)) {
            return;
        }

        if (isJungle(biome)
                && hasUpgrade(profile, PlayerUpgrades.FISHING_UPGRADE_TITANIUM_LURE)
                && tryGiveFish(player, profile, ItemBase.FISH_CHUB_TITANIC, 1.0D / 35.0D)) {
            return;
        }

        if (isJungle(biome)
                && tryGiveFish(player, profile, ItemBase.FISH_CHUB, 1.0D / 6.0D)) {
            return;
        }

        if (tryGiveFish(player, profile, ItemBase.FISH_CARP, 1.0D / 6.0D)) {
            return;
        }

        rollFishingGemReward(player, profile);
    }

    private boolean tryGiveQuestFish(
            Player player,
            PlayerProfile profile,
            Biome biome,
            World world
    ) {
        if (!hasActiveFishingQuest(profile)) {
            return false;
        }

        ItemBase questFish = profile.getQuestFish();

        if (questFish == null) {
            return false;
        }

        if (!isQuestFishAvailable(player, profile, questFish, biome, world)) {
            return false;
        }

        if (!PotionEffectManager.rollAnglerFish(profile, QUEST_FISH_BONUS_CHANCE)) {
            return false;
        }

        new ObtainTreat(plugin).GiveTreat(player, questFish);

        player.sendMessage(
                ChatColor.AQUA + "" + ChatColor.ITALIC
                        + "Your fishing quest helped you find "
                        + questFish.getName()
                        + "!"
        );

        player.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_SPLASH, 0.9F, 1.35F);

        return true;
    }

    private boolean hasActiveFishingQuest(PlayerProfile profile) {
        if (profile == null) {
            return false;
        }

        int currentAmount = profile.getPlayerVariable(PlayerVariables.FISHING_QUEST_AMOUNT);
        int targetAmount = profile.getPlayerVariable(PlayerVariables.FISHING_QUEST_TARGET_AMOUNT);

        return targetAmount > 0 && currentAmount < targetAmount;
    }

    private boolean isQuestFishAvailable(
            Player player,
            PlayerProfile profile,
            ItemBase fish,
            Biome biome,
            World world
    ) {
        if (fish == null) {
            return false;
        }

        if (fish == ItemBase.FISH_CARP) {
            return true;
        }

        if (fish == ItemBase.FISH_CHUB) {
            return isJungle(biome);
        }

        if (fish == ItemBase.FISH_CHUB_TITANIC) {
            return isJungle(biome)
                    && hasUpgrade(profile, PlayerUpgrades.FISHING_UPGRADE_TITANIUM_LURE);
        }

        if (fish == ItemBase.FISH_SUNFISH) {
            return isJungle(biome) && isDay(world);
        }

        if (fish == ItemBase.FISH_MOONFISH) {
            return isJungle(biome) && isNight(world);
        }

        if (fish == ItemBase.FISH_SHROOMA_RED || fish == ItemBase.FISH_SHROOMA_BROWN) {
            return isDarkForest(biome);
        }

        if (fish == ItemBase.FISH_BATFISH) {
            return isPlainsOrForestLike(biome)
                    && isNight(world)
                    && hasEquippedCubitStat(profile, CubitStat.FLY, 10_000);
        }

        if (fish == ItemBase.FISH_CATFISH) {
            return isRiver(biome);
        }

        if (fish == ItemBase.FISH_BEASTFIN) {
            return isStonyShore(biome)
                    && hasEquippedCubitStat(profile, CubitStat.POWER, 10_000);
        }

        if (fish == ItemBase.FISH_TETRAMINO) {
            return isSwampLike(biome);
        }

        if (fish == ItemBase.FISH_SNAD) {
            return isDesert(biome);
        }

        if (fish == ItemBase.FISH_SANDSNAPPER) {
            return isDesert(biome) && isUnderground(player);
        }

        if (fish == ItemBase.FISH_CROWNFISH) {
            return isJungle(biome)
                    && hasEquippedBait(profile, ItemBase.BAIT_TROPICAL);
        }

        if (fish == ItemBase.FISH_BLOBFISH) {
            return isColdOceanLike(biome)
                    && hasEquippedCubitStat(profile, CubitStat.SWIM, 20_000)
                    && hasEquippedBait(profile, ItemBase.BAIT_DEEPSEA);
        }

        if (fish == ItemBase.FISH_FLYING_MAKKO) {
            return isWarmOcean(biome)
                    && hasEquippedCubitStat(profile, CubitStat.SWIM, 15_000)
                    && hasEquippedCubitStat(profile, CubitStat.FLY, 15_000);
        }

        if (fish == ItemBase.FISH_ABYSS_SNAPPER) {
            return isDeepDark(biome)
                    && hasEquippedBait(profile, ItemBase.BAIT_DEEPSEA);
        }

        if (fish == ItemBase.FISH_VOID_SQUID) {
            return isColdOceanLike(biome)
                    && hasEquippedBait(profile, ItemBase.BAIT_DEEPSEA);
        }

        if (fish == ItemBase.FISH_PHOENIX_FISH) {
            return isDesert(biome)
                    && isDay(world)
                    && hasEquippedCubitStat(profile, CubitStat.SWIM, 1_000_000);
        }

        if (fish == ItemBase.FISH_COMMON_BLUBHORSE) {
            return isCoralReefLike(biome)
                    && isDay(world)
                    && isClearWeather(world);
        }

        if (fish == ItemBase.FISH_PETITE_BLUBHORSE) {
            return isCoralReefLike(biome)
                    && isDay(world)
                    && isClearWeather(world)
                    && hasEquippedBait(profile, ItemBase.BAIT_TROPICAL);
        }

        if (fish == ItemBase.FISH_TIDAL_SHELLFISH) {
            return isWarmOcean(biome)
                    && hasEquippedBait(profile, ItemBase.BAIT_TROPICAL);
        }

        return false;
    }

    private void rollFishingUtilityUpgrades(PlayerProfile profile) {
        if (hasUpgrade(profile, PlayerUpgrades.FISHING_UPGRADE_FISHING_FRENZY)
                && roll(1.0D / 30.0D)) {
            profile.setActivateFishingFrenzy(true);
        }

        if (hasUpgrade(profile, PlayerUpgrades.FISHING_UPGRADE_DOUBLE_HAUL)
                && roll(0.10D)) {
            profile.setActivateDoubleHaul(true);
        }
    }

    private boolean tryGiveFish(
            Player player,
            PlayerProfile profile,
            ItemBase fish,
            double baseChance
    ) {
        if (!PotionEffectManager.rollAnglerFish(profile, baseChance)) {
            return false;
        }

        new ObtainTreat(plugin).GiveTreat(player, fish);
        return true;
    }

    private void rollFishingGemReward(Player player, PlayerProfile profile) {
        if (!hasUpgrade(profile, PlayerUpgrades.FISHING_UPGRADE_GEM_FINDER)) {
            return;
        }

        if (!roll(1.0D / 30.0D)) {
            return;
        }

        int gems = ThreadLocalRandom.current().nextInt(10, 31);

        profile.addMiniGameTokens(MiniGameToken.GEMS, gems);

        player.sendMessage(
                ChatColor.AQUA + "" + ChatColor.ITALIC
                        + "You found "
                        + gems
                        + " gems while fishing!"
        );

        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0F, 1.2F);
    }

    private boolean hasUpgrade(PlayerProfile profile, PlayerUpgrades upgrade) {
        if (profile == null || upgrade == null || profile.getUpgrades() == null) {
            return false;
        }

        Boolean unlocked = profile.getUpgrades().get(upgrade);

        return unlocked != null && unlocked;
    }

    private Cubit getEquippedCubit(PlayerProfile profile) {
        if (profile == null) {
            return null;
        }

        CubitEntity activeCubitEntity = profile.getActiveCubitEntity();

        if (activeCubitEntity != null && activeCubitEntity.getCubit() != null) {
            return activeCubitEntity.getCubit();
        }

        return profile.getLastEquippedCubit();
    }

    private boolean hasEquippedCubitStat(
            PlayerProfile profile,
            CubitStat stat,
            int requiredExp
    ) {
        Cubit cubit = getEquippedCubit(profile);

        if (cubit == null || stat == null) {
            return false;
        }

        return cubit.getCubitStatExp(stat) >= requiredExp;
    }

    private boolean hasEquippedBait(PlayerProfile profile, ItemBase bait) {
        if (profile == null || bait == null) {
            return false;
        }

        ItemBase equippedBait = FishingBaitManager.getUsableEquippedBait(profile);

        return equippedBait == bait;
    }

    private boolean isJungle(Biome biome) {
        return biome == Biome.JUNGLE
                || biome == Biome.SPARSE_JUNGLE
                || biome == Biome.BAMBOO_JUNGLE;
    }

    private boolean isDarkForest(Biome biome) {
        return biome != null && biome.name().contains("DARK_FOREST");
    }

    private boolean isPlainsOrForestLike(Biome biome) {
        if (biome == null) {
            return false;
        }

        String biomeName = biome.name();

        return biomeName.contains("PLAINS")
                || biomeName.contains("FOREST")
                || biomeName.equals("MEADOW")
                || biomeName.equals("CHERRY_GROVE")
                || biomeName.equals("TAIGA")
                || biomeName.equals("OLD_GROWTH_PINE_TAIGA")
                || biomeName.equals("OLD_GROWTH_SPRUCE_TAIGA");
    }

    private boolean isRiver(Biome biome) {
        return biome != null && biome.name().contains("RIVER");
    }

    private boolean isStonyShore(Biome biome) {
        return biome == Biome.STONY_SHORE;
    }

    private boolean isSwampLike(Biome biome) {
        return biome == Biome.SWAMP
                || biome == Biome.MANGROVE_SWAMP;
    }

    private boolean isDesert(Biome biome) {
        return biome == Biome.DESERT;
    }

    private boolean isDeepDark(Biome biome) {
        return biome == Biome.DEEP_DARK;
    }

    private boolean isWarmOcean(Biome biome) {
        return biome == Biome.WARM_OCEAN;
    }

    private boolean isCoralReefLike(Biome biome) {
        /*
         * Vanilla Minecraft does not expose "Coral Reef" as a separate biome.
         * Coral reefs naturally generate in Warm Ocean, so Warm Ocean is used here.
         */
        return biome == Biome.WARM_OCEAN;
    }

    private boolean isColdOceanLike(Biome biome) {
        if (biome == null) {
            return false;
        }

        String biomeName = biome.name();

        return biomeName.equals("COLD_OCEAN")
                || biomeName.equals("DEEP_COLD_OCEAN")
                || biomeName.equals("FROZEN_OCEAN")
                || biomeName.equals("DEEP_FROZEN_OCEAN");
    }

    private boolean isUnderground(Player player) {
        if (player == null) {
            return false;
        }

        return player.getLocation().getBlockY() < player.getWorld().getSeaLevel()
                || player.getLocation().getBlock().getLightFromSky() == 0;
    }

    private boolean isClearWeather(World world) {
        if (world == null) {
            return false;
        }

        return !world.hasStorm() && !world.isThundering();
    }

    private boolean isDay(World world) {
        if (world == null) {
            return false;
        }

        long time = world.getTime() % 24000L;

        return time < 13000L;
    }

    private boolean isNight(World world) {
        if (world == null) {
            return false;
        }

        long time = world.getTime() % 24000L;

        return time >= 13000L;
    }

    private boolean roll(double chance) {
        return ThreadLocalRandom.current().nextDouble() < chance;
    }
}