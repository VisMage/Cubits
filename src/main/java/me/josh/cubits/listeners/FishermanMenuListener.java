package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.menus.*;
import me.josh.cubits.menus.shopkeepers.FishermanShop;
import me.josh.cubits.menus.shopkeepers.SetDailyShopStock;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerVariables;
import me.josh.cubits.quests.TaskRewardUtil;
import me.josh.cubits.utils.SoundUtil;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class FishermanMenuListener implements Listener {
    private final Main plugin;

    public FishermanMenuListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent e) {
        Player p = e.getPlayer();
        PlayerProfile playerProfile = plugin.getPlayerProfileManager().getProfileOf(p.getUniqueId());

        if(e.getRightClicked() instanceof Villager) {
            Villager v = (Villager)e.getRightClicked();

            // Open the correct shop menu (Add other slayer master later)
            if (v.getCustomName() != null && v.getCustomName().equalsIgnoreCase("Tugboat Jones")) {
                FishermanMenu.openFishermanMenu(plugin, p);
                //SoundUtil.playToPlayer(p, Sound.ENTITY_VILLAGER_YES, 1, 1);
                //p.sendMessage(ChatColor.LIGHT_PURPLE + "Tugboat Jones: " + ChatColor.WHITE + "Aye, caught anything good matey?");
                e.setCancelled(true);
                return;
            }
            // Add other slayer masters here

            // End of checking which villager was right-clicked
        }
    }


    @EventHandler
    public void onMenuClick(InventoryClickEvent e) {

        if (!e.getView().getTitle().startsWith("Fisherman Menu")) return;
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

        if (e.getCurrentItem().getType().equals(Material.GRAY_STAINED_GLASS_PANE)) {
            return;
        } else if (e.getCurrentItem().getType().equals(Material.FISHING_ROD)) {
            if (playerProfile.getPlayerVariables().get(PlayerVariables.FISHING_QUEST_TARGET_AMOUNT) == 0) {
                SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
                FishingTask.getRandomEntry(plugin, p);
            }else if(playerProfile.getPlayerVariables().get(PlayerVariables.FISHING_QUEST_AMOUNT) >= playerProfile.getPlayerVariables().get(PlayerVariables.FISHING_QUEST_TARGET_AMOUNT)){
                SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
                int reward = playerProfile.getPlayerVariable(PlayerVariables.FISHING_QUEST_REWARD);
                TaskRewardUtil.giveFishingTaskHandInReward(p, playerProfile, reward);
                playerProfile.setPlayerVariable(PlayerVariables.FISHING_QUEST_REWARD, 0);
                playerProfile.setPlayerVariable(PlayerVariables.FISHING_QUEST_AMOUNT, 0);
                playerProfile.setPlayerVariable(PlayerVariables.FISHING_QUEST_TARGET_AMOUNT, 0);
                playerProfile.addPlayerVariables(PlayerVariables.FISHING_QUESTS_COMPLETE, 1);
                playerProfile.addPlayerVariables(PlayerVariables.FISHING_STREAK, 1);
                FishingTask.getRandomEntry(plugin, p);
            }else{
                SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
            }
            FishermanMenu.openFishermanMenu(plugin, p);
        } else if (e.getCurrentItem().getType().equals(Material.GOLD_INGOT)) {
            SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_BIT, 1, 1);
            FishermanShop.OpenFishermanShop(plugin, p, "Fisherman Shop", SetDailyShopStock.fishing_store_Item1, SetDailyShopStock.fishing_store_Item2, SetDailyShopStock.fishing_store_Item3, playerProfile.getPlayerVariables().get(PlayerVariables.FAVOR_FISHERMAN));
        } else if (e.getCurrentItem().getType().equals(Material.MAP)) {
            SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_BIT, 1, 1);

        } else if (e.getCurrentItem().getType().equals(Material.PAPER)) {
            SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_BIT, 1, 1);
        } else if (e.getCurrentItem().getType().equals(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE)) {
            SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_BIT, 1, 1);
            FishingUpgradeShop.OpenFishingUpgradeStore(plugin, p);
        } else if (e.getCurrentItem().getType().equals(Material.BARRIER)) {
            SoundUtil.playToPlayer(p, Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
            p.closeInventory();
        }

    }



}
