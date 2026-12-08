package me.josh.cubits.minigame.rally;

import me.josh.cubits.Main;
import me.josh.cubits.commands.SubCommand;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /cb race ... for players, and /cb race setup ... for building tracks (cubits.admin).
 */
public final class RaceCommand implements SubCommand {

    @Override
    public String getName() {
        return "race";
    }

    @Override
    public String getDescription() {
        return "Cubit Rally races: /cb race join|trial|leave|list";
    }

    @Override
    public void executeCommand(Main plugin, Player player, String[] args) {
        RallyManager manager = RallyManager.get();

        if (manager == null) {
            player.sendMessage(ChatColor.RED + "Races are not running right now.");
            return;
        }

        String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "help";

        switch (sub) {
            case "join" -> {
                if (args.length < 3) {
                    player.sendMessage(ChatColor.RED + "Usage: /cb race join <track>");
                    return;
                }

                player.sendMessage(manager.join(player, args[2]));
            }
            case "trial" -> {
                if (args.length < 3) {
                    player.sendMessage(ChatColor.RED + "Usage: /cb race trial <track>");
                    return;
                }

                player.sendMessage(manager.trial(player, args[2]));
            }
            case "leave" -> {
                String message = manager.leave(player);

                if (message != null) {
                    player.sendMessage(message);
                }
            }
            case "list" -> list(manager, player);
            case "setup" -> {
                if (!player.hasPermission("cubits.admin")) {
                    player.sendMessage(ChatColor.RED + "You don't have permission to set up tracks.");
                    return;
                }

                setup(manager, player, args);
            }
            case "start" -> {
                if (requireAdmin(player) && args.length >= 3) {
                    player.sendMessage(manager.forceStart(args[2]));
                }
            }
            case "stop" -> {
                if (requireAdmin(player) && args.length >= 3) {
                    player.sendMessage(manager.stop(args[2]));
                }
            }
            case "reload" -> {
                if (!requireAdmin(player)) {
                    return;
                }

                if (manager.hasRunningSession()) {
                    player.sendMessage(ChatColor.RED + "Wait until no race is running, or stop them first.");
                    return;
                }

                manager.getStore().reload();
                player.sendMessage(ChatColor.GREEN + "races.yml reloaded.");
            }
            default -> help(player);
        }
    }

    private boolean requireAdmin(Player player) {
        if (!player.hasPermission("cubits.admin")) {
            player.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return false;
        }

        return true;
    }

    private void help(Player player) {
        player.sendMessage(ChatColor.GOLD + "Cubit Rally");
        player.sendMessage(ChatColor.YELLOW + "/cb race list" + ChatColor.GRAY + " - tracks you can race");
        player.sendMessage(ChatColor.YELLOW + "/cb race join <track>" + ChatColor.GRAY + " - queue for a race (2+ racers, rewards)");
        player.sendMessage(ChatColor.YELLOW + "/cb race trial <track>" + ChatColor.GRAY + " - solo time trial (no rewards)");
        player.sendMessage(ChatColor.YELLOW + "/cb race leave" + ChatColor.GRAY + " - leave a race or queue");

        if (player.hasPermission("cubits.admin")) {
            player.sendMessage(ChatColor.GOLD + "Setup: " + ChatColor.YELLOW + "/cb race setup <track> "
                    + ChatColor.GRAY + "create [name] | pos1 | pos2 | addstart | clearstarts | addcheckpoint [radius] | "
                    + "removecheckpoint | addcrate | clearcrates | cubitpark | laps <n> | players <min> <max> | info | delete");
            player.sendMessage(ChatColor.GRAY + "The last checkpoint is the finish line. Also: /cb race start|stop <track>, /cb race reload");
        }
    }

    private void list(RallyManager manager, Player player) {
        if (manager.getStore().all().isEmpty()) {
            player.sendMessage(ChatColor.GRAY + "No race tracks have been built yet.");
            return;
        }

        player.sendMessage(ChatColor.GOLD + "Race tracks:");

        for (RallyTrack track : manager.getStore().all()) {
            String problem = track.getProblem();
            long best = manager.getStore().getBestTime(track.getId(), player.getUniqueId());
            player.sendMessage(ChatColor.YELLOW + " " + track.getId() + ChatColor.GRAY + " - " + track.getDisplayName()
                    + (problem == null ? "" : ChatColor.RED + " (not ready)")
                    + (best >= 0 ? ChatColor.GRAY + "  your best: " + ChatColor.WHITE + RallySession.formatTime(best) : ""));
        }
    }

