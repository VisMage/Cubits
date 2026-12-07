package me.josh.cubits.playerdata;

import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.items.ItemType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CubitPlayerInventory implements Serializable {
    private static final long serialVersionUID = 2;

    private List<CubitItemStack> inventory;

    public CubitPlayerInventory() {
        this.inventory = new ArrayList<>();
    }

    public void sanitize() {
        if (inventory == null) {
            inventory = new ArrayList<>();
            return;
        }

        inventory.removeIf(stack ->
                stack == null
                        || stack.getItemBase() == null
                        || stack.getAmount() <= 0
        );
    }

    public void addItem(ItemBase itemBase, int amount) {
        if (itemBase == null || amount <= 0) {
            return;
        }

        sanitize();

        String identifier = itemBase.getIdentifier();

        if (identifier == null || identifier.isBlank()) {
            return;
        }

        for (CubitItemStack stack : inventory) {
            ItemBase stackItem = stack.getItemBase();

            if (stackItem == null || stackItem.getIdentifier() == null) {
                continue;
            }

            if (stackItem.getIdentifier().equals(identifier)) {
                stack.setAmount(stack.getAmount() + amount);
                return;
            }
        }

        inventory.add(new CubitItemStack(itemBase, amount));
    }

    public void removeItem(ItemBase itemBase, int amount) {
        if (itemBase == null || amount <= 0) {
            return;
        }

        sanitize();

        String identifier = itemBase.getIdentifier();

        if (identifier == null || identifier.isBlank()) {
            return;
        }

        for (int i = 0; i < inventory.size(); i++) {
            CubitItemStack stack = inventory.get(i);
            ItemBase stackItem = stack.getItemBase();

            if (stackItem == null || stackItem.getIdentifier() == null) {
                continue;
            }

            if (!stackItem.getIdentifier().equals(identifier)) {
                continue;
            }

            int newAmount = stack.getAmount() - amount;

            if (newAmount <= 0) {
                inventory.remove(i);
            } else {
                stack.setAmount(newAmount);
            }

            return;
        }
    }

    public List<CubitItemStack> getByType(ItemType itemType) {
        List<CubitItemStack> matchingItems = new ArrayList<>();

        if (itemType == null) {
            return matchingItems;
        }

        sanitize();

        for (CubitItemStack stack : inventory) {
            ItemBase itemBase = stack.getItemBase();

            if (itemBase == null || itemBase.getItemType() == null) {
                continue;
            }

            if (itemBase.getItemType().equals(itemType)) {
                matchingItems.add(stack);
            }
        }

        return matchingItems;
    }

    public CubitItemStack getByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        sanitize();

        for (CubitItemStack stack : inventory) {
            ItemBase itemBase = stack.getItemBase();

            if (itemBase == null || itemBase.getIdentifier() == null) {
                continue;
            }

            if (itemBase.getIdentifier().equals(identifier)) {
                return stack;
            }
        }

        return null;
    }

    public boolean containsItem(ItemBase itemBase) {
        if (itemBase == null) {
            return false;
        }

        return getByIdentifier(itemBase.getIdentifier()) != null;
    }

    /**
     * Keep this only for old code compatibility.
     * Prefer containsItem().
     */
    public boolean contains(ItemBase itemBase) {
        return containsItem(itemBase);
    }

    public List<CubitItemStack> getInventory() {
        sanitize();
        return inventory;
    }
}