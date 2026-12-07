package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.enchants.EnchantManager;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.potions.PotionEffectManager;
import me.josh.cubits.utils.FishingEventUtil;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.Vault;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Beehive;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Axolotl;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Blaze;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.ElderGuardian;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Frog;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Hoglin;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Slime;
import org.bukkit.entity.Spider;
import org.bukkit.entity.Squid;
import org.bukkit.entity.Turtle;
import org.bukkit.entity.Warden;
import org.bukkit.entity.Witch;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDispenseLootEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

public class FindCubitListener implements Listener {
    private static final Set<Material> BASIC_ROCKS = EnumSet.of(
            Material.STONE,
            Material.DEEPSLATE,
            Material.DIORITE,
            Material.ANDESITE,
            Material.GRANITE
    );

    private static final Set<Material> IRON_ORES = EnumSet.of(
            Material.IRON_ORE,
            Material.DEEPSLATE_IRON_ORE
    );

    private static final Set<Material> COAL_ORES = EnumSet.of(
            Material.COAL_ORE,
            Material.DEEPSLATE_COAL_ORE
    );

    private static final Set<Material> GOLD_ORES = EnumSet.of(
            Material.GOLD_ORE,
            Material.DEEPSLATE_GOLD_ORE
    );

    private static final Set<Material> COPPER_ORES = EnumSet.of(
            Material.COPPER_ORE,
            Material.DEEPSLATE_COPPER_ORE
    );

    private static final Set<Material> REDSTONE_ORES = EnumSet.of(
            Material.REDSTONE_ORE,
            Material.DEEPSLATE_REDSTONE_ORE
    );

    private static final Set<Material> LAPIS_ORES = EnumSet.of(
            Material.LAPIS_ORE,
            Material.DEEPSLATE_LAPIS_ORE
    );

    private static final Set<Material> DIAMOND_ORES = EnumSet.of(
            Material.DIAMOND_ORE,
            Material.DEEPSLATE_DIAMOND_ORE
    );

    private static final Set<Material> EMERALD_ORES = EnumSet.of(
            Material.EMERALD_ORE,
            Material.DEEPSLATE_EMERALD_ORE
    );

    private final Main plugin;

