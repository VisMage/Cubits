package me.josh.cubits.commands;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.utils.PermissionUtil;
import me.josh.cubits.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.UUID;

public class CubitStatCommand implements SubCommand {
    private static final String NAME = "CubitStat";
    private static final String DESCRIPTION = "Edits a player's Cubit stat XP.";

    @Override
    public void executeCommand(Main plugin, Player player, String[] args) {
        if (!PermissionUtil.require(player, "cubits.admin")) {
            return;
        }

        if (args.length != 6) {
            Utils.msg(player, "&cUsage: /cb cubitstat <player> <active|last|uuid> <stat> <set|add|remove> <amount>");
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

        Cubit cubit = findCubit(targetProfile, args[2]);

        if (cubit == null) {
            Utils.msg(player, "&cCould not find that Cubit. Use active, last, or a full Cubit UUID.");
            return;
        }

        CubitStat stat;

        try {
            stat = CubitStat.valueOf(normalizeEnumName(args[3]));
        } catch (IllegalArgumentException e) {
            Utils.msg(player, "&cInvalid Cubit stat: " + args[3]);
            return;
        }

        String action = args[4].toLowerCase(Locale.ROOT);

        int amount;

        try {
            amount = Integer.parseInt(args[5]);
        } catch (NumberFormatException e) {
            Utils.msg(player, "&cAmount must be a whole number.");
            return;
        }

        if (amount < 0) {
            Utils.msg(player, "&cAmount cannot be negative.");
            return;
        }

        int currentExp = cubit.getStats().getOrDefault(stat, 0);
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

        cubit.getStats().put(stat, newExp);

        Utils.msg(
                player,
                "&aUpdated "
                        + cubit.getName()
                        + " "
                        + stat.name()
                        + " XP to "
                        + newExp
                        + " &7(Level "
                        + cubit.getCubitLevel(stat)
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

    private Cubit findCubit(PlayerProfile profile, String input) {
        if (profile == null || input == null || input.isBlank()) {
            return null;
        }

        if (input.equalsIgnoreCase("active")) {
            if (profile.getActiveCubitEntity() != null
                    && profile.getActiveCubitEntity().getCubit() != null) {
                return profile.getActiveCubitEntity().getCubit();
            }

            return profile.getLastEquippedCubit();
        }

        if (input.equalsIgnoreCase("last")) {
            return profile.getLastEquippedCubit();
        }

        try {
            UUID cubitUuid = UUID.fromString(input);
            return profile.getCubitByUUID(cubitUuid);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private String normalizeEnumName(String input) {
        return input.toUpperCase(Locale.ROOT).replace("-", "_");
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