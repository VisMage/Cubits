package me.josh.cubits.lootbox;

import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.utils.WeightedEntry;
import me.josh.cubits.utils.WeightedList;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Lootbox {

    public static final Lootbox MOSSY_LOOTBOX;
    public static final Lootbox DUSTY_LOOTBOX;
    public static final Lootbox FROSTY_LOOTBOX;
    public static final Lootbox TREASURE_LOOTBOX;
    public static final Lootbox LEGACY_LOOTBOX;
    public static final Lootbox PIRATE_LOOTBOX;
    private WeightedList<LootboxEntry> weightedLootboxEnteries;

    private Lootbox(){
        weightedLootboxEnteries = new WeightedList<>();
    }

    static {

        int dayOfYear = LocalDate.now().getDayOfYear();

        MOSSY_LOOTBOX = new Lootbox();
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.PUFFSTOOL_CRIMSON), 1));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.FROGGO_MYSTIC), 1));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.CUBEE_RGB), 1));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SAPPLEBERRY, 3), 20));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BRAMBLE_FRUIT, 3), 12));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SAPPLEBERRY, 5), 10));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BRAMBLE_FRUIT, 5), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.GOLDEN_BRAMBLE_FRUIT, 1), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.MULCHBERRY, 3), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.WHEAT, 15), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SUGARPOP_BUD, 3), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.TOMATO, 3), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.ARIA_FLOWER, 3), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.MAHNA_PETALS, 3), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.COBBLE_CRUNCHIES, 3), 1));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.ROVITA, 2), 1));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.HONEYDEW, 2), 1));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BELLETHORN, 1), 6));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 100), 15));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 200), 4));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 500), 1));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 10), 3));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 35), 2));
        MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 50), 1));

        if(dayOfYear >= 120 && dayOfYear <= 135) {
            MOSSY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.WHITE_PARTY_HAT, 1), 5));
        }



        DUSTY_LOOTBOX = new Lootbox();
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.CUBEE_PHARAOH), 1));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.FROGGO_TEMPERATE), 1));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.DUSTBERRY, 5), 15));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.CURACURACARROT, 5), 12));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.DUSTBERRY, 10), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.CURACURACARROT, 10), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.GOLDEN_CURACURACARROT, 1), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SUNKISSED_WHEAT, 2), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.DESERT_ONION, 3), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.COCOA_BEANS, 3), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.GARLIC, 3), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.GINGER, 3), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.LEMON, 3), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.LIME, 3), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.WILD_PEPPER, 3), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.CACTUS_BUD, 1), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BELLETHORN, 1), 6));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 100), 15));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 200), 4));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 500), 1));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 10), 3));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 35), 2));
        DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 50), 1));

        if(dayOfYear >= 120 && dayOfYear <= 135) {
            DUSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.WHITE_PARTY_HAT, 1), 5));
        }


        FROSTY_LOOTBOX = new Lootbox();
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.FROGGO_TUNDRA), 1));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.GLACIER_LETTUCE, 3), 15));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.GLACIER_LETTUCE, 5), 8));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.TOMATO, 3), 6));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.COLIFLOWER, 3), 6));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.COLIFLOWER_PURPLE, 1), 1));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.COLIFLOWER_YELLOW, 1), 1));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BEETROOT, 4), 6));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.ROCK_SHROOM, 4), 4));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BLUEBERRY, 3), 15));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BLUEBERRY, 5), 6));

        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BELLETHORN, 1), 6));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 100), 15));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 200), 4));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 500), 1));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 10), 3));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 35), 2));
        FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 50), 1));

        if(dayOfYear >= 120 && dayOfYear <= 135) {
            FROSTY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.WHITE_PARTY_HAT, 1), 5));
        }

        TREASURE_LOOTBOX = new Lootbox();
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.SHELLY), 1));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.SHELLY_RUSTIC), 1));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.MIMIC_CHEST), 1));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.KEY_MOSSY, 3), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.KEY_DUSTY, 3), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.KEY_ICY, 3), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SAPPLEBERRY, 6), 10));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BRAMBLE_FRUIT, 5), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.GOLDEN_BRAMBLE_FRUIT, 1), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.MULCHBERRY, 5), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.WHEAT, 15), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.ARIA_FLOWER, 3), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.MAHNA_PETALS, 3), 6));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.COBBLE_CRUNCHIES, 6), 1));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.ROVITA, 2), 1));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.HONEYDEW, 2), 1));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 100), 10));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 200), 4));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 500), 1));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 10), 3));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 35), 2));
        TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 50), 1));

        if(dayOfYear >= 120 && dayOfYear <= 135) {
            TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.SHELLY_COCOA), 1));
            TREASURE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.SHELLY_VANILLA), 1));
        }


        PIRATE_LOOTBOX = new Lootbox();
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.SHELLY_VANILLA), 1));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SEAWEED, 3), 10));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SEAWEED, 5), 5));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SEAWEED, 10), 3));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.SEAWEED, 20), 3));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.FISHY_CRACKER, 1), 10));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.FISHY_CRACKER, 3), 5));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.FISHY_CRACKER, 5), 3));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.GOLDEN_FISHY_CRACKER, 1), 2));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.DEEPSEA_SUSHI, 1), 5));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BAIT_TROPICAL, 10), 6));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BAIT_TROPICAL, 20), 3));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BAIT_TROPICAL, 35), 1));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BAIT_DEEPSEA, 10), 6));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BAIT_DEEPSEA, 20), 3));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BAIT_DEEPSEA, 35), 1));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 100), 6));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 200), 3));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 500), 1));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 10), 3));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 35), 2));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 50), 1));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.FISHING, 1), 5));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.FISHING, 3), 3));
        PIRATE_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.FISHING, 5), 1));




        LEGACY_LOOTBOX = new Lootbox();
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.BELLETHORN, 1), 2));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 100), 20));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 200), 8));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.COINS, 500), 1));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 10), 8));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 35), 5));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new TokenLootboxEntry(MiniGameToken.GEMS, 50), 1));

        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.SHELLY_COCOA), 1));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.SHELLY_VANILLA), 1));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new CubitLootboxEntry(CubitBase.GOOBER_PARTY), 1));
        LEGACY_LOOTBOX.weightedLootboxEnteries.add(new WeightedEntry<>(new ItemLootboxEntry(ItemBase.WHITE_PARTY_HAT, 1), 1));




    }

    public WeightedList<LootboxEntry> getWeightedLootboxEnteries() {
        return weightedLootboxEnteries;
    }

}
