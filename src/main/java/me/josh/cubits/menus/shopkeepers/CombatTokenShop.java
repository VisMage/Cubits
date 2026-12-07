package me.josh.cubits.menus.shopkeepers;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.MiniGameToken;
import org.bukkit.entity.Player;

public final class CombatTokenShop {
    public static final String INVENTORY_NAME = "Combat Token Shop";

    private CombatTokenShop() {
    }

    public static void openCombatTokenShop(Main plugin, Player player) {
        TokenShopMenu.openTokenShop(
                plugin,
                player,
                INVENTORY_NAME,
                MiniGameToken.COMBAT,
                "Combat Tokens",
                SetDailyShopStock.combat_store_Item1,
                SetDailyShopStock.combat_store_Item2,
                SetDailyShopStock.combat_store_Item3,
                0
        );
    }
}