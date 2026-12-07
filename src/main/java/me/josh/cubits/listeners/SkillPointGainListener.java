package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerStat;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerHarvestBlockEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class SkillPointGainListener implements Listener {
    private static final Set<Material> BASIC_MINING_BLOCKS = EnumSet.of(
            Material.STONE,
            Material.DEEPSLATE,
            Material.DIORITE,
            Material.GRANITE,
            Material.ANDESITE,
            Material.CALCITE,
            Material.TUFF,
            Material.COBBLESTONE,
            Material.MOSSY_COBBLESTONE,
            Material.BLACKSTONE,
            Material.NETHERRACK,
            Material.SANDSTONE,
            Material.RED_SANDSTONE,
            Material.END_STONE,
            Material.GRAVEL
    );

    private static final Set<Material> LEAVES = EnumSet.of(
            Material.OAK_LEAVES,
            Material.SPRUCE_LEAVES,
            Material.BIRCH_LEAVES,
            Material.ACACIA_LEAVES,
            Material.DARK_OAK_LEAVES,
            Material.MANGROVE_LEAVES,
            Material.CHERRY_LEAVES,
            Material.AZALEA_LEAVES,
            Material.FLOWERING_AZALEA_LEAVES
    );

    private final Main plugin;

    public SkillPointGainListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }

        if (!(event.getCaught() instanceof Item)) {
            return;
        }

        addPlayerStat(event.getPlayer(), PlayerStat.FISHING, 20);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        LivingEntity killedEntity = event.getEntity();
        Player killer = killedEntity.getKiller();

        if (killer == null) {
            return;
        }

        PlayerProfile profile = getProfile(killer);

        if (profile == null) {
            return;
        }

        if (killedEntity instanceof EnderDragon) {
            profile.addStats(PlayerStat.ADVENTURING, 500);
            return;
        }

        if (killedEntity instanceof Enemy) {
            profile.addStats(PlayerStat.ADVENTURING, 3);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        Block block = event.getBlock();
        Material blockType = block.getType();
        ItemStack tool = player.getInventory().getItemInMainHand();

        handleMiningBreak(player, profile, blockType, tool);
        handleForagingBreak(profile, blockType, tool);
        handleFarmingBreak(player, profile, block);
    }

    @EventHandler(ignoreCancelled = true)
    public void onItemConsume(PlayerItemConsumeEvent event) {
        ItemStack consumedItem = event.getItem();

        if (consumedItem == null || consumedItem.getType() != Material.COOKIE) {
            return;
        }

        addPlayerStat(event.getPlayer(), PlayerStat.COOKING, 4);
    }

    @EventHandler(ignoreCancelled = true)
    public void onHarvest(PlayerHarvestBlockEvent event) {
        Player player = event.getPlayer();
        Material harvestedType = event.getHarvestedBlock().getType();

        if (harvestedType == Material.SWEET_BERRY_BUSH
                || harvestedType == Material.CAVE_VINES_PLANT
                || harvestedType == Material.CAVE_VINES) {
            addPlayerStat(player, PlayerStat.FORAGING, 4);
        }
    }

    @EventHandler
    public void onFurnaceExtract(FurnaceExtractEvent event) {
        Player player = event.getPlayer();
        int itemAmount = Math.max(0, event.getItemAmount());
        int expPerItem = getCookingExpPerSmeltedItem(event.getItemType());

        if (itemAmount <= 0 || expPerItem <= 0) {
            return;
        }

        addPlayerStat(player, PlayerStat.COOKING, itemAmount * expPerItem);
    }

    private void handleMiningBreak(
            Player player,
            PlayerProfile profile,
            Material blockType,
            ItemStack tool
    ) {
        if (BASIC_MINING_BLOCKS.contains(blockType)) {
            profile.addStats(PlayerStat.MINING, 1);
        }

        int oreExp = getOreMiningExp(blockType);

        if (oreExp > 0 && !hasSilkTouch(tool)) {
            profile.addStats(PlayerStat.MINING, oreExp);
        }

        if (isOre(blockType) && !hasSilkTouch(tool)) {
            rollMiningExpBoost(player, profile);
        }
    }

    private void handleForagingBreak(PlayerProfile profile, Material blockType, ItemStack tool) {
        if (blockType == Material.DEAD_BUSH
                && !hasSilkTouch(tool)
                && !isShears(tool)) {
            profile.addStats(PlayerStat.FORAGING, 30);
        }

        if (isLog(blockType)) {
            profile.addStats(PlayerStat.FORAGING, 10);
        }

        if (LEAVES.contains(blockType)
                && !hasSilkTouch(tool)
                && !isShears(tool)) {
            profile.addStats(PlayerStat.FORAGING, 3);
        }
    }

    private void handleFarmingBreak(Player player, PlayerProfile profile, Block block) {
        Material blockType = block.getType();

        if (!isFullyGrown(block)) {
            return;
        }

        switch (blockType) {
            case BEETROOTS -> profile.addStats(PlayerStat.FARMING, 8);
            case CARROTS, WHEAT -> profile.addStats(PlayerStat.FARMING, 6);
            case POTATOES -> {
                if (player.getLocation().getBlock().getBiome() == Biome.TAIGA) {
                    profile.addStats(PlayerStat.FARMING, 6);
                }
            }
            case COCOA -> profile.addStats(PlayerStat.FARMING, 18);
            default -> {
                // Not a farming stat crop.
            }
        }
    }

    private void rollMiningExpBoost(Player player, PlayerProfile profile) {
        int miningLevel = Math.min(50, profile.getPlayerLevel(PlayerStat.MINING));
        float chance = (10.0F + miningLevel) / 10000.0F;

        if (ThreadLocalRandom.current().nextFloat() >= chance) {
            return;
        }

        int boostAmount = Math.max(100, profile.getPlayerLevel(PlayerStat.MINING) * 100);

        profile.addStats(PlayerStat.MINING, boostAmount);

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);

        player.sendMessage(
                ChatColor.GRAY + "Your pickaxe lets out a roar, granting a "
                        + ChatColor.AQUA + boostAmount
                        + ChatColor.GRAY + " Mining EXP boost!"
        );
    }

    private int getOreMiningExp(Material material) {
        return switch (material) {
            case DIAMOND_ORE, DEEPSLATE_DIAMOND_ORE -> 200;

            case EMERALD_ORE,
                 DEEPSLATE_EMERALD_ORE,
                 COAL_ORE,
                 DEEPSLATE_COAL_ORE,
                 COPPER_ORE,
                 DEEPSLATE_COPPER_ORE,
                 IRON_ORE,
                 DEEPSLATE_IRON_ORE,
                 GOLD_ORE,
                 DEEPSLATE_GOLD_ORE,
                 LAPIS_ORE,
                 DEEPSLATE_LAPIS_ORE,
                 REDSTONE_ORE,
                 DEEPSLATE_REDSTONE_ORE -> 10;

            default -> 0;
        };
    }

    private int getCookingExpPerSmeltedItem(Material material) {
        return switch (material) {
            case BAKED_POTATO, COOKED_CHICKEN -> 6;
            case COOKED_BEEF, COOKED_PORKCHOP, COOKED_MUTTON -> 12;
            case COOKED_RABBIT -> 30;
            default -> 0;
        };
    }

    private boolean isFullyGrown(Block block) {
        if (block == null) {
            return false;
        }

        BlockData blockData = block.getBlockData();

        if (!(blockData instanceof Ageable ageable)) {
            return false;
        }

        return ageable.getAge() >= ageable.getMaximumAge();
    }

    private boolean hasSilkTouch(ItemStack itemStack) {
        return itemStack != null && itemStack.containsEnchantment(Enchantment.SILK_TOUCH);
    }

    private boolean isShears(ItemStack itemStack) {
        return itemStack != null && itemStack.getType() == Material.SHEARS;
    }

    private boolean isOre(Material material) {
        return material != null && material.name().contains("ORE");
    }

    private boolean isLog(Material material) {
        return material != null && material.name().contains("LOG");
    }

    private void addPlayerStat(Player player, PlayerStat stat, int amount) {
        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        profile.addStats(stat, amount);
    }

    private PlayerProfile getProfile(Player player) {
        if (player == null || plugin.getPlayerProfileManager() == null) {
            return null;
        }

        return plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());
    }
}