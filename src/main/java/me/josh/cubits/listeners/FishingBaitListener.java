package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.fishing.FishingBaitManager;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

public class FishingBaitListener implements Listener {
    private final Main plugin;

    public FishingBaitListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }

        if (!(event.getCaught() instanceof Item)) {
            return;
        }

        Player player = event.getPlayer();

        if (plugin.getPlayerProfileManager() == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        ItemBase equippedBait = FishingBaitManager.getUsableEquippedBait(profile);

        if (equippedBait == null) {
            return;
        }

        FishingBaitManager.consumeEquippedBait(player, profile, equippedBait);
        FishingBaitManager.applyBaitEffect(plugin, player, profile, equippedBait, event);
    }
}
