package me.josh.cubits.items;

import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public final class RegionalKeyRewardManager {
    private static final double KEY_CHANCE = 0.05D;

    private RegionalKeyRewardManager() {
    }

    public static void tryGiveRegionalKey(Player player, PlayerProfile profile) {
        if (player == null || profile == null) {
            return;
        }

        if (ThreadLocalRandom.current().nextDouble() >= KEY_CHANCE) {
            return;
        }

        Biome biome = player.getLocation().getBlock().getBiome();
        ItemBase key = getKeyForBiome(biome);

        if (key == null) {
            return;
        }

        profile.addCubitItem(key, 1);

        player.sendMessage(
                ChatColor.GRAY + "" + ChatColor.ITALIC
                        + "You also found a "
                        + ChatColor.GOLD
                        + key.getName()
                        + ChatColor.GRAY
                        + "" + ChatColor.ITALIC
                        + "!"
        );

        player.playSound(
                player.getLocation(),
                Sound.BLOCK_NOTE_BLOCK_CHIME,
                1.0F,
                1.35F
        );
    }

    private static ItemBase getKeyForBiome(Biome biome) {
        if (biome == null) {
            return null;
        }

        String biomeName = biome.name();

        if (isIcyBiome(biomeName)) {
            return ItemBase.KEY_ICY;
        }

        if (isDustyBiome(biomeName)) {
            return ItemBase.KEY_DUSTY;
        }

        if (isMossyBiome(biomeName)) {
            return ItemBase.KEY_MOSSY;
        }

        return null;
    }

    private static boolean isMossyBiome(String biomeName) {
        if (biomeName == null) {
            return false;
        }

        return biomeName.equals("PLAINS")
                || biomeName.equals("SUNFLOWER_PLAINS")
                || biomeName.equals("MEADOW")
                || biomeName.equals("FOREST")
                || biomeName.equals("FLOWER_FOREST")
                || biomeName.equals("BIRCH_FOREST")
                || biomeName.equals("OLD_GROWTH_BIRCH_FOREST")
                || biomeName.equals("DARK_FOREST")
                || biomeName.equals("CHERRY_GROVE")
                || biomeName.equals("JUNGLE")
                || biomeName.equals("SPARSE_JUNGLE")
                || biomeName.equals("BAMBOO_JUNGLE")
                || biomeName.equals("SWAMP")
                || biomeName.equals("MANGROVE_SWAMP")
                || biomeName.equals("TAIGA")
                || biomeName.equals("OLD_GROWTH_PINE_TAIGA")
                || biomeName.equals("OLD_GROWTH_SPRUCE_TAIGA");
    }

    private static boolean isDustyBiome(String biomeName) {
        if (biomeName == null) {
            return false;
        }

        return biomeName.equals("DESERT")
                || biomeName.equals("BADLANDS")
                || biomeName.equals("ERODED_BADLANDS")
                || biomeName.equals("WOODED_BADLANDS")
                || biomeName.equals("SAVANNA")
                || biomeName.equals("SAVANNA_PLATEAU")
                || biomeName.equals("WINDSWEPT_SAVANNA");
    }

    private static boolean isIcyBiome(String biomeName) {
        if (biomeName == null) {
            return false;
        }

        return biomeName.equals("SNOWY_PLAINS")
                || biomeName.equals("ICE_SPIKES")
                || biomeName.equals("SNOWY_TAIGA")
                || biomeName.equals("SNOWY_BEACH")
                || biomeName.equals("FROZEN_RIVER")
                || biomeName.equals("FROZEN_OCEAN")
                || biomeName.equals("DEEP_FROZEN_OCEAN")
                || biomeName.equals("GROVE")
                || biomeName.equals("SNOWY_SLOPES")
                || biomeName.equals("JAGGED_PEAKS")
                || biomeName.equals("FROZEN_PEAKS");
    }
}