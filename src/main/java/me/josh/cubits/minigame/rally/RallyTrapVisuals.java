package me.josh.cubits.minigame.rally;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

/** Display entities for traps. They are never saved with the world (setPersistent(false)). */
final class RallyTrapVisuals {

    private RallyTrapVisuals() {
    }

    static Entity spawn(RallyTrap.Kind kind, Location location) {
        if (location.getWorld() == null) {
            return null;
        }

        return switch (kind) {
            case SPIKE_MINE -> flat(location, Material.CACTUS, 0.5f, 0.35f);
            case GOO -> flat(location, Material.SLIME_BLOCK, 1.6f, 0.08f);
            case FROST -> flat(location, Material.BLUE_ICE, 1.8f, 0.06f);
            case BOUNCE_PAD -> flat(location, Material.WHITE_WOOL, 1.2f, 0.2f);
            case FAKE_CRATE -> location.getWorld().spawn(location.clone().add(0, 0.5, 0), ItemDisplay.class, display -> {
                display.setPersistent(false);
                display.setItemStack(new ItemStack(Material.CHEST));
                display.setBillboard(Display.Billboard.VERTICAL);
            });
            case POLLEN -> null;
        };
    }

    private static Entity flat(Location location, Material material, float width, float height) {
        Location spot = location.clone();
        spot.setPitch(0);
        spot.setYaw(0);

        return location.getWorld().spawn(spot, BlockDisplay.class, display -> {
            display.setPersistent(false);
            display.setBlock(material.createBlockData());
            display.setTransformation(new Transformation(
                    new Vector3f(-width / 2f, 0.01f, -width / 2f),
                    new AxisAngle4f(),
                    new Vector3f(width, height, width),
                    new AxisAngle4f()));
        });
    }
}
