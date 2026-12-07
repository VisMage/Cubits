package me.josh.cubits.playerdata;

import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.items.ItemType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CubitPlayerInventory implements Serializable {
    private static final long serialVersionUID = 2;

    private List<CubitItemStack> inventory;

    /*
     * SAVE SAFETY: stacks whose item identifier is no longer known are parked here
     * instead of being deleted. This field is new; saves written before it existed
     * load with it as null, which sanitize() turns into an empty list. Older plugin
     * builds that read a newer save simply ignore this field.
     */
    private List<CubitItemStack> unresolvedItems;

    public CubitPlayerInventory() {
        this.inventory = new ArrayList<>();
    }

    public void sanitize() {
        if (inventory == null) {
            inventory = new ArrayList<>();
        } else if (inventory.getClass() != ArrayList.class) {
            inventory = new ArrayList<>(inventory);
        }

        if (unresolvedItems == null) {
            unresolvedItems = new ArrayList<>();
        }

        List<CubitItemStack> resolvedAgain = new ArrayList<>();

        // Items that were unknown when loaded but exist again (e.g. the item was re-added).
        unresolvedItems.removeIf(stack -> {
            if (stack == null) {
                return true;
            }

            if (stack.getItemBase() != null) {
                resolvedAgain.add(stack);
                return true;
            }

            return !stack.isUnresolved();
        });

        // Move unknown items out of the live inventory instead of deleting them.
        inventory.removeIf(stack -> {
            if (stack != null && stack.isUnresolved()) {
                unresolvedItems.add(stack);
                return true;
            }

            return stack == null
                    || stack.getItemBase() == null
                    || stack.getAmount() <= 0;
        });

        for (CubitItemStack stack : resolvedAgain) {
            if (stack.getAmount() > 0) {
                mergeIntoInventory(stack.getItemBase(), stack.getAmount());
            }
        }
    }

    private void mergeIntoInventory(ItemBase itemBase, int amount) {
        String identifier = itemBase.getIdentifier();

        for (CubitItemStack stack : inventory) {
            ItemBase stackItem = stack.getItemBase();

            if (stackItem != null && identifier != null && identifier.equals(stackItem.getIdentifier())) {
                long merged = (long) stack.getAmount() + amount;
                stack.setAmount(merged > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) merged);
                return;
            }
        }

        inventory.add(new CubitItemStack(itemBase, amount));
    }

    /**
     * Stacks from the save file whose item no longer exists. Kept so they are never lost.
     */
    public List<CubitItemStack> getUnresolvedItems() {
        sanitize();
        return Collections.unmodifiableList(unresolvedItems);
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