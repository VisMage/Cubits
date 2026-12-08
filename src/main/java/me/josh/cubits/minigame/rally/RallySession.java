package me.josh.cubits.minigame.rally;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.cubitentity.ParkourCubitLockManager;
import me.josh.cubits.minigame.common.MinigameKeys;
import me.josh.cubits.minigame.common.MinigameModifiers;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * One running race (or solo time trial) on one track.
 *
 * Lifecycle: {@link #start} saves every racer's state through the recovery service before
 * changing anything; {@link #tick} runs the race; every way out ({@link #removeRacer},
 * {@link #end}) restores the player through the same recovery service.
 */
public final class RallySession {

    enum State { COUNTDOWN, RUNNING, ENDED }

    private static final String GAME = "rally";

    private final RallyManager manager;
    private final Main plugin;
    private final RallyTrack track;
    private final boolean trial;
    private final String id;

    private State state = State.COUNTDOWN;
    private long tick;
    private long goTick;
    private long startMillis;
    private long firstFinishTick = -1;
    private int startedWith;

    private final Map<UUID, RallyRacer> racers = new LinkedHashMap<>();
    private final Set<UUID> leftEarly = new HashSet<>();
    private final List<RallyRacer> finishOrder = new ArrayList<>();
    private final List<RallyTrap> traps = new ArrayList<>();
    private final Set<UUID> ownTeleports = new HashSet<>();
    private final List<PendingBlast> pendingBlasts = new ArrayList<>();
    private final List<WallBlock> walls = new ArrayList<>();
    private long[] crateReadyTick = new long[0];
    private Entity[] crateDisplays = new Entity[0];

    private record PendingBlast(UUID owner, long fireTick) {
    }

    private record WallBlock(Block block, long expiresTick) {
    }

    RallySession(RallyManager manager, RallyTrack track, boolean trial, String id) {
        this.manager = manager;
        this.plugin = manager.getPlugin();
        this.track = track;
        this.trial = trial;
        this.id = id;
    }

    // =============================================================== start

    /** Saves and prepares every player. Returns how many made it in. */
    int start(List<Player> players) {
        World world = track.getWorld();

        if (world == null) {
            return 0;
        }

        int slot = 0;

        for (Player player : players) {
            if (slot >= track.getMaxPlayers()) {
                player.sendMessage(ChatColor.RED + "The race on " + track.getDisplayName() + " is full.");
                continue;
            }

            Cubit cubit = manager.getRacingCubit(player);

            if (cubit == null) {
                player.sendMessage(ChatColor.RED + "You need a Cubit in your squad to race.");
                continue;
            }

            if (!manager.getRecovery().begin(player, GAME)) {
                player.sendMessage(ChatColor.RED + "Your items couldn't be saved safely, so you were not entered. Nothing was changed.");
                continue;
            }

            RallyRacer racer = new RallyRacer(player.getUniqueId(), player.getName(), cubit, slot);
            racers.put(player.getUniqueId(), racer);

            try {
                prepare(player, racer, track.getStart(slot));
            } catch (Exception e) {
                plugin.getLogger().log(java.util.logging.Level.SEVERE, "Could not prepare " + player.getName() + " for a race.", e);
                racers.remove(player.getUniqueId());
                manager.getRecovery().restore(player, true);
                player.sendMessage(ChatColor.RED + "Something went wrong getting you into the race. You've been put back.");
                continue;
            }

            slot++;
        }

        startedWith = racers.size();

        if (racers.isEmpty()) {
            state = State.ENDED;
            return 0;
        }

        int countdownTicks = Math.max(1, manager.getStore().setting("start-countdown-seconds", 5)) * 20;
        goTick = tick + countdownTicks;

        crateReadyTick = new long[track.getCrates().size()];
        crateDisplays = new Entity[track.getCrates().size()];

        for (int i = 0; i < crateDisplays.length; i++) {
            spawnCrate(i);
        }

        return racers.size();
    }

    private void prepare(Player player, RallyRacer racer, Location start) {
        if (player.isDead()) {
            throw new IllegalStateException(player.getName() + " is dead.");
        }

        player.leaveVehicle();

        if (start == null || !teleport(player, start)) {
            throw new IllegalStateException("Could not teleport " + player.getName() + " to the start.");
        }

        player.closeInventory();
        player.getInventory().clear();
        player.setItemOnCursor(null);

        for (PotionEffect effect : new ArrayList<>(player.getActivePotionEffects())) {
            player.removePotionEffect(effect.getType());
        }

        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(false);
        player.setFlying(false);
        player.setFireTicks(0);
        player.setFallDistance(0);
        player.setFoodLevel(20);
        player.setSaturation(20);

        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        player.setHealth(maxHealth == null ? 20.0D : maxHealth.getValue());

        applyStatModifiers(player, racer);
        setHold(player, racer, true);

        player.getInventory().setItem(RallyItems.SLOT_BOOST, RallyItems.boost());
        String skin = racer.cubit.getAltSkin() == null || racer.cubit.getAltSkin().isBlank()
                ? racer.cubit.getCubitBase().getDefaultSkin()
                : racer.cubit.getAltSkin();
        player.getInventory().setItem(RallyItems.SLOT_ABILITY, RallyItems.ability(racer.ability, skin));
        player.getInventory().setItem(RallyItems.SLOT_CHECKPOINT, RallyItems.checkpoint());
        player.getInventory().setItem(RallyItems.SLOT_LEAVE, RallyItems.leave());
        player.getInventory().setHeldItemSlot(RallyItems.SLOT_BOOST);

        racer.respawnPoint = start.clone();
        racer.bossBar = Bukkit.createBossBar(ChatColor.YELLOW + track.getDisplayName(), BarColor.YELLOW, BarStyle.SOLID);
        racer.bossBar.addPlayer(player);

        racer.headDisplay = start.getWorld().spawn(start, ItemDisplay.class, display -> {
            display.setPersistent(false);
            display.setItemStack(RallyItems.ability(racer.ability, skin));
            display.setBillboard(Display.Billboard.CENTER);
            display.setTeleportDuration(2);
        });

        Location park = track.getCubitParkOrDefault();

        if (park != null) {
            ParkourCubitLockManager.lock(plugin, player, park);
        }

        player.sendMessage(ChatColor.GOLD + "Racing with " + ChatColor.LIGHT_PURPLE + displayName(racer.cubit)
                + ChatColor.GOLD + ". Ability: " + ChatColor.LIGHT_PURPLE + racer.ability.getDisplayName());
        player.sendMessage(ChatColor.GRAY + racer.ability.getDescription());
    }

    private void applyStatModifiers(Player player, RallyRacer racer) {
        RallyStats s = racer.stats;
        MinigameModifiers.set(player, Attribute.MOVEMENT_SPEED, key("run"), s.runSpeedBonus(), AttributeModifier.Operation.ADD_SCALAR);
        MinigameModifiers.set(player, Attribute.WATER_MOVEMENT_EFFICIENCY, key("swim"), s.swimEfficiency(), AttributeModifier.Operation.ADD_NUMBER);
        MinigameModifiers.set(player, Attribute.OXYGEN_BONUS, key("oxygen"), s.swimOxygen(), AttributeModifier.Operation.ADD_NUMBER);
        MinigameModifiers.set(player, Attribute.JUMP_STRENGTH, key("jump"), s.jumpBonus(), AttributeModifier.Operation.ADD_SCALAR);
        MinigameModifiers.set(player, Attribute.SAFE_FALL_DISTANCE, key("safefall"), s.safeFallBonus(), AttributeModifier.Operation.ADD_NUMBER);
        MinigameModifiers.set(player, Attribute.KNOCKBACK_RESISTANCE, key("kbres"), s.knockbackResistance(), AttributeModifier.Operation.ADD_NUMBER);
    }

    private static NamespacedKey key(String name) {
        return MinigameKeys.modifier(GAME, name);
    }

    // =============================================================== tick

    void tick() {
        if (state == State.ENDED) {
            return;
        }

        tick++;

        if (state == State.COUNTDOWN) {
            tickCountdown();
            return;
        }

        long elapsedSeconds = (System.currentTimeMillis() - startMillis) / 1000L;

        if (elapsedSeconds >= manager.getStore().setting("max-race-seconds", 600)) {
            end("time ran out");
            return;
        }

        if (firstFinishTick >= 0 && tick - firstFinishTick >= manager.getStore().setting("finish-timeout-seconds", 60) * 20L) {
            end("the finish timer ran out");
            return;
        }

        for (RallyRacer racer : new ArrayList<>(racers.values())) {
            Player player = Bukkit.getPlayer(racer.uuid);

            if (player == null || !player.isOnline()) {
                racers.remove(racer.uuid);
                leftEarly.add(racer.uuid);
                continue;
            }

            tickRacer(player, racer);

            if (state == State.ENDED) {
                return;
            }
        }

        tickTraps();
        tickWalls();
        tickBlasts();
        tickCrates();

        if (tick % 5 == 0) {
            updatePlacesAndBars();
        }

        if (racers.isEmpty()) {
            end(null);
        }
    }

    private void tickCountdown() {
        long remaining = goTick - tick;

        for (RallyRacer racer : racers.values()) {
            Player player = Bukkit.getPlayer(racer.uuid);

            if (player == null) {
                continue;
            }

            moveHead(player, racer);

            if (remaining % 20 == 0 && remaining > 0 && remaining <= 100) {
                player.sendTitle(ChatColor.YELLOW + String.valueOf(remaining / 20), "", 0, 20, 5);
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 1f, 1f);
            }
        }

        if (remaining > 0) {
            return;
        }

        state = State.RUNNING;
        startMillis = System.currentTimeMillis();

        for (RallyRacer racer : racers.values()) {
            Player player = Bukkit.getPlayer(racer.uuid);

            if (player == null) {
                continue;
            }

            racer.frozenUntilTick = 0;
            setHold(player, racer, false);
            player.sendTitle(ChatColor.GREEN + "GO!", "", 0, 20, 10);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 2f);
        }
    }

    private void tickRacer(Player player, RallyRacer racer) {
        moveHead(player, racer);

        // Timed modifiers.
        setHold(player, racer, tick < Math.max(racer.frozenUntilTick, racer.rootUntilTick));
        setTimed(player, racer.slowOn, tick < racer.slowUntilTick, key("slow"), Attribute.MOVEMENT_SPEED, -0.4D,
                AttributeModifier.Operation.MULTIPLY_SCALAR_1, on -> racer.slowOn = on);
        setTimed(player, racer.boostOn, tick < racer.boostUntilTick, key("boost"), Attribute.MOVEMENT_SPEED, 0.35D,
                AttributeModifier.Operation.ADD_SCALAR, on -> racer.boostOn = on);
        setTimed(player, racer.abilityBoostOn, tick < racer.abilityBoostUntilTick, key("ability"), Attribute.MOVEMENT_SPEED,
                racer.abilityBoostAmount, AttributeModifier.Operation.ADD_SCALAR, on -> racer.abilityBoostOn = on);

        if (tick < racer.pollenUntilTick && tick % 4 == 0) {
            placeTrap(RallyTrap.Kind.POLLEN, player.getLocation(), racer, 60);
        }

        if (racer.shieldCharges > 0 && tick >= racer.shieldUntilTick) {
            racer.shieldCharges = 0;
        }

        // Boost meter on the XP bar, place as the level number.
        racer.meter = Math.min(racer.maxMeter(), racer.meter + racer.meterRegenPerTick());
        player.setExp((float) Math.max(0, Math.min(0.999D, racer.meter / racer.maxMeter())));
        player.setFoodLevel(20);

        Location location = player.getLocation();

        // Left the track or fell out of it: back to the checkpoint.
        if (!track.isInRegion(location) || location.getY() < track.getMinY()) {
            respawn(player, racer, ChatColor.YELLOW + "Back to your checkpoint!");
            return;
        }

        checkCheckpoint(player, racer, location);
        checkWallPush(player, racer, location);
    }

    private interface Toggle {
        void set(boolean on);
    }

    private void setTimed(Player player, boolean currentlyOn, boolean shouldBeOn, NamespacedKey key, Attribute attribute,
                          double amount, AttributeModifier.Operation operation, Toggle toggle) {
        if (shouldBeOn == currentlyOn) {
            return;
        }

        if (shouldBeOn) {
            MinigameModifiers.set(player, attribute, key, amount, operation);
        } else {
            MinigameModifiers.remove(player, attribute, key);
        }

        toggle.set(shouldBeOn);
    }

    private void setHold(Player player, RallyRacer racer, boolean on) {
        if (racer.holdOn == on) {
            return;
        }

        if (on) {
            MinigameModifiers.set(player, Attribute.MOVEMENT_SPEED, key("hold_speed"), -1.0D, AttributeModifier.Operation.MULTIPLY_SCALAR_1);
            MinigameModifiers.set(player, Attribute.JUMP_STRENGTH, key("hold_jump"), -1.0D, AttributeModifier.Operation.MULTIPLY_SCALAR_1);
        } else {
            MinigameModifiers.remove(player, Attribute.MOVEMENT_SPEED, key("hold_speed"));
            MinigameModifiers.remove(player, Attribute.JUMP_STRENGTH, key("hold_jump"));
        }

        racer.holdOn = on;
    }

    private void moveHead(Player player, RallyRacer racer) {
        if (racer.headDisplay == null || !racer.headDisplay.isValid()) {
            return;
        }

        Location location = player.getLocation();
        Vector side = location.getDirection().setY(0);

        if (side.lengthSquared() < 1.0E-4) {
            side = new Vector(1, 0, 0);
        }

        side = side.normalize().crossProduct(new Vector(0, 1, 0)).multiply(0.8D);
        Location target = location.clone().add(side).add(0, 2.2D, 0);

        if (racer.headDisplay.getWorld().equals(target.getWorld())) {
            racer.headDisplay.teleport(target);
        }
    }

    // =============================================================== checkpoints

    private void checkCheckpoint(Player player, RallyRacer racer, Location location) {
        List<RallyTrack.Checkpoint> checkpoints = track.getCheckpoints();
        RallyTrack.Checkpoint next = checkpoints.get(racer.nextCheckpoint);

        if (!next.contains(location)) {
            return;
        }

        racer.respawnPoint = track.getCheckpointLocation(racer.nextCheckpoint);
        boolean lastOfLap = racer.nextCheckpoint == checkpoints.size() - 1;

        if (lastOfLap && racer.lap == track.getLaps() - 1) {
            finish(player, racer);
            return;
        }

        if (lastOfLap) {
            racer.lap++;
            racer.nextCheckpoint = 0;
            player.sendTitle("", ChatColor.AQUA + "Lap " + (racer.lap + 1) + "/" + track.getLaps(), 0, 30, 10);
        } else {
            racer.nextCheckpoint++;
        }

        player.playSound(location, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.4f);
    }

    void respawn(Player player, RallyRacer racer, String message) {
        Location point = racer.respawnPoint == null ? track.getStart(racer.startIndex) : racer.respawnPoint;

        if (point == null) {
            return;
        }

        teleport(player, point);
        player.setVelocity(new Vector(0, 0, 0));
        player.setFallDistance(0);

        if (racer.skipNextRespawnFreeze) {
            racer.skipNextRespawnFreeze = false;
            boostRacer(racer, 0.6D, 30);
            player.getWorld().spawnParticle(Particle.FLAME, point, 30, 0.4, 0.6, 0.4, 0.02);
        } else {
            racer.frozenUntilTick = tick + Math.round(manager.getStore().settingDouble("respawn-freeze-seconds", 1.0D) * 20);
        }

        if (message != null) {
            player.sendMessage(message);
        }
    }

    private void finish(Player player, RallyRacer racer) {
        racer.finished = true;
        racer.finishMillis = System.currentTimeMillis() - startMillis;
        finishOrder.add(racer);
        racer.place = finishOrder.size();

        if (firstFinishTick < 0) {
            firstFinishTick = tick;

            if (racers.size() > 1) {
                broadcast(ChatColor.GOLD + player.getName() + " finished first! Everyone else has "
                        + manager.getStore().setting("finish-timeout-seconds", 60) + " seconds left.");
            }
        }

        String time = formatTime(racer.finishMillis);
        player.sendTitle(ChatColor.GOLD + ordinal(racer.place) + " place!", ChatColor.WHITE + time, 5, 50, 10);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        broadcast(ChatColor.YELLOW + player.getName() + " finished " + ordinal(racer.place) + " in " + time + ".");

        boolean personalBest = manager.getStore().recordTime(track.getId(), racer.uuid, racer.name, racer.finishMillis);

        if (personalBest) {
            player.sendMessage(ChatColor.GREEN + "New personal best on " + track.getDisplayName() + "!");
        }

        // Rewards are given now, while the player is certainly online, and only in real races.
        List<String> rewardLines = new ArrayList<>();

        if (rewardsAllowed()) {
            rewardLines.addAll(manager.getRewards().give(player, racer, track, racer.place));
        }

        removeRacer(player, null);

        if (trial) {
            player.sendMessage(ChatColor.GRAY + "Time trials don't give rewards. Race with others for prizes!");
        } else if (!rewardLines.isEmpty()) {
            player.sendMessage(ChatColor.GOLD + "Race rewards:");

            for (String line : rewardLines) {
                player.sendMessage(ChatColor.GRAY + " - " + line);
            }
        } else if (!rewardsAllowed()) {
            player.sendMessage(ChatColor.GRAY + "Rewards need at least 2 racers in the race.");
        }
    }

    /** Rewards only in real races that still have at least 2 racers who didn't quit. */
    private boolean rewardsAllowed() {
        if (trial || startedWith < 2) {
            return false;
        }

        return startedWith - leftEarly.size() >= 2;
    }

    // =============================================================== places

    private void updatePlacesAndBars() {
        List<RallyRacer> running = new ArrayList<>(racers.values());
        running.sort(Comparator.comparingDouble(this::progress).reversed());

        int place = finishOrder.size() + 1;

        for (RallyRacer racer : running) {
            racer.place = place++;
            Player player = Bukkit.getPlayer(racer.uuid);

            if (player == null) {
                continue;
            }

            player.setLevel(racer.place);

            if (racer.bossBar != null) {
                long millis = System.currentTimeMillis() - startMillis;
                int total = Math.max(1, trial ? 1 : startedWith);
                String title = trial
                        ? ChatColor.YELLOW + "Time trial " + ChatColor.WHITE + formatTime(millis)
                        : ChatColor.YELLOW + "Place " + racer.place + "/" + total
                        + ChatColor.GRAY + "  Lap " + (racer.lap + 1) + "/" + track.getLaps()
                        + ChatColor.WHITE + "  " + formatTime(millis);
                racer.bossBar.setTitle(title);
                racer.bossBar.setProgress(Math.max(0, Math.min(1,
                        (racer.lap * track.getCheckpoints().size() + racer.nextCheckpoint)
                                / (double) (track.getLaps() * track.getCheckpoints().size()))));
            }
        }
    }

    private double progress(RallyRacer racer) {
        Player player = Bukkit.getPlayer(racer.uuid);
        double distance = 0;

        if (player != null) {
            Location next = track.getCheckpointLocation(racer.nextCheckpoint);

            if (next != null && next.getWorld().equals(player.getWorld())) {
                distance = Math.min(9999, next.distance(player.getLocation()));
            }
        }

        return (racer.lap * track.getCheckpoints().size() + racer.nextCheckpoint) * 10000.0D - distance;
    }

    /** The racer one place ahead, or null. */
    RallyRacer racerAhead(RallyRacer racer) {
        RallyRacer best = null;

        for (RallyRacer other : racers.values()) {
            if (other != racer && other.place == racer.place - 1) {
                best = other;
            }
        }

        return best;
    }

    // =============================================================== items

    void useItem(Player player, RallyItems.Kind kind) {
        RallyRacer racer = racers.get(player.getUniqueId());

        if (racer == null) {
            return;
        }

        if (kind == RallyItems.Kind.LEAVE) {
            removeRacer(player, ChatColor.YELLOW + "You left the race.");
            leftEarly.add(player.getUniqueId());
            return;
        }

        if (state != State.RUNNING) {
            return;
        }

        switch (kind) {
            case BOOST -> {
                if (racer.boostOn) {
                    return;
                }

                if (racer.meter < 35) {
                    player.sendActionBar(ChatColor.RED + "Not enough boost!");
                    return;
                }

                racer.meter -= 35;
                racer.boostUntilTick = tick + 30;
                player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.7f, 1.4f);
                player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 8, 0.2, 0.1, 0.2, 0.02);
            }
            case ABILITY -> {
                if (tick < racer.abilityReadyTick) {
                    player.sendActionBar(ChatColor.RED + racer.ability.getDisplayName() + " is recharging.");
                    return;
                }

                RallyAbilityEffects.use(this, player, racer);
                int cooldown = (int) Math.round(racer.ability.getTemplate().getBaseCooldownTicks() * racer.stats.cooldownMultiplier());
                racer.abilityReadyTick = tick + cooldown;
                player.setCooldown(player.getInventory().getItem(RallyItems.SLOT_ABILITY) == null
                        ? Material.PLAYER_HEAD
                        : player.getInventory().getItem(RallyItems.SLOT_ABILITY).getType(), cooldown);
            }
            case CRATE -> useCrateItem(player, racer);
            case CHECKPOINT -> respawn(player, racer, ChatColor.YELLOW + "Back to your checkpoint.");
            default -> {
            }
        }
    }

    private void useCrateItem(Player player, RallyRacer racer) {
        RallyItems.CrateItem item = racer.crateItem;

        if (item == null) {
            return;
        }

        switch (item) {
            case BURST -> boostRacer(racer, 0.8D, 40);
            case TRIPLE_BURST -> boostRacer(racer, 0.6D, 30);
            case SHIELD -> giveShield(racer, 200);
            case GOO_BOMB -> placeTrap(RallyTrap.Kind.GOO, behind(player, 2.0D), racer, 400);
            case SNARE_AHEAD -> {
                RallyRacer ahead = racerAhead(racer);

                if (ahead == null) {
                    player.sendActionBar(ChatColor.GRAY + "Nobody ahead of you!");
                    return;
                }

                debuff(racer, ahead, Debuff.ROOT, 20);
            }
        }

        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 0.8f);
        racer.crateUses--;

        if (racer.crateUses <= 0) {
            racer.crateItem = null;
            player.getInventory().setItem(RallyItems.SLOT_CRATE, null);
        }
    }

    // =============================================================== crates

    private void spawnCrate(int index) {
        World world = track.getWorld();

        if (world == null) {
            return;
        }

        Location location = track.getCrates().get(index).in(world).add(0, 0.5, 0);
        crateDisplays[index] = world.spawn(location, ItemDisplay.class, display -> {
            display.setPersistent(false);
            display.setItemStack(new ItemStack(Material.CHEST));
            display.setBillboard(Display.Billboard.VERTICAL);
        });
    }

    private void tickCrates() {
        World world = track.getWorld();

        if (world == null) {
            return;
        }

        for (int i = 0; i < crateReadyTick.length; i++) {
            if (tick < crateReadyTick[i]) {
                continue;
            }

            if (crateDisplays[i] == null || !crateDisplays[i].isValid()) {
                spawnCrate(i);
            }

            Location crate = track.getCrates().get(i).in(world);

            for (RallyRacer racer : racers.values()) {
                if (racer.crateItem != null) {
                    continue;
                }

                Player player = Bukkit.getPlayer(racer.uuid);

                if (player == null || player.getLocation().distanceSquared(crate) > 2.25D) {
                    continue;
                }

                RallyItems.CrateItem item = rollCrate(racer);
                racer.crateItem = item;
                racer.crateUses = item == RallyItems.CrateItem.TRIPLE_BURST ? 3 : 1;
                player.getInventory().setItem(RallyItems.SLOT_CRATE, RallyItems.crate(item));
                player.playSound(crate, Sound.BLOCK_CHEST_OPEN, 0.8f, 1.2f);
                player.sendActionBar(ChatColor.AQUA + "Got " + item.getDisplayName() + "!");

                crateReadyTick[i] = tick + 200;

                if (crateDisplays[i] != null) {
                    crateDisplays[i].remove();
                    crateDisplays[i] = null;
                }

                break;
            }
        }
    }

    private RallyItems.CrateItem rollCrate(RallyRacer racer) {
        double luck = racer.stats.luckMultiplier();
        double total = 0;

        for (RallyItems.CrateItem item : RallyItems.CrateItem.values()) {
            total += item.weight(luck);
        }

        double roll = ThreadLocalRandom.current().nextDouble(total);

        for (RallyItems.CrateItem item : RallyItems.CrateItem.values()) {
            roll -= item.weight(luck);

            if (roll < 0) {
                return item;
            }
        }

        return RallyItems.CrateItem.BURST;
    }

    // =============================================================== effects used by abilities

    enum Debuff { SLOW, ROOT, DARKNESS }

    /** Applies a debuff from one racer to another, unless a shield blocks it. Duration scales with the owner's Dark Magic. */
    void debuff(RallyRacer owner, RallyRacer target, Debuff debuff, int baseTicks) {
        debuff(owner == null ? 1.0D : owner.stats.debuffMultiplier(), target, debuff, baseTicks);
    }

    void debuff(double ownerMultiplier, RallyRacer target, Debuff debuff, int baseTicks) {
        Player player = Bukkit.getPlayer(target.uuid);

        if (player == null || target.finished) {
            return;
        }

        if (target.shieldCharges > 0) {
            target.shieldCharges--;
            player.playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1f, 1f);
            player.sendActionBar(ChatColor.AQUA + "Your shield blocked it!");
            return;
        }

        long ticks = Math.round(baseTicks * ownerMultiplier);

        switch (debuff) {
            case SLOW -> target.slowUntilTick = Math.max(target.slowUntilTick, tick + ticks);
            case ROOT -> {
                target.rootUntilTick = Math.max(target.rootUntilTick, tick + ticks);
                player.getWorld().spawnParticle(Particle.SPORE_BLOSSOM_AIR, player.getLocation(), 15, 0.3, 0.5, 0.3, 0);
            }
            case DARKNESS -> player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, (int) ticks, 0, false, false, true));
        }
    }

    void boostRacer(RallyRacer racer, double amount, int ticks) {
        racer.abilityBoostAmount = amount;
        racer.abilityBoostUntilTick = tick + ticks;

        Player player = Bukkit.getPlayer(racer.uuid);

        if (player != null && racer.abilityBoostOn) {
            // Re-apply with the new amount.
            MinigameModifiers.set(player, Attribute.MOVEMENT_SPEED, key("ability"), amount, AttributeModifier.Operation.ADD_SCALAR);
        }
    }

    void giveShield(RallyRacer racer, int ticks) {
        racer.shieldCharges = 1;
        racer.shieldUntilTick = tick + ticks;
        Player player = Bukkit.getPlayer(racer.uuid);

        if (player != null) {
            player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_TURTLE, 1f, 1f);
        }
    }

    void clearDebuffs(RallyRacer racer) {
        racer.slowUntilTick = 0;
        racer.rootUntilTick = 0;
        Player player = Bukkit.getPlayer(racer.uuid);

        if (player != null) {
            player.removePotionEffect(PotionEffectType.DARKNESS);
        }
    }

    /** Knockback that respects the target's Power (knockback resistance). */
    void push(RallyRacer target, Vector velocity) {
        Player player = Bukkit.getPlayer(target.uuid);

        if (player == null || target.finished) {
            return;
        }

        if (target.shieldCharges > 0) {
            target.shieldCharges--;
            player.sendActionBar(ChatColor.AQUA + "Your shield blocked it!");
            return;
        }

        double resist = 1.0D - target.stats.knockbackResistance();
        player.setVelocity(player.getVelocity().add(velocity.multiply(resist)));
    }

    /** Other racers within range of a location. */
    List<RallyRacer> racersNear(Location location, double range, RallyRacer except) {
        List<RallyRacer> near = new ArrayList<>();

        for (RallyRacer other : racers.values()) {
            if (other == except || other.finished) {
                continue;
            }

            Player player = Bukkit.getPlayer(other.uuid);

            if (player != null && player.getWorld().equals(location.getWorld())
                    && player.getLocation().distanceSquared(location) <= range * range) {
                near.add(other);
            }
        }

        return near;
    }

    Location behind(Player player, double distance) {
        Vector back = player.getLocation().getDirection().setY(0);

        if (back.lengthSquared() < 1.0E-4) {
            back = new Vector(0, 0, 1);
        }

        back = back.normalize().multiply(-distance);
        Location spot = player.getLocation().clone().add(back);
        spot.setY(Math.floor(player.getLocation().getY()));
        return spot;
    }

    // =============================================================== traps

    void placeTrap(RallyTrap.Kind kind, Location location, RallyRacer owner, int lifetimeTicks) {
        if (!track.isInRegion(location)) {
            return;
        }

        Entity display = RallyTrapVisuals.spawn(kind, location);
        traps.add(new RallyTrap(kind, location, owner == null ? null : owner.uuid, tick + lifetimeTicks,
                owner == null ? 1.0D : owner.stats.debuffMultiplier(), display));
    }

    private void tickTraps() {
        Iterator<RallyTrap> iterator = traps.iterator();

        while (iterator.hasNext()) {
            RallyTrap trap = iterator.next();

            if (tick >= trap.expiresTick || trap.used) {
                trap.removeDisplay();
                iterator.remove();
                continue;
            }

            if (trap.kind == RallyTrap.Kind.POLLEN && tick % 4 == 0) {
                trap.location.getWorld().spawnParticle(Particle.FALLING_NECTAR, trap.location.clone().add(0, 0.5, 0), 2, 0.3, 0.2, 0.3, 0);
            }

            for (RallyRacer racer : racers.values()) {
                if (racer.finished || (racer.uuid.equals(trap.owner) && !trap.affectsOwner())) {
                    continue;
                }

                Player player = Bukkit.getPlayer(racer.uuid);

                if (player == null || !player.getWorld().equals(trap.location.getWorld())) {
                    continue;
                }

                Location at = player.getLocation();
                double dx = at.getX() - trap.location.getX();
                double dz = at.getZ() - trap.location.getZ();
                double dy = at.getY() - trap.location.getY();
                double r = trap.radius();

                if (dx * dx + dz * dz > r * r || dy < -1.0D || dy > 2.0D) {
                    continue;
                }

                Long last = trap.lastHit.get(racer.uuid);

                if (last != null && tick - last < 20) {
                    continue;
                }

                trap.lastHit.put(racer.uuid, tick);
                trigger(trap, racer, player);

                if (!trap.isMultiUse()) {
                    trap.used = true;
                    break;
                }
            }
        }
    }

    private void trigger(RallyTrap trap, RallyRacer racer, Player player) {
        switch (trap.kind) {
            case SPIKE_MINE -> {
                debuff(trap.ownerDebuffMultiplier, racer, Debuff.SLOW, 40);
                push(racer, new Vector(0, 0.8, 0));
                player.getWorld().spawnParticle(Particle.CRIT, player.getLocation(), 20, 0.3, 0.3, 0.3, 0.1);
                player.playSound(player.getLocation(), Sound.ENTITY_PUFFER_FISH_STING, 1f, 1f);
            }
            case GOO -> {
                debuff(trap.ownerDebuffMultiplier, racer, Debuff.SLOW, 60);
                player.playSound(player.getLocation(), Sound.BLOCK_HONEY_BLOCK_SLIDE, 1f, 1f);
            }
            case FROST -> {
                debuff(trap.ownerDebuffMultiplier, racer, Debuff.SLOW, 30);
                Vector slide = new Vector(ThreadLocalRandom.current().nextDouble(-1, 1), 0.1, ThreadLocalRandom.current().nextDouble(-1, 1));
                push(racer, slide.normalize().multiply(0.9));
                player.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.6f, 1.6f);
            }
            case FAKE_CRATE -> {
                debuff(trap.ownerDebuffMultiplier, racer, Debuff.ROOT, 20);
                player.sendActionBar(ChatColor.RED + "It was a Mimic!");
                player.playSound(player.getLocation(), Sound.BLOCK_CHEST_CLOSE, 1f, 0.6f);
            }
            case BOUNCE_PAD -> {
                player.setVelocity(player.getVelocity().setY(1.3));
                player.playSound(player.getLocation(), Sound.BLOCK_WOOL_STEP, 1f, 0.6f);
            }
            case POLLEN -> debuff(trap.ownerDebuffMultiplier, racer, Debuff.SLOW, 20);
        }
    }

    // =============================================================== walls

    /** Places a temporary wall; blocks only go where there is air inside the track. */
    void placeWall(Player owner, Material material) {
        Location base = behind(owner, 2.0D);
        Vector forward = owner.getLocation().getDirection().setY(0);

        if (forward.lengthSquared() < 1.0E-4) {
            forward = new Vector(0, 0, 1);
        }

        Vector side = forward.normalize().crossProduct(new Vector(0, 1, 0)).normalize();

        for (int s = -1; s <= 1; s++) {
            for (int h = 0; h < 2; h++) {
                Location spot = base.clone().add(side.clone().multiply(s)).add(0, h, 0);

                if (!track.isInRegion(spot)) {
                    continue;
                }

                Block block = spot.getBlock();

                if (manager.getTempBlocks().place(block, material, id)) {
                    walls.add(new WallBlock(block, tick + 160));
                }
            }
        }
    }

    private void tickWalls() {
        Iterator<WallBlock> iterator = walls.iterator();

        while (iterator.hasNext()) {
            WallBlock wall = iterator.next();

            if (tick >= wall.expiresTick()) {
                manager.getTempBlocks().remove(wall.block());
                iterator.remove();
            }
        }
    }

    private void checkWallPush(Player player, RallyRacer racer, Location location) {
        if (walls.isEmpty()) {
            racer.wallPushTicks = 0;
            return;
        }

        Block touching = null;

        for (WallBlock wall : walls) {
            Block block = wall.block();

            if (block.getWorld().equals(location.getWorld())
                    && Math.abs(block.getX() + 0.5 - location.getX()) < 1.0
                    && Math.abs(block.getZ() + 0.5 - location.getZ()) < 1.0
                    && block.getY() >= location.getBlockY() - 1
                    && block.getY() <= location.getBlockY() + 1) {
                touching = block;
                break;
            }
        }

        if (touching == null) {
            racer.wallPushTicks = 0;
            return;
        }

        racer.wallPushTicks++;

        if (racer.wallPushTicks >= racer.stats.wallPushTicks()) {
            racer.wallPushTicks = 0;
            breakWallColumn(touching);
            player.playSound(location, Sound.BLOCK_STONE_BREAK, 1f, 1f);
        }
    }

    private void breakWallColumn(Block block) {
        Iterator<WallBlock> iterator = walls.iterator();

        while (iterator.hasNext()) {
            WallBlock wall = iterator.next();
            Block other = wall.block();

            if (other.getX() == block.getX() && other.getZ() == block.getZ() && other.getWorld().equals(block.getWorld())) {
                other.getWorld().spawnParticle(Particle.BLOCK, other.getLocation().add(0.5, 0.5, 0.5), 12,
                        0.3, 0.3, 0.3, other.getBlockData());
                manager.getTempBlocks().remove(other);
                iterator.remove();
            }
        }
    }

    // =============================================================== blasts

    void scheduleBlast(RallyRacer owner, int fuseTicks) {
        pendingBlasts.add(new PendingBlast(owner.uuid, tick + fuseTicks));
    }

    private void tickBlasts() {
        Iterator<PendingBlast> iterator = pendingBlasts.iterator();

        while (iterator.hasNext()) {
            PendingBlast blast = iterator.next();
            RallyRacer owner = racers.get(blast.owner());
            Player player = owner == null ? null : Bukkit.getPlayer(owner.uuid);

            if (player == null) {
                iterator.remove();
                continue;
            }

            if (tick < blast.fireTick()) {
                player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation().add(0, 1, 0), 3, 0.2, 0.2, 0.2, 0);
                continue;
            }

            iterator.remove();
            Location center = player.getLocation();
            center.getWorld().spawnParticle(Particle.EXPLOSION, center, 1);
            center.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.2f);

            for (RallyRacer target : racersNear(center, 5.0D, owner)) {
                Player targetPlayer = Bukkit.getPlayer(target.uuid);

                if (targetPlayer == null) {
                    continue;
                }

                Vector away = targetPlayer.getLocation().toVector().subtract(center.toVector()).setY(0);

                if (away.lengthSquared() < 1.0E-4) {
                    away = new Vector(1, 0, 0);
                }

                push(target, away.normalize().multiply(1.4).setY(0.5));
            }
        }
    }

    // =============================================================== attacks

    /** Hitting another racer shoves them (Power), at most once a second. */
    void attack(Player attacker, Entity target) {
        RallyRacer racer = racers.get(attacker.getUniqueId());

        if (racer == null || state != State.RUNNING || !(target instanceof Player targetPlayer)) {
            return;
        }

        RallyRacer victim = racers.get(targetPlayer.getUniqueId());

        if (victim == null || tick - racer.lastShoveTick < 20) {
            return;
        }

        racer.lastShoveTick = tick;
        Vector direction = targetPlayer.getLocation().toVector().subtract(attacker.getLocation().toVector()).setY(0);

        if (direction.lengthSquared() < 1.0E-4) {
            return;
        }

        push(victim, direction.normalize().multiply(racer.stats.shoveStrength()).setY(0.3));
        targetPlayer.playSound(targetPlayer.getLocation(), Sound.ENTITY_PLAYER_ATTACK_KNOCKBACK, 1f, 1f);
    }

    // =============================================================== leaving and ending

    boolean isParticipant(UUID uuid) {
        return state != State.ENDED && racers.containsKey(uuid);
    }

    RallyRacer getRacer(UUID uuid) {
        return racers.get(uuid);
    }

    boolean isOwnTeleport(UUID uuid) {
        return ownTeleports.contains(uuid);
    }

    boolean teleport(Player player, Location location) {
        ownTeleports.add(player.getUniqueId());

        try {
            return player.teleport(location);
        } finally {
            ownTeleports.remove(player.getUniqueId());
        }
    }

    /** Takes one racer out of the race and restores them. Safe to call more than once. */
    void removeRacer(Player player, String message) {
        RallyRacer racer = racers.remove(player.getUniqueId());

        if (racer == null) {
            return;
        }

        cleanupRacerVisuals(racer);

        if (!racer.finished) {
            racer.finished = true;
        }

        boolean restored = manager.getRecovery().restore(player, true);
        ParkourCubitLockManager.unlock(plugin, player);
        player.setCooldown(Material.PLAYER_HEAD, 0);

        if (!restored) {
            player.sendMessage(ChatColor.RED + "Your items couldn't be restored right now. They're saved safely and will "
                    + "come back when you rejoin; staff have been told.");
        } else if (message != null) {
            player.sendMessage(message);
        }

        if (racers.isEmpty() && state != State.ENDED) {
            end(null);
        }
    }

    /** Player died anyway: drop them without restoring (the shared layer restores on respawn). */
    void dropAfterDeath(Player player) {
        RallyRacer racer = racers.remove(player.getUniqueId());

        if (racer == null) {
            return;
        }

        leftEarly.add(racer.uuid);
        cleanupRacerVisuals(racer);
        ParkourCubitLockManager.unlock(plugin, player);

        if (racers.isEmpty() && state != State.ENDED) {
            end(null);
        }
    }

    void markLeftEarly(UUID uuid) {
        leftEarly.add(uuid);
    }

    private void cleanupRacerVisuals(RallyRacer racer) {
        if (racer.bossBar != null) {
            racer.bossBar.removeAll();
            racer.bossBar = null;
        }

        if (racer.headDisplay != null) {
            racer.headDisplay.remove();
            racer.headDisplay = null;
        }
    }

    /** Ends the race, restoring everyone still in it. Safe to call more than once. */
    void end(String reason) {
        if (state == State.ENDED) {
            return;
        }

        state = State.ENDED;

        for (RallyRacer racer : new ArrayList<>(racers.values())) {
            Player player = Bukkit.getPlayer(racer.uuid);

            if (player == null) {
                racers.remove(racer.uuid);
                continue;
            }

            String message = reason == null
                    ? ChatColor.YELLOW + "The race is over."
                    : ChatColor.YELLOW + "The race ended because " + reason + ". You didn't finish this time.";
            removeRacer(player, message);
        }

        racers.clear();

        for (RallyTrap trap : traps) {
            trap.removeDisplay();
        }

        traps.clear();

        for (Entity display : crateDisplays) {
            if (display != null && display.isValid()) {
                display.remove();
            }
        }

        walls.clear();
        manager.getTempBlocks().removeOwnedBy(id);
        manager.onSessionEnded(this);
    }

    private void broadcast(String message) {
        for (RallyRacer racer : racers.values()) {
            Player player = Bukkit.getPlayer(racer.uuid);

            if (player != null) {
                player.sendMessage(message);
            }
        }
    }

    // =============================================================== helpers

    long getTick() {
        return tick;
    }

    RallyTrack getTrack() {
        return track;
    }

    boolean isTrial() {
        return trial;
    }

    boolean isRunning() {
        return state != State.ENDED;
    }

    Main getPlugin() {
        return plugin;
    }

    static String formatTime(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis / 1000) % 60;
        long tenths = (millis / 100) % 10;
        return minutes + ":" + (seconds < 10 ? "0" : "") + seconds + "." + tenths;
    }

    static String ordinal(int place) {
        if (place % 100 >= 11 && place % 100 <= 13) {
            return place + "th";
        }

        return switch (place % 10) {
            case 1 -> place + "st";
            case 2 -> place + "nd";
            case 3 -> place + "rd";
            default -> place + "th";
        };
    }

    private static String displayName(Cubit cubit) {
        if (cubit.getName() != null && !cubit.getName().isBlank()) {
            return cubit.getName();
        }

        return cubit.getCubitBase() == null ? "your Cubit" : cubit.getCubitBase().getName();
    }

    /** Stat XP for this result, scaled by place. */
    static int statXp(RallyTrack track, CubitStat stat, int place) {
        double multiplier = switch (place) {
            case 1 -> 2.0D;
            case 2 -> 1.5D;
            case 3 -> 1.25D;
            default -> 1.0D;
        };

        return (int) Math.round(track.getStatXp().getOrDefault(stat, 0) * multiplier);
    }
}
