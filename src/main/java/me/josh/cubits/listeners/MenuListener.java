package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.commands.*;
import me.josh.cubits.menus.AchievementMenu;
import me.josh.cubits.menus.EnchantMenu;
import me.josh.cubits.menus.QuestMenu;
import me.josh.cubits.menus.index.IndexMenu;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerVariables;
import me.josh.cubits.utils.SoundUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MenuListener implements Listener {
    private final Main plugin;

    public MenuListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent e) {

        if (!e.getView().getTitle().startsWith("Player Menu")) return;
        if (e.getCurrentItem() == null) return;

        e.setCancelled(true);

        Player p = (Player) e.getWhoClicked();
        PlayerProfile playerProfile = plugin.getPlayerProfileManager().getProfileOf(p.getUniqueId());
        int customModelDataValue;

        //Fix error?
        if (e.getCurrentItem() == null) {
            return;
        }

        // Check if clicked item has CustomModelData. If it does, saves it to int. If not, int set to 0.
        if (e.getCurrentItem().getItemMeta() != null && e.getCurrentItem().getItemMeta().hasCustomModelData()) {
            customModelDataValue = e.getCurrentItem().getItemMeta().getCustomModelData();
        } else {
            customModelDataValue = 0;
        }

        // Check for individual item types, CustomModelData, or Item Name
        if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10002) { // Stats
            new PlayerStatMenuCommand().executeCommand(plugin, p, new String[]{"0"});
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
        } else if (e.getCurrentItem().getType().equals(Material.GRAY_STAINED_GLASS_PANE)) {
            return;
        } else if (e.getCurrentItem().getType().equals(Material.PLAYER_HEAD)) {
            if (playerProfile.getActiveCubitEntity().getCubit() != null) {
                new SummaryCommand().executeCommand(plugin, p, new String[]{"1"});
                SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
            }
        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10007) { // Achievements
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);

            if(playerProfile.getPlayerVariables().get(PlayerVariables.ACHIEVEMENT_TIER) == plugin.achievementRankMax){
                p.sendMessage(ChatColor.ITALIC + "Current max achievement rank reached!");
                p.sendMessage(ChatColor.ITALIC + "More ranks coming soon!");
            }else{
                AchievementMenu.openAchievementMenu(plugin, p);
            }

        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10001) { // Cubits
            new PetMenuCommand().executeCommand(plugin, p, new String[]{"1"});
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
        } else if (e.getCurrentItem().getType().equals(Material.BARRIER)) {
            SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
            p.closeInventory();
        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10005) { //Quests
            QuestMenu.openQuestMenu(plugin, p);
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10004) { // Collections
            p.sendMessage("Collections coming soon!");
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10003) { // Bag
            new BagCategoryCommand().executeCommand(plugin, p, new String[]{"0"});
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
        } else if (e.getCurrentItem().getType().equals(Material.GRAY_DYE)) {
            return;
        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10006) { // Battlepass
            p.sendMessage("It slumbers...");
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
            return;
        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10008) { // Leaderboards
            //p.sendMessage("Leaderboards and Player Profiles coming soon!");
            new LeaderboardCommand().executeCommand(plugin, p, new String[]{"1"});
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
            return;
        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10009) { // Index
            new IndexMenu().executeCommand(plugin, p, new String[]{"0"});
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
        } else if (e.getCurrentItem().getType().equals(Material.CLOCK) && customModelDataValue == 10010) { // Options
            p.sendMessage("Coming soon!");
            SoundUtil.playToPlayer(p, Sound.UI_BUTTON_CLICK, 1, 1);
            return;
        } else if (EnchantMenu.isPetMenuIcon(plugin, e.getCurrentItem())) {
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            EnchantMenu.openEnchantMenu(plugin, p);
            return;
        }


    }

}
