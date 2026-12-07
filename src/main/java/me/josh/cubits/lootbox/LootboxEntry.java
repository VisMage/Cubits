package me.josh.cubits.lootbox;

import me.josh.cubits.playerdata.PlayerProfile;

public interface LootboxEntry {
    void obtain(PlayerProfile profile);

    String getRewardName();
}