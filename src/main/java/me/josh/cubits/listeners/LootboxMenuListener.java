package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.lootbox.Lootbox;
import me.josh.cubits.lootbox.LootboxEntry;
import me.josh.cubits.lootbox.LootboxOpeningManager;
import me.josh.cubits.menus.shopkeepers.LootBoxMenu;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

public class LootboxMenuListener implements Listener {
    private static final String MENU_TITLE = "Loot Box Menu";

    private static final Color[] ROULETTE_COLORS = {
            Color.AQUA,
            Color.FUCHSIA,
            Color.LIME,
            Color.YELLOW,
            Color.ORANGE,
            Color.RED,
            Color.PURPLE
    };

    private final Main plugin;

    public LootboxMenuListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        Entity clickedEntity = event.getRightClicked();

        if (!(clickedEntity instanceof Villager villager)) {
            return;
        }

        if (villager.getCustomName() == null) {
            return;
        }

        if (!villager.getCustomName().equalsIgnoreCase("Lootbox Menu")) {
            return;
        }

        event.setCancelled(true);

        if (LootboxOpeningManager.isOpening(player)) {
            player.sendMessage(ChatColor.RED + "Your lootbox is still opening!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            return;
        }

        LootBoxMenu.OpenLootBoxMenu(plugin, player);
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 1.0F, 1.0F);
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!event.getView().getTitle().startsWith(MENU_TITLE)) {
            return;
        }

        event.setCancelled(true);

        if (event.getRawSlot() >= event.getView().getTopInventory().getSize()) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType().isAir()) {
            return;
        }

        if (clickedItem.getType() == Material.GRAY_STAINED_GLASS_PANE) {
            return;
        }

        if (clickedItem.getType() == Material.BARRIER) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0F, 1.0F);
            player.closeInventory();
            return;
        }

        if (LootboxOpeningManager.isOpening(player)) {
            player.sendMessage(ChatColor.RED + "Your lootbox is already opening!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            player.closeInventory();
            return;
        }

        if (clickedItem.getType() != Material.CLOCK) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            player.closeInventory();
            return;
        }

        ItemBase keyItem = getKeyFromClickedItem(clickedItem);

        if (keyItem == null) {
            return;
        }

        Lootbox lootbox = getLootboxForKey(keyItem);

        if (lootbox == null) {
            return;
        }

        if (!hasAtLeastOneKey(profile, keyItem)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            player.sendMessage(ChatColor.RED + "You do not have any " + keyItem.getName() + ChatColor.RED + " keys.");
            return;
        }

        if (!LootboxOpeningManager.beginOpening(player)) {
            player.sendMessage(ChatColor.RED + "Your lootbox is already opening!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            player.closeInventory();
            return;
        }

        profile.removeCubitItem(keyItem, 1);
        player.closeInventory();

        LootboxEntry reward = rollReward(lootbox);

        if (reward == null) {
            profile.addCubitItem(keyItem, 1);
            LootboxOpeningManager.finishOpening(player);

            player.sendMessage(ChatColor.RED + "That lootbox did not contain a valid reward. Your key was refunded.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            return;
        }

        startLootboxAnimation(player, profile, reward);
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!event.getView().getTitle().startsWith(MENU_TITLE)) {
            return;
        }

        int topInventorySize = event.getView().getTopInventory().getSize();

        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < topInventorySize) {
                event.setCancelled(true);
                return;
            }
        }
    }

    private ItemBase getKeyFromClickedItem(ItemStack clickedItem) {
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = clickedItem.getItemMeta();

        if (itemMeta == null) {
            return null;
        }

        NamespacedKey identifierKey = new NamespacedKey(plugin, "identifier");
        PersistentDataContainer container = itemMeta.getPersistentDataContainer();

        String identifier = container.get(identifierKey, PersistentDataType.STRING);

        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        return CubitDatabase.getDummyItem(identifier);
    }

    private boolean hasAtLeastOneKey(PlayerProfile profile, ItemBase keyItem) {
        if (profile == null || keyItem == null) {
            return false;
        }

        CubitItemStack keyStack = profile.getCubitItemByIdentifier(keyItem.getIdentifier());

        return keyStack != null && keyStack.getAmount() > 0;
    }

    private Lootbox getLootboxForKey(ItemBase keyItem) {
        if (keyItem == null) {
            return null;
        }

        if (keyItem == ItemBase.KEY_MOSSY) {
            return Lootbox.MOSSY_LOOTBOX;
        }

        if (keyItem == ItemBase.KEY_DUSTY) {
            return Lootbox.DUSTY_LOOTBOX;
        }

        if (keyItem == ItemBase.KEY_ICY) {
            return Lootbox.FROSTY_LOOTBOX;
        }

        if (keyItem == ItemBase.KEY_PIRATE) {
            return Lootbox.PIRATE_LOOTBOX;
        }

        return null;
    }

    private LootboxEntry rollReward(Lootbox lootbox) {
        if (lootbox == null || lootbox.getWeightedLootboxEnteries() == null) {
            return null;
        }

        Object weightedValue = lootbox.getWeightedLootboxEnteries().getWeightedValue();

        if (!(weightedValue instanceof LootboxEntry reward)) {
            return null;
        }

        return reward;
    }

    private void startLootboxAnimation(Player player, PlayerProfile profile, LootboxEntry reward) {
        player.sendMessage(ChatColor.LIGHT_PURPLE + "Opening lootbox...");
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 1.0F, 1.25F);

        new BukkitRunnable() {
            private int ticksElapsed = 0;
            private final int animationLengthTicks = 70;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    reward.obtain(profile);
                    LootboxOpeningManager.finishOpening(player);
                    cancel();
                    return;
                }

                if (ticksElapsed >= animationLengthTicks) {
                    finishLootboxAnimation(player, profile, reward);
                    LootboxOpeningManager.finishOpening(player);
                    cancel();
                    return;
                }

                playRouletteTick(player, ticksElapsed);
                ticksElapsed += 2;
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void playRouletteTick(Player player, int ticksElapsed) {
        Location location = player.getLocation().add(0.0D, 1.2D, 0.0D);
        World world = player.getWorld();

        float pitch = Math.min(2.0F, 0.65F + (ticksElapsed / 55.0F));

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.8F, pitch);

        if (ticksElapsed % 8 == 0) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.65F, pitch);
        }

        Color color = ROULETTE_COLORS[(ticksElapsed / 2) % ROULETTE_COLORS.length];
        Particle.DustOptions dustOptions = new Particle.DustOptions(color, 1.35F);

        double angle = ticksElapsed * 0.35D;

        for (int i = 0; i < 7; i++) {
            double theta = angle + ((Math.PI * 2.0D) / 7.0D) * i;

            Location particleLocation = location.clone().add(Math.cos(theta) * 0.85D, Math.sin((ticksElapsed + i) * 0.25D) * 0.2D, Math.sin(theta) * 0.85D);

            world.spawnParticle(Particle.DUST, particleLocation, 4, 0.03D, 0.03D, 0.03D, 0.0D, dustOptions);
        }

        world.spawnParticle(Particle.ENCHANT, location, 12, 0.45D, 0.45D, 0.45D, 0.25D);
    }

    private void finishLootboxAnimation(Player player, PlayerProfile profile, LootboxEntry reward) {
        reward.obtain(profile);

        String rewardName = reward.getRewardName();

        player.sendTitle(
                ChatColor.GOLD + "Lootbox Opened!", ChatColor.WHITE + rewardName, 10, 60, 20
        );

        player.sendMessage(
                ChatColor.LIGHT_PURPLE + "You received " + ChatColor.WHITE + rewardName + ChatColor.LIGHT_PURPLE + "!"
        );

        //player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0F, 1.0F);
        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0F, 1.45F);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.15F);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8F, 1.25F);

        //spawnFireworkEffect(player);
    }

    private void spawnFireworkEffect(Player player) {
        Location location = player.getLocation().add(0.0D, 1.0D, 0.0D);
        World world = player.getWorld();

        Firework firework = world.spawn(location, Firework.class);
        FireworkMeta fireworkMeta = firework.getFireworkMeta();

        fireworkMeta.addEffect(
                FireworkEffect.builder()
                        .with(FireworkEffect.Type.BALL_LARGE)
                        .withColor(Color.AQUA, Color.FUCHSIA, Color.LIME, Color.YELLOW)
                        .withFade(Color.WHITE)
                        .trail(true)
                        .flicker(true)
                        .build()
        );

        fireworkMeta.setPower(0);
        firework.setFireworkMeta(fireworkMeta);

        Bukkit.getScheduler().runTaskLater(plugin, firework::detonate, 2L);
    }
}