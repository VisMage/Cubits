package me.josh.cubits.npcs;

@FunctionalInterface
public interface NpcDialogueCondition {
    boolean passes(NpcDialogueContext context);
}
