package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.items.ObtainTreat;
import me.josh.cubits.utils.FishingEventUtil;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Beehive;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDispenseLootEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerHarvestBlockEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public class FindTreatListener implements Listener {
    private final Main plugin;

    public FindTreatListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (!FishingEventUtil.isActualFishingCatch(event)) {
            return;
        }

        if (!(event.getCaught() instanceof Item caughtItem)) {
            return;
        }

        Player player = event.getPlayer();
        Material caughtType = caughtItem.getItemStack().getType();

        // Fishy Cracker: 1/15 from catching something while fishing.
        if (rollChance(1, 15)) {
            giveTreat(player, ItemBase.FISHY_CRACKER);
        }

        // Golden Fishy Cracker: 1/100 from catching something while fishing.
        if (rollChance(1, 100)) {
            giveTreat(player, ItemBase.GOLDEN_FISHY_CRACKER);
        }

        // Water: 1/10 from catching any vanilla fish.
        if (isVanillaFish(caughtType) && rollChance(1, 10)) {
            giveTreat(player, ItemBase.WATER);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        LivingEntity killedEntity = event.getEntity();

        if (killedEntity instanceof EnderDragon) {
            rollDragonfruitForEndPlayers();
            return;
        }

        Player killer = killedEntity.getKiller();

        if (killer == null) {
            return;
        }

        // Dragonfruit: 1/3 from killing the Ender Dragon.
        if (killedEntity instanceof EnderDragon && rollChance(1, 3)) {
            giveTreat(killer, ItemBase.DRAGONFRUIT);
        }

        // Elder Berry: 1/20 from killing an Enderman, only if no other Endermen are within 3 blocks of the player when the Enderman dies.
        if (killedEntity instanceof Enderman
                && !hasOtherEndermanWithinRadius(killer, killedEntity, 3.0D)
                && rollChance(1, 20)) {
            giveTreat(killer, ItemBase.ELDER_BERRY);
        }

        // Dragonfruit: 1/1,000,000 from killing Zombies.
        if (killedEntity instanceof Zombie && rollChance(1, 1_000_000)) {
            giveTreat(killer, ItemBase.DRAGONFRUIT);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityBreed(EntityBreedEvent event) {
        if (!(event.getBreeder() instanceof Player player)) {
            return;
        }

        LivingEntity bredEntity = event.getEntity();

        // Tamago: 1/30 from breeding chickens.
        if (bredEntity instanceof Chicken && rollChance(1, 30)) {
            giveTreat(player, ItemBase.TAMAGO);
        }

        // Sukisuki Fruit: 1/50 from breeding any animal.
        if (rollChance(1, 50)) {
            giveTreat(player, ItemBase.SUKISUKI_FRUIT);
        }

        // Chocolate Milk: 1/35 from breeding cows.
        if (bredEntity instanceof Cow && rollChance(1, 35)) {
            giveTreat(player, ItemBase.CHOCOLATE_MILK);
        }

        // Truffle: 1/30 from breeding pigs.
        if (bredEntity instanceof Pig && rollChance(1, 30)) {
            giveTreat(player, ItemBase.TRUFFLE);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        Material blockType = block.getType();
        Biome biome = block.getBiome();

        ItemStack tool = player.getInventory().getItemInMainHand();

        boolean hasSilkTouch = hasSilkTouch(tool);
        boolean usingShears = isShears(tool);

        // Wild Beans: 1/150 from fully-grown Beetroots.
        if (blockType == Material.BEETROOTS
                && isFullyGrown(block)
                && rollChance(1, 150)) {
            giveTreat(player, ItemBase.WILD_BEANS);
        }


        // Ginger: 1/150 from fully-grown Carrots in desert-like biomes.
        if (blockType == Material.CARROTS
                && isFullyGrown(block)
                && isDesertLikeBiome(biome)
                && rollChance(1, 150)) {
            giveTreat(player, ItemBase.GINGER);
        }

        // Glacier Lettuce: 1/200 from fully-grown Wheat, Carrots, Potatoes, or Beetroots
        // in tundra-like biomes.
        if (isBasicCrop(blockType)
                && isFullyGrown(block)
                && isTundraLikeBiome(biome)
                && rollChance(1, 200)) {
            giveTreat(player, ItemBase.GLACIER_LETTUCE);
        }

        // Wild Pepper: 1/150 from fully-grown Beetroots in savanna-like biomes.
        if (blockType == Material.BEETROOTS
                && isFullyGrown(block)
                && isSavannaLikeBiome(biome)
                && rollChance(1, 150)) {
            giveTreat(player, ItemBase.WILD_PEPPER);
        }

        // Cobble Crunchies: 1/1,000 from Stone or Deepslate without Silk Touch. REMOVED: && !hasSilkTouch
        if ((blockType == Material.STONE || blockType == Material.DEEPSLATE)
                && rollChance(1, 1_000)) {
            giveTreat(player, ItemBase.COBBLE_CRUNCHIES);
        }

        // Ore Crunchies:
        if ((blockType == Material.COAL_ORE || blockType == Material.DEEPSLATE_COAL_ORE || blockType == Material.COPPER_ORE || blockType == Material.DEEPSLATE_COPPER_ORE || blockType == Material.IRON_ORE || blockType == Material.DEEPSLATE_IRON_ORE || blockType == Material.GOLD_ORE || blockType == Material.DEEPSLATE_GOLD_ORE || blockType == Material.LAPIS_ORE || blockType == Material.DEEPSLATE_LAPIS_ORE || blockType == Material.DIAMOND_ORE || blockType == Material.DEEPSLATE_DIAMOND_ORE || blockType == Material.EMERALD_ORE || blockType == Material.DEEPSLATE_EMERALD_ORE || blockType == Material.REDSTONE_ORE || blockType == Material.DEEPSLATE_REDSTONE_ORE)
                && !hasSilkTouch
                && rollChance(1, 30)) {
            giveTreat(player, ItemBase.ORE_CRUNCHIES);
        }

        // Gem Berries
        if ((blockType == Material.DIAMOND_ORE || blockType == Material.DEEPSLATE_DIAMOND_ORE || blockType == Material.EMERALD_ORE || blockType == Material.DEEPSLATE_EMERALD_ORE)
                && !hasSilkTouch
                && rollChance(1, 20)) {
            giveTreat(player, ItemBase.GEM_BERRY);
        }

        // Mulchberry: 1/250 from dirt-like blocks while storming.
        if (isDirtLike(blockType)
                && player.getWorld().hasStorm()
                && rollChance(1, 250)) {
            giveTreat(player, ItemBase.MULCHBERRY);
        }

        // Double Cherries: 1/250 from Cherry Leaves without Silk Touch or Shears.
        if (blockType == Material.CHERRY_LEAVES
                && !hasSilkTouch
                && !usingShears
                && rollChance(1, 250)) {
            giveTreat(player, ItemBase.DOUBLE_CHERRIES);
        }

        // Green Apple: 1/250 from breaking Oak Leaves without Silk Touch.
        if (blockType == Material.OAK_LEAVES
                && !hasSilkTouch(tool)
                && !usingShears
                && rollChance(1, 100)) {
            giveTreat(player, ItemBase.ORANGE);
        }

        // Orange: 1/250 from breaking Birch Leaves without Silk Touch.
        if (blockType == Material.BIRCH_LEAVES
                && !hasSilkTouch
                && !usingShears
                && rollChance(1, 100)) {
            giveTreat(player, ItemBase.ORANGE);
        }

        // Banana: 1/250 from breaking Jungle Leaves without Silk Touch.
        if (blockType == Material.JUNGLE_LEAVES
                && !hasSilkTouch
                && !usingShears
                && rollChance(1, 100)) {
            giveTreat(player, ItemBase.BANANA);
        }

        // Dustberry: 1/10 from Dead Bush without Silk Touch or Shears.
        if (blockType == Material.DEAD_BUSH
                && !hasSilkTouch
                && !usingShears
                && rollChance(1, 10)) {
            giveTreat(player, ItemBase.DUSTBERRY);
        }

        // Wyndberry: 1/75 from grass/ferns in Meadow without Silk Touch or Shears.
        if (isGrassLike(blockType)
                && biome == Biome.MEADOW
                && !hasSilkTouch
                && !usingShears
                && rollChance(1, 75)) {
            giveTreat(player, ItemBase.WYNDBERRY);
        }

        // Bramble Fruit: 1/100 from logs.
        if (isLog(blockType) && rollChance(1, 100)) {
            giveTreat(player, ItemBase.BRAMBLE_FRUIT);
        }

        // Golden Bramble Fruit: 1/1,000 from logs.
        if (isLog(blockType) && rollChance(1, 1_000)) {
            giveTreat(player, ItemBase.GOLDEN_BRAMBLE_FRUIT);
        }

        // Bramble Fruit: 1/2,000 from leaves without Silk Touch or Shears.
        if (isLeaves(blockType)
                && !hasSilkTouch
                && !usingShears
                && rollChance(1, 2_000)) {
            giveTreat(player, ItemBase.BRAMBLE_FRUIT);
        }

        // Lemon: 1/100 from breaking any leaves in desert-like biomes.
        if (isLeaves(blockType)
                && isDesertLikeBiome(biome)
                && rollChance(1, 100)) {
            giveTreat(player, ItemBase.LEMON);
        }

        // Lime: 1/100 from breaking any leaves in desert-like biomes.
        if (isLeaves(blockType)
                && isDesertLikeBiome(biome)
                && rollChance(1, 100)) {
            giveTreat(player, ItemBase.LIME);
        }

        // Hearty Turnip: 1/64 from fully-grown Beetroots.
        if (blockType == Material.BEETROOTS
                && isFullyGrown(block)
                && rollChance(1, 64)) {
            giveTreat(player, ItemBase.HEARTY_TURNIP);
        }

        // Golden Hearty Turnip: 1/360 from fully-grown Beetroots.
        if (blockType == Material.BEETROOTS
                && isFullyGrown(block)
                && rollChance(1, 360)) {
            giveTreat(player, ItemBase.GOLDEN_HEARTY_TURNIP);
        }

        // Desert Onion: 1/50 from fully-grown Beetroots in desert-like biomes.
        if (blockType == Material.BEETROOTS
                && isFullyGrown(block)
                && isDesertLikeBiome(biome)
                && rollChance(1, 150)) {
            giveTreat(player, ItemBase.DESERT_ONION);
        }

        // Curacuracarrot: 1/200 from fully-grown Carrots.
        if (blockType == Material.CARROTS
                && isFullyGrown(block)
                && roll(0.005F)) {
            giveTreat(player, ItemBase.CURACURACARROT);
        }

        // Tomato: 1/100 from fully-grown Carrots.
        if (blockType == Material.CARROTS
                && isFullyGrown(block)
                && rollChance(1, 100)) {
            giveTreat(player, ItemBase.TOMATO);
        }

        // Wheat: 1/200 from fully-grown Wheat.
        if (blockType == Material.WHEAT
                && isFullyGrown(block)
                && rollChance(1, 200)) {
            giveTreat(player, ItemBase.WHEAT);
        }

        // Snowtato: 1/200 from fully-grown Potatoes in Taiga.
        if (blockType == Material.POTATOES
                && isFullyGrown(block)
                && biome == Biome.TAIGA
                && rollChance(1, 200)) {
            giveTreat(player, ItemBase.SNOWTATO);
        }

        // Strawberry: 1/300 from fully-grown Potatoes or Cocoa.
        if ((blockType == Material.POTATOES || blockType == Material.COCOA)
                && isFullyGrown(block)
                && rollChance(1, 300)) {
            giveTreat(player, ItemBase.STRAWBERRY);
        }

        // Honeydew: 1/30 from Melon blocks without Silk Touch.
        if (blockType == Material.MELON
                && !hasSilkTouch
                && rollChance(1, 30)) {
            giveTreat(player, ItemBase.HONEYDEW);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHarvest(PlayerHarvestBlockEvent event) {
        Player player = event.getPlayer();
        Block harvestedBlock = event.getHarvestedBlock();

        if (harvestedBlock == null) {
            return;
        }

        Material harvestedType = harvestedBlock.getType();
        Biome biome = harvestedBlock.getBiome();

        // Sappleberry: 1/30 from harvesting Sweet Berries.
        if (harvestedType == Material.SWEET_BERRY_BUSH
                && rollChance(1, 30)) {
            giveTreat(player, ItemBase.SAPPLEBERRY);
        }

        // Blueberry: 1/100 from harvesting Sweet Berries in tundra-like biomes.
        if (harvestedType == Material.SWEET_BERRY_BUSH
                && isTundraLikeBiome(biome)
                && rollChance(1, 100)) {
            giveTreat(player, ItemBase.BLUEBERRY);
        }

        // Wild Grapes: 1/100 from harvesting Sweet Berries in savana-like biomes.
        if (harvestedType == Material.SWEET_BERRY_BUSH
                && isSavannaLikeBiome(biome)
                && rollChance(1, 100)) {
            giveTreat(player, ItemBase.WILD_GRAPES);
        }

        // Strawberry: 1/30 from harvesting Cave Vines.
        if ((harvestedType == Material.CAVE_VINES_PLANT || harvestedType == Material.CAVE_VINES)
                && rollChance(1, 30)) {
            giveTreat(player, ItemBase.STRAWBERRY);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCarvePumpkin(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();

        if (clickedBlock == null || clickedBlock.getType() != Material.PUMPKIN) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();

        if (!isShears(tool)) {
            return;
        }

        // Plumpkin: 1/30 from carving Pumpkins.
        if (rollChance(1, 30)) {
            giveTreat(player, ItemBase.PLUMPKIN);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockClick(FurnaceExtractEvent event) {
        Player player = event.getPlayer();

        if (event.getItemType() != Material.BAKED_POTATO) {
            return;
        }

        int amount = Math.max(0, event.getItemAmount());

        for (int i = 0; i < amount; i++) {
            // Cinnamon Roll: 1/50 per Baked Potato extracted.
            if (rollChance(1, 50)) {
                giveTreat(player, ItemBase.CINNAMONROLL);
            }
        }
    }


    @EventHandler(ignoreCancelled = true)
    public void onCollectHoneyBottle(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();

        if (clickedBlock == null) {
            return;
        }

        if (clickedBlock.getType() != Material.BEE_NEST
                && clickedBlock.getType() != Material.BEEHIVE) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (itemInHand == null || itemInHand.getType() != Material.GLASS_BOTTLE) {
            return;
        }

        if (!(clickedBlock.getBlockData() instanceof Beehive beehive)) {
            return;
        }

        if (beehive.getHoneyLevel() < beehive.getMaximumHoneyLevel()) {
            return;
        }

        // Pure Honey: 1/5 from collecting honey with a glass bottle.
        if (rollChance(1, 5)) {
            giveTreat(player, ItemBase.PURE_HONEY);
        }

        // Royal Honey: 1/100 from collecting honey with a glass bottle.
        if (rollChance(1, 100)) {
            giveTreat(player, ItemBase.ROYAL_HONEY);
        }
    }







    private void giveTreat(Player player, ItemBase itemBase) {
        if (player == null || itemBase == null) {
            return;
        }

        new ObtainTreat(plugin).GiveTreat(player, itemBase);

         //Nazoberry: 1/300 chance to also obtain when obtaining any other treat.
        if (itemBase != ItemBase.NAZOBERRY && rollChance(1, 300)) {
            new ObtainTreat(plugin).GiveTreat(player, ItemBase.NAZOBERRY);
        }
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

    private boolean rollChance(int numerator, int denominator) {
        if (numerator <= 0 || denominator <= 0) {
            return false;
        }

        return roll(numerator / (float) denominator);
    }

    private boolean roll(float chance) {
        return ThreadLocalRandom.current().nextFloat() < chance;
    }

    private boolean hasSilkTouch(ItemStack itemStack) {
        return itemStack != null && itemStack.containsEnchantment(Enchantment.SILK_TOUCH);
    }

    private boolean isShears(ItemStack itemStack) {
        return itemStack != null && itemStack.getType() == Material.SHEARS;
    }

    private boolean isVanillaFish(Material material) {
        return material == Material.COD
                || material == Material.SALMON
                || material == Material.TROPICAL_FISH
                || material == Material.PUFFERFISH;
    }

    private boolean isDirtLike(Material material) {
        return material == Material.DIRT
                || material == Material.COARSE_DIRT
                || material == Material.GRASS_BLOCK
                || material == Material.PODZOL
                || material == Material.MYCELIUM
                || material == Material.ROOTED_DIRT;
    }

    private boolean isGrassLike(Material material) {
        return material == Material.GRASS_BLOCK
                || material == Material.TALL_GRASS
                || material == Material.FERN
                || material == Material.LARGE_FERN;
    }

    private boolean isLeaves(Material material) {
        return material != null && material.name().endsWith("_LEAVES");
    }

    private boolean isLog(Material material) {
        return material != null
                && (material.name().endsWith("_LOG")
                || material.name().endsWith("_STEM"));
    }

    private boolean isDesertLikeBiome(Biome biome) {
        if (biome == null) {
            return false;
        }

        String biomeName = biome.name();

        return biomeName.equals("DESERT")
                || biomeName.equals("BADLANDS")
                || biomeName.equals("ERODED_BADLANDS")
                || biomeName.equals("WOODED_BADLANDS")
                || biomeName.equals("SAVANNA")
                || biomeName.equals("SAVANNA_PLATEAU")
                || biomeName.equals("WINDSWEPT_SAVANNA");
    }

    private boolean isTundraLikeBiome(Biome biome) {
        if (biome == null) {
            return false;
        }

        String biomeName = biome.name();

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


    private void rollDragonfruitForEndPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().getEnvironment() != World.Environment.THE_END) {
                continue;
            }

            if (rollChance(1, 3)) {
                giveTreat(player, ItemBase.DRAGONFRUIT);
            }
        }
    }


    private boolean hasOtherEndermanWithinRadius(Player player, LivingEntity killedEntity, double radius) {
        if (player == null || killedEntity == null || radius <= 0) {
            return false;
        }

        double radiusSquared = radius * radius;

        for (Entity nearbyEntity : player.getWorld().getNearbyEntities(
                player.getLocation(),
                radius,
                radius,
                radius
        )) {
            if (!(nearbyEntity instanceof Enderman)) {
                continue;
            }

            if (nearbyEntity.getUniqueId().equals(killedEntity.getUniqueId())) {
                continue;
            }

            if (!nearbyEntity.getWorld().equals(player.getWorld())) {
                continue;
            }

            if (nearbyEntity.getLocation().distanceSquared(player.getLocation()) > radiusSquared) {
                continue;
            }

            return true;
        }

        return false;
    }

    @EventHandler(ignoreCancelled = true)
    public void onArchaeologyLootDispensed(BlockDispenseLootEvent event) {
        Player player = event.getPlayer();

        if (player == null) {
            return;
        }

        Block block = event.getBlock();

        if (block == null) {
            return;
        }

        Material blockType = block.getType();

        if (blockType != Material.SUSPICIOUS_SAND
                && blockType != Material.SUSPICIOUS_GRAVEL) {
            return;
        }

        Biome biome = block.getBiome();

        if (!isDesertLikeBiome(biome)
                && !isOceanBiome(biome)
                && !isJungleBiome(biome)) {
            return;
        }

        // Pottari Shards from brushing suspicious sand/gravel in desert-like, ocean, or jungle biomes.

        if (isDesertLikeBiome(biome)) {
            if (rollChance(1, 30)) {
                giveTreat(player, ItemBase.SHARD_DUSTY);
                player.playSound(player.getLocation(), Sound.BLOCK_SAND_BREAK, 0.8F, 1.35F);
                player.getWorld().spawnParticle(Particle.DUST_PLUME, block.getLocation().add(0.5D, 0.8D, 0.5D), 12, 0.25D, 0.25D, 0.25D, 0.02D);
            }
        }

        if (isJungleBiome(biome)) {
            if (rollChance(1, 30)) {
                giveTreat(player, ItemBase.SHARD_VERDANT);
                player.playSound(player.getLocation(), Sound.BLOCK_SAND_BREAK, 0.8F, 1.35F);
                player.getWorld().spawnParticle(Particle.DUST_PLUME, block.getLocation().add(0.5D, 0.8D, 0.5D), 12, 0.25D, 0.25D, 0.25D, 0.02D);
            }
        }

        if (isOceanBiome(biome)) {
            if (rollChance(1, 30)) {
                giveTreat(player, ItemBase.SHARD_TIDE);
                player.playSound(player.getLocation(), Sound.BLOCK_SAND_BREAK, 0.8F, 1.35F);
                player.getWorld().spawnParticle(Particle.DUST_PLUME, block.getLocation().add(0.5D, 0.8D, 0.5D), 12, 0.25D, 0.25D, 0.25D, 0.02D);
            }
        }


    }

    private boolean isOceanBiome(Biome biome) {
        return biome != null && biome.name().contains("OCEAN");
    }

    private boolean isJungleBiome(Biome biome) {
        return biome == Biome.JUNGLE
                || biome == Biome.SPARSE_JUNGLE
                || biome == Biome.BAMBOO_JUNGLE;
    }


    @EventHandler(ignoreCancelled = true)
    public void onCollectHoneycomb(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();

        if (!isFullBeeNestOrHive(clickedBlock)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (itemInHand == null || itemInHand.getType() != Material.SHEARS) {
            return;
        }

        // Elderberry: from collecting honeycomb with shears.
        if (rollChance(1, 20)) {
            giveTreat(player, ItemBase.HONEYCOMB);
        }

    }

    private boolean isFullBeeNestOrHive(Block block) {
        if (block == null) {
            return false;
        }

        if (block.getType() != Material.BEE_NEST
                && block.getType() != Material.BEEHIVE) {
            return false;
        }

        if (!(block.getBlockData() instanceof Beehive beehive)) {
            return false;
        }

        return beehive.getHoneyLevel() >= beehive.getMaximumHoneyLevel();
    }

    private boolean isBasicCrop(Material material) {
        return material == Material.WHEAT
                || material == Material.CARROTS
                || material == Material.POTATOES
                || material == Material.BEETROOTS;
    }

    private boolean isSavannaLikeBiome(Biome biome) {
        if (biome == null) {
            return false;
        }

        String biomeName = biome.name();

        return biomeName.equals("SAVANNA")
                || biomeName.equals("SAVANNA_PLATEAU")
                || biomeName.equals("WINDSWEPT_SAVANNA");
    }









}