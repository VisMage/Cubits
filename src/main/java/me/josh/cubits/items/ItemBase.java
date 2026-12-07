package me.josh.cubits.items;

import java.util.HashMap;

import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.playerdata.PlayerProfile;

public abstract class ItemBase {

    public static final StatBoostItem BRAMBLE_FRUIT = new StatBoostItem("Bramble Fruit", "BRAMBLE_FRUIT", "POW + 40, STAMINA + 40", 178, "Chopping Logs 1/200, Crate Rewards", 20, statMap(CubitStat.STAMINA, 40, CubitStat.POWER, 40));

    public static final StatBoostItem GOLDEN_BRAMBLE_FRUIT = new StatBoostItem("Golden Bramble Fruit",
            "GOLDEN_BRAMBLE_FRUIT", "POW + 800, STAMINA +600", 206,
            "Chopping Logs 1/1000, Crate Rewards", 500, statMap(CubitStat.STAMINA, 10, CubitStat.POWER, 40));

    public static final StatBoostItem SAPPLEBERRY = new StatBoostItem("Sappleberries", "SAPPLEBERRY",
            "FLY/SWIM + 40", 240, "Harvesting Sweet Berries 1/30, Crate Rewards",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.FLY, 40, CubitStat.SWIM, 40));

    public static final StatBoostItem FISHY_CRACKER = new StatBoostItem("Fishy Cracker", "FISHY_CRACKER",
            "SWIM + 80", 203, "Fishing 1/15",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.SWIM, 60));

    public static final StatBoostItem GOLDEN_FISHY_CRACKER = new StatBoostItem("Golden Fishy Cracker",
            "GOLDEN_FISHY_CRACKER", "SWIM + 1200, STAMINA + 600", 208,
            "Fishing 1/100", 500, statMap(CubitStat.STAMINA, 600, CubitStat.SWIM, 1200));

    public static final StatBoostItem MULCHBERRY = new StatBoostItem("Mulchberry", "MULCHBERRY",
            "POW + 80", 219, "Breaking Dirt Block while Raining 1/250, Crate Rewards",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.POWER, 80));

    public static final StatBoostItem WYNDBERRY = new StatBoostItem("Wyndberry", "WYNDBERRY",
            "FLY + 80", 254, "Break Grass in Meadow Biome 1/75",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.FLY, 80));

    public static final StatBoostItem COBBLE_CRUNCHIES = new StatBoostItem("Cobble Crunchies", "COBBLE_CRUNCHIES",
            "POW + 40, STAMINA +50", 185, "Mining Stone 1/1000",
            20, statMap(CubitStat.STAMINA, 50, CubitStat.POWER, 40));

    public static final StatBoostItem ORE_CRUNCHIES = new StatBoostItem("Ore Crunchies", "ORE_CRUNCHIES",
            "POW + 50, STAMINA +50", 22, "Mining Ore 1/30",
            20, statMap(CubitStat.STAMINA, 50, CubitStat.POWER, 50));

    public static final StatBoostItem GEM_BERRY = new StatBoostItem("Gem Berries", "GEM_BERRY",
            "POW + 120, STAMINA +250", 22, "Mining Diamond or Emerald Ore 1/20",
            20, statMap(CubitStat.STAMINA, 250, CubitStat.POWER, 120));

    public static final StatBoostItem ELDER_BERRY = new StatBoostItem("Elderberries", "ELDER_BERRY",
            "POW + 50, STAMINA +50", 22, "Killing lone Enderman 1/20",
            20, statMap(CubitStat.STAMINA, 50, CubitStat.POWER, 50));


    public static final StatBoostItem SUKISUKI_FRUIT = new StatBoostItem("Sukisuki Fruit", "SUKISUKI_FRUIT",
            "RUN/FLY + 40, STAMINA +60", 248, "Breeding Any Animals 1/50",
            20, statMap(CubitStat.STAMINA, 60, CubitStat.RUN, 40, CubitStat.FLY, 40));

    public static final StatBoostItem PRETZEL = new StatBoostItem("Big Pretzel", "PRETZEL",
            "STAMINA + 200", 175, "Carrot's General Store",
            20, statMap(CubitStat.STAMINA, 200));

    public static final StatBoostItem HEARTY_TURNIP = new StatBoostItem("Hearty Turnip", "HEARTY_TURNIP",
            "RUN/FLY +30, STAMINA +80", 213, "Harvest Beetroots 1/64",
            50, statMap(CubitStat.STAMINA, 80, CubitStat.RUN, 30, CubitStat.FLY, 30));

    public static final StatBoostItem GOLDEN_HEARTY_TURNIP = new StatBoostItem("Golden Hearty Turnip", "GOLDEN_HEARTY_TURNIP",
            "RUN/FLY +400, STAMINA +750", 209, "Harvest Beetroots 1/360",
            500, statMap(CubitStat.STAMINA, 750, CubitStat.RUN, 400, CubitStat.FLY, 400));

    public static final StatBoostItem CURACURACARROT = new StatBoostItem("Curacura Carrot", "CURACURACARROT",
            "RUN + 60", 197, "Harvesting Carrots 1/200",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.RUN, 60));

    public static final StatBoostItem GOLDEN_CURACURACARROT = new StatBoostItem("Golden Curacura Carrot", "GOLDEN_CURACURACARROT",
            "RUN + 1200 + STAMINA + 600", 207, "???",
            500, statMap(CubitStat.STAMINA, 600, CubitStat.RUN, 1200));

    public static final StatBoostItem STRAWBERRY = new StatBoostItem("Strawberry", "STRAWBERRY",
            "SWIM + 60", 247, "Harvest Glow Berries 1/30",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.SWIM, 60));

    public static final StatBoostItem GREEN_APPLE = new StatBoostItem("Green Apple", "GREEN_APPLE",
            "SWIM + 40", 211, "Breaking Oak Leaves without Shears or Silk Touch 1/250",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.SWIM, 40));

    public static final StatBoostItem DUSTBERRY = new StatBoostItem("Dustberry", "DUSTBERRY",
            "POW/SWIM + 60", 202, "Breaking Dead Bush 1/10, Crate Rewards",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.POWER, 60, CubitStat.SWIM, 60));

    public static final StatBoostItem SNOWTATO = new StatBoostItem("Snowtato", "SNOWTATO",
            "POW + 60, STAMINA + 80", 242, "Harvesting Potatoes in Cold Biomes 1/200, Crate Rewards",
            20, statMap(CubitStat.STAMINA, 80, CubitStat.POWER, 60));

    public static final StatBoostItem CINNAMONROLL = new StatBoostItem("Cinnamon Roll", "CINNAMONROLL",
            "FLY + 40, STAMINA + 80", 183, "Carrot's General Store",
            20, statMap(CubitStat.STAMINA, 80, CubitStat.SWIM, 40));

    public static final StatBoostItem DEEPSEA_SUSHI = new StatBoostItem("Deepsea Sushi", "DEEPSEA_SUSHI",
            "SWIM + 800", 199, "Fishing Treasure Chests, Tugboat Jones' Fishing Shop",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.SWIM, 800));

    public static final StatBoostItem CHOCOLATE_MILK = new StatBoostItem("Chocolate Milk", "CHOCOLATE_MILK",
            "POW/SWIM + 40, STAMINA + 50", 182, "Breeding Cows 1/35",
            20, statMap(CubitStat.STAMINA, 50, CubitStat.POWER, 40, CubitStat.SWIM, 40));

    public static final StatBoostItem SUGAR_COOKIE = new StatBoostItem("Sugar Cookie", "SUGAR_COOKIE",
            "SWIM + 40", 188, "???",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.SWIM, 40));

    public static final StatBoostItem CLOVER_COOKIE = new StatBoostItem("Clover Cookie", "CLOVER_COOKIE",
            "SWIM + 40", 190, "???",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.SWIM, 40));

    public static final StatBoostItem CONFETTI_COOKIE = new StatBoostItem("Confetti Cookie", "CONFETTI_COOKIE",
            "SWIM + 40", 191, "???",
            20, statMap(CubitStat.STAMINA, 10, CubitStat.SWIM, 40));

    public static final StatBoostItem DOUBLE_CHERRIES = new StatBoostItem("Double Cherries", "DOUBLE_CHERRIES",
            "RUN/FLY + 40, STAMINA + 50", 200, "Breaking Cherry Leaves 1/250",
            20, statMap(CubitStat.STAMINA, 50, CubitStat.RUN, 40, CubitStat.FLY, 40));

    public static final StatBoostItem DRAGONFRUIT = new StatBoostItem("Dragonfruit", "DRAGONFRUIT",
            "ALL + 1000", 201, "Killing the Ender Dragon 1/3",
            1000, statMap(CubitStat.STAMINA, 1000, CubitStat.POWER, 1000, CubitStat.SWIM, 1000, CubitStat.RUN, 1000, CubitStat.FLY, 1000));

    public static final StatBoostItem MUFFIN = new StatBoostItem("Muffin", "MUFFIN",
            "ALL + 40", 218, "Carrot's General Store",
            30, statMap(CubitStat.STAMINA, 40, CubitStat.POWER, 40, CubitStat.SWIM, 40, CubitStat.RUN, 40, CubitStat.FLY, 40));

    public static final StatBoostItem PURE_HONEY = new StatBoostItem("Pure Honey", "PURE_HONEY",
            "STAMINA + 40", 232, "Collect Honey from a Bee Hive 1/5",
            20, statMap(CubitStat.STAMINA, 40));

    public static final StatBoostItem ROYAL_HONEY = new StatBoostItem("Royal Honey", "ROYAL_HONEY",
            "ALL + 1200", 238, "Collect Honey from a Bee Hive 1/100",
            20, statMap(CubitStat.STAMINA, 1200, CubitStat.POWER, 1200, CubitStat.SWIM, 1200, CubitStat.RUN, 1200, CubitStat.FLY, 1200));

    public static final StatBoostItem WILD_GRAPES = new StatBoostItem("Wild Grapes", "WILD_GRAPES",
            "SWIM + 50", 253, "Harvesting Sweet Berries in Savana-like biome 1/100",
            20, statMap(CubitStat.SWIM, 50));

    public static final StatBoostItem MILK = new StatBoostItem("Milk", "MILK",
            "POW + 50", 216, "???",
            20, statMap(CubitStat.POWER, 50));

    public static final StatBoostItem RICE = new StatBoostItem("Rice", "RICE",
            "STAMINA + 50", 235, "Carrot's General Store",
            20, statMap(CubitStat.STAMINA, 50));

    public static final StatBoostItem NAZOBERRY = new StatBoostItem("Nazoberry", "NAZOBERRY",
            "???", 227, "Obtain any Treat or Ingredient 1/100",
            300, statMap(CubitStat.STAMINA, 10));

    public static final GradeBoostItem MYSTIC_POWER_FRUIT = new GradeBoostItem(
            "Mystic Power Fruit",
            "MYSTIC_POWER_FRUIT",
            "Boost POW grade by 1, POW/STAMINA + 10000",
            222,
            "Oddity Merchant, Crate Rewards",
            10000,
            statMap(CubitStat.POWER, 10000, CubitStat.STAMINA, 10000),
            statMap(CubitStat.POWER, 1)
    );

    public static final GradeBoostItem MYSTIC_SWIM_FRUIT = new GradeBoostItem(
            "Mystic Swim Fruit",
            "MYSTIC_SWIM_FRUIT",
            "Boost SWIM grade by 1, SWIM/STAMINA + 10000",
            225,
            "Oddity Merchant, Crate Rewards",
            10000,
            statMap(CubitStat.SWIM, 10000, CubitStat.STAMINA, 10000),
            statMap(CubitStat.SWIM, 1)
    );

    public static final GradeBoostItem MYSTIC_RUN_FRUIT = new GradeBoostItem(
            "Mystic Run Fruit",
            "MYSTIC_RUN_FRUIT",
            "Boost RUN grade by 1, RUN/STAMINA + 10000",
            223,
            "Oddity Merchant, Crate Rewards",
            10000,
            statMap(CubitStat.RUN, 10000, CubitStat.STAMINA, 10000),
            statMap(CubitStat.RUN, 1)
    );

    public static final GradeBoostItem MYSTIC_FLY_FRUIT = new GradeBoostItem(
            "Mystic Fly Fruit",
            "MYSTIC_FLY_FRUIT",
            "Boost FLY grade by 1, FLY/STAMINA + 10000",
            221,
            "Oddity Merchant, Crate Rewards",
            10000,
            statMap(CubitStat.FLY, 10000, CubitStat.STAMINA, 10000),
            statMap(CubitStat.FLY, 1)
    );

    public static final GradeBoostItem MYSTIC_STAMINA_FRUIT = new GradeBoostItem(
            "Mystic Stamina Fruit",
            "MYSTIC_STAMINA_FRUIT",
            "Boost STAMINA grade by 1, STAMINA + 10000",
            224,
            "Oddity Merchant, Crate Rewards",
            10000,
            statMap(CubitStat.STAMINA, 10000),
            statMap(CubitStat.STAMINA, 1)
    );





    // COSMETIC ITEMS
    public static final CosmeticItem ROCK_PELT = new CosmeticItem("Rock Pelt", "ROCK_PELT",
            "Gives your Pet Rock a fancy new look!", 1001,
            "Oddity Merchant, Crate Rewards", 10000,
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGQyZjc4MWYwM2MzNjViYmM1ZGQxZTcxODZhYjM4ZGM2OTQ2NWU4MzZjOWZlMDY2YTlhODQ0ZjM0YTRkYTkyIn19fQ==");





    // KEYS
    public static final DummyItem KEY_MOSSY = new DummyItem("Mossy Key", "KEY_MOSSY",
            "Opens the mossy chest! Good luck!", 901,
            "Finding treats in Plains-like biomes 1/20", 100);

    public static final DummyItem KEY_DUSTY = new DummyItem("Dusty Key", "KEY_DUSTY",
            "Opens the dusty chest! Good luck!", 902,
            "Findings treats in Desert-like biomes 1/20", 100);

    public static final DummyItem KEY_ICY = new DummyItem("Frosty Key", "KEY_FROSTY",
            "Opens the dusty chest! Good luck!", 903,
            "Findings treats in Tundra-like biomes 1/20", 100);

    public static final DummyItem KEY_PIRATE = new DummyItem("Pirate Key", "KEY_PIRATE",
            "Opens the pirate's booty! Good luck!", 903,
            "Completing Fishing Tasks 1/3", 100);




    // SIGILSTONES
    public static final DummyItem SIGILSTONE_AXIE_CRYSTAL = new DummyItem("Crystal Axie Sigilstone",
            "SIGILSTONE_AXIE_CRYSTAL", "A mysterious runic stone that can summon a Crystal Axie.",
            951, "Curiosity Merchant", 0);

    public static final DummyItem SIGILSTONE_BLAZE_CRYSTAL = new DummyItem("Crystal Blaze Sigilstone",
            "SIGILSTONE_BLAZE_CRYSTAL", "A mysterious runic stone that can summon a Crystal Blaze.",
            951, "Curiosity Merchant", 0);









    // DUMMY ITEMS
    public static final DummyItem WHEAT = new DummyItem("Pale Wheat", "WHEAT",
            "A high-quality ingredient used in cooking.", 121,
            "Harvesting Wheat 1/200, Crate Rewards", 10);

    public static final DummyItem SUNKISSED_WHEAT = new DummyItem("Sunkissed Wheat", "SUNKISSED_WHEAT",
            "A high-quality ingredient used in cooking.", 109,
            "Harvesting Wheat in Desert biomes 1/350, Crate Rewards", 10);

    public static final DummyItem DUMMY = new DummyItem("Dummy", "DUMMY",
            "A developer item, report if you see this!", 999, "???", 10);

    public static final DummyItem BANANA = new DummyItem("Banana", "BANANA",
            "A high-quality ingredient used in cooking.", 259,
            "Breaking Jungle Leaves without Shears or Silk Touch 1/250", 10);

    public static final DummyItem BEETROOT = new DummyItem("Beetroot", "BEETROOT",
            "A high-quality ingredient used in cooking.", 262, "???", 10);

    public static final DummyItem BLUEBERRY = new DummyItem("Blueberry", "BLUEBERRY",
            "A high-quality ingredient used in cooking.", 265,
            "Harvesting Sweet Berries in Tundra-like biome 1/100", 10);

    public static final DummyItem CAVE_CARROT = new DummyItem("Cave Carrot", "CAVE_CARROT",
            "A high-quality ingredient used in cooking.", 271, "Crate Rewards", 10);

    public static final DummyItem COCOA_BEANS = new DummyItem("Cocoa", "COCOA_BEANS",
            "A high-quality ingredient used in cooking.", 275, "Crate Rewards", 10);

    public static final DummyItem COLIFLOWER = new DummyItem("Coliflower", "COLIFLOWER",
            "A high-quality ingredient used in cooking.", 276, "???", 10);

    public static final DummyItem COLIFLOWER_PURPLE = new DummyItem("Purple Coliflower", "COLIFLOWER_PURPLE",
            "A high-quality ingredient used in cooking.", 341, "???", 10);

    public static final DummyItem COLIFLOWER_YELLOW = new DummyItem("Yellow Coliflower", "COLIFLOWER_YELLOW",
            "A high-quality ingredient used in cooking.", 126, "???", 10);

    public static final DummyItem CORN = new DummyItem("Corn", "CORN",
            "A high-quality ingredient used in cooking.", 280, "???", 10);

    public static final DummyItem GARLIC = new DummyItem("Garlic", "GARLIC",
            "A high-quality ingredient used in cooking.", 300,
            "Crate Rewards", 10);

    public static final DummyItem PLUMPKIN = new DummyItem("Plumpkin", "PLUMPKIN",
            "A high-quality ingredient used in cooking.", 339, "Carving Pumpkin 1/30", 10);

    public static final DummyItem PLUMPKIN_PALE = new DummyItem("Pale Plumpkin", "PLUMPKIN_PALE",
            "A high-quality ingredient used in cooking.", 334, "???", 10);

    public static final DummyItem PLUMPKIN_GOLDEN = new DummyItem("Golden Plumpkin", "PLUMPKIN_GOLDEN",
            "A high-quality ingredient used in cooking.", 305,
            "???", 500);

    public static final DummyItem HONEYDEW = new DummyItem("Honeydew", "HONEYDEW",
            "A high-quality ingredient used in cooking.", 308,
            "Harvesting Melons 1/30, Crate Rewards", 10);

    public static final DummyItem LEMON = new DummyItem("Lemon", "LEMON",
            "A high-quality ingredient used in cooking.", 318,
            "Breaking leaves in Desert-like biome 1/100, Crate Rewards", 10);

    public static final DummyItem GLACIER_LETTUCE = new DummyItem("Glacier Lettuce", "GLACIER_LETTUCE",
            "A high-quality ingredient used in cooking.", 303,
            "Farming Wheat/Carrots/Potatoes/Beetroot in a Tundra-like biome 1/200", 10);

    public static final DummyItem LIME = new DummyItem("Lime", "LIME",
            "A high-quality ingredient used in cooking.", 319,
            "Breaking leaves in Desert-like biome 1/100, Crate Rewards", 10);

    public static final DummyItem DESERT_ONION = new DummyItem("Desert Onion",
            "DESERT_ONION", "A high-quality ingredient used in cooking.", 285,
            "Farming Beetroot in Desert-like biome 1/150, Crate Rewards", 10);

    public static final DummyItem ORANGE = new DummyItem("Orange", "ORANGE",
            "A high-quality ingredient used in cooking.", 331,
            "Breaking Birch Leaves without Shears or Silk Touch 1/250", 10);

    public static final DummyItem WILD_PEPPER = new DummyItem("Wild Pepper", "WILD_PEPPER",
            "A high-quality ingredient used in cooking.", 123,
            "Farming beetroot in a Savana-like biome 1/150, Crate Rewards", 10);

    public static final DummyItem PINEAPPLE = new DummyItem("Pineapple", "PINEAPPLE",
            "A high-quality ingredient used in cooking.", 337,
            "???", 10);

    public static final DummyItem SQUASH = new DummyItem("Squash", "SQUASH",
            "A high-quality ingredient used in cooking.", 102,
            "???", 10);

    public static final DummyItem SUGARCANE = new DummyItem("Sugarcane", "SUGARCANE",
            "A high-quality ingredient used in cooking.", 108,
            "???", 10);

    public static final DummyItem TAMAGO = new DummyItem("Tamago", "TAMAGO",
            "A high-quality ingredient used in cooking.", 999,
            "Breeding Chickens 1/30", 10);

    public static final DummyItem TOMATO = new DummyItem("Tomato", "TOMATO",
            "A high-quality ingredient used in cooking.", 116,
            "Harvesting Carrots 1/100, Crate Rewards", 10);

    public static final DummyItem WATER = new DummyItem("Pure Water", "WATER",
            "A high-quality ingredient used in cooking.", 120,
            "Fishing 1/10", 10);

    public static final DummyItem CACTUS_BUD = new DummyItem("Cactus Bud", "CACTUS_BUD",
            "A high-quality ingredient used in cooking.", 269,
            "Crate Rewards", 10);

    public static final DummyItem ROCK_SHROOM = new DummyItem("Rock Shroom", "ROCK_SHROOM",
            "A high-quality ingredient used in cooking.", 345,
            "???", 10);

    public static final DummyItem IRONSHROOM = new DummyItem("Ironshroom", "IRONSHROOM",
            "A high-quality ingredient used in cooking.", 312,
            "???", 10);

    public static final DummyItem LEEK = new DummyItem("Leek", "LEEK",
            "A high-quality ingredient used in cooking.", 316,
            "???", 10);

    public static final DummyItem GINGER = new DummyItem("Ginger", "GINGER",
            "A high-quality ingredient used in cooking.", 302,
            "Farming carrots in desert-like biome 1/150, Crate Rewards", 10);

    public static final DummyItem SUGARPOP_BUD = new DummyItem("Sugarpop Bud", "SUGARPOP_BUD",
            "A high-quality ingredient used in cooking.", 111,
            "Crate Rewards", 10);

    public static final DummyItem HONEYCOMB = new DummyItem("Honeycomb", "HONEYCOMB",
            "A high-quality ingredient used in cooking.", 111,
            "Harvesting Honeycomb 1/20", 10);

    public static final DummyItem TRUFFLE = new DummyItem("Truffle", "TRUFFLE",
            "A high-quality ingredient used in cooking.", 118,
            "Breeding Pigs 1/30", 10);

    public static final DummyItem WILD_BEANS = new DummyItem("Wild Beans", "WILD_BEANS",
            "Me and the boys at 3am looking for BEANS!", 118,
            "Harvesting Beetroot 1/150", 10);

    public static final DummyItem SEAWEED = new DummyItem("Seaweed", "SEAWEED",
            "A high-quality ingredient used in cooking.", 354,
            "Fishing Treasure Chests, Tugboat Jones' Fishing Shop", 10);









    // ALCHEMY INGREDIENTS
    public static final DummyItem ARIA_POWDER = new DummyItem("Aria Powder", "ARIA_POWDER", "A high-quality ingredient used in alchemy.", 999, "Harvesting Wheat 1/200", 10);

    public static final DummyItem ARIA_FLOWER = new DummyItem("Aria Flower", "ARIA_FLOWER", "A high-quality ingredient used in alchemy.", 255, "Crate Rewards", 10);

    public static final DummyItem MAHNA_PETALS = new DummyItem("Mahna Petals", "MAHNA_PETALS", "A high-quality ingredient used in alchemy.", 321, "Crate Rewards", 10);

    public static final DummyItem ROVITA = new DummyItem("Rovita", "ROVITA", "A high-quality ingredient used in alchemy.", 348, "Crate Rewards", 10);

    public static final DummyItem BELLETHORN = new DummyItem("Bellethorn", "BELLETHORN", "A high-quality ingredient used in alchemy.", 263, "Crate Rewards", 10);







    // FISH
    public static final DummyItem FISH_CARP = new DummyItem("Carp", "FISH_CARP",
            "Sought after by fishermen.", 587,
            "Fishing in various Biomes", 10);

    public static final DummyItem FISH_CHUB = new DummyItem("Chub", "FISH_CHUB",
            "Sought after by fishermen.", 560,
            "Jungle Fishing", 10);

    public static final DummyItem FISH_CHUB_TITANIC = new DummyItem("Titanic Chub", "FISH_CHUB_TITANIC",
            "Sought after by fishermen.", 560,
            "Jungle Fishing with Titanium Lure", 100);

    public static final DummyItem FISH_SUNFISH = new DummyItem("Sunfish", "FISH_SUNFISH",
            "Sought after by fishermen.", 544,
            "Jungle Fishing during Day", 15);

    public static final DummyItem FISH_MOONFISH = new DummyItem("Moonfish", "FISH_MOONFISH",
            "Sought after by fishermen.", 543,
            "Jungle Fishing during Night", 15);

    public static final DummyItem FISH_SHROOMA_RED = new DummyItem("Red Shrooma", "FISH_SHROOMA_RED",
            "Sought after by fishermen.", 557,
            "Roofed Forest and Mushroom Biome Fishing", 12);

    public static final DummyItem FISH_SHROOMA_BROWN = new DummyItem("Brown Shrooma", "FISH_SHROOMA_BROWN",
            "Sought after by fishermen.", 558,
            "Roofed Forest and Mushroom Biome Fishing", 12);

    public static final DummyItem FISH_BATFISH = new DummyItem("Batfish", "FISH_CHUB",
            "Sought after by fishermen.", 648,
            "Plains or Forest-like biome fishing at night, requires Cubit with 10,000+ FLY", 10);

    public static final DummyItem FISH_CATFISH = new DummyItem("Catfish", "FISH_CATFISH",
            "Sought after by fishermen.", 544,
            "River Biome Fishing", 10);

    public static final DummyItem FISH_BEASTFIN = new DummyItem("Beastfin", "FISH_BEASTFIN",
            "Sought after by fishermen.", 538,
            "Stony Shore biome fishing, requires Cubit with 10,000+ POW", 10);

    public static final DummyItem FISH_TETRAMINO = new DummyItem("Tetramino", "FISH_TETRAMINO",
            "Sought after by fishermen.", 565,
            "Swamp or Mangrove Fishing", 10);

    public static final DummyItem FISH_SNAD = new DummyItem("Snad", "FISH_SNAD",
            "Sought after by fishermen.", 611,
            "Desert Fishing", 10);

    public static final DummyItem FISH_SANDSNAPPER = new DummyItem("Snadsnapper", "FISH_SANDSNAPPER",
            "Sought after by fishermen.", 631,
            "Desert Underground Fishing", 10);

    public static final DummyItem FISH_CROWNFISH = new DummyItem("Crownfish", "FISH_CROWNFISH",
            "Sought after by fishermen.", 544,
            "Jungle Fishing, requires Tropical Bait", 10);

    public static final DummyItem FISH_BLOBFISH = new DummyItem("Blobfish", "FISH_BLOBFISH",
            "Sought after by fishermen.", 363,
            "Cold Ocean fishing, requires Cubit with 20,000+ SWIM, and Deepsea Bait", 10);

    public static final DummyItem FISH_FLYING_MAKKO = new DummyItem("Flying Makko", "FISH_FLYING_MAKKO",
            "Sought after by fishermen.", 556,
            "Warm Ocean fishing, requires Cubit with 15,000+ SWIM/FLY", 10);

    public static final DummyItem FISH_ABYSS_SNAPPER = new DummyItem("Abyss Snapper", "FISH_ABYSS_SNAPPER",
            "Sought after by fishermen.", 662,
            "Deep Dark fishing, requires Deepsea Bait", 10);

    public static final DummyItem FISH_VOID_SQUID = new DummyItem("Viod Squid", "FISH_VOID_SQUID",
            "Sought after by fishermen.", 674,
            "Cold Ocean fishing, requires Deepsea Bait", 10);

    public static final DummyItem FISH_PHOENIX_FISH = new DummyItem("Phoenix Fish", "FISH_PHOENIX_FISH",
            "Sought after by fishermen.", 597,
            "Desert fishing during the day, requires Cubit with 1,000,000+ SWIM", 1000);

    public static final DummyItem FISH_COMMON_BLUBHORSE = new DummyItem("Common Blubhorse", "FISH_COMMON_BLUBHORSE",
            "Sought after by fishermen.", 668,
            "Warm Ocean fishing during the day, requires clear weather", 10);

    public static final DummyItem FISH_PETITE_BLUBHORSE = new DummyItem("Petite Blubhorse", "FISH_PETITE_BLUBHORSE",
            "Sought after by fishermen.", 669,
            "Warm Ocean fishing during the day, requires clear weather and Tropical Bait", 10);

    public static final DummyItem FISH_TIDAL_SHELLFISH = new DummyItem("Tidal Shellfish", "FISH_TIDAL_SHELLFISH",
            "Sought after by fishermen.", 663,
            "Warm Ocean fishing, requires Tropical Bait", 10);












    public static final DummyItem BAIT_DEEPSEA = new DummyItem("Deepsea Bait", "BAIT_DEEPSEA",
            "Fishing bait used to lure deepsea creatures.", 501,
            "Fishing Treasures, Tugboat Jones' Fishing Shop", 10);

    public static final DummyItem BAIT_TROPICAL = new DummyItem("Tropical Bait", "BAIT_TROPICAL",
            "Fishing bait used to lure tropical creatures.", 502,
            "Fishing Treasures, Tugboat Jones' Fishing Shop", 10);






    // COOKBOOKS
    public static final DummyItem ALCHEMY_BOOK1 = new DummyItem("Alchemy Book", "ALCHEMY_BOOK1", "Unlocks additional Potion recipes!", 724, "Purchased from the Curiosity Merchant", 1000);

    public static final DummyItem SCROLL_CHEF_POTION = new DummyItem("Chef Potion Scroll", "SCROLL_CHEF_POTION", "Chance to cook two items at once.", 739, "Purchased from the Curiosity Merchant", 1000);

    public static final DummyItem SCROLL_CRUSADER_POTION = new DummyItem("Crusader Potion Scroll", "SCROLL_CRUSADER_POTION", "Chance for slayer kills to count twice.", 739, "Purchased from the Curiosity Merchant", 1000);

    public static final DummyItem SCROLL_MIDUS_POTION = new DummyItem("Midus Potion Scroll", "SCROLL_MIDUS_POTION", "Chance to find coins along with any treats found.", 739, "Purchased from the Curiosity Merchant", 1000);







    // ENCHANTS
    public static final DummyItem SPELLBOOK_LUCKY1 = new DummyItem("Lucky I", "SPELLBOOK_LUCKY1",
            "Increases the odds of finding Cubits.", 777,
            "Purchased from the Curiosity Merchant", 5000);
    public static final DummyItem SPELLBOOK_LUCKY2 = new DummyItem("Lucky II", "SPELLBOOK_LUCKY2",
            "Increases the odds of finding Cubits.", 777,
            "Purchased from the Curiosity Merchant", 5000);
    public static final DummyItem SPELLBOOK_LUCKY3 = new DummyItem("Lucky II", "SPELLBOOK_LUCKY3",
            "Increases the odds of finding Cubits.", 777,
            "Purchased from the Curiosity Merchant", 5000);
    public static final DummyItem SPELLBOOK_LUCKY4 = new DummyItem("Lucky VI", "SPELLBOOK_LUCKY4",
            "Increases the odds of finding Cubits.", 777,
            "Purchased from the Curiosity Merchant", 5000);
    public static final DummyItem SPELLBOOK_LUCKY5 = new DummyItem("Lucky V", "SPELLBOOK_LUCKY5",
            "Increases the odds of finding Cubits.", 777,
            "Purchased from the Curiosity Merchant", 5000);

    public static final DummyItem SPELLBOOK_COINS1 = new DummyItem("Coins I", "SPELLBOOK_COINS1",
            "Increases the amount of coins gained from various activities.", 814,
            "Purchased from the Curiosity Merchant", 5000);

    public static final DummyItem SPELLBOOK_TREASURE_HUNTER1 = new DummyItem("Treasure Hunter I", "SPELLBOOK_TREASURE_HUNTER1",
            "Increases the amount of coins gained from various activities.", 822,
            "Purchased from the Curiosity Merchant", 5000);

    public static final DummyItem SPELLBOOK_LUMBERJACK1 = new DummyItem("Lumberjack I", "SPELLBOOK_LUMBERJACK1",
            "Increases the amount of coins gained from various activities.", 782,
            "Purchased from the Curiosity Merchant", 5000);

    public static final DummyItem SPELLBOOK_POWER_MINER1 = new DummyItem("Power Miner I", "SPELLBOOK_POWER_MINER1",
            "Increases the amount of coins gained from various activities.", 810,
            "Purchased from the Curiosity Merchant", 5000);




    public static final DummyItem SPELLBOOK_SHINY_HUNTER = new DummyItem("Shiny Hunter", "SPELLBOOK_SHINY_HUNTER",
            "Chance for your Cubit to gain a burst of stat EXP when completing a parkour course.", 896,
            "Purchased from the Curiosity Merchant", 5000);

    public static final DummyItem SPELLBOOK_HUGE_HUNTER = new DummyItem("Huge Hunter", "SPELLBOOK_HUGE_HUNTER",
            "Chance for your Cubit to gain a burst of stat EXP when completing a parkour course.", 930,
            "Purchased from the Curiosity Merchant", 5000);


    public static final DummyItem SPELLBOOK_GRACEFUL = new DummyItem("Graceful", "SPELLBOOK_GRACEFUL",
            "Chance for your Cubit to gain a burst of stat EXP when completing a parkour course.", 818,
            "Purchased from the Curiosity Merchant", 5000);

    public static final DummyItem SPELLBOOK_PLUNDER1 = new DummyItem("Plunder", "SPELLBOOK_PLUNDER1",
            "Increases the odds of finding treasure chests while fishing.", 863,
            "Purchased from the Curiosity Merchant", 5000);












    // POTTARI SHARDS
    public static final DummyItem SHARD_DUSTY = new DummyItem("Dusty Pottari Shard", "SHARD_DUSTY",
            "A high-quality ingredient used in alchemy.", 263,
            "Archeology in Desert biome 1/30", 10);
    public static final DummyItem SHARD_VERDANT = new DummyItem("Verdant Pottari Shard", "SHARD_VERDANT",
            "A high-quality ingredient used in alchemy.", 263,
            "Archeology in Desert biome 1/30", 10);
    public static final DummyItem SHARD_TIDE = new DummyItem("Tide Pottari Shard", "SHARD_TIDE",
            "A high-quality ingredient used in alchemy 1/30", 263,
            "Archeology in Desert biome.", 10);
    public static final DummyItem MAGIC_CLAY = new DummyItem("Magic Clay", "MAGIC_CLAY",
            "Magically infused clay used to bring Pottari to life!", 354,
            "???", 1000);










    // HELD ITEMS
    public static final ItemBase NONE = new HeldItem("None", "NONE", "---", 999,
            "???", 0, statMap());

    public static final HeldItem WHITE_PARTY_HAT = new HeldItem("White Party Hat", "WHITE_PARTY_HAT",
            "Boosts charisma!", 999, "Loot boxes from Cubit launch!",
            20000, statMap(CubitStat.STAMINA, 50));

    public static final HeldItem SLAYER_BANDANA = new HeldItem("Slayer Bandana", "SLAYER_BANDANA",
            "---", 999, "Slayer Shop",
            20, statMap(CubitStat.STAMINA, 50));

    public static final HeldItem SPIKED_BARB = new HeldItem("Spiked Barb", "SPIKED_BARB",
            "Protects against the first enemy ability in races.", 999,
            "Slayer Shop", 20, statMap(CubitStat.STAMINA, 50));





    // POTIONS
    public static final PotionItem LUCKY_POTION = new PotionItem(
            "Lucky Potion",
            "LUCKY_POTION",
            "Increases odds of finding Cubits.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            WATER,
            PURE_HONEY,
            GINGER,
            BELLETHORN,
            DUMMY,
            5,
            5,
            3,
            1,
            0
    );

    public static final PotionItem BOUNTIFUL_POTION = new PotionItem(
            "Bountiful Potion",
            "BOUNTIFUL_POTION",
            "Chance for double item drops.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            WATER,
            PURE_HONEY,
            ARIA_POWDER,
            ROVITA,
            DUMMY,
            5,
            5,
            5,
            1,
            0
    );

    public static final PotionItem MIDUS_POTION = new PotionItem(
            "Midus Potion",
            "MIDUS_POTION",
            "Chance to find coins along with any treats found.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            WATER,
            GOLDEN_CURACURACARROT,
            MAHNA_PETALS,
            BELLETHORN,
            DUMMY,
            5,
            1,
            2,
            0,
            0
    );

    public static final PotionItem CHEF_POTION = new PotionItem(
            "Chef Potion",
            "CHEF_POTION",
            "Chance to cook two items at once.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            WATER,
            PURE_HONEY,
            SUNKISSED_WHEAT,
            ARIA_POWDER,
            DUMMY,
            5,
            5,
            1,
            3,
            0
    );

    public static final PotionItem EXPERIENCE_POTION = new PotionItem(
            "Experience Potion",
            "EXPERIENCE_POTION",
            "Chance to gain extra exp from treats.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            PURE_HONEY,
            WHEAT,
            ARIA_POWDER,
            DUMMY,
            DUMMY,
            5,
            8,
            1,
            0,
            0
    );

    public static final PotionItem TREASURE_POTION = new PotionItem(
            "Treasure Potion",
            "TREASURE_POTION",
            "Chance to find coins, gems, and tokens passively.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            PURE_HONEY,
            WHEAT,
            ARIA_POWDER,
            DUMMY,
            DUMMY,
            5,
            8,
            1,
            0,
            0
    );

    public static final PotionItem SHINY_POTION = new PotionItem(
            "Shiny Potion",
            "SHINY_POTION",
            "Increased chance to find shiny Cubits.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            WATER,
            GINGER,
            MAHNA_PETALS,
            BELLETHORN,
            DUMMY,
            5,
            3,
            3,
            1,
            0
    );

    public static final PotionItem SLAYER_POTION = new PotionItem(
            "Slayer Potion",
            "SLAYER_POTION",
            "Encounter harder slayer monsters, with greater rewards.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            PURE_HONEY,
            WHEAT,
            ARIA_POWDER,
            DUMMY,
            DUMMY,
            5,
            8,
            1,
            0,
            0
    );

    public static final PotionItem CRUSADER_POTION = new PotionItem(
            "Crusader Potion",
            "CRUSADER_POTION",
            "Chance for slayer kills to count twice.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            WATER,
            WHEAT,
            ARIA_POWDER,
            DUMMY,
            DUMMY,
            5,
            8,
            1,
            0,
            0
    );

    public static final PotionItem PROSPECTOR_POTION = new PotionItem(
            "Prospector Potion",
            "PROSPECTOR_POTION",
            "Chance for active Cubit to gain random stat exp when breaking ores.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            WATER,
            GEM_BERRY,
            ARIA_POWDER,
            DUMMY,
            DUMMY,
            5,
            3,
            3,
            0,
            0
    );

    public static final PotionItem CHAOS_POTION = new PotionItem(
            "Chaos Potion",
            "CHAOS_POTION",
            "Randomly redistribute the equipped Cubit\\'s stats.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            PURE_HONEY,
            WHEAT,
            ARIA_POWDER,
            DUMMY,
            DUMMY,
            5,
            8,
            1,
            0,
            0
    );

    public static final PotionItem ANGLER_POTION = new PotionItem(
            "Angler Potion",
            "ANGLER_POTION",
            "Chance to obtain extra loot from fishing.",
            999,
            30,
            "Alchemy",
            100,
            "Pure Honey x5, Wheat 8, Aria Powder x1",
            WATER,
            FISH_CARP,
            SEAWEED,
            ARIA_POWDER,
            DUMMY,
            5,
            5,
            5,
            3,
            0
    );


    //COOKING ITEMS
    public static final CookingItem HONEYBUN = new CookingItem(
            "Honeybun",
            "HONEYBUN",
            "FLY +500, STAMINA +1200",
            145,
            "Cooking",
            100,
            "Pure Honey x5, Wheat 5, Honeycomb x5",
            PURE_HONEY,
            WHEAT,
            HONEYCOMB,
            DUMMY,
            DUMMY,
            5,
            5,
            5,
            0,
            0,
            statMap(CubitStat.STAMINA, 1200, CubitStat.FLY, 500)
    );

    public static final CookingItem SAPPLEBERRY_PIE = new CookingItem(
            "Sappleberry Pie",
            "SAPPLEBERRY_PIE",
            "FLY/SWIM + 600, STAMINA +600",
            158,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            SAPPLEBERRY,
            WHEAT,
            STRAWBERRY,
            DUMMY,
            DUMMY,
            10,
            10,
            3,
            0,
            0,
            statMap(CubitStat.STAMINA, 600, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem BREAD = new CookingItem(
            "Bread",
            "BREAD",
            "STAMINA +800",
            127,
            "Cooking",
            100,
            "Wheat x10",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            10,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 800)
    );

    public static final CookingItem COBBLEROLL = new CookingItem(
            "Cobbleroll",
            "COBBLEROLL",
            "STAMINA +1000, POW +1000",
            132,
            "Cooking",
            100,
            "Cobble Crunchies x10, Wheat x10, Cocoa x3",
            COBBLE_CRUNCHIES,
            WHEAT,
            COCOA_BEANS,
            DUMMY,
            DUMMY,
            5,
            5,
            5,
            0,
            0,
            statMap(CubitStat.STAMINA, 1000, CubitStat.POWER, 1000)
    );

    public static final CookingItem FRUIT_SALAD = new CookingItem(
            "Fruit Salad",
            "FRUIT_SALAD",
            "ALL +800",
            141,
            "Cooking",
            100,
            "Wheat x1",
            STRAWBERRY,
            BLUEBERRY,
            PINEAPPLE,
            ORANGE,
            SAPPLEBERRY,
            5,
            5,
            5,
            5,
            5,
            statMap(CubitStat.STAMINA, 800, CubitStat.FLY, 800, CubitStat.SWIM, 800, CubitStat.RUN, 800, CubitStat.POWER, 800)
    );

    public static final CookingItem SPICY_CURRY = new CookingItem(
            "Spicy Curry",
            "SPICY_CURRY",
            "POW + 2500, STAMINA +400",
            159,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            RICE,
            WILD_PEPPER,
            WATER,
            LEEK,
            DUMMY,
            10,
            8,
            5,
            1,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.POWER, 2500)
    );

    public static final CookingItem BURGER = new CookingItem(
            "Burger",
            "BURGER",
            "POW/SWIM/RUN/FLY + 800, STAMINA +1000",
            128,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            TRUFFLE,
            TOMATO,
            GLACIER_LETTUCE,
            DESERT_ONION,
            5,
            5,
            3,
            5,
            5,
            statMap(CubitStat.STAMINA, 1000, CubitStat.FLY, 800, CubitStat.SWIM, 800, CubitStat.POWER, 800, CubitStat.RUN, 800)
    );

    public static final CookingItem BURRITO = new CookingItem(
            "Burrito",
            "BURRITO",
            "POW/RUN + 800, STAMINA +1000",
            129,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            RICE,
            WILD_BEANS,
            DESERT_ONION,
            DUMMY,
            5,
            5,
            5,
            5,
            0,
            statMap(CubitStat.STAMINA, 1000, CubitStat.POWER, 800, CubitStat.RUN, 800)
    );

    public static final CookingItem CROISSANT = new CookingItem(
            "Croissant",
            "CROISSANT",
            "POW/RUN + 800, STAMINA +400",
            135,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            SUNKISSED_WHEAT,
            GARLIC,
            DUMMY,
            DUMMY,
            DUMMY,
            5,
            5,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.POWER, 800, CubitStat.RUN, 800)
    );

    public static final CookingItem DANGO = new CookingItem(
            "Dango",
            "DANGO",
            "FLY/SWIM + 800, STAMINA +400",
            136,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            PURE_HONEY,
            SUGARPOP_BUD,
            DUMMY,
            DUMMY,
            5,
            5,
            2,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 800, CubitStat.SWIM, 800)
    );

    public static final CookingItem DRAGON_FRUIT_PIE = new CookingItem(
            "Dragon Fruit Pie",
            "DRAGON_FRUIT_PIE",
            "ALL +15000",
            137,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            DRAGONFRUIT,
            ELDER_BERRY,
            SUKISUKI_FRUIT,
            WYNDBERRY,
            NAZOBERRY,
            5,
            20,
            10,
            10,
            1,
            statMap(CubitStat.STAMINA, 15000, CubitStat.FLY, 15000, CubitStat.SWIM, 15000, CubitStat.RUN, 15000, CubitStat.POWER, 15000)
    );

    public static final CookingItem EGG_TOAST = new CookingItem(
            "Egg Toast",
            "EGG_TOAST",
            "POW + 1000, STAMINA +1200",
            139,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            TAMAGO,
            DUMMY,
            DUMMY,
            DUMMY,
            10,
            5,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 1200, CubitStat.POWER, 1000)
    );

    public static final CookingItem FRUIT_SANDWICH = new CookingItem(
            "Fruit Sandwich",
            "FRUIT_SANDWICH",
            "ALL +1500",
            142,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            SUKISUKI_FRUIT,
            PINEAPPLE,
            ORANGE,
            BANANA,
            5,
            5,
            5,
            5,
            5,
            statMap(CubitStat.STAMINA, 1500, CubitStat.FLY, 1500, CubitStat.SWIM, 1500, CubitStat.RUN, 1500, CubitStat.POWER, 1500)
    );

    public static final CookingItem GRAPE_DOUGHNUT = new CookingItem(
            "Grape Doughnut",
            "GRAPE_DOUGHNUT",
            "FLY +1200, STAMINA +600",
            143,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            WILD_GRAPES,
            PURE_HONEY,
            SUGARPOP_BUD,
            DUMMY,
            5,
            10,
            3,
            1,
            0,
            statMap(CubitStat.STAMINA, 600, CubitStat.FLY, 1200)
    );

    public static final CookingItem GRILLED_CHEESE = new CookingItem(
            "Grilled Cheese",
            "GRILLED_CHEESE",
            "FLY/SWIM + 600, STAMINA +400",
            144,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem ICE_CREAM = new CookingItem(
            "Ice Cream",
            "ICE_CREAM",
            "FLY/SWIM + 600, STAMINA +400",
            147,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WATER,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem ICE_CREAM_SANDWICH = new CookingItem(
            "Ice Cream Sandwich",
            "ICE_CREAM_SANDWICH",
            "FLY/SWIM + 600, STAMINA +400",
            146,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem RAMEN = new CookingItem(
            "Ramen",
            "RAMEN",
            "FLY/RUN + 1000, STAMINA +1500",
            155,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            SUNKISSED_WHEAT,
            DESERT_ONION,
            SEAWEED,
            TAMAGO,
            DUMMY,
            2,
            5,
            5,
            5,
            0,
            statMap(CubitStat.STAMINA, 1500, CubitStat.FLY, 1000, CubitStat.RUN, 1000)
    );

    public static final CookingItem SALMON_SUSHI = new CookingItem(
            "Savory Sushi",
            "SALMON_SUSHI",
            "SWIM + 1800, STAMINA +200",
            157,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            FISH_CARP,
            SEAWEED,
            DUMMY,
            DUMMY,
            DUMMY,
            10,
            10,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 200, CubitStat.SWIM, 1800)
    );

    public static final CookingItem STRAWBERRY_DOUGHNUT = new CookingItem(
            "Strawberry Doughnut",
            "STRAWBERRY_DOUGHNUT",
            "RUN + 1200, STAMINA +400",
            161,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            STRAWBERRY,
            PURE_HONEY,
            SUGARPOP_BUD,
            DUMMY,
            5,
            10,
            3,
            1,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.RUN, 1200)
    );

    public static final CookingItem STRAWBERRY_CAKE = new CookingItem(
            "Strawberry Cake",
            "STRAWBERRY_CAKE",
            "FLY/SWIM + 1600, STAMINA +1200",
            162,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            STRAWBERRY,
            SAPPLEBERRY,
            WYNDBERRY,
            SUGARPOP_BUD,
            10,
            8,
            8,
            8,
            2,
            statMap(CubitStat.STAMINA, 1200, CubitStat.FLY, 1600, CubitStat.SWIM, 1600)
    );

    public static final CookingItem SUSHI_ROLL = new CookingItem(
            "Sushi Roll",
            "SUSHI_ROLL",
            "POW/SWIM + 2000, STAMINA +1000",
            163,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            FISH_CARP,
            FISH_SUNFISH,
            FISH_MOONFISH,
            SEAWEED,
            DUMMY,
            5,
            5,
            5,
            10,
            0,
            statMap(CubitStat.STAMINA, 1000, CubitStat.FLY, 2000, CubitStat.SWIM, 2000)
    );

    public static final CookingItem TACO = new CookingItem(
            "Taco",
            "TACO",
            "FLY/SWIM + 600, STAMINA +400",
            165,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem TAMAGO_SANDO = new CookingItem(
            "Tamago Sando",
            "TAMAGO_SANDO",
            "FLY/SWIM + 600, STAMINA +400",
            166,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            TAMAGO,
            MULCHBERRY,
            DUSTBERRY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem TAMAGO_NIGIRI = new CookingItem(
            "Tamago Nigiri",
            "TAMAGO_NIGIRI",
            "FLY/SWIM + 600, STAMINA +400",
            167,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem TANOOKI_COOKIE = new CookingItem(
            "Tanooki Cookie",
            "TANOOKI_COOKIE",
            "FLY/SWIM + 600, STAMINA +400",
            168,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem TUNA_SUSHI = new CookingItem(
            "Tuna Sushi",
            "TUNA_SUSHI",
            "POW/SWIM + 600, STAMINA +800",
            169,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            RICE,
            SEAWEED,
            FISH_CHUB,
            DUMMY,
            DUMMY,
            5,
            5,
            5,
            0,
            0,
            statMap(CubitStat.STAMINA, 800, CubitStat.POWER, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem WAFFLE = new CookingItem(
            "Waffle",
            "WAFFLE",
            "FLY/SWIM + 600, STAMINA +400",
            172,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem WAFFLE_PLATTER = new CookingItem(
            "Waffle Platter",
            "WAFFLE_PLATTER",
            "FLY/SWIM + 600, STAMINA +400",
            171,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem DUMPLING = new CookingItem(
            "Dumpling",
            "DUMPLING",
            "FLY/SWIM + 600, STAMINA +400",
            138,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem LEMONADE = new CookingItem(
            "Lemonade",
            "LEMONADE",
            "FLY/SWIM + 1800, STAMINA +100",
            150,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            LEMON,
            LIME,
            WATER,
            DUMMY,
            DUMMY,
            5,
            5,
            10,
            0,
            0,
            statMap(CubitStat.STAMINA, 100, CubitStat.FLY, 1800, CubitStat.SWIM, 1800)
    );

    public static final CookingItem MACAROON = new CookingItem(
            "Macaroon",
            "MACAROON",
            "FLY/SWIM + 600, STAMINA +400",
            151,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem MINT_COOKIE = new CookingItem(
            "Mint Cookie",
            "MINT_COOKIE",
            "FLY/SWIM + 600, STAMINA +400",
            152,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem VANILLA_COOKIE = new CookingItem(
            "Vanilla Cookie",
            "VANILLA_COOKIE",
            "FLY/SWIM + 600, STAMINA +400",
            170,
            "Cooking",
            100,
            "Sappleberries x10, Wheat x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem FORBIDDEN_TREAT = new CookingItem(
            "Forbidden Treat",
            "FORBIDDEN_TREAT",
            "POW/SWIM/RUN/FLY +15000, STAMINA +25000",
            140,
            "Cooking",
            100,
            "---",
            DRAGONFRUIT,
            BELLETHORN,
            NAZOBERRY,
            GOLDEN_BRAMBLE_FRUIT,
            PURE_HONEY,
            10,
            3,
            3,
            3,
            1,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem MYSTERY_MEAL = new CookingItem(
            "Mystery Meal",
            "MYSTERY_MEAL",
            "Gives a random boost of 1-1000 to every stat!",
            153,
            "Cooking",
            100,
            "---",
            NAZOBERRY,
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            10,
            10,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 10)
    );

    public static final CookingItem OKONOMIYAKI = new CookingItem(
            "Okonomiyaki",
            "OKONOMIYAKI",
            "FLY/SWIM + 600, STAMINA +400",
            154,
            "Cooking",
            100,
            "Dragonfruit x10, Bellethorn x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem IKURA = new CookingItem(
            "Ikura",
            "IKURA",
            "FLY/SWIM + 600, STAMINA +400",
            148,
            "Cooking",
            100,
            "Dragonfruit x10, Bellethorn x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem SAKURA_MOCHI = new CookingItem(
            "Sakura Mochi",
            "SAKURA_MOCHI",
            "FLY/SWIM + 600, STAMINA +400",
            156,
            "Cooking",
            100, "Dragonfruit x10, Bellethorn x10, Strawberry x3", WHEAT, DUMMY, DUMMY, DUMMY, DUMMY, 1, 0, 0, 0, 0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem FORBIDDEN_RAMEN = new CookingItem(
            "Forbidden Ramen",
            "FORBIDDEN_RAMEN",
            "FLY/SWIM + 600, STAMINA +400",
            205,
            "Cooking",
            100,
            "Dragonfruit x10, Bellethorn x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem CHAOS_COOKIE = new CookingItem(
            "Chaos Cookie",
            "CHAOS_COOKIE",
            "Randomly redistribute POW/SWIM/RUN/FLY/STAMINA",
            131,
            "Cooking",
            100,
            "Dragonfruit x10, Bellethorn x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    public static final CookingItem NAZO_HONEY = new CookingItem(
            "Nazo Honey",
            "NAZO_HONEY",
            "Random stat +600",
            226,
            "Cooking",
            100,
            "Dragonfruit x10, Bellethorn x10, Strawberry x3",
            WHEAT,
            DUMMY,
            DUMMY,
            DUMMY,
            DUMMY,
            1,
            0,
            0,
            0,
            0,
            statMap(CubitStat.STAMINA, 400, CubitStat.FLY, 600, CubitStat.SWIM, 600)
    );

    protected String name;
    protected String identifier;
    protected String description;
    protected int customModelData;
    protected String glosseryObtain;
    protected int cost;
    protected ItemType itemType;

    public ItemBase() {
    }

    protected ItemBase(String name, String identifier, String description, int customModeldata, String glosseryObtain, int cost) {
        this.name = name;
        this.identifier = identifier;
        this.description = description;
        this.customModelData = customModeldata;
        this.glosseryObtain = glosseryObtain;
        this.cost = cost;
    }

    private static HashMap<CubitStat, Integer> statMap(Object... entries) {
        HashMap<CubitStat, Integer> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put((CubitStat) entries[i], (Integer) entries[i + 1]);
        }
        return map;
    }

    public abstract void OnConsume(Cubit cubit, PlayerProfile playerProfile);

    public abstract void OnUnequip(Cubit cubit, PlayerProfile playerProfile);

    public String getName() {
        return this.name;
    }

    public String getIdentifier() {
        return this.identifier;
    }

    public String getDescription() {
        return this.description;
    }

    public int getCustomModelData() {
        return this.customModelData;
    }

    public String getGlosseryObtain() {
        return this.glosseryObtain;
    }

    public int getCost() {
        return this.cost;
    }

    public ItemType getItemType() {
        return this.itemType;
    }
}