package me.josh.cubits.playerdata;

public enum PlayerStat {
    FARMING("Farming"),
    FORAGING("Foraging"),
    ADVENTURING("Combat"),
    MINING("Mining"),
    FISHING("Fishing"),
    MAGIC("Magic"),
    ALCHEMY("Alchemy"),
    CRAFTING("Crafting"),
    COOKING("Cooking"),
    SLAYER("Slayer"),
    AGILITY("Agility");

    private final String displayName;

    PlayerStat(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}