package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.commands.SummaryCommand;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.cubitentity.CubitReactionManager;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class RightClickCubitListener implements Listener {
    private final Main plugin;

    public RightClickCubitListener(Main plugin) {
        this.plugin = plugin;
    }

    /*
     * The Cubit is clicked through its Interaction box (the wolf is hidden and the armor
     * stand is a hitbox-less marker). PlayerInteractEntityEvent covers it; the extra
     * "AtEntity" variant and the off-hand duplicate are ignored so one click = one pet.
     */
    @EventHandler
    public void onRightClickCubit(PlayerInteractEntityEvent event) {
        if (event instanceof PlayerInteractAtEntityEvent) {
            return;
        }

        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Entity clicked = event.getRightClicked();

        if (!(clicked instanceof Wolf) && !(clicked instanceof ArmorStand) && !(clicked instanceof Interaction)) {
            return;
        }

        Player player = event.getPlayer();

        if (plugin.getPlayerProfileManager() == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        CubitEntity activeCubitEntity = profile.getActiveCubitEntity();

        if (activeCubitEntity == null) {
            return;
        }

        Cubit cubit = activeCubitEntity.getCubit();

        if (cubit == null) {
            return;
        }

        boolean clickedWolf = activeCubitEntity.getWolf() != null
                && clicked.equals(activeCubitEntity.getWolf());

        boolean clickedArmorStand = activeCubitEntity.getArmorStand() != null
                && clicked.equals(activeCubitEntity.getArmorStand());

        boolean clickedInteraction = activeCubitEntity.getInteraction() != null
                && clicked.equals(activeCubitEntity.getInteraction());

        if (!clickedWolf && !clickedArmorStand && !clickedInteraction) {
            return;
        }

        event.setCancelled(true);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            CubitEntity currentEntity = profile.getActiveCubitEntity();

            if (currentEntity == null) {
                return;
            }

            Wolf wolf = currentEntity.getWolf();

            if (wolf != null && !wolf.isDead()) {
                wolf.setSitting(false);
            }
        }, 1L);

        if (player.isSneaking()) {
            new SummaryCommand().executeCommand(plugin, player, new String[]{"1"});
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
            return;
        }

        ItemStack mainHandItem = player.getInventory().getItemInMainHand();

        if (mainHandItem != null && mainHandItem.getType() == Material.COOKIE) {
            feedCubit(player, profile, cubit, mainHandItem);
            return;
        }

        petCubit(player, profile, cubit);
    }

    private void feedCubit(
            Player player,
            PlayerProfile profile,
            Cubit cubit,
            ItemStack mainHandItem
    ) {
        player.sendMessage(
                ChatColor.WHITE
                        + "You fed "
                        + ChatColor.LIGHT_PURPLE
                        + cubit.getName()
                        + ChatColor.WHITE
                        + " a cookie!"
        );

        if (mainHandItem.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        } else {
            mainHandItem.setAmount(mainHandItem.getAmount() - 1);
            player.getInventory().setItemInMainHand(mainHandItem);
        }

        CubitReactionManager.playFeed(plugin, player, profile);
    }

    private void petCubit(Player player, PlayerProfile profile, Cubit cubit) {
        player.sendMessage(
                ChatColor.WHITE
                        + "You pet "
                        + ChatColor.LIGHT_PURPLE
                        + cubit.getName()
                        + ChatColor.WHITE
                        + "."
        );

        CubitReactionManager.playPet(plugin, player, profile);
    }
}