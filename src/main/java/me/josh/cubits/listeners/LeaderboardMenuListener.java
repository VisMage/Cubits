package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.commands.MenuCommand;
import me.josh.cubits.menus.LeaderboardMenu;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class LeaderboardMenuListener implements Listener {
    private final Main plugin;

    public LeaderboardMenuListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onLeaderboardMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!LeaderboardMenu.isLeaderboardTitle(event.getView().getTitle())) {
            return;
        }

        event.setCancelled(true);

        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) {
            return;
        }

        if (event.getCurrentItem() == null || event.getCurrentItem().getType().isAir()) {
            return;
        }

        int currentPage = LeaderboardMenu.getPageFromTitle(event.getView().getTitle());
        Material clickedType = event.getCurrentItem().getType();

        if (event.getRawSlot() == 49 && clickedType == Material.BARRIER) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            new MenuCommand().executeCommand(plugin, player, new String[0]);
            return;
        }

        if (event.getRawSlot() == 0 && clickedType == Material.ARROW) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            LeaderboardMenu.openLeaderboardMenu(plugin, player, currentPage - 1);
            return;
        }

        if (event.getRawSlot() == 8 && clickedType == Material.ARROW) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            LeaderboardMenu.openLeaderboardMenu(plugin, player, currentPage + 1);
        }
    }
}