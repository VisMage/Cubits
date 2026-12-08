package me.josh.cubits.minigame.common;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Everything about a player that a minigame may change, captured before the game starts.
 *
 * Items are stored with Paper's {@link ItemStack#serializeAsBytes()}, which is upgraded by
 * the server's data fixers, so a snapshot written on one version still restores after an update.
 */
public final class PlayerSnapshot {

    private static final int FORMAT_VERSION = 1;

    private final UUID playerUuid;
    private final String playerName;
    private final String gameId;

    private String worldName;
    private UUID worldUuid;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;

    private GameMode gameMode;
    private double health;
    private int foodLevel;
    private float saturation;
    private float exhaustion;
    private int level;
    private float exp;
    private int totalExperience;
    private int fireTicks;
    private int remainingAir;
    private boolean allowFlight;
    private boolean flying;
    private float walkSpeed;
    private float flySpeed;

    private ItemStack[] inventory = new ItemStack[0];
    private final List<PotionEffect> effects = new ArrayList<>();

    private PlayerSnapshot(UUID playerUuid, String playerName, String gameId) {
        this.playerUuid = playerUuid;
        this.playerName = playerName;
        this.gameId = gameId;
    }

    public static PlayerSnapshot capture(Player player, String gameId) {
        PlayerSnapshot snapshot = new PlayerSnapshot(player.getUniqueId(), player.getName(), gameId);

        Location location = player.getLocation();
        snapshot.worldName = location.getWorld() == null ? null : location.getWorld().getName();
        snapshot.worldUuid = location.getWorld() == null ? null : location.getWorld().getUID();
        snapshot.x = location.getX();
        snapshot.y = location.getY();
        snapshot.z = location.getZ();
        snapshot.yaw = location.getYaw();
        snapshot.pitch = location.getPitch();

        snapshot.gameMode = player.getGameMode();
        snapshot.health = player.getHealth();
        snapshot.foodLevel = player.getFoodLevel();
        snapshot.saturation = player.getSaturation();
        snapshot.exhaustion = player.getExhaustion();
        snapshot.level = player.getLevel();
        snapshot.exp = player.getExp();
        snapshot.totalExperience = player.getTotalExperience();
        snapshot.fireTicks = player.getFireTicks();
        snapshot.remainingAir = player.getRemainingAir();
        snapshot.allowFlight = player.getAllowFlight();
        snapshot.flying = player.isFlying();
        snapshot.walkSpeed = player.getWalkSpeed();
        snapshot.flySpeed = player.getFlySpeed();

        ItemStack[] contents = player.getInventory().getContents();
        snapshot.inventory = new ItemStack[contents.length];

        for (int i = 0; i < contents.length; i++) {
            snapshot.inventory[i] = isEmpty(contents[i]) ? null : contents[i].clone();
        }

        snapshot.effects.addAll(player.getActivePotionEffects());

        return snapshot;
    }

    /** Puts the player back exactly as captured. Teleport is optional so callers can skip it (e.g. on respawn). */
    public void apply(Player player, boolean teleport) {
        player.closeInventory();

        ItemStack[] restored = new ItemStack[player.getInventory().getSize()];

        for (int i = 0; i < restored.length && i < inventory.length; i++) {
            restored[i] = inventory[i] == null ? null : inventory[i].clone();
        }

        player.getInventory().setContents(restored);
        player.updateInventory();

        for (PotionEffect active : new ArrayList<>(player.getActivePotionEffects())) {
            player.removePotionEffect(active.getType());
        }

        for (PotionEffect effect : effects) {
            player.addPotionEffect(effect);
        }

        if (gameMode != null) {
            player.setGameMode(gameMode);
        }

        player.setAllowFlight(allowFlight);
        player.setFlying(allowFlight && flying);
        player.setWalkSpeed(walkSpeed);
        player.setFlySpeed(flySpeed);

        double maxHealth = 20.0D;
        AttributeInstance maxHealthAttribute = player.getAttribute(Attribute.MAX_HEALTH);

        if (maxHealthAttribute != null) {
            maxHealth = maxHealthAttribute.getValue();
        }

        player.setHealth(Math.max(0.5D, Math.min(health, maxHealth)));
        player.setFoodLevel(foodLevel);
        player.setSaturation(saturation);
        player.setExhaustion(exhaustion);
        player.setLevel(level);
        player.setExp(exp);
        player.setTotalExperience(totalExperience);
        player.setFireTicks(fireTicks);
        player.setRemainingAir(remainingAir);
        player.setFallDistance(0.0F);

        if (teleport) {
            Location location = getLocation();

            if (location != null) {
                player.teleport(location);
            }
        }
    }

