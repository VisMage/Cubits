package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitentity.CubitBuildPause;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.cubitentity.CubitEntityPositioning;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Item;
import org.bukkit.entity.Marker;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.BoundingBox;

/**
 * Keeps a following Cubit out of the way while building:
 * - blocks can be placed where the Cubit is standing,
 * - placing/breaking blocks starts a short "build pause" (Cubit waits behind you),
 * - a Cubit that ends up inside a freshly placed block is moved behind the player.
 */
public class CubitBuildListener implements Listener {
    private final Main plugin;
    private final NamespacedKey cubitUuidKey;

    public CubitBuildListener(Main plugin) {
        this.plugin = plugin;
        this.cubitUuidKey = new NamespacedKey(plugin, "cubitUUID");
    }

    /**
     * Vanilla refuses a placement when a mob (our invisible wolf) overlaps the block. If the
     * ONLY things in the way are Cubit entities, and the block could otherwise be placed there,
     * allow it.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onCanBuild(BlockCanBuildEvent event) {
        if (event.isBuildable() || event.getPlayer() == null) {
            return;
        }

        Block block = event.getBlock();

        if (!event.getBlockData().isSupported(block)) {
            return; // refused for another reason (e.g. torch on nothing)
        }

        BoundingBox blockBox = BoundingBox.of(block);
        boolean cubitInTheWay = false;

        for (Entity entity : block.getWorld().getNearbyEntities(blockBox)) {
            if (isCubitEntity(entity)) {
                cubitInTheWay = true;
                continue;
            }

            if (doesNotBlockBuilding(entity)
                    || (entity instanceof Player other && other.getGameMode() == GameMode.SPECTATOR)) {
                continue;
            }

            return; // a real mob/player/boat etc. is in the way: keep vanilla's answer
        }

        if (cubitInTheWay) {
            event.setBuildable(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        startBuildPause(player);

        CubitEntity cubitEntity = getCubitEntity(player);

        if (cubitEntity == null || cubitEntity.getWolf() == null) {
            return;
        }

        Wolf wolf = cubitEntity.getWolf();

        if (wolf.getWorld().equals(event.getBlockPlaced().getWorld())
                && wolf.getBoundingBox().overlaps(BoundingBox.of(event.getBlockPlaced()))) {
            cubitEntity.teleportTo(
                    CubitEntityPositioning.findSafeSpotBehind(player, CubitEntityPositioning.FOLLOW_DISTANCE)
            );
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        startBuildPause(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        CubitBuildPause.clear(event.getPlayer().getUniqueId());
    }

    private void startBuildPause(Player player) {
        CubitBuildPause.markBuilding(player.getUniqueId());

        CubitEntity cubitEntity = getCubitEntity(player);

        if (cubitEntity != null) {
            // While building, the Cubit's click box is hidden so it can't catch your clicks.
            cubitEntity.setClickableFor(plugin, player, CubitBuildPause.isClickable(player));
        }
    }

    private CubitEntity getCubitEntity(Player player) {
        if (plugin.getPlayerProfileManager() == null) {
            return null;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());

        if (profile == null || profile.getActiveCubitEntity() == null || !profile.getActiveCubitEntity().isActive()) {
            return null;
        }

        return profile.getActiveCubitEntity();
    }

    private boolean isCubitEntity(Entity entity) {
        return entity.getPersistentDataContainer().has(cubitUuidKey, PersistentDataType.STRING);
    }

    private static boolean doesNotBlockBuilding(Entity entity) {
        return entity instanceof Item
                || entity instanceof ExperienceOrb
                || entity instanceof Projectile
                || entity instanceof Display
                || entity instanceof Interaction
                || entity instanceof Marker;
    }
}