    private void setup(RallyManager manager, Player player, String[] args) {
        if (args.length < 4) {
            help(player);
            return;
        }

        if (manager.hasRunningSession()) {
            player.sendMessage(ChatColor.RED + "Stop running races before editing tracks.");
            return;
        }

        RallyTrackStore store = manager.getStore();
        String trackId = args[2].toLowerCase(Locale.ROOT);
        String action = args[3].toLowerCase(Locale.ROOT);

        if (!trackId.matches("[a-z0-9_-]{1,32}")) {
            player.sendMessage(ChatColor.RED + "Track ids use letters, numbers, - and _ only.");
            return;
        }

        if (!action.equals("create") && !store.exists(trackId)) {
            player.sendMessage(ChatColor.RED + "No track " + trackId + ". Create it with /cb race setup " + trackId + " create");
            return;
        }

        Location here = player.getLocation();
        RallyTrack.Pos pos = RallyTrack.Pos.of(here);

        switch (action) {
            case "create" -> {
                if (store.exists(trackId)) {
                    player.sendMessage(ChatColor.RED + "That track already exists.");
                    return;
                }

                ConfigurationSection section = store.edit(trackId);
                section.set("display-name", args.length > 4 ? String.join(" ", java.util.Arrays.copyOfRange(args, 4, args.length)) : trackId);
                section.set("world", here.getWorld().getName());
                section.set("laps", 1);
                section.set("min-players", 2);
                section.set("max-players", 8);
                save(store, player, "Created " + trackId + " in world " + here.getWorld().getName()
                        + ". Next: pos1, pos2, addstart, addcheckpoint.");
            }
            case "pos1", "pos2" -> {
                if (!sameWorld(store, trackId, player)) {
                    return;
                }

                store.edit(trackId).set("region." + action, pos.format());
                save(store, player, "Set the track region " + action + ".");
            }
            case "addstart" -> {
                if (!sameWorld(store, trackId, player)) {
                    return;
                }

                store.appendToList(store.edit(trackId), "starts", pos.format());
                save(store, player, "Added start position #" + store.edit(trackId).getStringList("starts").size() + ".");
            }
            case "clearstarts" -> {
                store.edit(trackId).set("starts", new ArrayList<String>());
                save(store, player, "Cleared start positions.");
            }
            case "addcheckpoint" -> {
                if (!sameWorld(store, trackId, player)) {
                    return;
                }

                double radius = 3.0D;

                if (args.length > 4) {
                    try {
                        radius = Math.max(1.0D, Double.parseDouble(args[4]));
                    } catch (NumberFormatException e) {
                        player.sendMessage(ChatColor.RED + "Radius must be a number.");
                        return;
                    }
                }

                store.appendToList(store.edit(trackId), "checkpoints", pos.format() + "|" + radius);
                save(store, player, "Added checkpoint #" + store.edit(trackId).getStringList("checkpoints").size()
                        + " (radius " + radius + "). The last checkpoint is the finish.");
            }
            case "removecheckpoint" -> {
                List<String> list = new ArrayList<>(store.edit(trackId).getStringList("checkpoints"));

                if (list.isEmpty()) {
                    player.sendMessage(ChatColor.RED + "No checkpoints to remove.");
                    return;
                }

                list.remove(list.size() - 1);
                store.edit(trackId).set("checkpoints", list);
                save(store, player, "Removed the last checkpoint.");
            }
            case "addcrate" -> {
                if (!sameWorld(store, trackId, player)) {
                    return;
                }

                store.appendToList(store.edit(trackId), "crates", pos.format());
                save(store, player, "Added a prize crate spot.");
            }
            case "clearcrates" -> {
                store.edit(trackId).set("crates", new ArrayList<String>());
                save(store, player, "Cleared prize crate spots.");
            }
            case "cubitpark" -> {
                if (!sameWorld(store, trackId, player)) {
                    return;
                }

                store.edit(trackId).set("cubit-park", pos.format());
                save(store, player, "Racers' Cubits will wait here during races.");
            }
            case "laps" -> {
                Integer laps = parse(args, 4, player);

                if (laps != null) {
                    store.edit(trackId).set("laps", Math.max(1, laps));
                    save(store, player, "Laps set to " + Math.max(1, laps) + ".");
                }
            }
            case "players" -> {
                Integer min = parse(args, 4, player);
                Integer max = parse(args, 5, player);

                if (min != null && max != null) {
                    int safeMin = Math.max(2, min);
                    store.edit(trackId).set("min-players", safeMin);
                    store.edit(trackId).set("max-players", Math.max(safeMin, max));
                    save(store, player, "Players set to " + safeMin + "-" + Math.max(safeMin, max)
                            + " (races always need at least 2).");
                }
            }
            case "info" -> {
                RallyTrack track = store.get(trackId);

                if (track == null) {
                    player.sendMessage(ChatColor.RED + "That track failed to load; check the console.");
                    return;
                }

                String problem = track.getProblem();
                player.sendMessage(ChatColor.GOLD + track.getDisplayName() + ChatColor.GRAY + " (" + trackId + ")");
                player.sendMessage(ChatColor.GRAY + "World: " + track.getWorldName() + ", laps: " + track.getLaps()
                        + ", starts: " + track.getStarts().size() + ", checkpoints: " + track.getCheckpoints().size()
                        + ", crates: " + track.getCrates().size() + ", players: " + track.getMinPlayers() + "-" + track.getMaxPlayers());
                player.sendMessage(problem == null ? ChatColor.GREEN + "Ready to race." : ChatColor.RED + "Not ready: " + problem + ".");
            }
            case "delete" -> {
                store.delete(trackId);
                save(store, player, "Deleted " + trackId + ".");
            }
            default -> help(player);
        }
    }

    private boolean sameWorld(RallyTrackStore store, String trackId, Player player) {
        String world = store.edit(trackId).getString("world");

        if (world != null && !world.equals(player.getWorld().getName())) {
            player.sendMessage(ChatColor.RED + "This track is in world " + world + ". Stand in that world to edit it.");
            return false;
        }

        return true;
    }

    private Integer parse(String[] args, int index, Player player) {
        if (args.length <= index) {
            player.sendMessage(ChatColor.RED + "Missing a number.");
            return null;
        }

        try {
            return Integer.parseInt(args[index]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + args[index] + " isn't a whole number.");
            return null;
        }
    }

    private void save(RallyTrackStore store, Player player, String message) {
        if (store.saveAndReload()) {
            player.sendMessage(ChatColor.GREEN + message);
        } else {
            player.sendMessage(ChatColor.RED + "Couldn't save races.yml; check the console.");
        }
    }
}
