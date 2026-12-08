package me.josh.cubits.commands;

import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.cubitentity.ParkourCubitLockManager;
import me.josh.cubits.enchants.EnchantManager;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.menus.index.IndexMenu;
import me.josh.cubits.Main;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.util.*;

public class CommandManager implements CommandExecutor, TabCompleter {
    private static final  String ERROR_COLOR = "&c";

    public final Main plugin;

    private Map<String, SubCommand> subCommandByName;

    public CommandManager(Main plugin) {

        this.plugin = plugin;
        ParkourCubitLockManager.start(plugin);
        subCommandByName = new HashMap<String, SubCommand>();

        // Add all String, SubCommand pairs to the command map
        MenuCommand menuCommand = new MenuCommand();
        subCommandByName.put(menuCommand.getName().toLowerCase(), menuCommand);

        PlayerStatMenuCommand playerStatMenuCommand = new PlayerStatMenuCommand();
        subCommandByName.put(playerStatMenuCommand.getName().toLowerCase(), playerStatMenuCommand);
        
        StarterCommand starterCommand = new StarterCommand();
        subCommandByName.put(starterCommand.getName().toLowerCase(), starterCommand);

        BagCategoryCommand bagCategoryCommand = new BagCategoryCommand();
        subCommandByName.put(bagCategoryCommand.getName().toLowerCase(), bagCategoryCommand);

        SummaryCommand summeryCommand = new SummaryCommand();
        subCommandByName.put(summeryCommand.getName().toLowerCase(), summeryCommand);

        PetMenuCommand petMenuCommand = new PetMenuCommand();
        subCommandByName.put(petMenuCommand.getName().toLowerCase(), petMenuCommand);

        SubCommand leaderboardCommand = new LeaderboardCommand();
        subCommandByName.put(leaderboardCommand.getName().toLowerCase(), leaderboardCommand);

        IndexMenu indexMenu = new IndexMenu();
        subCommandByName.put(indexMenu.getName().toLowerCase(), indexMenu);

        GiveCommand giveCommand = new GiveCommand();
        subCommandByName.put(giveCommand.getName().toLowerCase(), giveCommand);

        GiveCurrencyCommand giveCurrencyCommand = new GiveCurrencyCommand();
        subCommandByName.put(giveCurrencyCommand.getName().toLowerCase(), giveCurrencyCommand);

        GiveItemCommand giveItemCommand = new GiveItemCommand();
        subCommandByName.put(giveItemCommand.getName().toLowerCase(), giveItemCommand);

        SubCommand itemAmountCommand = new ItemAmountCommand();
        subCommandByName.put(itemAmountCommand.getName().toLowerCase(), itemAmountCommand);

        GiftCommand giftCommand = new GiftCommand();
        subCommandByName.put(giftCommand.getName().toLowerCase(), giftCommand);

        SubCommand playerStatCommand = new PlayerStatCommand();
        subCommandByName.put(playerStatCommand.getName().toLowerCase(), playerStatCommand);

        SubCommand cubitStatCommand = new CubitStatCommand();
        subCommandByName.put(cubitStatCommand.getName().toLowerCase(), cubitStatCommand);

        SubCommand fishingBaitCommand = new FishingBaitCommand();
        subCommandByName.put(fishingBaitCommand.getName().toLowerCase(), fishingBaitCommand);

        HelpCommand helpCommand = new HelpCommand();
        subCommandByName.put(helpCommand.getName().toLowerCase(), helpCommand);

        DebugCommand debugCommand = new DebugCommand();
        subCommandByName.put(debugCommand.getName().toLowerCase(), debugCommand);

        SubCommand enchantCommand = new EnchantCommand();
        subCommandByName.put(enchantCommand.getName().toLowerCase(), enchantCommand);

        SubCommand raceCommand = new me.josh.cubits.minigame.rally.RaceCommand();
        subCommandByName.put(raceCommand.getName().toLowerCase(), raceCommand);

        helpCommand.init(subCommandByName);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

//        if (args.length > 0 && args[0].equalsIgnoreCase("givecurrency") && args.length == 4) {
//            return handleGiveCurrencyToPlayer(sender, args);
//        }

        if (args.length > 0 && args[0].equalsIgnoreCase("givecurrency")) {
            return handleGiveCurrencyToPlayer(sender, args);
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("givecubit")) {
            return handleGiveCubitToPlayer(sender, args);
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("addactivecubitstat")) {
            return handleAddActiveCubitStat(sender, args);
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("giveitem") && args.length == 4) {
            return handleGiveItemToPlayer(sender, args);
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("parkourlockactivecubit")) {
            return handleParkourLockActiveCubit(sender, args);
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("parkourunlockactivecubit")) {
            return handleParkourUnlockActiveCubit(sender, args);
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("parkourgracefulreward")) {
            return handleParkourGracefulReward(sender, args);
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use Cubits commands");
            return false;
        }

        Player player = (Player) sender;

        // If no arguments are added to /cb, bring up the /cb help menu
        if(args.length == 0) {
            subCommandByName.get("help").executeCommand(plugin, player, args);
            return false;
        }
        // If the sub-command entered is not a registered sub-command
        if(!subCommandByName.containsKey(args[0].toLowerCase())) {
            Utils.msg(player, String.format("%sInvalid Command", ERROR_COLOR));
            Utils.msg(player, String.format("%sUse /cb Help to see a list of Cubits commands", ERROR_COLOR));
            return false;
        }

        subCommandByName.get(args[0].toLowerCase()).executeCommand(plugin, player, args);
        return true;
    }


    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        List<String> tabList = new ArrayList<>();