    public Location getLocation() {
        World world = worldUuid == null ? null : Bukkit.getWorld(worldUuid);

        if (world == null && worldName != null) {
            world = Bukkit.getWorld(worldName);
        }

        if (world == null) {
            world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);

            if (world == null) {
                return null;
            }

            return world.getSpawnLocation();
        }

        return new Location(world, x, y, z, yaw, pitch);
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public String getGameId() {
        return gameId;
    }

    public int countItems() {
        int count = 0;

        for (ItemStack item : inventory) {
            if (!isEmpty(item)) {
                count++;
            }
        }

        return count;
    }

    /** True when both snapshots hold the same items in the same slots. */
    public boolean sameItemsAs(PlayerSnapshot other) {
        if (other == null) {
            return false;
        }

        int size = Math.max(inventory.length, other.inventory.length);

        for (int i = 0; i < size; i++) {
            ItemStack a = i < inventory.length ? inventory[i] : null;
            ItemStack b = i < other.inventory.length ? other.inventory[i] : null;

            if (isEmpty(a) && isEmpty(b)) {
                continue;
            }

            if (isEmpty(a) || isEmpty(b)) {
                return false;
            }

            if (a.getAmount() != b.getAmount() || !a.isSimilar(b)) {
                return false;
            }
        }

        return true;
    }

    // ---------------------------------------------------------------- YAML

    public YamlConfiguration toYaml() {
        YamlConfiguration yaml = new YamlConfiguration();

        yaml.set("format-version", FORMAT_VERSION);
        yaml.set("player-uuid", playerUuid.toString());
        yaml.set("player-name", playerName);
        yaml.set("game", gameId);
        yaml.set("created", System.currentTimeMillis());

        yaml.set("location.world", worldName);
        yaml.set("location.world-uuid", worldUuid == null ? null : worldUuid.toString());
        yaml.set("location.x", x);
        yaml.set("location.y", y);
        yaml.set("location.z", z);
        yaml.set("location.yaw", (double) yaw);
        yaml.set("location.pitch", (double) pitch);

        yaml.set("state.game-mode", gameMode == null ? null : gameMode.name());
        yaml.set("state.health", health);
        yaml.set("state.food-level", foodLevel);
        yaml.set("state.saturation", (double) saturation);
        yaml.set("state.exhaustion", (double) exhaustion);
        yaml.set("state.level", level);
        yaml.set("state.exp", (double) exp);
        yaml.set("state.total-experience", totalExperience);
        yaml.set("state.fire-ticks", fireTicks);
        yaml.set("state.remaining-air", remainingAir);
        yaml.set("state.allow-flight", allowFlight);
        yaml.set("state.flying", flying);
        yaml.set("state.walk-speed", (double) walkSpeed);
        yaml.set("state.fly-speed", (double) flySpeed);

        yaml.set("inventory.size", inventory.length);

        for (int i = 0; i < inventory.length; i++) {
            if (!isEmpty(inventory[i])) {
                yaml.set("inventory.slots." + i, Base64.getEncoder().encodeToString(inventory[i].serializeAsBytes()));
            }
        }

        int index = 0;

        for (PotionEffect effect : effects) {
            String path = "effects." + index++;
            yaml.set(path + ".type", effect.getType().getKey().toString());
            yaml.set(path + ".duration", effect.getDuration());
            yaml.set(path + ".amplifier", effect.getAmplifier());
            yaml.set(path + ".ambient", effect.isAmbient());
            yaml.set(path + ".particles", effect.hasParticles());
            yaml.set(path + ".icon", effect.hasIcon());
        }

        return yaml;
    }

