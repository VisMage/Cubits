package me.josh.cubits.fishing;

import me.josh.cubits.Main;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.items.ObtainTreat;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerStat;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerFishEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class FishingBaitManager {
    private static final List<ItemBase> BAIT_ITEMS = List.of(
            ItemBase.BAIT_DEEPSEA,
            ItemBase.BAIT_TROPICAL
    );

    private FishingBaitManager() {
    }

    public static List<ItemBase> getBaitItems() {
        return BAIT_ITEMS;
    }

    public static boolean isFishingBait(ItemBase itemBase) {
        if (itemBase == null) {
            return false;
        }

        return getBaitByIdentifier(itemBase.getIdentifier()) != null;
    }

    public static ItemBase getBaitByIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        for (ItemBase bait : BAIT_ITEMS) {
            if (bait == null || bait.getIdentifier() == null) {
                continue;
            }

            if (bait.getIdentifier().equalsIgnoreCase(identifier)) {
                return bait;
            }
        }

        return null;
    }

    public static List<CubitItemStack> getOwnedBaitStacks(PlayerProfile profile) {
        List<CubitItemStack> ownedBait = new ArrayList<>();

        if (profile == null) {
            return ownedBait;
        }

        for (ItemBase bait : BAIT_ITEMS) {
            if (bait == null) {
                continue;
            }

            CubitItemStack stack = profile.getCubitItemByIdentifier(bait.getIdentifier());

            if (stack != null && stack.getAmount() > 0) {
                ownedBait.add(stack);
            }
        }

        return ownedBait;
    }

    public static ItemBase getUsableEquippedBait(PlayerProfile profile) {
        if (profile == null) {
            return null;
        }

        ItemBase bait = getBaitByIdentifier(profile.getEquippedFishingBaitIdentifier());

        if (bait == null) {
            profile.clearEquippedFishingBait();
            return null;
        }

        CubitItemStack stack = profile.getCubitItemByIdentifier(bait.getIdentifier());

        if (stack == null || stack.getAmount() <= 0) {
            profile.clearEquippedFishingBait();
            return null;
        }

        return bait;
    }

    public static boolean isEquipped(PlayerProfile profile, ItemBase bait) {
        if (profile == null || bait == null || bait.getIdentifier() == null) {
            return false;
        }

        String equippedIdentifier = profile.getEquippedFishingBaitIdentifier();

        return equippedIdentifier != null
                && equippedIdentifier.equalsIgnoreCase(bait.getIdentifier());
    }

    public static void consumeEquippedBait(Player player, PlayerProfile profile, ItemBase bait) {
        if (player == null || profile == null || bait == null) {
            return;
        }

        profile.removeCubitItem(bait, 1);

        CubitItemStack remainingStack = profile.getCubitItemByIdentifier(bait.getIdentifier());

        if (remainingStack == null || remainingStack.getAmount() <= 0) {
            profile.clearEquippedFishingBait();

            player.sendMessage(
                    ChatColor.GRAY + "You used your last "
                            + ChatColor.AQUA + bait.getName()
                            + ChatColor.GRAY + "."
            );

            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.8F, 1.2F);
        }
    }

    public static void applyBaitEffect(
            Main plugin,
            Player player,
            PlayerProfile profile,
            ItemBase bait,
            PlayerFishEvent event
    ) {
        if (plugin == null || player == null || profile == null || bait == null || event == null) {
            return;
        }

        switch (bait.getIdentifier()) {
            case "BAIT_DEEPSEA" -> applyDeepseaBait(plugin, player, profile, event);
            case "BAIT_TROPICAL" -> applyTropicalBait(plugin, player, profile, event);
            default -> {
                // Unknown bait. No effect.
            }
        }
    }

    private static void applyDeepseaBait(
            Main plugin,
            Player player,
            PlayerProfile profile,
            PlayerFishEvent event
    ) {
        event.setExpToDrop(Math.max(0, event.getExpToDrop()) + 2);
        profile.addStats(PlayerStat.FISHING, 15);

        if (roll(0.15D)) {
            ItemBase bonusFish = ThreadLocalRandom.current().nextBoolean()
                    ? ItemBase.FISH_CARP
                    : ItemBase.FISH_MOONFISH;

            new ObtainTreat(plugin).GiveTreat(player, bonusFish);

            player.sendMessage(
                    ChatColor.DARK_AQUA + "Deepsea Bait "
                            + ChatColor.GRAY + "attracted an extra catch!"
            );

            player.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_SPLASH, 1.0F, 0.75F);
        }
    }

    private static void applyTropicalBait(
            Main plugin,
            Player player,
            PlayerProfile profile,
            PlayerFishEvent event
    ) {
        event.setExpToDrop(Math.max(0, event.getExpToDrop()) + 2);
        profile.addStats(PlayerStat.FISHING, 10);

        if (roll(0.15D)) {
            ItemBase bonusFish = ThreadLocalRandom.current().nextBoolean()
                    ? ItemBase.FISH_CHUB
                    : ItemBase.FISH_SUNFISH;

            new ObtainTreat(plugin).GiveTreat(player, bonusFish);

            player.sendMessage(
                    ChatColor.YELLOW + "Tropical Bait "
                            + ChatColor.GRAY + "attracted an extra catch!"
            );

            player.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_SPLASH, 1.0F, 1.35F);
        }
    }

    private static boolean roll(double chance) {
        return ThreadLocalRandom.current().nextDouble() < chance;
    }
}