package me.josh.cubits.minigame.rally.ability;

/** The six shared ability shapes. Each family's ability is a flavored version of one of these. */
public enum AbilityTemplate {
    DASH(240),
    LEAP(200),
    TRAP(300),
    DEBUFF(300),
    SHIELD(300),
    DISRUPT(360);

    private final int baseCooldownTicks;

    AbilityTemplate(int baseCooldownTicks) {
        this.baseCooldownTicks = baseCooldownTicks;
    }

    public int getBaseCooldownTicks() {
        return baseCooldownTicks;
    }
}
