package me.josh.cubits.menus.shopkeepers;

import me.josh.cubits.Main;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public final class TokenShopMenu extends CubitGui {
    private static final int INVENTORY_SIZE = 54;

    private static final int INFO_SLOT = 4;
    private static final int FAVOR_SLOT = 45;
    private static final int CLOSE_SLOT = 49;

    private static final int SLOT_1 = 20;
    private static final int SLOT_2 = 22;
    private static final int SLOT_3 = 24;

    private TokenShopMenu() {
    }

    public static void openTokenShop(
            Main plugin,
            Player player,
            String inventoryName,
            MiniGameToken currency,
            String currencyName,
            ItemBase item1,
            ItemBase item2,
            ItemBase item3,
            int favor
    ) {
        if (plugin == null || player == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            return;
        }

        Inventory inventory = Bukkit.createInventory(
                player,
                INVENTORY_SIZE,
                inventoryName
        );

        addBorderTrim(inventory);

        inventory.setItem(INFO_SLOT, getPlayerHeadWithTokenStats(plugin, player));
        inventory.setItem(CLOSE_SLOT, QUIT_MENU_ICON);

        inventory.setItem(
                FAVOR_SLOT,
                createFavorItem(favor)
        );

        setShopItem(plugin, inventory, SLOT_1, inventoryName, currencyName, item1);
        setShopItem(plugin, inventory, SLOT_2, inventoryName, currencyName, item2);
        setShopItem(plugin, inventory, SLOT_3, inventoryName, currencyName, item3);

        player.openInventory(inventory);
    }

    private static void setShopItem(
            Main plugin,
            Inventory inventory,
            int slot,
            String shopTitle,
            String currencyName,
            ItemBase itemBase
    ) {
        if (itemBase == null) {
            return;
        }

        inventory.setItem(
                slot,
                createShopItem(plugin, shopTitle, currencyName, itemBase)
        );
    }

    private static ItemStack createShopItem(
            Main plugin,
            String shopTitle,
            String currencyName,
            ItemBase itemBase
    ) {
        ItemStack itemStack = new ItemStack(Material.CLOCK, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        itemMeta.setDisplayName(itemBase.getName());
        itemMeta.setCustomModelData(itemBase.getCustomModelData());

        NamespacedKey identifierKey = new NamespacedKey(plugin, "identifier");

        itemMeta.getPersistentDataContainer().set(
                identifierKey,
                PersistentDataType.STRING,
                itemBase.getIdentifier()
        );

        int cost = TokenShopPricing.getCostForShop(shopTitle, itemBase);
        int amount = TokenShopPricing.getAmountForShop(shopTitle, itemBase);

        List<String> lore = new ArrayList<>();

        lore.add(ChatColor.GRAY + itemBase.getDescription());
        lore.add("");
        lore.add(ChatColor.WHITE + "Amount: "
                + ChatColor.AQUA
                + amount
                + "x");

        lore.add(ChatColor.WHITE + "Cost: "
                + ChatColor.AQUA
                + cost
                + " "
                + currencyName);
        lore.add("");
        lore.add(ChatColor.YELLOW + "Click to purchase.");

        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }

    private static ItemStack createFavorItem(int favor) {
        ItemStack itemStack = new ItemStack(Material.NETHER_STAR, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        itemMeta.setDisplayName(ChatColor.LIGHT_PURPLE + "Favor: " + favor);

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Higher favor unlocks shop slots");
        lore.add(ChatColor.GRAY + "and rarer daily items.");

        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }
}