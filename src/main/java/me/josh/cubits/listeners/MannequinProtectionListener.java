package me.josh.cubits.listeners;

import me.josh.cubits.npcs.NpcDialogueRegistry;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class MannequinProtectionListener implements Listener {
    @EventHandler(priority = EventPriority.LOWEST)
    public void onProtectedMannequinDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();

        if (!isProtectedMannequin(entity)) {
            return;
        }

        event.setCancelled(true);
        stopMovement(entity);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onProtectedMannequinDamageByEntity(EntityDamageByEntityEvent event) {
        Entity damagedEntity = event.getEntity();

        if (!isProtectedMannequin(damagedEntity)) {
            return;
        }

        event.setCancelled(true);
        stopMovement(damagedEntity);

        Entity damager = event.getDamager();

        if (damager instanceof Projectile projectile && isPlayerShotProjectile(projectile)) {
            projectile.remove();
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onProjectileHitProtectedMannequin(ProjectileHitEvent event) {
        Entity hitEntity = event.getHitEntity();

        if (!isProtectedMannequin(hitEntity)) {
            return;
        }

        Projectile projectile = event.getEntity();

        if (isPlayerShotProjectile(projectile)) {
            projectile.remove();
        }

        stopMovement(hitEntity);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        ArmorStand armorStand = event.getRightClicked();

        if (!isProtectedMannequin(armorStand)) {
            return;
        }

        event.setCancelled(true);
        stopMovement(armorStand);
    }

    private boolean isProtectedMannequin(Entity entity) {
        if (entity == null) {
            return false;
        }

        if (NpcDialogueRegistry.hasRegisteredDialogue(entity)) {
            return true;
        }

        /*
         * Extra fallback tags in case you have decorative mannequins
         * that are not registered as dialogue NPCs.
         */
        return entity.getScoreboardTags().contains("mannequin")
                || entity.getScoreboardTags().contains("npc")
                || entity.getScoreboardTags().contains("cubits_npc")
                || entity.getScoreboardTags().contains("protected_mannequin");
    }

    private boolean isPlayerShotProjectile(Projectile projectile) {
        if (projectile == null) {
            return false;
        }

        ProjectileSource shooter = projectile.getShooter();

        return shooter instanceof Player;
    }

    private void stopMovement(Entity entity) {
        if (entity == null) {
            return;
        }

        entity.setVelocity(new Vector(0, 0, 0));

        if (entity instanceof ArmorStand armorStand) {
            armorStand.setGravity(false);
            armorStand.setInvulnerable(true);
        }
    }
}