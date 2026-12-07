package me.josh.cubits.npcs;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class NpcDialogueContext {
    private final Main plugin;
    private final Player player;
    private final PlayerProfile profile;
    private final Entity npc;

    public NpcDialogueContext(
            Main plugin,
            Player player,
            PlayerProfile profile,
            Entity npc
    ) {
        this.plugin = plugin;
        this.player = player;
        this.profile = profile;
        this.npc = npc;
    }

    public Main getPlugin() {
        return plugin;
    }

    public Player getPlayer() {
        return player;
    }

    public PlayerProfile getProfile() {
        return profile;
    }

    public Entity getNpc() {
        return npc;
    }
}
