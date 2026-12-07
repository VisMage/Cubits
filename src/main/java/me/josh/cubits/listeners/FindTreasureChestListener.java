package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.enchants.EnchantManager;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.menus.TreasureChest;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerUpgrades;
import me.josh.cubits.utils.FishingEventUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public class FindTreasureChestListener implements Listener {
    private final Main plugin;

    public FindTreasureChestListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (!FishingEventUtil.isActualFishingCatch(event)) {
            return;
        }

        if (!(event.getCaught() instanceof Item)) {
            return;
        }

        Player player = event.getPlayer();
        PlayerProfile profile = getProfile(player);

        if (profile == null) {
            return;
        }

        int denominator = 30;

        if (hasUpgrade(profile, PlayerUpgrades.FISHING_UPGRADE_TREASURE_LURE)) {
            denominator = 20;
        }

        double baseChance = 1.0D / denominator;
        double finalChance = EnchantManager.applyPlunderTreasureChance(profile, baseChance);

        if (roll(finalChance)) {
            new TreasureChest().OpenTreasureChest(plugin, player, ItemBase.DUMMY, 1, 0);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Material blockType = event.getBlock().getType();
        ItemStack tool = player.getInventory().getItemInMainHand();

        if ((blockType == Material.STONE || blockType == Material.DEEPSLATE)
                && !hasSilkTouch(tool)
                && roll(0.001D)) {
            new TreasureChest().OpenTreasureChest(plugin, player, ItemBase.DUMMY, 3, 0);
        }

        if (blockType.name().contains("LOG") && roll(1.0D / 300.0D)) {
            new TreasureChest().OpenTreasureChest(plugin, player, ItemBase.DUMMY, 2, 0);
        }
    }

    private PlayerProfile getProfile(Player player) {
        if (player == null || plugin.getPlayerProfileManager() == null) {
            return null;
        }

        return plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());
    }

    private boolean hasUpgrade(PlayerProfile profile, PlayerUpgrades upgrade) {
        if (profile == null || upgrade == null || profile.getUpgrades() == null) {
            return false;
        }

        Boolean unlocked = profile.getUpgrades().get(upgrade);

        return unlocked != null && unlocked;
    }

    private boolean hasSilkTouch(ItemStack itemStack) {
        return itemStack != null && itemStack.containsEnchantment(Enchantment.SILK_TOUCH);
    }

    private boolean roll(double chance) {
        return ThreadLocalRandom.current().nextDouble() < Math.min(1.0D, Math.max(0.0D, chance));
    }
}