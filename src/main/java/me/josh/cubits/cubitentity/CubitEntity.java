package me.josh.cubits.cubitentity;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.persistence.PersistentDataType;

public class CubitEntity {
    private Cubit cubit;
    private ArmorStand armorStand;
    private Wolf wolf;

    public CubitEntity() {
    }

    public void EquipCubit(Main plugin, Player player, Cubit cubit) {
        EquipCubit(plugin, player, cubit, CubitEntityPositioning.getBehindPlayer(player));
    }

    public void EquipCubit(Main plugin, Player player, Cubit cubit, Location spawnLocation) {
        DespawnCubit();

        if (plugin == null || player == null || cubit == null) {
            return;
        }

        this.cubit = cubit;

        if (!CubitEntityWorldRules.canSpawnCubitEntity(player.getWorld())) {
            return;
        }

        Location location = spawnLocation == null
                ? CubitEntityPositioning.getBehindPlayer(player)
                : spawnLocation.clone();

        location.setWorld(player.getWorld());

        NamespacedKey cubitUuidKey = new NamespacedKey(plugin, "cubitUUID");

        wolf = player.getWorld().spawn(spawnLocation, Wolf.class);
        wolf.setOwner(player);
        wolf.setMaxHealth(1000.0D);
        wolf.setHealth(1000.0D);
        wolf.setInvisible(true);
        wolf.setInvulnerable(true);
        wolf.setSilent(true);
        wolf.setPersistent(false);
        makeWolfPassive();

        wolf.getPersistentDataContainer().set(cubitUuidKey, PersistentDataType.STRING, cubit.getUuid().toString());

        armorStand = player.getWorld().spawn(getArmorStandLocation(spawnLocation), ArmorStand.class);
        armorStand.setGravity(false);
        armorStand.setVisible(false);
        armorStand.setInvulnerable(true);
        armorStand.setPersistent(false);

        armorStand.getPersistentDataContainer().set(cubitUuidKey, PersistentDataType.STRING, cubit.getUuid().toString());

        applyCubitScale();
        SetCubitHead();
    }


    private void makeWolfPassive() {
        if (wolf == null) {
            return;
        }

        wolf.setTarget(null);
        wolf.setSitting(false);
        wolf.setCollidable(false);
    }


    public void teleportBehind(Player player) {
        if (player == null || wolf == null || wolf.isDead()) {
            return;
        }

        teleportTo(CubitEntityPositioning.getBehindPlayer(player));
    }

    public void teleportTo(Location location) {
        if (location == null || wolf == null || wolf.isDead()) {
            return;
        }

        wolf.teleport(location);

        if (armorStand != null && !armorStand.isDead()) {
            armorStand.teleport(getArmorStandLocation(location));
        }
    }

    public Location getVisualLocation() {
        if (armorStand != null && !armorStand.isDead()) {
            return armorStand.getLocation().clone().add(0.0D, 1.0D, 0.0D);
        }

        if (wolf != null && !wolf.isDead()) {
            return wolf.getLocation().clone().add(0.0D, 1.0D, 0.0D);
        }

        return null;
    }

    private Location getArmorStandLocation(Location baseLocation) {
        return baseLocation.clone().add(0.0D, -0.5D, 0.0D);
    }

    private void applyCubitScale() {
        if (armorStand == null || cubit == null) {
            return;
        }

        AttributeInstance scaleAttribute = armorStand.getAttribute(Attribute.SCALE);

        if (scaleAttribute == null) {
            return;
        }

        if (cubit.getSize() == 2) {
            scaleAttribute.setBaseValue(2.0D);
        } else if (cubit.getSize() == 3) {
            scaleAttribute.setBaseValue(3.0D);
        }
    }

    public void SetCubitHead() {
        if (armorStand == null || cubit == null || cubit.getCubitBase() == null) {
            return;
        }

        if (armorStand.getEquipment() == null) {
            return;
        }

        String skin = cubit.getAltSkin() == null
                ? cubit.getCubitBase().getDefaultSkin()
                : cubit.getAltSkin();

        armorStand.getEquipment().setHelmet(CreateHead.createHead(skin));
    }

    public void UnequipCubit(PlayerProfile profile) {
        if (profile != null) {
            profile.setLastEquippedCubit(null);
        }

        cubit = null;
        DespawnCubit();
    }

    public void DespawnCubit() {
        if (wolf != null) {
            wolf.remove();
            wolf = null;
        }

        if (armorStand != null) {
            armorStand.remove();
            armorStand = null;
        }
    }

    public boolean isActive() {
        return wolf != null
                && !wolf.isDead()
                && armorStand != null
                && !armorStand.isDead()
                && cubit != null;
    }

    public Cubit getCubit() {
        return cubit;
    }

    public ArmorStand getArmorStand() {
        return armorStand;
    }

    public Wolf getWolf() {
        return wolf;
    }
}