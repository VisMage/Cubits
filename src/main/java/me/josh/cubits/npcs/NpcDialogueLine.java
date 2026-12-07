package me.josh.cubits.npcs;

import org.bukkit.Sound;

public class NpcDialogueLine {
    private final String message;
    private final Sound sound;
    private final float volume;
    private final float pitch;

    public NpcDialogueLine(String message, Sound sound, float volume, float pitch) {
        this.message = message;
        this.sound = sound;
        this.volume = volume;
        this.pitch = pitch;
    }

    public String getMessage() {
        return message;
    }

    public Sound getSound() {
        return sound;
    }

    public float getVolume() {
        return volume;
    }

    public float getPitch() {
        return pitch;
    }
}
