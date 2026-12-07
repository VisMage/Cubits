package me.josh.cubits.commands;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.utils.PermissionUtil;
import me.josh.cubits.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.UUID;

public class ItemAmountCommand implements SubCommand {
    private static final String NAME = "ItemAmount";
    private static final String DESCRIPTION = "Sets, adds, or removes Cubit item amounts.";

    @Override
    public void executeCommand(Main plugin, Player player, String[] args) {
        if (!PermissionUtil.require(player, "cubits.admin")) {
            return;
        }

        if (args.length != 5) {
            Utils.msg(player, "&cUsage: /cb itemamount <player> <item_identifier> <set|add|remove> <amount>");
            return;
        }

        PlayerProfile targetProfile = findProfile(plugin, args[1]);

        if (targetProfile == null) {
            Utils.msg(player, "&cCould not find a player profile for: " + args[1]);
            return;
        }

        ItemBase itemBase = CubitDatabase.getAllItem(args[2]);

        if (itemBase == null) {
            Utils.msg(player, "&cInvalid item identifier: " + args[2]);
            return;
        }

        String action = args[3].toLowerCase(Locale.ROOT);

        int amount;

        try {
            amount = Integer.parseInt(args[4]);
        } catch (NumberFormatException e) {
            Utils.msg(player, "&cAmount must be a whole number.");
            return;
        }

        if (amount < 0) {
            Utils.msg(player, "&cAmount cannot be negative.");
            return;
        }

        int currentAmount = getCurrentAmount(targetProfile, itemBase);
        int newAmount;

        switch (action) {
            case "set" -> newAmount = amount;
            case "add" -> {
                long updated = (long) currentAmount + amount;
                newAmount = updated > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) updated;
            }
            case "remove" -> newAmount = Math.max(0, currentAmount - amount);
            default -> {
                Utils.msg(player, "&cAction must be set, add, or remove.");
                return;
            }
        }

        setItemAmount(targetProfile, itemBase, newAmount);

        Utils.msg(
                player,
                "&aSet "
                        + getProfileName(targetProfile)
                        + "'s "
                        + itemBase.getName()
                        + " amount to "
                        + newAmount
                        + "."
        );
    }

    private PlayerProfile findProfile(Main plugin, String input) {
        if (plugin == null
                || plugin.getPlayerProfileManager() == null
                || input == null
                || input.isBlank()) {
            return null;
        }

        Player onlinePlayer = Bukkit.getPlayerExact(input);

        if (onlinePlayer != null) {
            return plugin.getPlayerProfileManager().getProfileOf(onlinePlayer.getUniqueId());
        }

        try {
            UUID uuid = UUID.fromString(input);
            PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(uuid);

            if (profile != null) {
                return profile;
            }
        } catch (IllegalArgumentException ignored) {
            // Not a UUID. Try username scan below.
        }

        for (PlayerProfile profile : plugin.getPlayerProfileManager().getPlayerProfiles()) {
            if (profile == null) {
                continue;
            }

            if (profile.getUsername() != null
                    && profile.getUsername().equalsIgnoreCase(input)) {
                return profile;
            }
        }

        return null;
    }

    private int getCurrentAmount(PlayerProfile profile, ItemBase itemBase) {
        CubitItemStack stack = profile.getCubitItemByIdentifier(itemBase.getIdentifier());

        if (stack == null) {
            return 0;
        }

        return Math.max(0, stack.getAmount());
    }

    private void setItemAmount(PlayerProfile profile, ItemBase itemBase, int newAmount) {
        int currentAmount = getCurrentAmount(profile, itemBase);

        if (newAmount <= 0) {
            if (currentAmount > 0) {
                profile.removeCubitItem(itemBase, currentAmount);
            }

            return;
        }

        if (currentAmount <= 0) {
            profile.addCubitItem(itemBase, newAmount);
            return;
        }

        CubitItemStack stack = profile.getCubitItemByIdentifier(itemBase.getIdentifier());

        if (stack != null) {
            stack.setAmount(newAmount);
        }
    }

    private String getProfileName(PlayerProfile profile) {
        if (profile == null) {
            return "Unknown";
        }

        if (profile.getUsername() != null && !profile.getUsername().isBlank()) {
            return profile.getUsername();
        }

        return String.valueOf(profile.getUuid());
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }
}
