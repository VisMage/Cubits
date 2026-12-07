package me.josh.cubits.menus.shopkeepers;

import me.josh.cubits.Main;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;
import org.bukkit.entity.Player;

public final class FishermanShop {
    public static final String INVENTORY_NAME = "Fisherman Shop";

    private FishermanShop() {
    }

    public static void OpenFishermanShop(
            Main plugin,
            Player player,
            String ignoredInventoryName,
            ItemBase item1,
            ItemBase item2,
            ItemBase item3,
            int favor
    ) {
        TokenShopMenu.openTokenShop(
                plugin,
                player,
                INVENTORY_NAME,
                MiniGameToken.FISHING,
                "Fishing Tokens",
                item1,
                item2,
                item3,
                favor
        );
    }
}