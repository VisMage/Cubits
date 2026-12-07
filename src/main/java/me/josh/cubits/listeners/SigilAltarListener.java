package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.cubitentity.CreateHead;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.menus.SigilAltarMenu;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.sigil.SigilAltarOpeningManager;
import me.josh.cubits.sigil.SigilstoneManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

public class SigilAltarListener implements Listener {
    private static final String ALTAR_TAG = "sigil_altar";

    private final Main plugin;

    public SigilAltarListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClickAltar(PlayerInteractEntityEvent event) {
        Entity clickedEntity = event.getRightClicked();

        if (!clickedEntity.getScoreboardTags().contains(ALTAR_TAG)) {
            return;
        }

        event.setCancelled(true);

        Player player = event.getPlayer();

        if (SigilAltarOpeningManager.isSummoning(player)) {
            player.sendMessage(ChatColor.RED + "The altar is still summoning your Cubit!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            return;
        }

        SigilAltarMenu.openSigilAltar(plugin, player, 1);
        player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0F, 1.1F);
    }

    @EventHandler
    public void onAltarDamaged(EntityDamageEvent event) {
        if (event.getEntity().getScoreboardTags().contains(ALTAR_TAG)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onSigilAltarMenuClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (!SigilAltarMenu.isSigilAltarTitle(event.getView().getTitle())) {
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

        int currentPage = SigilAltarMenu.getPageFromTitle(event.getView().getTitle());

        if (event.getRawSlot() == 49 && clickedItem.getType() == Material.BARRIER) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            player.closeInventory();
            return;
        }

        if (event.getRawSlot() == 0 && clickedItem.getType() == Material.ARROW) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            SigilAltarMenu.openSigilAltar(plugin, player, currentPage - 1);
            return;
        }

        if (event.getRawSlot() == 8 && clickedItem.getType() == Material.ARROW) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            SigilAltarMenu.openSigilAltar(plugin, player, currentPage + 1);
            return;
        }

        ItemBase sigilstone = getSigilstoneFromClickedItem(clickedItem);

        if (sigilstone == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            player.closeInventory();
            return;
        }

        CubitItemStack sigilstoneStack = profile.getCubitItemByIdentifier(sigilstone.getIdentifier());

