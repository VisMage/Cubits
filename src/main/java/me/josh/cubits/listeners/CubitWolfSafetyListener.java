package me.josh.cubits.listeners;

import me.josh.cubits.cubitentity.CubitEntityPositioning;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityTeleportEvent;
import me.josh.cubits.Main;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.persistence.PersistentDataType;

public class CubitWolfSafetyListener implements Listener {
    private final Main plugin;
    private final NamespacedKey cubitUuidKey;

    public CubitWolfSafetyListener(Main plugin) {
        this.plugin = plugin;
        this.cubitUuidKey = new NamespacedKey(plugin, "cubitUUID");
    }

    @EventHandler(ignoreCancelled = true)
    public void onCubitWolfTarget(EntityTargetLivingEntityEvent event) {
        if (!(event.getEntity() instanceof Wolf wolf)) {
            return;
        }

        if (!isCubitEntity(wolf)) {
            return;
        }

        event.setCancelled(true);
        wolf.setTarget(null);
        wolf.setSitting(false);
    }

    @EventHandler(ignoreCancelled = true)
    public void onCubitWolfDamage(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();

        if (!(damager instanceof Wolf wolf)) {
            return;
        }

        if (!isCubitEntity(wolf)) {
            return;
        }

        event.setCancelled(true);
        wolf.setTarget(null);
        wolf.setSitting(false);
    }

    @EventHandler(ignoreCancelled = true)
    public void onCubitWolfGetsHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Wolf wolf)) {
            return;
        }

        if (!isCubitEntity(wolf)) {
            return;
        }

        wolf.setTarget(null);
        wolf.setSitting(false);
    }

    /**
     * Vanilla tamed wolves teleport to a random spot around their owner, often right in front
     * of them. Cubit wolves use CubitFollowGoal instead; if a vanilla teleport still happens
     * (e.g. the custom AI could not be installed), redirect it to a spot behind the owner.
     */
    @EventHandler(ignoreCancelled = true)
    public void onCubitWolfTeleport(EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof Wolf wolf) || !isCubitEntity(wolf)) {
            return;
        }

        if (!(wolf.getOwner() instanceof Player owner) || !owner.isOnline()) {
            return;
        }

        if (event.getTo() == null || !owner.getWorld().equals(event.getTo().getWorld())) {
            return;
        }

        event.setTo(CubitEntityPositioning.findSafeSpotBehind(owner, CubitEntityPositioning.FOLLOW_DISTANCE));
    }

    private boolean isCubitEntity(Entity entity) {
        if (entity == null) {
            return false;
        }

        return entity.getPersistentDataContainer().has(
                cubitUuidKey,
                PersistentDataType.STRING
        );
    }
}