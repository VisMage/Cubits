package me.josh.cubits.lootbox;

import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.PlayerProfile;

public class ItemLootboxEntry implements LootboxEntry {
    private final ItemBase itemBase;
    private final int amount;

    public ItemLootboxEntry(ItemBase itemBase, int amount) {
        this.itemBase = itemBase;
        this.amount = amount;
    }

    @Override
    public void obtain(PlayerProfile profile) {
        if (profile == null || itemBase == null || amount <= 0) {
            return;
        }

        profile.addCubitItem(itemBase, amount);
    }

    @Override
    public String getRewardName() {
        if (itemBase == null) {
            return "Unknown Item";
        }

        return amount + "x " + itemBase.getName();
    }

    public ItemBase getItemBase() {
        return itemBase;
    }

    public int getAmount() {
        return amount;
    }
}