        if (sigilstoneStack == null || sigilstoneStack.getAmount() <= 0) {
            player.sendMessage(ChatColor.RED + "You do not have that Sigilstone.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            SigilAltarMenu.openSigilAltar(plugin, player, currentPage);
            return;
        }

        CubitBase cubitBase = SigilstoneManager.getCubitBaseForSigilstone(sigilstone);

        if (cubitBase == null) {
            player.sendMessage(ChatColor.RED + "That Sigilstone does not point to a valid CubitBase.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            return;
        }

        if (!SigilAltarOpeningManager.beginSummoning(player)) {
            player.sendMessage(ChatColor.RED + "The altar is already summoning your Cubit!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            player.closeInventory();
            return;
        }

        profile.removeCubitItem(sigilstone, 1);
        player.closeInventory();

        startSummoningSequence(player, profile, cubitBase);
    }

    @EventHandler
    public void onSigilAltarDrag(InventoryDragEvent event) {
        if (!SigilAltarMenu.isSigilAltarTitle(event.getView().getTitle())) {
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

    private ItemBase getSigilstoneFromClickedItem(ItemStack clickedItem) {
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = clickedItem.getItemMeta();

        if (itemMeta == null) {
            return null;
        }

        NamespacedKey key = new NamespacedKey(plugin, "itemIdentifier");

        String identifier = itemMeta.getPersistentDataContainer().get(
                key,
                PersistentDataType.STRING
        );

        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        ItemBase itemBase = CubitDatabase.getAllItem(identifier);

        if (!SigilstoneManager.isSigilstone(itemBase)) {
            return null;
        }

        return itemBase;
    }

    private void startSummoningSequence(Player player, PlayerProfile profile, CubitBase cubitBase) {
        player.sendMessage(ChatColor.LIGHT_PURPLE + "The Sigilstone begins to pulse...");
        player.playSound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 1.0F, 0.9F);

        new BukkitRunnable() {
            private int ticksElapsed = 0;
            private final int animationLengthTicks = 90;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    profile.addCubit(cubitBase);
                    SigilAltarOpeningManager.finishSummoning(player);
                    cancel();
                    return;
                }

                if (ticksElapsed >= animationLengthTicks) {
                    finishSummoning(player, profile, cubitBase);
                    SigilAltarOpeningManager.finishSummoning(player);
                    cancel();
                    return;
                }

                playSummoningTick(player, ticksElapsed);
                ticksElapsed += 2;
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void playSummoningTick(Player player, int ticksElapsed) {
        World world = player.getWorld();
        Location center = player.getLocation().add(0.0D, 1.1D, 0.0D);

        double radius = 0.65D + (ticksElapsed / 120.0D);
        double angle = ticksElapsed * 0.25D;

        Particle.DustOptions purpleDust = new Particle.DustOptions(Color.PURPLE, 1.4F);
        Particle.DustOptions aquaDust = new Particle.DustOptions(Color.AQUA, 1.2F);

        for (int i = 0; i < 8; i++) {
            double theta = angle + ((Math.PI * 2.0D) / 8.0D) * i;

            Location particleLocation = center.clone().add(
                    Math.cos(theta) * radius,
                    Math.sin((ticksElapsed + i) * 0.18D) * 0.25D,
                    Math.sin(theta) * radius
            );

            world.spawnParticle(
                    i % 2 == 0 ? Particle.DUST : Particle.ENCHANT,
                    particleLocation,
                    i % 2 == 0 ? 3 : 8,
                    0.03D,
                    0.03D,
                    0.03D,
                    0.0D,
                    i % 2 == 0 ? purpleDust : null
            );
        }

        world.spawnParticle(
                Particle.PORTAL,
                center,
                18,
                0.45D,
                0.45D,
                0.45D,
                0.15D
        );

        if (ticksElapsed % 10 == 0) {
            float pitch = Math.min(2.0F, 0.7F + (ticksElapsed / 80.0F));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.9F, pitch);
        }

        if (ticksElapsed % 24 == 0) {
            player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 0.8F, 1.2F);
        }

        world.spawnParticle(
                Particle.DUST,
                center.clone().add(0.0D, 0.15D, 0.0D),
                5,
                0.2D,
                0.2D,
                0.2D,
                0.0D,
                aquaDust
        );
    }

    private void finishSummoning(Player player, PlayerProfile profile, CubitBase cubitBase) {
        spawnSummonedCubitPreview(player, cubitBase);

        profile.addCubit(cubitBase);

        player.sendTitle(
                ChatColor.LIGHT_PURPLE + "Cubit Summoned!",
                ChatColor.WHITE + cubitBase.getName(),
                10,
                60,
                20
        );

        player.sendMessage(
                ChatColor.LIGHT_PURPLE + "The altar summoned "
                        + ChatColor.WHITE + cubitBase.getName()
                        + ChatColor.LIGHT_PURPLE + "!"
        );

        //player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.15F);
        player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0F, 1.0F);

        player.getWorld().spawnParticle(
                Particle.FIREWORK,
                player.getLocation().add(0.0D, 1.2D, 0.0D),
                45,
                0.5D,
                0.6D,
                0.5D,
                0.08D
        );
    }

    private void spawnSummonedCubitPreview(Player player, CubitBase cubitBase) {
        Location spawnLocation = player.getLocation()
                .add(player.getLocation().getDirection().normalize().multiply(2.0D))
                .add(0.0D, 0.2D, 0.0D);

        ArmorStand armorStand = player.getWorld().spawn(spawnLocation, ArmorStand.class);

        armorStand.setVisible(false);
        armorStand.setMarker(true);
        armorStand.setGravity(false);
        armorStand.setInvulnerable(true);
        armorStand.setCustomName(ChatColor.LIGHT_PURPLE + cubitBase.getName());
        armorStand.setCustomNameVisible(true);
        armorStand.setPersistent(false);

        EntityEquipment equipment = armorStand.getEquipment();

        if (equipment != null) {
            equipment.setHelmet(CreateHead.createHead(cubitBase.getDefaultSkin()));
        }

        Bukkit.getScheduler().runTaskLater(plugin, armorStand::remove, 100L);
    }
}