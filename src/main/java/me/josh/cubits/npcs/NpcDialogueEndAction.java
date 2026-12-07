package me.josh.cubits.npcs;

@FunctionalInterface
public interface NpcDialogueEndAction {
    void run(NpcDialogueContext context);
}