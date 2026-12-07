package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.commands.MenuCommand;
import me.josh.cubits.enchants.EnchantManager;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.menus.EnchantMenu;
import me.josh.cubits.menus.EnchantSelectionMenu;
import me.josh.cubits.menus.PetMenu;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class EnchantMenuListener implements Listener {
    private final Main plugin;

    public EnchantMenuListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEnchantMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (EnchantMenu.isEnchantMenuTitle(event.getView().getTitle())) {
            handleMainEnchantMenuClick(event, player);
            return;
        }

        if (EnchantSelectionMenu.isSelectionTitle(event.getView().getTitle())) {
            handleSelectionMenuClick(event, player);
        }
    }

    private void handleMainEnchantMenuClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType().isAir()) {
            return;
        }

        if (clickedItem.getType() == Material.BARRIER) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            //PetMenu.OpenPetMenu(plugin, player, 1);
            new MenuCommand().executeCommand(plugin, player, new String[]{"0"});
            return;
        }

        Integer enchantSlot = EnchantMenu.getSlotFromIcon(plugin, clickedItem);

        if (enchantSlot == null) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        int unlockedSlots = EnchantManager.getUnlockedSlots(profile);

        if (enchantSlot < 0 || enchantSlot >= unlockedSlots) {
            player.sendMessage(ChatColor.RED + "That enchant slot is locked.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            return;
        }

        String equippedIdentifier = profile.getEquippedEnchantIdentifier(enchantSlot);
        ItemBase equippedSpellbook = EnchantManager.getSpellbookByIdentifier(equippedIdentifier);

        if (equippedSpellbook == null) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            EnchantSelectionMenu.openSelectionMenu(plugin, player, enchantSlot, 1);
            return;
        }

        profile.clearEquippedEnchantIdentifier(enchantSlot);
        profile.addCubitItem(equippedSpellbook, 1);

        player.sendMessage(
                ChatColor.GRAY + "Unequipped "
                        + ChatColor.LIGHT_PURPLE + equippedSpellbook.getName()
                        + ChatColor.GRAY + "."
        );

        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0F, 0.8F);
        EnchantMenu.openEnchantMenu(plugin, player);
    }

    private void handleSelectionMenuClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType().isAir()) {
            return;
        }

        int enchantSlot = EnchantSelectionMenu.getEnchantSlotFromTitle(event.getView().getTitle());
        int currentPage = EnchantSelectionMenu.getPageFromTitle(event.getView().getTitle());

        if (clickedItem.getType() == Material.BARRIER) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            EnchantMenu.openEnchantMenu(plugin, player);
            return;
        }

        if (event.getRawSlot() == 0 && clickedItem.getType() == Material.ARROW) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            EnchantSelectionMenu.openSelectionMenu(plugin, player, enchantSlot, currentPage - 1);
            return;
        }

        if (event.getRawSlot() == 8 && clickedItem.getType() == Material.ARROW) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            EnchantSelectionMenu.openSelectionMenu(plugin, player, enchantSlot, currentPage + 1);
            return;
        }

        String selectedIdentifier = EnchantSelectionMenu.getSpellbookIdentifier(plugin, clickedItem);

        if (selectedIdentifier == null || selectedIdentifier.isBlank()) {
            return;
        }

        ItemBase selectedSpellbook = EnchantManager.getSpellbookByIdentifier(selectedIdentifier);

        if (selectedSpellbook == null) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        int unlockedSlots = EnchantManager.getUnlockedSlots(profile);

        if (enchantSlot < 0 || enchantSlot >= unlockedSlots) {
            player.sendMessage(ChatColor.RED + "That enchant slot is locked.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            EnchantMenu.openEnchantMenu(plugin, player);
            return;
        }

        CubitItemStack ownedStack = profile.getCubitItemByIdentifier(selectedSpellbook.getIdentifier());

        if (ownedStack == null || ownedStack.getAmount() <= 0) {
            player.sendMessage(ChatColor.RED + "You do not have that Spellbook anymore.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            EnchantSelectionMenu.openSelectionMenu(plugin, player, enchantSlot, currentPage);
            return;
        }

        String previousIdentifier = profile.getEquippedEnchantIdentifier(enchantSlot);
        ItemBase previousSpellbook = EnchantManager.getSpellbookByIdentifier(previousIdentifier);

        if (previousSpellbook != null) {
            profile.addCubitItem(previousSpellbook, 1);
        }

        profile.removeCubitItem(selectedSpellbook, 1);
        profile.setEquippedEnchantIdentifier(enchantSlot, selectedSpellbook.getIdentifier());

        player.sendMessage(
                ChatColor.GRAY + "Equipped "
                        + ChatColor.LIGHT_PURPLE + selectedSpellbook.getName()
                        + ChatColor.GRAY + "."
        );

        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0F, 1.2F);
        EnchantMenu.openEnchantMenu(plugin, player);
    }

    private PlayerProfile getProfile(Player player) {
        if (player == null || plugin.getPlayerProfileManager() == null) {
            return null;
        }

        return plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());
    }
}
