package me.josh.cubits.menus.shopkeepers;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerVariables;
import org.bukkit.entity.Player;

public final class CuriosityGemShop {
    public static final String INVENTORY_NAME = "Curiosity Merchant";

    private CuriosityGemShop() {
    }

    public static void openCuriosityGemShop(Main plugin, Player player) {
        int favor = 0;

        if (plugin != null
                && plugin.getPlayerProfileManager() != null
                && player != null
                && plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId()) != null) {
            favor = plugin.getPlayerProfileManager()
                    .getProfileOf(player.getUniqueId())
                    .getPlayerVariable(PlayerVariables.FAVOR_CUSIOSITY_SHOP);
        }

        TokenShopMenu.openTokenShop(
                plugin,
                player,
                INVENTORY_NAME,
                MiniGameToken.GEMS,
                "Gems",
                SetDailyShopStock.curiosity_merchant_Item1,
                SetDailyShopStock.curiosity_merchant_Item2,
                SetDailyShopStock.curiosity_merchant_Item3,
                favor
        );
    }
}