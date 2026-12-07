package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.npcs.NpcDialogue;
import me.josh.cubits.npcs.NpcDialogueContext;
import me.josh.cubits.npcs.NpcDialogueRegistry;
import me.josh.cubits.npcs.NpcDialogueSessionManager;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NpcDialogueListener implements Listener {
    private static final long DUPLICATE_INTERACTION_WINDOW_MS = 250L;

    private final Main plugin;
    private final Map<UUID, Long> lastInteractionMillisByPlayer = new HashMap<>();

    public NpcDialogueListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClickNpc(PlayerInteractEntityEvent event) {
        handleNpcInteraction(event.getPlayer(), event.getRightClicked(), true);
    }

    @EventHandler
    public void onRightClickNpcAt(PlayerInteractAtEntityEvent event) {
        handleNpcInteraction(event.getPlayer(), event.getRightClicked(), true);
    }

    @EventHandler
    public void onLeftClickNpc(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }

        Entity npc = event.getEntity();

        if (!NpcDialogueRegistry.hasRegisteredDialogue(npc)) {
            return;
        }

        event.setCancelled(true);
        handleNpcInteraction(player, npc, false);
    }

    private void handleNpcInteraction(Player player, Entity npc, boolean rightClick) {
        if (player == null || npc == null) {
            return;
        }

        if (!NpcDialogueRegistry.hasRegisteredDialogue(npc)) {
            return;
        }

        if (isDuplicateInteraction(player)) {
            return;
        }

        if (NpcDialogueSessionManager.isInDialogue(player)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8F, 1.0F);
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            return;
        }

        NpcDialogueContext context = new NpcDialogueContext(
                plugin,
                player,
                profile,
                npc
        );

        NpcDialogue dialogue = NpcDialogueRegistry.getDialogueFor(npc, context);

        if (dialogue == null) {
            player.sendMessage(ChatColor.GRAY + "This NPC has nothing to say right now.");
            return;
        }

        NpcDialogueSessionManager.playDialogue(plugin, context, dialogue);
    }

    private boolean isDuplicateInteraction(Player player) {
        long now = System.currentTimeMillis();
        Long lastInteraction = lastInteractionMillisByPlayer.get(player.getUniqueId());

        if (lastInteraction != null
                && now - lastInteraction < DUPLICATE_INTERACTION_WINDOW_MS) {
            return true;
        }

        lastInteractionMillisByPlayer.put(player.getUniqueId(), now);
        return false;
    }
}