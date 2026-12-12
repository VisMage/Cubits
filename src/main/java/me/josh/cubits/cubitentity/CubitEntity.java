package me.josh.cubits.cubitentity;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.persistence.PersistentDataType;

public class CubitEntity {
    private Cubit cubit;
    private ArmorStand armorStand;
    private Wolf wolf;
    /** Small clickable box at the Cubit's head, used for petting/feeding/summary. */
    private Interaction interaction;

    private static final float INTERACTION_SIZE = 0.6F;

    public CubitEntity() {
    }

    public void EquipCubit(Main plugin, Player player, Cubit cubit) {
        EquipCubit(plugin, player, cubit,
                CubitEntityPositioning.findSafeSpotBehind(player, CubitEntityPositioning.FOLLOW_DISTANCE));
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
                ? CubitEntityPositioning.findSafeSpotBehind(player, CubitEntityPositioning.FOLLOW_DISTANCE)
                : spawnLocation.clone();

        location.setWorld(player.getWorld());

        NamespacedKey cubitUuidKey = new NamespacedKey(plugin, "cubitUUID");

        wolf = player.getWorld().spawn(location, Wolf.class);
        wolf.setOwner(player);
        wolf.setMaxHealth(1000.0D);
        wolf.setHealth(1000.0D);
        wolf.setInvisible(true);
        wolf.setInvulnerable(true);
        wolf.setSilent(true);
        wolf.setPersistent(false);
        /*
         * The wolf is only the Cubit's "legs" (pathfinding). It is invisible anyway, so hide it
         * from every client: players are no longer pushed by it, and their clicks go straight
         * through it to the blocks behind.
         */
        wolf.setVisibleByDefault(false);
        makeWolfPassive();
        installFollowAi(plugin, player);

        wolf.getPersistentDataContainer().set(cubitUuidKey, PersistentDataType.STRING, cubit.getUuid().toString());

        armorStand = player.getWorld().spawn(getArmorStandLocation(location), ArmorStand.class);
        armorStand.setGravity(false);
        armorStand.setVisible(false);
        armorStand.setInvulnerable(true);
        armorStand.setPersistent(false);
        // Marker = no hitbox: it can't block block placement or catch the player's clicks.
        armorStand.setMarker(true);

        armorStand.getPersistentDataContainer().set(cubitUuidKey, PersistentDataType.STRING, cubit.getUuid().toString());

        interaction = player.getWorld().spawn(getInteractionLocation(getArmorStandLocation(location)), Interaction.class);
        interaction.setInteractionWidth(INTERACTION_SIZE);
        interaction.setInteractionHeight(INTERACTION_SIZE);
        interaction.setResponsive(true);
        interaction.setPersistent(false);
        interaction.getPersistentDataContainer().set(cubitUuidKey, PersistentDataType.STRING, cubit.getUuid().toString());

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

    /**
     * Swap all vanilla wolf behaviour (follow-owner with its "teleport next to owner",
     * wandering, begging, attacking) for CubitFollowGoal, which loosely wanders near the player.
     */
    private void installFollowAi(Main plugin, Player player) {
        if (wolf == null) {
            return;
        }

        try {
            Bukkit.getMobGoals().removeAllGoals(wolf);
            Bukkit.getMobGoals().addGoal(wolf, 1, new CubitFollowGoal(plugin, wolf, player.getUniqueId()));
        } catch (Throwable t) {
            // Non-Paper server or changed API: keep vanilla follow AI rather than a frozen Cubit.
            plugin.getLogger().warning("Could not install Cubit follow AI, using vanilla wolf AI: " + t);
        }
    }


    public void teleportBehind(Player player) {
        if (player == null || wolf == null || wolf.isDead()) {
            return;
        }

        teleportTo(CubitEntityPositioning.findSafeSpotBehind(player, CubitEntityPositioning.FOLLOW_DISTANCE));
    }

    public void teleportTo(Location location) {
        if (location == null || wolf == null || wolf.isDead()) {
            return;
        }

        wolf.teleport(location);

        if (armorStand != null && !armorStand.isDead()) {
            armorStand.teleport(getArmorStandLocation(location));
        }

        moveInteraction(location);
    }

    /** Keep the clickable head box on the Cubit. Called from teleports and the Animator. */
    public void moveInteraction(Location wolfLocation) {
        if (interaction != null && !interaction.isDead() && wolfLocation != null) {
            interaction.teleport(getInteractionLocation(getArmorStandLocation(wolfLocation)));
        }
    }

    /** Same as moveInteraction, but from the armor stand position (keeps the idle bob in sync). */
    public void moveInteractionToArmorStand(Location armorStandLocation) {
        if (interaction != null && !interaction.isDead() && armorStandLocation != null) {
            interaction.teleport(getInteractionLocation(armorStandLocation));
        }
    }

    private double getScale() {
        return cubit == null ? 1.0D : Math.max(1, cubit.getSize());
    }

    /**
     * The head (helmet) of a standing armor stand sits roughly 1.45 to 2.0 blocks above its
     * feet, times its scale. The interaction box starts at its bottom-centre.
     */
    private Location getInteractionLocation(Location armorStandLocation) {
        double scale = getScale();
        return armorStandLocation.clone().add(0.0D, 1.45D * scale - 0.05D * scale, 0.0D);
    }

    /** Hide/show the clickable head box for the owner (hidden while they build). */
    public void setClickableFor(Main plugin, Player player, boolean clickable) {
        if (interaction == null || interaction.isDead() || player == null) {
            return;
        }

        boolean visible = player.canSee(interaction);

        if (clickable == visible) {
            return; // already right, don't resend entity packets
        }

        if (clickable) {
            player.showEntity(plugin, interaction);
        } else {
            player.hideEntity(plugin, interaction);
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

        if (interaction != null && cubit.getSize() > 1) {
            interaction.setInteractionWidth(INTERACTION_SIZE * cubit.getSize());
            interaction.setInteractionHeight(INTERACTION_SIZE * cubit.getSize());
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

        if (interaction != null) {
            interaction.remove();
            interaction = null;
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

    public Interaction getInteraction() {
        return interaction;
    }
}