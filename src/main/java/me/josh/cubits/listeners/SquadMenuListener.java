package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.menus.PetMenu;
import me.josh.cubits.menus.SquadMenu;
import me.josh.cubits.menus.SquadSelectionMenu;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.utils.SoundUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class SquadMenuListener implements Listener {
    private final Main plugin;

    public SquadMenuListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onSquadMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (SquadMenu.isSquadMenuTitle(event.getView().getTitle())) {
            handleSquadMenuClick(event, player);
            return;
        }

        if (SquadSelectionMenu.isSelectionTitle(event.getView().getTitle())) {
            handleSelectionMenuClick(event, player);
        }
    }

    private void handleSquadMenuClick(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType().isAir()) {
            return;
        }

        if (clickedItem.getType() == Material.BARRIER) {
            SoundUtil.playToPlayer(player, Sound.UI_BUTTON_CLICK, 1, 1);
            PetMenu.OpenPetMenu(plugin, player, 1);
            return;
        }

        Integer squadSlot = SquadMenu.getSlotFromIcon(plugin, clickedItem);

        if (squadSlot == null) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        Cubit cubit = profile.getSquadCubit(squadSlot);

        if (cubit == null) {
            SoundUtil.playToPlayer(player, Sound.UI_BUTTON_CLICK, 1, 1);
            SquadSelectionMenu.openSelectionMenu(plugin, player, squadSlot, 1);
            return;
        }

        profile.clearSquadCubit(squadSlot);

        player.sendMessage(
                ChatColor.GRAY + "Removed "
                        + ChatColor.LIGHT_PURPLE + cubit.getName()
                        + ChatColor.GRAY + " from Squad Slot "
                        + ChatColor.AQUA + (squadSlot + 1)
                        + ChatColor.GRAY + "."
        );

        SoundUtil.playToPlayer(player, Sound.ITEM_BOOK_PAGE_TURN, 1, 1);
        SquadMenu.openSquadMenu(plugin, player);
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

        int squadSlot = SquadSelectionMenu.getSquadSlotFromTitle(event.getView().getTitle());
        int currentPage = SquadSelectionMenu.getPageFromTitle(event.getView().getTitle());

        if (clickedItem.getType() == Material.BARRIER) {
            SoundUtil.playToPlayer(player, Sound.UI_BUTTON_CLICK, 1, 1);
            SquadMenu.openSquadMenu(plugin, player);
            return;
        }

        if (event.getRawSlot() == 0 && clickedItem.getType() == Material.ARROW) {
            SoundUtil.playToPlayer(player, Sound.UI_BUTTON_CLICK, 1, 1);
            SquadSelectionMenu.openSelectionMenu(plugin, player, squadSlot, currentPage - 1);
            return;
        }

        if (event.getRawSlot() == 8 && clickedItem.getType() == Material.ARROW) {
            SoundUtil.playToPlayer(player, Sound.UI_BUTTON_CLICK, 1, 1);
            SquadSelectionMenu.openSelectionMenu(plugin, player, squadSlot, currentPage + 1);
            return;
        }

        UUID cubitUuid = SquadSelectionMenu.getCubitUuidFromIcon(plugin, clickedItem);

        if (cubitUuid == null) {
            return;
        }

        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        Cubit cubit = profile.getCubitByUUID(cubitUuid);

        if (cubit == null) {
            player.sendMessage(ChatColor.RED + "That Cubit could not be found.");
            SoundUtil.playToPlayer(player, Sound.ENTITY_VILLAGER_NO, 1, 1);
            SquadMenu.openSquadMenu(plugin, player);
            return;
        }

        if (profile.isCubitInSquad(cubit)) {
            player.sendMessage(ChatColor.RED + "That Cubit is already in your squad.");
            SoundUtil.playToPlayer(player, Sound.ENTITY_VILLAGER_NO, 1, 1);
            SquadSelectionMenu.openSelectionMenu(plugin, player, squadSlot, currentPage);
            return;
        }

        profile.setSquadCubit(squadSlot, cubit);

        player.sendMessage(
                ChatColor.GRAY + "Assigned "
                        + ChatColor.LIGHT_PURPLE + cubit.getName()
                        + ChatColor.GRAY + " to Squad Slot "
                        + ChatColor.AQUA + (squadSlot + 1)
                        + ChatColor.GRAY + "."
        );

        SoundUtil.playToPlayer(player, Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
        SquadMenu.openSquadMenu(plugin, player);
    }

    private PlayerProfile getProfile(Player player) {
        if (player == null || plugin.getPlayerProfileManager() == null) {
            return null;
        }

        return plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());
    }
}