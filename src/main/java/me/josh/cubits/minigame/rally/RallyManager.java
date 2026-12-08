package me.josh.cubits.minigame.rally;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.minigame.common.MinigameHost;
import me.josh.cubits.minigame.common.MinigameKeys;
import me.josh.cubits.minigame.common.MinigameProtectionListener;
import me.josh.cubits.minigame.common.RecoveryService;
import me.josh.cubits.minigame.common.TempBlockStore;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Runs Cubit Rally: track queues, sessions, and the shared minigame safety layer.
 *
 * Main only calls {@link #enable()} and {@link #disable()}.
 */
public final class RallyManager implements MinigameHost {

    private static final Pattern LEAVE_COMMAND = Pattern.compile("^(cb|cubit|cubits|pet)\\s+race\\s+leave\\b.*");

    private static RallyManager instance;

    private final Main plugin;
    private final RallyTrackStore store;
    private final RecoveryService recovery;
    private final TempBlockStore tempBlocks;
    private final RallyRewards rewards;
    private final Map<String, RallySession> sessions = new HashMap<>();
    private final Map<String, LinkedHashSet<UUID>> queues = new LinkedHashMap<>();
    private final Map<String, Long> queueStartTick = new HashMap<>();
    private BukkitTask task;
    private long tick;
    private int sessionCounter;

    public RallyManager(Main plugin) {
        this.plugin = plugin;
        MinigameKeys.init(plugin);
        this.store = new RallyTrackStore(plugin);
        this.recovery = new RecoveryService(plugin);
        this.tempBlocks = new TempBlockStore(plugin);
        this.rewards = new RallyRewards(plugin);
    }

    public static RallyManager get() {
        return instance;
    }

    public void enable() {
        instance = this;

        // Anything left behind by a crash: temporary wall blocks, then players' saved state.
        tempBlocks.removeAll();
        store.reload();

        MinigameProtectionListener protection = new MinigameProtectionListener(plugin, recovery);
        protection.addHost(this);
        Bukkit.getPluginManager().registerEvents(recovery, plugin);
        Bukkit.getPluginManager().registerEvents(protection, plugin);
        Bukkit.getPluginManager().registerEvents(new RallyListener(this), plugin);

        for (Player player : Bukkit.getOnlinePlayers()) {
            recovery.recoverIfNeeded(player);
        }

        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    /** Ends every race and restores every racer. Runs on plugin disable, reload and server stop. */
    public void disable() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        for (RallySession session : new ArrayList<>(sessions.values())) {
            try {
                session.end("the server is restarting");
            } catch (Exception e) {
                plugin.getLogger().log(java.util.logging.Level.SEVERE, "Error while ending a race on shutdown.", e);
            }
        }

        sessions.clear();
        queues.clear();
        tempBlocks.removeAll();
        instance = null;
    }

    private void tick() {
        tick++;

        for (RallySession session : new ArrayList<>(sessions.values())) {
            try {
                session.tick();
            } catch (Exception e) {
                plugin.getLogger().log(java.util.logging.Level.SEVERE, "A race crashed; ending it safely.", e);
                session.end("of an error");
            }
        }

        if (tick % 20 == 0) {
            tickQueues();
        }
    }

    // ------------------------------------------------------------- queues

    private void tickQueues() {
        int lobbySeconds = Math.max(1, store.setting("lobby-countdown-seconds", 20));

        for (Iterator<Map.Entry<String, LinkedHashSet<UUID>>> it = queues.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<String, LinkedHashSet<UUID>> entry = it.next();
            String trackId = entry.getKey();
            Set<UUID> queue = entry.getValue();
            queue.removeIf(uuid -> Bukkit.getPlayer(uuid) == null || sessionOf(uuid) != null);

            RallyTrack track = store.get(trackId);

            if (track == null || queue.isEmpty()) {
                it.remove();
                queueStartTick.remove(trackId);
                continue;
            }

            if (sessions.containsKey(trackId) || queue.size() < track.getMinPlayers()) {
                queueStartTick.remove(trackId);
                continue;
            }

            long started = queueStartTick.computeIfAbsent(trackId, k -> tick);
            long remaining = lobbySeconds - (tick - started) / 20;

            if (remaining > 0) {
                if (remaining == lobbySeconds || remaining == 10 || remaining <= 5) {
                    for (UUID uuid : queue) {
                        Player player = Bukkit.getPlayer(uuid);

                        if (player != null) {
                            player.sendMessage(ChatColor.YELLOW + "The race on " + track.getDisplayName() + " starts in "
                                    + remaining + "s (" + queue.size() + " racers). Use /cb race leave to back out.");
                            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.6f, 1.2f);
                        }
                    }
                }

                continue;
            }

            List<Player> players = new ArrayList<>();

            for (UUID uuid : queue) {
                Player player = Bukkit.getPlayer(uuid);

                if (player != null && players.size() < track.getMaxPlayers()) {
                    players.add(player);
                }
            }

            for (Player player : players) {
                queue.remove(player.getUniqueId());
            }

            queueStartTick.remove(trackId);
            startSession(track, players, false);
        }
    }

    private RallySession startSession(RallyTrack track, List<Player> players, boolean trial) {
        RallySession session = new RallySession(this, track, trial, "rally-" + track.getId() + "-" + (++sessionCounter));
        sessions.put(track.getId(), session);

        int entered = session.start(players);

        if (entered == 0) {
            sessions.remove(track.getId());
            return null;
        }

        if (!trial && entered < 2) {
            // Not enough racers made it in (e.g. someone's items couldn't be saved). Cancel safely.
            session.end("not enough racers could join");
            return null;
        }

        return session;
    }

    void onSessionEnded(RallySession session) {
        sessions.remove(session.getTrack().getId(), session);
    }

    // ------------------------------------------------------------- player actions

    public String join(Player player, String trackId) {
        RallyTrack track = store.get(trackId);

        if (track == null) {
            return ChatColor.RED + "There is no track called " + trackId + ".";
        }

        String problem = track.getProblem();

        if (problem != null) {
            return ChatColor.RED + track.getDisplayName() + " isn't ready: " + problem + ".";
        }

        if (sessionOf(player.getUniqueId()) != null) {
            return ChatColor.RED + "You're already in a race.";
        }

        if (getRacingCubit(player) == null) {
            return ChatColor.RED + "Put a Cubit in your squad first. Your frontmost squad Cubit races for you.";
        }

        leaveQueues(player.getUniqueId());
        queues.computeIfAbsent(track.getId(), k -> new LinkedHashSet<>()).add(player.getUniqueId());
        int size = queues.get(track.getId()).size();

        return ChatColor.GREEN + "You joined the queue for " + track.getDisplayName() + " (" + size + "/"
                + track.getMinPlayers() + " needed). You can keep playing until it starts.";
    }

    public String trial(Player player, String trackId) {
        RallyTrack track = store.get(trackId);

        if (track == null) {
            return ChatColor.RED + "There is no track called " + trackId + ".";
        }

        String problem = track.getProblem();

        if (problem != null) {
            return ChatColor.RED + track.getDisplayName() + " isn't ready: " + problem + ".";
        }

        if (sessionOf(player.getUniqueId()) != null) {
            return ChatColor.RED + "You're already in a race.";
        }

        if (sessions.containsKey(track.getId())) {
            return ChatColor.RED + "Someone is using " + track.getDisplayName() + " right now. Try again soon.";
        }

        if (getRacingCubit(player) == null) {
            return ChatColor.RED + "Put a Cubit in your squad first. Your frontmost squad Cubit races for you.";
        }

        leaveQueues(player.getUniqueId());
        List<Player> players = new ArrayList<>();
        players.add(player);

        long best = store.getBestTime(track.getId(), player.getUniqueId());
        RallySession session = startSession(track, players, true);

        if (session == null) {
            return ChatColor.RED + "The time trial couldn't start.";
        }

        return ChatColor.GREEN + "Time trial on " + track.getDisplayName() + "! No rewards, just your best time"
                + (best >= 0 ? " (current best " + RallySession.formatTime(best) + ")." : ".");
    }

    public String leave(Player player) {
        RallySession session = sessionOf(player.getUniqueId());

        if (session != null) {
            session.markLeftEarly(player.getUniqueId());
            session.removeRacer(player, ChatColor.YELLOW + "You left the race.");
            return null;
        }

        if (leaveQueues(player.getUniqueId())) {
            return ChatColor.YELLOW + "You left the race queue.";
        }

        return ChatColor.GRAY + "You're not in a race or queue.";
    }

    private boolean leaveQueues(UUID uuid) {
        boolean removed = false;

        for (LinkedHashSet<UUID> queue : queues.values()) {
            removed |= queue.remove(uuid);
        }

        return removed;
    }

    public String forceStart(String trackId) {
        RallyTrack track = store.get(trackId);
        LinkedHashSet<UUID> queue = track == null ? null : queues.get(track.getId());

        if (track == null || queue == null || queue.size() < 2) {
            return ChatColor.RED + "A race needs at least 2 queued racers.";
        }

        if (sessions.containsKey(track.getId())) {
            return ChatColor.RED + "A race is already running there.";
        }

        queueStartTick.put(track.getId(), tick - store.setting("lobby-countdown-seconds", 20) * 20L);
        return ChatColor.GREEN + "Starting now.";
    }

    public String stop(String trackId) {
        RallyTrack track = store.get(trackId);
        RallySession session = track == null ? null : sessions.get(track.getId());

        if (session == null) {
            return ChatColor.RED + "No race is running there.";
        }

        session.end("staff stopped it");
        return ChatColor.GREEN + "Race stopped and everyone restored.";
    }

    public boolean isQueued(UUID uuid) {
        for (LinkedHashSet<UUID> queue : queues.values()) {
            if (queue.contains(uuid)) {
                return true;
            }
        }

        return false;
    }

    public boolean hasRunningSession() {
        return !sessions.isEmpty();
    }

    // ------------------------------------------------------------- lookups

    RallySession sessionOf(UUID uuid) {
        for (RallySession session : sessions.values()) {
            if (session.isParticipant(uuid)) {
                return session;
            }
        }

        return null;
    }

    /** The frontmost Cubit in the player's squad (the first filled slot). */
    public Cubit getRacingCubit(Player player) {
        if (plugin.getPlayerProfileManager() == null) {
            return null;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());

        if (profile == null) {
            return null;
        }

        for (int slot = 0; slot < PlayerProfile.MAX_SQUAD_SLOTS; slot++) {
            Cubit cubit = profile.getSquadCubit(slot);

            if (cubit != null && cubit.getCubitBase() != null) {
                return cubit;
            }
        }

        return null;
    }

    Main getPlugin() {
        return plugin;
    }

    public RallyTrackStore getStore() {
        return store;
    }

    RecoveryService getRecovery() {
        return recovery;
    }

    TempBlockStore getTempBlocks() {
        return tempBlocks;
    }

    RallyRewards getRewards() {
        return rewards;
    }

    // ------------------------------------------------------------- MinigameHost

    @Override
    public boolean isParticipant(Player player) {
        return sessionOf(player.getUniqueId()) != null;
    }

    @Override
    public boolean isProtected(Location location) {
        for (RallySession session : sessions.values()) {
            if (session.isRunning() && session.getTrack().isInRegion(location)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean keepsOutsiders(Location location) {
        return store.settingBoolean("keep-out-spectators", true) && isProtected(location);
    }

    @Override
    public void onParticipantDamaged(Player player, EntityDamageEvent event) {
        RallySession session = sessionOf(player.getUniqueId());
        RallyRacer racer = session == null ? null : session.getRacer(player.getUniqueId());

        if (racer == null) {
            return;
        }

        switch (event.getCause()) {
            case VOID, LAVA, SUFFOCATION, DROWNING -> session.respawn(player, racer, ChatColor.YELLOW + "Back to your checkpoint!");
            case FIRE, FIRE_TICK -> player.setFireTicks(0);
            default -> {
            }
        }
    }

    @Override
    public void onParticipantAttack(Player attacker, Entity target) {
        RallySession session = sessionOf(attacker.getUniqueId());

        if (session != null) {
            session.attack(attacker, target);
        }
    }

    @Override
    public boolean isOwnTeleport(Player player, PlayerTeleportEvent event) {
        RallySession session = sessionOf(player.getUniqueId());
        return session != null && session.isOwnTeleport(player.getUniqueId());
    }

    @Override
    public void removeAndRestore(Player player, String reason) {
        RallySession session = sessionOf(player.getUniqueId());

        if (session != null) {
            session.markLeftEarly(player.getUniqueId());
            session.removeRacer(player, ChatColor.YELLOW + "You left the race (" + reason + ").");
        }
    }

    @Override
    public void removeAfterDeath(Player player) {
        RallySession session = sessionOf(player.getUniqueId());

        if (session != null) {
            session.dropAfterDeath(player);
        }
    }

    @Override
    public boolean isCommandAllowed(Player player, String commandLine) {
        return LEAVE_COMMAND.matcher(commandLine).matches();
    }
}