        if(args.length == 1) {
            for(Map.Entry<String, SubCommand> cmdEntry : subCommandByName.entrySet())
                tabList.add(cmdEntry.getKey().toLowerCase());
        }
//        else if(args.length == 2) {
//            for(Map.Entry<String, SubCommand> cmdEntry : subCommandByName.entrySet()) {
//                if(cmdEntry.getKey().equals(args[0])) {
//                    tabList = cmdEntry.getValue().getTabCompletionList();
//                    break;
//                }
//            }
//        }

        return tabList;
    }

    private boolean handleGiveCurrencyToPlayer(CommandSender sender, String[] args) {
        // New syntax:
        // /cb givecurrency <player> <currency> <amount>

        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("cubits.admin")) {
            sender.sendMessage("You do not have permission to use this command.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            sender.sendMessage("That player is not online.");
            return true;
        }

        MiniGameToken token;

        try {
            token = MiniGameToken.valueOf(args[2].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            sender.sendMessage("Invalid currency type: " + args[2]);
            sender.sendMessage("Examples: coins, gems, survival, combat, foraging, fishing, mythic, essence, red_iris");
            return true;
        }

        int amount;

        try {
            amount = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            sender.sendMessage("Amount must be a whole number.");
            return true;
        }

        if (amount <= 0) {
            sender.sendMessage("Amount must be greater than 0.");
            return true;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(target.getUniqueId());

        if (profile == null) {
            sender.sendMessage("Could not find a Cubits profile for " + target.getName() + ".");
            return true;
        }

        profile.addMiniGameTokens(token, amount);

        String currencyName = token.name().toLowerCase(Locale.ROOT);

        sender.sendMessage("Gave " + amount + " " + currencyName + " to " + target.getName() + ".");
        target.sendMessage("You received " + amount + " " + currencyName + ".");

        return true;
    }

    private boolean handleGiveCubitToPlayer(CommandSender sender, String[] args) {
        // Usage:
        // /cb givecubit <player> <cubitType...> [amount]
        //
        // Supported examples:
        // /cb givecubit Vis_Mage CRABBY_PANCAKE 1
        // /cb givecubit Vis_Mage Pancake Crabby 1
        // /cb givecubit Vis_Mage Pancake Crabby

        if (args.length < 3) {
            sender.sendMessage("Usage: /cb givecubit <player> <cubitType...> [amount]");
            return true;
        }

        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("cubits.admin")) {
            sender.sendMessage("You do not have permission to use this command.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            sender.sendMessage("That player is not online.");
            return true;
        }

        int amount = 1;
        int cubitNameEndIndex = args.length;

        // If the last argument is a number, treat it as the amount.
        if (args.length >= 4) {
            try {
                amount = Integer.parseInt(args[args.length - 1]);
                cubitNameEndIndex = args.length - 1;
            } catch (NumberFormatException ignored) {
                amount = 1;
                cubitNameEndIndex = args.length;
            }
        }

        if (amount <= 0) {
            sender.sendMessage("Amount must be greater than 0.");
            return true;
        }

        StringBuilder cubitNameBuilder = new StringBuilder();

        for (int i = 2; i < cubitNameEndIndex; i++) {
            if (cubitNameBuilder.length() > 0) {
                cubitNameBuilder.append(" ");
            }

            cubitNameBuilder.append(args[i]);
        }

        String cubitType = cubitNameBuilder.toString();

        CubitBase cubitBase = findCubitBaseFlexible(cubitType);

        if (cubitBase == null) {
            sender.sendMessage("Invalid Cubit type: " + cubitType);
            sender.sendMessage("Examples: CRABBY_PANCAKE, Pancake Crabby, AXIE, Crabby");
            return true;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(target.getUniqueId());

        if (profile == null) {
            sender.sendMessage("Could not find a Cubits profile for " + target.getName() + ".");
            return true;
        }

        for (int i = 0; i < amount; i++) {
            profile.addCubit(cubitBase);
        }

        sender.sendMessage("Gave " + amount + " " + cubitBase.getName() + " Cubit(s) to " + target.getName() + ".");
        target.sendMessage("You received " + amount + " " + cubitBase.getName() + " Cubit(s).");

        return true;
    }

    private boolean handleAddActiveCubitStat(CommandSender sender, String[] args) {
        // Usage:
        // /cb addactivecubitstat <player> <stat> <amount> [reason...]

        if (args.length < 4) {
            sender.sendMessage("Usage: /cb addactivecubitstat <player> <stat> <amount> [reason...]");
            sender.sendMessage("Stats: STAMINA, FLY, SWIM, RUN, POWER, MYSTIC, DARK_MAGIC, LUCK");
            return true;
        }

        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("cubits.admin")) {
            sender.sendMessage("You do not have permission to use this command.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            sender.sendMessage("That player is not online.");
            return true;
        }

        CubitStat stat;

        try {
            String statName = args[2]
                    .toUpperCase(Locale.ROOT)
                    .replace("-", "_");

            stat = CubitStat.valueOf(statName);
        } catch (IllegalArgumentException e) {
            sender.sendMessage("Invalid Cubit stat: " + args[2]);
            sender.sendMessage("Stats: STAMINA, FLY, SWIM, RUN, POWER, MYSTIC, DARK_MAGIC, LUCK");
            return true;
        }

        int amount;

        try {
            amount = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            sender.sendMessage("Amount must be a whole number.");
            return true;
        }

        if (amount <= 0) {
            sender.sendMessage("Amount must be greater than 0.");
            return true;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(target.getUniqueId());

        if (profile == null) {
            sender.sendMessage("Could not find a Cubits profile for " + target.getName() + ".");
            return true;
        }

        Cubit cubit = null;

        CubitEntity activeEntity = profile.getActiveCubitEntity();

        if (activeEntity != null && activeEntity.getCubit() != null) {
            cubit = activeEntity.getCubit();
        }

        if (cubit == null) {
            cubit = profile.getLastEquippedCubit();
        }

        if (cubit == null) {
            sender.sendMessage(target.getName() + " does not have an active Cubit equipped.");
            target.sendMessage("§7No active Cubit was equipped, so no Cubit stat points were awarded.");
            return true;
        }

        cubit.addStat(stat, amount);

        String cubitName = cubit.getName();

        if (cubitName == null || cubitName.trim().isEmpty()) {
            if (cubit.getCubitBase() != null && cubit.getCubitBase().getName() != null) {
                cubitName = cubit.getCubitBase().getName();
            } else {
                cubitName = "Your Cubit";
            }
        }

        String reason = "";

        if (args.length >= 5) {
            StringBuilder builder = new StringBuilder();

            for (int i = 4; i < args.length; i++) {
                if (builder.length() > 0) {
                    builder.append(" ");
                }

                builder.append(args[i]);
            }

            reason = builder.toString();
        }

        if (reason.trim().isEmpty()) {
            target.sendMessage("§d" + cubitName + " §agained §f" + amount + " " + stat.name() + " §astat points!");
        } else {
            target.sendMessage("§d" + cubitName + " §agained §f" + amount + " " + stat.name() + " §astat points from §f" + reason + "§a!");
        }

        sender.sendMessage("Added " + amount + " " + stat.name() + " stat points to " + target.getName() + "'s active Cubit.");

        return true;
    }

    private boolean handleGiveItemToPlayer(CommandSender sender, String[] args) {
        // /cb giveitem <player> <itemIdentifier> <amount>

        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("cubits.admin")) {
            sender.sendMessage("You do not have permission to use this command.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            sender.sendMessage("That player is not online.");
            return true;
        }

        ItemBase item = CubitDatabase.getAllItem(args[2]);

        if (item == null) {
            sender.sendMessage("Invalid Cubits item type: " + args[2]);
            return true;
        }

        int amount;

        try {
            amount = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            sender.sendMessage("Amount must be a whole number.");
            return true;
        }

        if (amount <= 0) {
            sender.sendMessage("Amount must be greater than 0.");
            return true;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(target.getUniqueId());

        if (profile == null) {
            sender.sendMessage("Could not find a Cubits profile for " + target.getName() + ".");
            return true;
        }

        profile.addCubitItem(item, amount);

        sender.sendMessage("Gave " + amount + " " + item.getName() + " to " + target.getName() + ".");
        target.sendMessage("You received " + amount + " " + item.getName() + ".");

        return true;
    }

    private boolean handleParkourLockActiveCubit(CommandSender sender, String[] args) {
        // /cb parkourlockactivecubit <player> <world> <x> <y> <z>

        if (args.length != 6) {
            sender.sendMessage("Usage: /cb parkourlockactivecubit <player> <world> <x> <y> <z>");
            return true;
        }

        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("cubits.admin")) {
            sender.sendMessage("You do not have permission to use this command.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            sender.sendMessage("That player is not online.");
            return true;
        }

        World world = Bukkit.getWorld(args[2]);

        if (world == null) {
            sender.sendMessage("Unknown world: " + args[2]);
            return true;
        }

        double x;
        double y;
        double z;

        try {
            x = Double.parseDouble(args[3]);
            y = Double.parseDouble(args[4]);
            z = Double.parseDouble(args[5]);
        } catch (NumberFormatException e) {
            sender.sendMessage("Coordinates must be numbers.");
            return true;
        }

        ParkourCubitLockManager.lock(plugin, target, new Location(world, x, y, z));

        sender.sendMessage("Locked " + target.getName() + "'s active Cubit for parkour.");
        return true;
    }

    private boolean handleParkourUnlockActiveCubit(CommandSender sender, String[] args) {
        // /cb parkourunlockactivecubit <player>

        if (args.length != 2) {
            sender.sendMessage("Usage: /cb parkourunlockactivecubit <player>");
            return true;
        }

        if (!(sender instanceof ConsoleCommandSender) && !sender.hasPermission("cubits.admin")) {
            sender.sendMessage("You do not have permission to use this command.");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);

        if (target == null) {
            sender.sendMessage("That player is not online.");
            return true;
        }

        ParkourCubitLockManager.unlock(plugin, target);

        sender.sendMessage("Unlocked " + target.getName() + "'s active Cubit.");
        return true;
    }

    private CubitBase findCubitBaseFlexible(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }

        // 1. Try the normal Cubits display-name lookup first.
        CubitBase direct = CubitDatabase.getCubitBase(input);

        if (direct != null) {
            return direct;
        }

        // 2. Try matching the public static field name, such as CRABBY_PANCAKE.
        try {
            for (Field field : CubitBase.class.getFields()) {
                if (!field.getType().equals(CubitBase.class)) {
                    continue;
                }

                if (field.getName().equalsIgnoreCase(input)) {
                    return (CubitBase) field.get(null);
                }
            }
        } catch (IllegalAccessException ignored) {
        }

        // 3. Try normalized display names:
        // Pancake Crabby, pancake_crabby, pancake-crabby, PancakeCrabby, etc.
        String normalizedInput = normalizeCubitName(input);

        for (CubitBase base : CubitDatabase.getCubitBaseDatabase()) {
            if (base == null || base.getName() == null) {
                continue;
            }

            if (normalizeCubitName(base.getName()).equals(normalizedInput)) {
                return base;
            }
        }

        return null;
    }

    private String normalizeCubitName(String input) {
        return input
                .toLowerCase(Locale.ROOT)
                .replace(" ", "")
                .replace("_", "")
                .replace("-", "")
                .replace("'", "")
                .replace("\"", "");
    }


    private boolean handleParkourGracefulReward(CommandSender sender, String[] args) {
        if (!(sender instanceof org.bukkit.command.ConsoleCommandSender)
                && !sender.hasPermission("cubits.admin")) {
            sender.sendMessage("You do not have permission to use this command.");
            return true;
        }

        if (args.length != 2) {
            sender.sendMessage("Usage: /cb parkourgracefulreward <player_uuid_or_name>");
            return true;
        }

        Player target = null;

        try {
            UUID uuid = UUID.fromString(args[1]);
            target = Bukkit.getPlayer(uuid);
        } catch (IllegalArgumentException ignored) {
            target = Bukkit.getPlayerExact(args[1]);
        }

        if (target == null) {
            sender.sendMessage("That player is not online.");
            return true;
        }

        EnchantManager.tryApplyGracefulParkourReward(plugin, target);
        return true;
    }


}
