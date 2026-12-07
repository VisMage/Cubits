package me.josh.cubits.npcs;

import org.bukkit.ChatColor;
import org.bukkit.Sound;

import java.util.ArrayList;
import java.util.List;

public class NpcDialogue {
    private final String npcName;
    private final List<NpcDialogueLine> lines;
    private final long lineDelayTicks;
    private final NpcDialogueCondition condition;
    private final NpcDialogueEndAction endAction;

    private NpcDialogue(Builder builder) {
        this.npcName = builder.npcName;
        this.lines = builder.lines;
        this.lineDelayTicks = builder.lineDelayTicks;
        this.condition = builder.condition;
        this.endAction = builder.endAction;
    }

    public String getNpcName() {
        return npcName;
    }

    public List<NpcDialogueLine> getLines() {
        return lines;
    }

    public long getLineDelayTicks() {
        return lineDelayTicks;
    }

    public boolean passes(NpcDialogueContext context) {
        return condition == null || condition.passes(context);
    }

    public void runEndAction(NpcDialogueContext context) {
        if (endAction != null) {
            endAction.run(context);
        }
    }

    public static Builder builder(String npcName) {
        return new Builder(npcName);
    }

    public static class Builder {
        private final String npcName;
        private final List<NpcDialogueLine> lines = new ArrayList<>();

        private long lineDelayTicks = 45L;
        private Sound defaultSound = Sound.ENTITY_VILLAGER_AMBIENT;
        private float defaultVolume = 1.0F;
        private float defaultPitch = 1.0F;

        private NpcDialogueCondition condition;
        private NpcDialogueEndAction endAction;

        private Builder(String npcName) {
            this.npcName = npcName;
        }

        public Builder line(String message) {
            lines.add(new NpcDialogueLine(
                    formatLine(npcName, message),
                    defaultSound,
                    defaultVolume,
                    defaultPitch
            ));

            return this;
        }

        public Builder line(String message, Sound sound, float volume, float pitch) {
            lines.add(new NpcDialogueLine(
                    formatLine(npcName, message),
                    sound,
                    volume,
                    pitch
            ));

            return this;
        }

        public Builder lineDelayTicks(long lineDelayTicks) {
            this.lineDelayTicks = Math.max(1L, lineDelayTicks);
            return this;
        }

        public Builder defaultSound(Sound sound) {
            if (sound != null) {
                this.defaultSound = sound;
            }

            return this;
        }

        public Builder defaultVolume(float defaultVolume) {
            this.defaultVolume = defaultVolume;
            return this;
        }

        public Builder defaultPitch(float defaultPitch) {
            this.defaultPitch = defaultPitch;
            return this;
        }

        public Builder condition(NpcDialogueCondition condition) {
            this.condition = condition;
            return this;
        }

        public Builder endAction(NpcDialogueEndAction endAction) {
            this.endAction = endAction;
            return this;
        }

        public NpcDialogue build() {
            return new NpcDialogue(this);
        }

        private String formatLine(String npcName, String message) {
            return ChatColor.GOLD + npcName
                    + ChatColor.DARK_GRAY + " > "
                    + ChatColor.WHITE + message;
        }
    }
}