    public FindCubitListener(Main plugin) {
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
        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        Material caughtMaterial = caughtItem.getItemStack().getType();
        Biome biome = getBiome(player);
        World world = player.getWorld();

        tryFindCubit(player, profile, CubitBase.FLOPPER, chance(1, 750)); // 1/750
        tryFindCubit(player, profile, CubitBase.FLOPPER_ANGRY, chance(1, 10000)); // 1/10,000

        if (isNear(player, 3800, 64, 1000, 250)) {
            tryFindCubit(player, profile, CubitBase.FLOPPER_RADIOACTIVE, chance(1, 300)); // 1/300
            tryFindCubit(player, profile, CubitBase.SHELLY_NUCLEAR, chance(1, 300)); // 1/300
        }

        if (isNear(player, 3835, 64, 1350, 70)) {
            tryFindCubit(player, profile, CubitBase.PUFFER_GRASS, chance(1, 300)); // 1/300
        }

        if (isNear(player, 4600, 100, 2520, 150)) {
            tryFindCubit(player, profile, CubitBase.PENGIN, chance(1, 300)); // 1/300
        }

        if (biome == Biome.DESERT && isDay(world)) {
            tryFindCubit(player, profile, CubitBase.FLOPPER_SAND, chance(1, 300)); // 1/300
        }

        if (biome == Biome.DEEP_DARK) {
            tryFindCubit(player, profile, CubitBase.AXIE_SCULK, chance(1, 300)); // 1/300
        }

        if (isSwampBiome(biome)) {
            tryFindCubit(player, profile, CubitBase.FROGGO, chance(1, 300)); // 1/300
            tryFindCubit(player, profile, CubitBase.FROGGO_GOLDEN, chance(1, 1000)); // 1/1,000
        }

        if (biome == Biome.LUSH_CAVES) {
            tryFindCubit(player, profile, CubitBase.BLOOP_GLOW, chance(1, 500)); // 1/500
        }

        if (isFrozenBiome(biome)) {
            tryFindCubit(player, profile, CubitBase.PUFFER_FROZEN, chance(1, 300)); // 1/300
        }

        if (biome == Biome.MANGROVE_SWAMP) {
            tryFindCubit(player, profile, CubitBase.CRABBY, chance(1, 300)); // 1/300
        }

        if (biome == Biome.WARM_OCEAN && caughtMaterial == Material.TROPICAL_FISH) {
            tryFindCubit(player, profile, CubitBase.FLOPPER_KOI, chance(1, 350)); // 1/350
            tryFindCubit(player, profile, CubitBase.FLOPPER_CLOWN, chance(1, 100)); // 1/100
        }

        if (caughtMaterial == Material.SALMON) {
            tryFindCubit(player, profile, CubitBase.FLOPPER_IRIDIUM, chance(1, 3000)); // 1/3,000
        }

        if (isDecemberEventDate()
                && (caughtMaterial == Material.SALMON
                || caughtMaterial == Material.COD
                || caughtMaterial == Material.PUFFERFISH)) {
            tryFindCubit(player, profile, CubitBase.AXIE_JOLLY, chance(1, 3000)); // 1/3,000
        }

        Cubit activeCubit = getActiveCubit(profile);

        if (activeCubit != null) {
            int swimExp = activeCubit.getStats().getOrDefault(CubitStat.SWIM, 0);

            if (swimExp >= 10000 && caughtMaterial == Material.PUFFERFISH) {
                tryFindCubit(player, profile, CubitBase.PUFFER_QWILL, chance(1, 250)); // 1/250
            }

            if (swimExp >= 10000 && caughtMaterial == Material.COD) {
                tryFindCubit(player, profile, CubitBase.FLOPPER, chance(1, 2000)); // 1/2,000
            }

            if (caughtMaterial == Material.COD
                    && biome == Biome.WARM_OCEAN
                    && !isDay(world)
                    && activeCubit.getCubitBase() == CubitBase.BLOOP_GLOW) {
                tryFindCubit(player, profile, CubitBase.JELLY_GLOW, chance(1, 1000)); // 1/1,000
            }
        }

        if (world.hasStorm() && caughtMaterial == Material.COD) {
            tryFindCubit(player, profile, CubitBase.FLOPPER_RAINSKIPPER, chance(1, 300)); // 1/300
        }

        if (caughtMaterial == Material.PUFFERFISH) {
            tryFindCubit(player, profile, CubitBase.PUFFER, chance(1, 300)); // 1/300
            tryFindCubit(player, profile, CubitBase.PUFFER_MC, chance(1, 1200)); // 1/1,200
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        LivingEntity killedEntity = event.getEntity();

        if (killedEntity instanceof EnderDragon) {
            rollEnderDragonCubitsForEndPlayers();
            return;
        }

        Player player = killedEntity.getKiller();

        if (player == null) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        if (killedEntity instanceof Slime) {
            tryFindCubit(player, profile, CubitBase.GOOBER, chance(1, 2000)); // 1/2,000
            tryFindCubit(player, profile, CubitBase.GOOBER_GARDEN, chance(1, 4000)); // 1/4,000
            tryFindCubit(player, profile, CubitBase.GOOBER, chance(1, 4000)); // 1/4,000

            if (isDecemberEventDate()) {
                tryFindCubit(player, profile, CubitBase.SLIME_JOLLY, chance(1, 3000)); // 1/3,000
            }
        }

        if (killedEntity instanceof Creeper) {
            tryFindCubit(player, profile, CubitBase.CREEPER_BABY, chance(1, 2000)); // 1/2,000
        }

        if (killedEntity instanceof Guardian) {
            tryFindCubit(player, profile, CubitBase.PUFFER_GUARDIAN, chance(1, 1000)); // 1/1,000
        }

        if (killedEntity instanceof ElderGuardian) {
            tryFindCubit(player, profile, CubitBase.PUFFER_ELDER, chance(1, 100)); // 1/100
        }

        if (killedEntity instanceof Spider) {
            tryFindCubit(player, profile, CubitBase.CUBEE_SPIDER, chance(1, 2000)); // 1/2,000

            if (isDecemberEventDate()) {
                tryFindCubit(player, profile, CubitBase.FROSTY_SPIDER, chance(1, 3000)); // 1/3,000
            }
        }

        if (killedEntity instanceof Phantom) {
            tryFindCubit(player, profile, CubitBase.CUBEE_PHANTOM, chance(1, 200)); // 1/200
        }

        if (killedEntity instanceof Bee && !isDay(player.getWorld())) {
            tryFindCubit(player, profile, CubitBase.CUBEE_ZOMBEE, chance(1, 333)); // about 1/333
        }

        if (killedEntity instanceof Squid) {
            tryFindCubit(player, profile, CubitBase.BLOOP, chance(1, 1000)); // 1/1,000
        }

        if (killedEntity instanceof Warden) {
            tryFindCubit(player, profile, CubitBase.WARDEN, chance(1, 20)); // 1/20
        }

        if (isHostilePhoenixMob(killedEntity)) {
            tryFindCubit(player, profile, CubitBase.PHOENIX, chance(1, 1000000)); // 1/1,000,000
        }

        if (isHostilePhoenixMob(killedEntity) && isSwampBiome(getBiome(player))) {
            tryFindCubit(player, profile, CubitBase.FROGGO_CRIMSON, chance(1, 2000)); // 1/2,000
            tryFindCubit(player, profile, CubitBase.FROGGO_CRIMSON, chance(1, 10000)); // 1/10,000
        }

        if (killedEntity instanceof EnderDragon) {
            tryFindCubit(player, profile, CubitBase.DRAKE_PLUM, chance(1, 10)); // 1/10
            tryFindCubit(player, profile, CubitBase.DRAKE_CYAN, chance(1, 20)); // 1/20
            tryFindCubit(player, profile, CubitBase.DRAKE_PEACH, chance(1, 30)); // 1/30
            tryFindCubit(player, profile, CubitBase.DRAKE_LEMON, chance(1, 40)); // 1/40
            tryFindCubit(player, profile, CubitBase.DRAKE_CITRUS, chance(1, 60)); // 1/60
            tryFindCubit(player, profile, CubitBase.DRAKE_LIME, chance(1, 80)); // 1/80
            tryFindCubit(player, profile, CubitBase.DRAKE_WHITE, chance(1, 100)); // 1/100
        }

        if (killedEntity instanceof Blaze && isDecemberEventDate()) {
            tryFindCubit(player, profile, CubitBase.FROSTY_BLAZE, chance(1, 2000)); // 1/2,000
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityBreed(EntityBreedEvent event) {
        if (!(event.getBreeder() instanceof Player player)) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        LivingEntity bredEntity = event.getEntity();
        Biome biome = getBiome(player);

        if (bredEntity instanceof Sheep) {
            tryFindCubit(player, profile, CubitBase.SHEEP, chance(1, 500)); // 1/500
            tryFindCubit(player, profile, CubitBase.SHEEP_SILLY, chance(1, 2000)); // 1/2,000
        }

        if (bredEntity instanceof Frog && isSwampBiome(biome)) {
            tryFindCubit(player, profile, CubitBase.FROGGO_TEMPERATE, chance(1, 300)); // 1/300
            tryFindCubit(player, profile, CubitBase.FROGGO_GOLDEN, chance(1, 1000)); // 1/1,000
        }

        if (bredEntity instanceof Axolotl) {
            tryFindCubit(player, profile, CubitBase.AXIE, chance(1, 100)); // 1/100
            tryFindCubit(player, profile, CubitBase.AXIE, chance(1, 1000)); // 1/1,000
        }

        if (bredEntity instanceof Bee) {
            tryFindCubit(player, profile, CubitBase.CUBEE, chance(1, 1000)); // 1/1,000
            tryFindCubit(player, profile, CubitBase.CUBEE_BUSINESS, chance(1, 4000)); // 1/4,000

            if (biome == Biome.CHERRY_GROVE) {
                tryFindCubit(player, profile, CubitBase.CUBEE_SAKURA, chance(1, 800)); // 1/800
            }

            if (isDecemberEventDate()) {
                tryFindCubit(player, profile, CubitBase.FROSTY_BUMBLE, chance(1, 500)); // 1/500
            }

            if (isHolding(player, Material.PINK_PETALS)) {
                if (player.getDisplayName().equals("Hokobble")) {
                    tryFindCubit(player, profile, CubitBase.CUBEE_LGBEE, chance(1, 300)); // 1/300
                } else if (player.getDisplayName().equals("TheDrChub")) {
                    tryFindCubit(player, profile, CubitBase.CUBEE_LGBEE, chance(1, 1000000)); // 1/1,000,000
                } else {
                    tryFindCubit(player, profile, CubitBase.CUBEE_LGBEE, chance(1, 500)); // 1/500
                }
            }

            if (isHolding(player, Material.BLUE_ORCHID)) {
                tryFindCubit(player, profile, CubitBase.CUBEE_PRIDE, chance(1, 1000)); // 1/1,000
            }
        }

        if (bredEntity instanceof Turtle) {
            tryFindCubit(player, profile, CubitBase.TURTLE, chance(1, 500)); // 1/500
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
        Material material = block.getType();
        ItemStack tool = player.getInventory().getItemInMainHand();
        boolean hasSilkTouch = hasSilkTouch(tool);
        Biome biome = getBiome(player);

        if (BASIC_ROCKS.contains(material)) {
            tryFindCubit(player, profile, CubitBase.ROCK, chance(1, 20000)); // 1/20,000
            tryFindCubit(player, profile, CubitBase.ROCK, chance(1, 100000)); // 1/100,000
        }

        if (!hasSilkTouch) {
            if (IRON_ORES.contains(material)) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_IRON, chance(1, 2000)); // 1/2,000
            }

            if (COAL_ORES.contains(material)) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_COAL, chance(1, 2000)); // 1/2,000
            }

            if (GOLD_ORES.contains(material)) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_GOLD, chance(1, 1200)); // about 1/1,200
            }

