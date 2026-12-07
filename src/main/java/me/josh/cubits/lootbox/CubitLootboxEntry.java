package me.josh.cubits.lootbox;

import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.playerdata.PlayerProfile;

public class CubitLootboxEntry implements LootboxEntry {
    private final CubitBase cubitBase;

    public CubitLootboxEntry(CubitBase cubitBase) {
        this.cubitBase = cubitBase;
    }

    @Override
    public void obtain(PlayerProfile profile) {
        if (profile == null || cubitBase == null) {
            return;
        }

        profile.addCubit(cubitBase);
    }

    @Override
    public String getRewardName() {
        if (cubitBase == null) {
            return "Unknown Cubit";
        }

        return cubitBase.getName();
    }

    public CubitBase getCubitBase() {
        return cubitBase;
    }
}