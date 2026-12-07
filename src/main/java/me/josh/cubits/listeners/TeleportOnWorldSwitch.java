package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;

public class TeleportOnWorldSwitch implements Listener {
    private final Main plugin;

    public TeleportOnWorldSwitch(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onWorldSwitch(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();

        if (plugin.getPlayerProfileManager() == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        CubitEntity activeCubitEntity = profile.getActiveCubitEntity();

        if (activeCubitEntity == null) {
            return;
        }

        Cubit cubitToReequip = activeCubitEntity.getCubit();

        if (cubitToReequip == null) {
            cubitToReequip = profile.getLastEquippedCubit();
        }

        activeCubitEntity.DespawnCubit();

        if (cubitToReequip == null) {
            return;
        }

        Cubit finalCubitToReequip = cubitToReequip;

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }

            if (plugin.getPlayerProfileManager() == null) {
                return;
            }

            PlayerProfile currentProfile = plugin.getPlayerProfileManager()
                    .getProfileOf(player.getUniqueId());

            if (currentProfile == null || currentProfile.getActiveCubitEntity() == null) {
                return;
            }

            currentProfile.equipActiveCubit(plugin, player, finalCubitToReequip);
            }, 2L);
    }
}