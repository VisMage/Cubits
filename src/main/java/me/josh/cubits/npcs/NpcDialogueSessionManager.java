package me.josh.cubits.npcs;

import me.josh.cubits.Main;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class NpcDialogueSessionManager {
    private static final Set<UUID> PLAYERS_IN_DIALOGUE = ConcurrentHashMap.newKeySet();

    private NpcDialogueSessionManager() {
    }

    public static boolean isInDialogue(Player player) {
        return player != null && PLAYERS_IN_DIALOGUE.contains(player.getUniqueId());
    }

    public static boolean begin(Player player) {
        return player != null && PLAYERS_IN_DIALOGUE.add(player.getUniqueId());
    }

    public static void end(Player player) {
        if (player != null) {
            PLAYERS_IN_DIALOGUE.remove(player.getUniqueId());
        }
    }

    public static void playDialogue(
            Main plugin,
            NpcDialogueContext context,
            NpcDialogue dialogue
    ) {
        if (plugin == null
                || context == null
                || context.getPlayer() == null
                || dialogue == null) {
            return;
        }

        Player player = context.getPlayer();

        if (!begin(player)) {
            return;
        }

        if (dialogue.getLines().isEmpty()) {
            try {
                dialogue.runEndAction(context);
            } finally {
                end(player);
            }

            return;
        }

        new BukkitRunnable() {
            private int index = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    end(player);
                    cancel();
                    return;
                }

                if (index >= dialogue.getLines().size()) {
                    try {
                        dialogue.runEndAction(context);
                    } finally {
                        end(player);
                        cancel();
                    }

                    return;
                }

                NpcDialogueLine line = dialogue.getLines().get(index);

                player.sendMessage(line.getMessage());

                if (line.getSound() != null) {
                    player.playSound(
                            player.getLocation(),
                            line.getSound(),
                            line.getVolume(),
                            line.getPitch()
                    );
                }

                index++;
            }
        }.runTaskTimer(plugin, 0L, dialogue.getLineDelayTicks());
    }
}