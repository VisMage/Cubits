package me.josh.cubits.npcs;

import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;
import org.bukkit.ChatColor;
import org.bukkit.Sound;

public final class NpcDialogueActions {
    private NpcDialogueActions() {
    }

    public static NpcDialogueEndAction none() {
        return context -> {
        };
    }

    public static NpcDialogueEndAction markFlag(String flag) {
        return context -> {
            if (context.getProfile() != null) {
                context.getProfile().addNpcDialogueFlag(flag);
            }
        };
    }

    public static NpcDialogueEndAction giveCoins(int amount) {
        return context -> {
            if (context.getProfile() == null || context.getPlayer() == null || amount <= 0) {
                return;
            }

            context.getProfile().addMiniGameTokens(MiniGameToken.COINS, amount);

            context.getPlayer().sendMessage(
                    ChatColor.GOLD + "You received "
                            + amount
                            + " coins!"
            );

            context.getPlayer().playSound(
                    context.getPlayer().getLocation(),
                    Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                    1.0F,
                    1.25F
            );
        };
    }

    public static NpcDialogueEndAction giveItem(ItemBase itemBase, int amount) {
        return context -> {
            if (context.getProfile() == null
                    || context.getPlayer() == null
                    || itemBase == null
                    || amount <= 0) {
                return;
            }

            context.getProfile().addCubitItem(itemBase, amount);

            context.getPlayer().sendMessage(
                    ChatColor.LIGHT_PURPLE + "You received "
                            + ChatColor.WHITE + amount
                            + "x "
                            + itemBase.getName()
                            + ChatColor.LIGHT_PURPLE + "!"
            );

            context.getPlayer().playSound(
                    context.getPlayer().getLocation(),
                    Sound.ENTITY_ITEM_PICKUP,
                    1.0F,
                    1.0F
            );
        };
    }

    public static NpcDialogueEndAction compound(NpcDialogueEndAction... actions) {
        return context -> {
            if (actions == null) {
                return;
            }

            for (NpcDialogueEndAction action : actions) {
                if (action != null) {
                    action.run(context);
                }
            }
        };
    }
}