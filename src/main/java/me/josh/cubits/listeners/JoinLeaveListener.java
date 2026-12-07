package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class JoinLeaveListener implements Listener {
    private final Main plugin;
    public JoinLeaveListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        profile.ensureDefaults();

        Cubit lastEquippedCubit = profile.getLastEquippedCubit();

        if (lastEquippedCubit != null) {
            profile.equipActiveCubit(plugin, player, lastEquippedCubit);
        }

        profile.setTradeReady(false);
        profile.setTreasureTrackerStep(0);
    }


    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        PlayerProfile profile =
                plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        CubitEntity activeCubitEntity = profile.getActiveCubitEntity();

        if (activeCubitEntity != null && activeCubitEntity.getCubit() != null) {
            activeCubitEntity.DespawnCubit();
        }

        profile.setTradeReady(false);
        profile.setTreasureTrackerStep(0);
    }


}