    public static PlayerSnapshot fromYaml(YamlConfiguration yaml) {
        String uuidText = yaml.getString("player-uuid");

        if (uuidText == null) {
            throw new IllegalArgumentException("Recovery file has no player-uuid.");
        }

        PlayerSnapshot snapshot = new PlayerSnapshot(
                UUID.fromString(uuidText),
                yaml.getString("player-name", "unknown"),
                yaml.getString("game", "unknown")
        );

        snapshot.worldName = yaml.getString("location.world");
        String worldUuid = yaml.getString("location.world-uuid");
        snapshot.worldUuid = worldUuid == null ? null : UUID.fromString(worldUuid);
        snapshot.x = yaml.getDouble("location.x");
        snapshot.y = yaml.getDouble("location.y");
        snapshot.z = yaml.getDouble("location.z");
        snapshot.yaw = (float) yaml.getDouble("location.yaw");
        snapshot.pitch = (float) yaml.getDouble("location.pitch");

        String mode = yaml.getString("state.game-mode");
        snapshot.gameMode = mode == null ? GameMode.SURVIVAL : GameMode.valueOf(mode);
        snapshot.health = yaml.getDouble("state.health", 20.0D);
        snapshot.foodLevel = yaml.getInt("state.food-level", 20);
        snapshot.saturation = (float) yaml.getDouble("state.saturation", 5.0D);
        snapshot.exhaustion = (float) yaml.getDouble("state.exhaustion", 0.0D);
        snapshot.level = yaml.getInt("state.level");
        snapshot.exp = (float) yaml.getDouble("state.exp");
        snapshot.totalExperience = yaml.getInt("state.total-experience");
        snapshot.fireTicks = yaml.getInt("state.fire-ticks");
        snapshot.remainingAir = yaml.getInt("state.remaining-air", 300);
        snapshot.allowFlight = yaml.getBoolean("state.allow-flight");
        snapshot.flying = yaml.getBoolean("state.flying");
        snapshot.walkSpeed = (float) yaml.getDouble("state.walk-speed", 0.2D);
        snapshot.flySpeed = (float) yaml.getDouble("state.fly-speed", 0.1D);

        int size = yaml.getInt("inventory.size", 41);
        snapshot.inventory = new ItemStack[size];
        ConfigurationSection slots = yaml.getConfigurationSection("inventory.slots");

        if (slots != null) {
            for (Map.Entry<String, Object> entry : slots.getValues(false).entrySet()) {
                int slot = Integer.parseInt(entry.getKey());

                if (slot < 0 || slot >= size) {
                    throw new IllegalArgumentException("Recovery file has an item in slot " + slot + " outside the inventory.");
                }

                byte[] bytes = Base64.getDecoder().decode(String.valueOf(entry.getValue()));
                snapshot.inventory[slot] = ItemStack.deserializeBytes(bytes);
            }
        }

        ConfigurationSection effectSection = yaml.getConfigurationSection("effects");

        if (effectSection != null) {
            for (String key : effectSection.getKeys(false)) {
                ConfigurationSection e = effectSection.getConfigurationSection(key);

                if (e == null) {
                    continue;
                }

                NamespacedKey typeKey = NamespacedKey.fromString(e.getString("type", ""));
                PotionEffectType type = typeKey == null ? null : Registry.EFFECT.get(typeKey);

                if (type == null) {
                    continue;
                }

                snapshot.effects.add(new PotionEffect(
                        type,
                        e.getInt("duration"),
                        e.getInt("amplifier"),
                        e.getBoolean("ambient"),
                        e.getBoolean("particles", true),
                        e.getBoolean("icon", true)
                ));
            }
        }

        return snapshot;
    }

    private static boolean isEmpty(ItemStack item) {
        return item == null || item.getType().isAir() || item.getAmount() <= 0;
    }
}
