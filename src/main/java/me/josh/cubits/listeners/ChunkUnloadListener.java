package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;

public class ChunkUnloadListener implements Listener {
    private final Main plugin;

    public ChunkUnloadListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        if (plugin.getPlayerProfileManager() == null) {
            return;
        }

        Chunk unloadingChunk = event.getChunk();

        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerProfile profile =
                    plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());

            if (profile == null) {
                continue;
            }

            CubitEntity activeCubitEntity = profile.getActiveCubitEntity();

            if (activeCubitEntity == null || activeCubitEntity.getCubit() == null) {
                continue;
            }

            Wolf wolf = activeCubitEntity.getWolf();

            if (wolf == null || wolf.isDead()) {
                continue;
            }

            if (!wolf.getWorld().equals(unloadingChunk.getWorld())) {
                continue;
            }

            Chunk wolfChunk = wolf.getLocation().getChunk();

            if (wolfChunk.getX() != unloadingChunk.getX()
                    || wolfChunk.getZ() != unloadingChunk.getZ()) {
                continue;
            }

            if (!wolf.isTamed() || wolf.getOwner() == null) {
                continue;
            }

            if (!player.getUniqueId().equals(wolf.getOwner().getUniqueId())) {
                continue;
            }

            if (!wolf.getWorld().equals(player.getWorld())) {
                continue;
            }

            double distanceSquared = wolf.getLocation().distanceSquared(player.getLocation());

            if (distanceSquared > 80 * 80) {
                activeCubitEntity.EquipCubit(
                        plugin,
                        player,
                        activeCubitEntity.getCubit()
                );
            }
        }
    }
}