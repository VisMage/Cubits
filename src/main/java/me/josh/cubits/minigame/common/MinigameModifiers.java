package me.josh.cubits.minigame.common;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * Adds and removes temporary attribute modifiers for minigames.
 *
 * Base attribute values are never changed. Only modifiers whose key starts with
 * cubits:minigame_ are added, and {@link #removeAll(Player)} strips every one of them.
 */
public final class MinigameModifiers {

    private MinigameModifiers() {
    }

    /** Adds (or replaces) one temporary modifier. */
    public static void set(Player player, Attribute attribute, NamespacedKey key, double amount, AttributeModifier.Operation operation) {
        if (player == null || attribute == null || key == null) {
            return;
        }

        AttributeInstance instance = player.getAttribute(attribute);

        if (instance == null) {
            return;
        }

        remove(instance, key);

        if (amount == 0.0D || Double.isNaN(amount) || Double.isInfinite(amount)) {
            return;
        }

        instance.addModifier(new AttributeModifier(key, amount, operation, EquipmentSlotGroup.ANY));
    }

    public static void remove(Player player, Attribute attribute, NamespacedKey key) {
        if (player == null || attribute == null) {
            return;
        }

        AttributeInstance instance = player.getAttribute(attribute);

        if (instance != null) {
            remove(instance, key);
        }
    }

    /** Removes every cubits:minigame_ modifier from every attribute the player has. Returns how many were removed. */
    public static int removeAll(Player player) {
        if (player == null) {
            return 0;
        }

        int removed = 0;

        for (Attribute attribute : Registry.ATTRIBUTE) {
            AttributeInstance instance = player.getAttribute(attribute);

            if (instance == null) {
                continue;
            }

            List<AttributeModifier> toRemove = new ArrayList<>();

            for (AttributeModifier modifier : instance.getModifiers()) {
                if (MinigameKeys.isMinigameModifier(modifier.getKey())) {
                    toRemove.add(modifier);
                }
            }

            for (AttributeModifier modifier : toRemove) {
                instance.removeModifier(modifier);
                removed++;
            }
        }

        return removed;
    }

    private static void remove(AttributeInstance instance, NamespacedKey key) {
        List<AttributeModifier> toRemove = new ArrayList<>();

        for (AttributeModifier modifier : instance.getModifiers()) {
            if (key.equals(modifier.getKey())) {
                toRemove.add(modifier);
            }
        }

        for (AttributeModifier modifier : toRemove) {
            instance.removeModifier(modifier);
        }
    }
}
