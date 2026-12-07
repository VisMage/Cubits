package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.menus.shopkeepers.*;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerVariables;
import me.josh.cubits.utils.SoundUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class ShopkeeperListener implements Listener {
    private final Main plugin;

    public ShopkeeperListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity clickedEntity = event.getRightClicked();

        if (!(clickedEntity instanceof Villager villager)) {
            return;
        }

        if (villager.getCustomName() == null) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        String npcName = ChatColor.stripColor(villager.getCustomName());

        if (npcName == null) {
            return;
        }

        if (npcName.equalsIgnoreCase("Carrot")) {
            GeneralStoreMenu.OpenTreatStore(
                    plugin,
                    player,
                    "Treat Shop",
                    SetDailyShopStock.general_store_Item1,
                    SetDailyShopStock.general_store_Item2,
                    SetDailyShopStock.general_store_Item3,
                    SetDailyShopStock.general_store_Item4,
                    SetDailyShopStock.general_store_Item5,
                    profile.getPlayerVariable(PlayerVariables.FAVOR_GENERALSHOP)
            );

            greetShop(player, event);
            return;
        }

        if (npcName.equalsIgnoreCase("Desert Trader")) {
            GeneralStoreMenu.OpenTreatStore(
                    plugin,
                    player,
                    "Desert Trader",
                    SetDailyShopStock.desert_store_Item1,
                    SetDailyShopStock.desert_store_Item2,
                    SetDailyShopStock.desert_store_Item3,
                    SetDailyShopStock.desert_store_Item4,
                    SetDailyShopStock.desert_store_Item5,
                    profile.getPlayerVariable(PlayerVariables.FAVOR_DESERT_TRADER)
            );

            greetShop(player, event);
            return;
        }

        if (npcName.equalsIgnoreCase("Curiosity Merchant")) {
            CuriosityGemShop.openCuriosityGemShop(plugin, player);

            greetShop(player, event);
            return;
        }

        if (npcName.equalsIgnoreCase("Combat Trainer")
                || npcName.equalsIgnoreCase("Combat Shop")
                || npcName.equalsIgnoreCase("Combat Token Shop")) {
            CombatTokenShop.openCombatTokenShop(plugin, player);

            greetShop(player, event);
        }
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        String shopTitle = getKnownShopTitle(event.getView().getTitle());

        if (shopTitle == null) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType().isAir()) {
            return;
        }

        if (clickedItem.getType() == Material.GRAY_STAINED_GLASS_PANE) {
            return;
        }

        if (clickedItem.getType() == Material.BARRIER) {
            SoundUtil.playToPlayer(player, Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
            player.closeInventory();
            return;
        }

        if (clickedItem.getType() != Material.CLOCK) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            return;
        }

        ItemBase itemBase = getItemBaseFromClickedItem(clickedItem);

        if (itemBase == null) {
            return;
        }

        MiniGameToken currency = TokenShopPricing.getCurrencyForShop(shopTitle);
        String currencyName = TokenShopPricing.getCurrencyNameForShop(shopTitle);
        ShopOffer offer = TokenShopPricing.getOfferForShop(shopTitle, itemBase);

        int cost = offer.getCost();
        int amount = offer.getAmount();

        int balance = profile.getMiniGameTokens().getOrDefault(currency, 0);

        if (balance < cost) {
            SoundUtil.playToPlayer(player, Sound.ENTITY_VILLAGER_NO, 1, 1);

            player.sendMessage(
                    ChatColor.RED + "You need "
                            + cost
                            + " "
                            + currencyName
                            + " to buy "
                            + itemBase.getName()
                            + "."
            );

            return;
        }

        SoundUtil.playToPlayer(player, Sound.ENTITY_VILLAGER_TRADE, 1, 1);

        profile.removeMiniGameTokens(currency, cost);
        profile.addCubitItem(itemBase, amount);

        player.sendMessage(
                ChatColor.GREEN + "Purchased "
                        + ChatColor.AQUA + amount + "x "
                        + ChatColor.WHITE + itemBase.getName()
                        + ChatColor.GREEN + " for "
                        + ChatColor.AQUA + cost + " " + currencyName
                        + ChatColor.GREEN + "."
        );

        reopenShop(player, profile, shopTitle);
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        String shopTitle = getKnownShopTitle(event.getView().getTitle());

        if (shopTitle == null) {
            return;
        }

        int topInventorySize = event.getView().getTopInventory().getSize();

        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < topInventorySize) {
                event.setCancelled(true);
                return;
            }
        }
    }

    private void greetShop(Player player, PlayerInteractEntityEvent event) {
        SoundUtil.playToPlayer(player, Sound.ENTITY_VILLAGER_YES, 1, 1);

        player.sendMessage(
                ChatColor.LIGHT_PURPLE + "Shopkeeper: "
                        + ChatColor.WHITE + "Take a look!"
        );

        event.setCancelled(true);
    }

    private void reopenShop(Player player, PlayerProfile profile, String shopTitle) {
        if (shopTitle.equals("Treat Shop")) {
            profile.addPlayerVariables(PlayerVariables.FAVOR_GENERALSHOP, 1);

            GeneralStoreMenu.OpenTreatStore(
                    plugin,
                    player,
                    "Treat Shop",
                    SetDailyShopStock.general_store_Item1,
                    SetDailyShopStock.general_store_Item2,
                    SetDailyShopStock.general_store_Item3,
                    SetDailyShopStock.general_store_Item4,
                    SetDailyShopStock.general_store_Item5,
                    profile.getPlayerVariable(PlayerVariables.FAVOR_GENERALSHOP)
            );

            return;
        }

        if (shopTitle.equals("Desert Trader")) {
            profile.addPlayerVariables(PlayerVariables.FAVOR_DESERT_TRADER, 1);

            GeneralStoreMenu.OpenTreatStore(
                    plugin,
                    player,
                    "Desert Trader",
                    SetDailyShopStock.desert_store_Item1,
                    SetDailyShopStock.desert_store_Item2,
                    SetDailyShopStock.desert_store_Item3,
                    SetDailyShopStock.desert_store_Item4,
                    SetDailyShopStock.desert_store_Item5,
                    profile.getPlayerVariable(PlayerVariables.FAVOR_DESERT_TRADER)
            );

            return;
        }

        if (shopTitle.equals("Slayer Shop")) {
            profile.addPlayerVariables(PlayerVariables.FAVOR_SLAYER_SHOP, 1);

            SlayerShop.OpenSlayerStore(
                    plugin,
                    player,
                    "Slayer Shop",
                    SetDailyShopStock.slayer_store_Item1,
                    SetDailyShopStock.slayer_store_Item2,
                    SetDailyShopStock.slayer_store_Item3,
                    profile.getPlayerVariable(PlayerVariables.FAVOR_SLAYER_SHOP)
            );

            return;
        }

        if (shopTitle.equals(FishermanShop.INVENTORY_NAME)) {
            profile.addPlayerVariables(PlayerVariables.FAVOR_FISHERMAN, 1);

            FishermanShop.OpenFishermanShop(
                    plugin,
                    player,
                    FishermanShop.INVENTORY_NAME,
                    SetDailyShopStock.fishing_store_Item1,
                    SetDailyShopStock.fishing_store_Item2,
                    SetDailyShopStock.fishing_store_Item3,
                    profile.getPlayerVariable(PlayerVariables.FAVOR_FISHERMAN)
            );

            return;
        }

        if (shopTitle.equals(CuriosityGemShop.INVENTORY_NAME)) {
            profile.addPlayerVariables(PlayerVariables.FAVOR_CUSIOSITY_SHOP, 1);
            CuriosityGemShop.openCuriosityGemShop(plugin, player);
            return;
        }

        if (shopTitle.equals(CombatTokenShop.INVENTORY_NAME)) {
            CombatTokenShop.openCombatTokenShop(plugin, player);
        }
    }

    private String getKnownShopTitle(String inventoryTitle) {
        if (inventoryTitle == null) {
            return null;
        }

        if (inventoryTitle.startsWith("Treat Shop")) {
            return "Treat Shop";
        }

        if (inventoryTitle.startsWith("Desert Trader")) {
            return "Desert Trader";
        }

        if (inventoryTitle.startsWith("Slayer Shop")) {
            return "Slayer Shop";
        }

        if (inventoryTitle.startsWith(FishermanShop.INVENTORY_NAME)) {
            return FishermanShop.INVENTORY_NAME;
        }

        if (inventoryTitle.startsWith("Curiosity Merchant")) {
            return "Curiosity Merchant";
        }

        if (inventoryTitle.startsWith(CuriosityGemShop.INVENTORY_NAME)) {
            return CuriosityGemShop.INVENTORY_NAME;
        }

        if (inventoryTitle.startsWith(CombatTokenShop.INVENTORY_NAME)) {
            return CombatTokenShop.INVENTORY_NAME;
        }

        return null;
    }

    private ItemBase getItemBaseFromClickedItem(ItemStack clickedItem) {
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = clickedItem.getItemMeta();

        if (itemMeta == null) {
            return null;
        }

        NamespacedKey identifierKey = new NamespacedKey(plugin, "identifier");

        String identifier = itemMeta.getPersistentDataContainer().get(
                identifierKey,
                PersistentDataType.STRING
        );

        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        return CubitDatabase.getAllItem(identifier);
    }

    private PlayerProfile getProfile(Player player) {
        if (player == null || plugin.getPlayerProfileManager() == null) {
            return null;
        }

        return plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());
    }
}