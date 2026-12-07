package me.josh.cubits.listeners;

import me.josh.cubits.Main;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerUpgrades;
import me.josh.cubits.playerdata.PlayerVariables;
import me.josh.cubits.potions.PotionEffectManager;
import me.josh.cubits.quests.TaskRewardUtil;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class QuestListener implements Listener {
    private final Main plugin;

    public QuestListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        LivingEntity killedEntity = event.getEntity();
        Player killer = killedEntity.getKiller();

        if (killer == null || plugin.getPlayerProfileManager() == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(killer.getUniqueId());

        if (profile == null) {
            return;
        }

        EntityType killedType = killedEntity.getType();

        if (!isSlayerTargetKill(profile, killedType)) {
            return;
        }

        addSlayerKillCredit(killer, profile);
    }

    private boolean isSlayerTargetKill(PlayerProfile profile, EntityType killedType) {
        if (profile == null || killedType == null) {
            return false;
        }

        EntityType slayerTarget = profile.getSlayerMob();

        if (slayerTarget == null) {
            return false;
        }

        if (slayerTarget == EntityType.EVOKER) {
            return killedType == EntityType.ENDER_DRAGON
                    || killedType == EntityType.WITHER
                    || killedType == EntityType.ELDER_GUARDIAN
                    || killedType == EntityType.EVOKER
                    || killedType == EntityType.WARDEN;
        }

        if (slayerTarget == EntityType.SPIDER) {
            if (killedType == EntityType.SPIDER) {
                return true;
            }

            return killedType == EntityType.CAVE_SPIDER
                    && hasUpgrade(profile, PlayerUpgrades.SLAYER_UPGRADE_SPIDER_SQUASHER);
        }

        return killedType == slayerTarget;
    }

    private void addSlayerKillCredit(Player player, PlayerProfile profile) {
        int currentAmount = getVariable(profile, PlayerVariables.SLAYER_AMOUNT);
        int targetAmount = getVariable(profile, PlayerVariables.SLAYER_TARGET_AMOUNT);

        if (targetAmount <= 0 || currentAmount >= targetAmount) {
            return;
        }

        int remainingKills = targetAmount - currentAmount;
        int killCredit = PotionEffectManager.getCrusaderKillCredit(player, profile);

        killCredit = Math.min(killCredit, remainingKills);

        if (killCredit <= 0) {
            return;
        }

        int newAmount = currentAmount + killCredit;

        profile.addPlayerVariables(PlayerVariables.SLAYER_AMOUNT, killCredit);

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);

        if (newAmount >= targetAmount) {
            TaskRewardUtil.notifySlayerTaskComplete(player);
        }
    }

    private boolean hasUpgrade(PlayerProfile profile, PlayerUpgrades upgrade) {
        if (profile == null || upgrade == null || profile.getUpgrades() == null) {
            return false;
        }

        Boolean unlocked = profile.getUpgrades().get(upgrade);

        return unlocked != null && unlocked;
    }

    private int getVariable(PlayerProfile profile, PlayerVariables variable) {
        if (profile == null || variable == null || profile.getPlayerVariables() == null) {
            return 0;
        }

        Integer value = profile.getPlayerVariables().get(variable);

        return value == null ? 0 : Math.max(0, value);
    }
}