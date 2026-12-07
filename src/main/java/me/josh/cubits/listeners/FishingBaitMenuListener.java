package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.fishing.FishingBaitManager;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.menus.FishingBaitMenu;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class FishingBaitMenuListener implements Listener {
    private final Main plugin;

    public FishingBaitMenuListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onFishingBaitMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!FishingBaitMenu.isFishingBaitMenuTitle(event.getView().getTitle())) {
            return;
        }

        event.setCancelled(true);

        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType().isAir()) {
            return;
        }

        int currentPage = FishingBaitMenu.getPageFromTitle(event.getView().getTitle());

        if (event.getRawSlot() == 49 && clickedItem.getType() == Material.BARRIER) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            player.closeInventory();
            return;
        }

        if (event.getRawSlot() == 0 && clickedItem.getType() == Material.ARROW) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            FishingBaitMenu.openFishingBaitMenu(plugin, player, currentPage - 1);
            return;
        }

        if (event.getRawSlot() == 8 && clickedItem.getType() == Material.ARROW) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            FishingBaitMenu.openFishingBaitMenu(plugin, player, currentPage + 1);
            return;
        }

        if (clickedItem.getType() != Material.CLOCK) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            player.closeInventory();
            return;
        }

        ItemBase bait = getBaitFromClickedItem(clickedItem);

        if (bait == null) {
            return;
        }

        CubitItemStack baitStack = profile.getCubitItemByIdentifier(bait.getIdentifier());

        if (baitStack == null || baitStack.getAmount() <= 0) {
            profile.clearEquippedFishingBait();

            player.sendMessage(ChatColor.RED + "You do not have any " + bait.getName() + ".");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);

            FishingBaitMenu.openFishingBaitMenu(plugin, player, currentPage);
            return;
        }

        if (FishingBaitManager.isEquipped(profile, bait)) {
            profile.clearEquippedFishingBait();

            player.sendMessage(
                    ChatColor.GRAY + "Unequipped "
                            + ChatColor.AQUA + bait.getName()
                            + ChatColor.GRAY + "."
            );

            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 0.85F);
        } else {
            profile.setEquippedFishingBait(bait);

            player.sendMessage(
                    ChatColor.GRAY + "Equipped "
                            + ChatColor.AQUA + bait.getName()
                            + ChatColor.GRAY + "."
            );

            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.25F);
        }

        FishingBaitMenu.openFishingBaitMenu(plugin, player, currentPage);
    }

    private ItemBase getBaitFromClickedItem(ItemStack clickedItem) {
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = clickedItem.getItemMeta();

        if (itemMeta == null) {
            return null;
        }

        NamespacedKey key = new NamespacedKey(plugin, "itemIdentifier");

        String identifier = itemMeta.getPersistentDataContainer().get(
                key,
                PersistentDataType.STRING
        );

        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        ItemBase itemBase = CubitDatabase.getAllItem(identifier);

        if (!FishingBaitManager.isFishingBait(itemBase)) {
            return null;
        }

        return itemBase;
    }
}
