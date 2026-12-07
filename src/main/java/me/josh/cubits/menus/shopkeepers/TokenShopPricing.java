package me.josh.cubits.menus.shopkeepers;

import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;

import java.util.HashMap;
import java.util.Map;

public final class TokenShopPricing {
    private static final Map<ItemBase, ShopOffer> FISHING_TOKEN_OFFERS = new HashMap<>();
    private static final Map<ItemBase, ShopOffer> COMBAT_TOKEN_OFFERS = new HashMap<>();
    private static final Map<ItemBase, ShopOffer> CURIOSITY_GEM_OFFERS = new HashMap<>();

    static {
        /*
         * Fisherman Shop prices.
         *
         * Format:
         * new ShopOffer(cost, amountReceived)
         *
         * Example:
         * 30 Deepsea Bait for 5 Fishing Tokens.
         */
        FISHING_TOKEN_OFFERS.put(ItemBase.BAIT_DEEPSEA, new ShopOffer(3, 30));
        FISHING_TOKEN_OFFERS.put(ItemBase.BAIT_TROPICAL, new ShopOffer(3, 30));
        FISHING_TOKEN_OFFERS.put(ItemBase.FISHY_CRACKER, new ShopOffer(1, 2));
        FISHING_TOKEN_OFFERS.put(ItemBase.GOLDEN_FISHY_CRACKER, new ShopOffer(15, 1));
        FISHING_TOKEN_OFFERS.put(ItemBase.DEEPSEA_SUSHI, new ShopOffer(5, 1));
        FISHING_TOKEN_OFFERS.put(ItemBase.SEAWEED, new ShopOffer(1, 3));

        /*
         * Combat Token Shop prices.
         */
        COMBAT_TOKEN_OFFERS.put(ItemBase.DUSTBERRY, new ShopOffer(2, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.BRAMBLE_FRUIT, new ShopOffer(2, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.MULCHBERRY, new ShopOffer(2, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.CAVE_CARROT, new ShopOffer(3, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.COCOA_BEANS, new ShopOffer(3, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.GARLIC, new ShopOffer(3, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.ROCK_SHROOM, new ShopOffer(3, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.IRONSHROOM, new ShopOffer(5, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.SLAYER_BANDANA, new ShopOffer(15, 1));
        COMBAT_TOKEN_OFFERS.put(ItemBase.SPIKED_BARB, new ShopOffer(15, 1));

        /*
         * Curiosity Merchant gem prices.
         * Add any curiosity items here.
         */
        CURIOSITY_GEM_OFFERS.put(ItemBase.GEM_BERRY, new ShopOffer(15, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.SPELLBOOK_LUCKY1, new ShopOffer(100, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.SPELLBOOK_GRACEFUL, new ShopOffer(100, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.SPELLBOOK_PLUNDER1, new ShopOffer(100, 1));

        CURIOSITY_GEM_OFFERS.put(ItemBase.GOLDEN_BRAMBLE_FRUIT, new ShopOffer(20, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.GOLDEN_CURACURACARROT, new ShopOffer(20, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.GOLDEN_HEARTY_TURNIP, new ShopOffer(20, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.GOLDEN_FISHY_CRACKER, new ShopOffer(20, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.SUGAR_COOKIE, new ShopOffer(5, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.BELLETHORN, new ShopOffer(15, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.MYSTIC_POWER_FRUIT, new ShopOffer(500, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.MYSTIC_FLY_FRUIT, new ShopOffer(500, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.MYSTIC_RUN_FRUIT, new ShopOffer(500, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.MYSTIC_SWIM_FRUIT, new ShopOffer(500, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.MYSTIC_STAMINA_FRUIT, new ShopOffer(500, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.SCROLL_CHEF_POTION, new ShopOffer(300, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.SCROLL_CRUSADER_POTION, new ShopOffer(300, 1));
        CURIOSITY_GEM_OFFERS.put(ItemBase.SCROLL_MIDUS_POTION, new ShopOffer(300, 1));


    }

    private TokenShopPricing() {
    }

    public static MiniGameToken getCurrencyForShop(String shopTitle) {
        if (FishermanShop.INVENTORY_NAME.equals(shopTitle)) {
            return MiniGameToken.FISHING;
        }

        if (CombatTokenShop.INVENTORY_NAME.equals(shopTitle)) {
            return MiniGameToken.COMBAT;
        }

        if (CuriosityGemShop.INVENTORY_NAME.equals(shopTitle)) {
            return MiniGameToken.GEMS;
        }

        return MiniGameToken.COINS;
    }

    public static String getCurrencyNameForShop(String shopTitle) {
        if (FishermanShop.INVENTORY_NAME.equals(shopTitle)) {
            return "Fishing Tokens";
        }

        if (CombatTokenShop.INVENTORY_NAME.equals(shopTitle)) {
            return "Combat Tokens";
        }

        if (CuriosityGemShop.INVENTORY_NAME.equals(shopTitle)) {
            return "Gems";
        }

        return "Coins";
    }

    public static ShopOffer getOfferForShop(String shopTitle, ItemBase itemBase) {
        if (itemBase == null) {
            return new ShopOffer(0, 1);
        }

        if (FishermanShop.INVENTORY_NAME.equals(shopTitle)) {
            return FISHING_TOKEN_OFFERS.getOrDefault(itemBase, new ShopOffer(1, 1));
        }

        if (CombatTokenShop.INVENTORY_NAME.equals(shopTitle)) {
            return COMBAT_TOKEN_OFFERS.getOrDefault(itemBase, new ShopOffer(1, 1));
        }

        if (CuriosityGemShop.INVENTORY_NAME.equals(shopTitle)) {
            return CURIOSITY_GEM_OFFERS.getOrDefault(itemBase, new ShopOffer(itemBase.getCost(), 1));
        }

        return new ShopOffer(itemBase.getCost(), 1);
    }

    public static int getCostForShop(String shopTitle, ItemBase itemBase) {
        return getOfferForShop(shopTitle, itemBase).getCost();
    }

    public static int getAmountForShop(String shopTitle, ItemBase itemBase) {
        return getOfferForShop(shopTitle, itemBase).getAmount();
    }

    public static boolean isTokenShop(String shopTitle) {
        return FishermanShop.INVENTORY_NAME.equals(shopTitle)
                || CombatTokenShop.INVENTORY_NAME.equals(shopTitle)
                || CuriosityGemShop.INVENTORY_NAME.equals(shopTitle);
    }
}