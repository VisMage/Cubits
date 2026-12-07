package me.josh.cubits.commands;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerStat;
import me.josh.cubits.utils.PermissionUtil;
import me.josh.cubits.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.UUID;

public class PlayerStatCommand implements SubCommand {
    private static final String NAME = "PlayerStat";
    private static final String DESCRIPTION = "Edits a player's stat XP.";

    @Override
    public void executeCommand(Main plugin, Player player, String[] args) {
        if (!PermissionUtil.require(player, "cubits.admin")) {
            return;
        }

        if (args.length != 5) {
            Utils.msg(player, "&cUsage: /cb playerstat <player> <stat> <set|add|remove> <amount>");
            return;
        }

        if (plugin.getPlayerProfileManager() == null) {
            Utils.msg(player, "&cPlayer profiles are not loaded.");
            return;
        }

        PlayerProfile targetProfile = findProfile(plugin, args[1]);

        if (targetProfile == null) {
            Utils.msg(player, "&cCould not find a player profile for: " + args[1]);
            return;
        }

        PlayerStat stat;

        try {
            stat = PlayerStat.valueOf(normalizeEnumName(args[2]));
        } catch (IllegalArgumentException e) {
            Utils.msg(player, "&cInvalid player stat: " + args[2]);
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

        int currentExp = targetProfile.getStats().getOrDefault(stat, 0);
        int newExp;

        switch (action) {
            case "set" -> newExp = amount;
            case "add" -> {
                long updated = (long) currentExp + amount;
                newExp = updated > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) updated;
            }
            case "remove" -> newExp = Math.max(0, currentExp - amount);
            default -> {
                Utils.msg(player, "&cAction must be set, add, or remove.");
                return;
            }
        }

        targetProfile.getStats().put(stat, newExp);

        Utils.msg(
                player,
                "&aUpdated "
                        + getProfileName(targetProfile)
                        + "'s "
                        + stat.name()
                        + " XP to "
                        + newExp
                        + " &7(Level "
                        + targetProfile.getPlayerLevel(stat)
                        + "&7)."
        );
    }

    private PlayerProfile findProfile(Main plugin, String input) {
        if (input == null || input.isBlank()) {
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
            // Not a UUID.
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

    private String normalizeEnumName(String input) {
        return input.toUpperCase(Locale.ROOT).replace("-", "_");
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