            if (COPPER_ORES.contains(material)) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_COPPER, chance(1, 2000)); // 1/2,000
            }

            if (REDSTONE_ORES.contains(material)) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_REDSTONE, chance(1, 750)); // 1/750
            }

            if (LAPIS_ORES.contains(material)) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_LAPIS, chance(1, 750)); // 1/750
            }

            if (DIAMOND_ORES.contains(material)) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_DIAMOND, chance(1, 600)); // 1/600
            }

            if (EMERALD_ORES.contains(material)) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_EMERALD, chance(1, 600)); // 1/600
            }

            if (material.name().contains("ORE")) {
                tryFindCubit(player, profile, CubitBase.BLOCKBUG_CRYSTAL, chance(1, 5000)); // 1/5,000
            }
        }

        if (material == Material.PUMPKIN) {
            tryFindCubit(player, profile, CubitBase.SHEEP_PUMPKIN, chance(1, 5000)); // 1/5,000
        }

        if (material == Material.OAK_LOG) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_OAK, chance(1, 10000)); // 1/10,000
        }

        if (material == Material.SPRUCE_LOG) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_SPRUCE, chance(1, 10000)); // 1/10,000
        }

        if (material == Material.BIRCH_LOG) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_BIRCH, chance(1, 10000)); // 1/10,000
        }

        if (material == Material.ACACIA_LOG) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_ACACIA, chance(1, 10000)); // 1/10,000
        }

        if (material == Material.DARK_OAK_LOG) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_DARK_OAK, chance(1, 10000)); // 1/10,000
        }

        if (material == Material.MANGROVE_LOG) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_MANGROVE, chance(1, 10000)); // 1/10,000

            if (isSwampBiome(biome)) {
                tryFindCubit(player, profile, CubitBase.FROGGO_TUNDRA, chance(1, 5000)); // 1/5,000
                tryFindCubit(player, profile, CubitBase.FROGGO_GOLDEN, chance(1, 10000)); // 1/10,000
            }
        }

        if (material == Material.CHERRY_LOG) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_CHERRY, chance(1, 10000)); // 1/10,000
        }

        if (material == Material.CRIMSON_STEM) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_CRIMSON, chance(1, 10000)); // 1/10,000
        }

        if (material == Material.WARPED_STEM) {
            tryFindCubit(player, profile, CubitBase.ROOTLING_WARPED, chance(1, 10000)); // 1/10,000
        }

        if (material == Material.CRIMSON_STEM || biome == Biome.CRIMSON_FOREST) {
            tryFindCubit(player, profile, CubitBase.PUFFSTOOL_CRIMSON, chance(1, 3000)); // 1/3,000
        }

        if (material == Material.WARPED_STEM || biome == Biome.WARPED_FOREST) {
            tryFindCubit(player, profile, CubitBase.PUFFSTOOL_COBALT, chance(1, 3000)); // 1/3,000
        }

        if (isFroggoCrop(material) && isFullyGrown(block) && isSwampBiome(biome)) {
            tryFindCubit(player, profile, CubitBase.FROGGO_WARPED, chance(1, 8000)); // 1/8,000
            tryFindCubit(player, profile, CubitBase.FROGGO_GOLDEN, chance(1, 20000)); // 1/20,000
        }

        // Turnip Budlet: 1/20000 from fully-grown Wheat, Carrots, Potatoes, or Beetroots.
        if (isBasicCrop(material) && isFullyGrown(block)) {
            tryFindCubit(player, profile, CubitBase.BUDLET_TURNIP, chance(1, 20000)); // 1/20,000
        }


        // BUDLET_ORNATE: 1/300 from fully-grown Pitcher Crop or Torchflower Crop.
        // This checks crop blocks, not decorative placed flowers.
        if (isAncientSheepCrop(material) && isFullyGrown(block)) {
            tryFindCubit(player, profile, CubitBase.BUDLET_TURNIP, chance(1, 300)); // 1/300
        }




    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();

        if (player.getGameMode() != GameMode.SURVIVAL) {
            return;
        }

        if (event.getItem().getType() != Material.COOKIE) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        tryFindCubit(player, profile, CubitBase.COOKIE, 0.999D); // 999/1,000
    }

    private void tryFindCubit(
            Player player,
            PlayerProfile profile,
            CubitBase cubitBase,
            double baseChance
    ) {
        if (player == null || profile == null || cubitBase == null || baseChance <= 0.0D) {
            return;
        }

        double enchantedChance = EnchantManager.applyLuckyCubitFindChance(profile, baseChance);

        int successes = PotionEffectManager.getCubitFindSuccesses(
                player,
                profile,
                enchantedChance
        );

        for (int i = 0; i < successes; i++) {
            profile.addCubit(cubitBase);
        }
    }

    private PlayerProfile getProfile(Player player) {
        if (player == null || plugin.getPlayerProfileManager() == null) {
            return null;
        }

        return plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());
    }

    private Cubit getActiveCubit(PlayerProfile profile) {
        if (profile == null || profile.getActiveCubitEntity() == null) {
            return null;
        }

        return profile.getActiveCubitEntity().getCubit();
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

    private boolean isFroggoCrop(Material material) {
        return material == Material.POTATOES
                || material == Material.CARROTS
                || material == Material.WHEAT
                || material == Material.BEETROOTS
                || material == Material.COCOA
                || material == Material.SWEET_BERRY_BUSH;
    }

    private boolean isHostilePhoenixMob(Entity entity) {
        return entity instanceof Zombie
                || entity instanceof Skeleton
                || entity instanceof Spider
                || entity instanceof Creeper
                || entity instanceof Enderman
                || entity instanceof Witch
                || entity instanceof Phantom
                || entity instanceof Piglin
                || entity instanceof Hoglin;
    }

    private boolean isHolding(Player player, Material material) {
        if (player == null || material == null) {
            return false;
        }

        return player.getInventory().getItemInMainHand().getType() == material
                || player.getInventory().getItemInOffHand().getType() == material;
    }

    private boolean hasSilkTouch(ItemStack itemStack) {
        return itemStack != null && itemStack.containsEnchantment(Enchantment.SILK_TOUCH);
    }

    private boolean isNear(Player player, double x, double y, double z, double radius) {
        if (player == null) {
            return false;
        }

        Location targetLocation = new Location(player.getWorld(), x, y, z);

        return player.getLocation().distanceSquared(targetLocation) <= radius * radius;
    }

    private Biome getBiome(Player player) {
        return player.getLocation().getBlock().getBiome();
    }

    private boolean isSwampBiome(Biome biome) {
        return biome == Biome.SWAMP || biome == Biome.MANGROVE_SWAMP;
    }

    private boolean isFrozenBiome(Biome biome) {
        return biome == Biome.TAIGA
                || biome == Biome.ICE_SPIKES
                || biome == Biome.FROZEN_OCEAN
                || biome == Biome.FROZEN_PEAKS
                || biome == Biome.FROZEN_RIVER
                || biome == Biome.DEEP_FROZEN_OCEAN;
    }

    private boolean isDay(World world) {
        if (world == null) {
            return true;
        }

        return world.getTime() < 13000L;
    }

    private boolean isDecemberEventDate() {
        int dayOfYear = LocalDate.now().getDayOfYear();

        return dayOfYear >= 334 && dayOfYear <= 365;
    }

    private boolean isAnniversaryEventDate() {
        int dayOfYear = LocalDate.now().getDayOfYear();

        return dayOfYear >= 120 && dayOfYear <= 135; //April 30-May 14
    }

    private double chance(int numerator, int denominator) {
        if (denominator <= 0) {
            return 0.0D;
        }

        return numerator / (double) denominator;
    }


    private void rollEnderDragonCubitsForEndPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().getEnvironment() != World.Environment.THE_END) {
                continue;
            }

            PlayerProfile profile = getProfile(player);

            if (profile == null) {
                continue;
            }

            tryFindCubit(player, profile, CubitBase.DRAKE_PLUM, chance(1, 10)); // 1/10
            tryFindCubit(player, profile, CubitBase.DRAKE_CYAN, chance(1, 20)); // 1/20
            tryFindCubit(player, profile, CubitBase.DRAKE_PEACH, chance(1, 30)); // 1/30
            tryFindCubit(player, profile, CubitBase.DRAKE_LEMON, chance(1, 40)); // 1/40
            tryFindCubit(player, profile, CubitBase.DRAKE_CITRUS, chance(1, 60)); // 1/60
            tryFindCubit(player, profile, CubitBase.DRAKE_LIME, chance(1, 80)); // 1/80
            tryFindCubit(player, profile, CubitBase.DRAKE_WHITE, chance(1, 100)); // 1/100
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onVaultLootDispensed(BlockDispenseLootEvent event) {
        Player player = event.getPlayer();

        if (player == null) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        Block block = event.getBlock();

        if (block == null) {
            return;
        }

        if (!(block.getBlockData() instanceof Vault)) {
            return;
        }

        // Copper Chest Mimic: 1/100 when a normal or ominous vault successfully dispenses loot.
        tryFindCubit(player, profile, CubitBase.MIMIC_CHEST_COPPER, chance(1, 100)); // 1/100
        tryFindCubit(player, profile, CubitBase.MIMIC_CHEST_COPPER_WEATHERED, chance(1, 500)); // 1/100
    }

    private boolean isBasicCrop(Material material) {
        return material == Material.WHEAT
                || material == Material.CARROTS
                || material == Material.POTATOES
                || material == Material.BEETROOTS;
    }

    private boolean isAncientSheepCrop(Material material) {
        return material == Material.PITCHER_CROP
                || material == Material.TORCHFLOWER_CROP;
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

        if (!isFullBeeNestOrHive(clickedBlock)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (itemInHand == null || itemInHand.getType() != Material.GLASS_BOTTLE) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        // GOOBER_HONEY: 1/1000 from filling a glass bottle with honey.
        tryFindCubit(player, profile, CubitBase.GOOBER_HONEY, chance(1, 1000)); // 1/1,000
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



}