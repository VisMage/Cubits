package me.josh.cubits.items;

import me.josh.cubits.Main;
import me.josh.cubits.cubitentity.CubitReactionManager;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerVariables;
import me.josh.cubits.potions.PotionEffectManager;
import me.josh.cubits.quests.TaskRewardUtil;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

public class ObtainTreat {
    private final Main plugin;

    public ObtainTreat(Main plugin) {
        this.plugin = plugin;
    }

    public void GiveTreat(Player player, ItemBase itemBase) {
        if (plugin == null || player == null || itemBase == null) {
            return;
        }

        if (plugin.getPlayerProfileManager() == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            return;
        }

        int amount = 1;

        if (profile.isActivateFishingFrenzy()) {
            int bonusAmount = ThreadLocalRandom.current().nextInt(3, 6);
            amount += bonusAmount;

            player.sendMessage(ChatColor.AQUA + "" + ChatColor.ITALIC + "Fishing Frenzy added " + bonusAmount + " extra items!");

            profile.setActivateFishingFrenzy(false);
        }

        if (profile.isActivateDoubleHaul()) {
            amount *= 2;

            player.sendMessage(ChatColor.AQUA + "" + ChatColor.ITALIC + "Double Haul doubled your catch to " + amount + "x " + itemBase.getName() + "!");

            profile.setActivateDoubleHaul(false);
        }

        amount = PotionEffectManager.applyBountifulPotion(
                player,
                profile,
                itemBase,
                amount
        );

        profile.addCubitItem(itemBase, amount);

        if (amount == 1) {
            player.sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + "You found " + itemBase.getName() + "!"
            );
        } else {
            player.sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + "You found " + amount + "x " + itemBase.getName() + "!");
        }

        player.playSound(player.getLocation(), Sound.BLOCK_BEEHIVE_ENTER, 1.0F, 1.0F);

        RegionalKeyRewardManager.tryGiveRegionalKey(player, profile);

        CubitReactionManager.playItemFind(plugin, player, profile);

        PotionEffectManager.tryGiveMidusCoins(player, profile);
        PotionEffectManager.tryGiveProspectorStatExp(player, profile);

        updateFishingTaskProgress(player, profile, itemBase, amount);
        updateQuestFishProgress(player, profile, itemBase, amount);

        if(itemBase == ItemBase.ALCHEMY_BOOK1){

        }

        if(itemBase == ItemBase.SCROLL_CHEF_POTION){
            profile.addCubitItem(ItemBase.CHEF_POTION, 1);
        }

        if(itemBase == ItemBase.SCROLL_CRUSADER_POTION){
            profile.addCubitItem(ItemBase.CRUSADER_POTION, 1);
        }

        if(itemBase == ItemBase.SCROLL_MIDUS_POTION){
            profile.addCubitItem(ItemBase.MIDUS_POTION, 1);
        }



        if (profile.getAch2ItemBase() == itemBase) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);
            profile.addPlayerVariables(PlayerVariables.ACHIEVEMENT_AMOUNT_2, amount);
        }

        if (profile.getAch5Fish() == itemBase) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.0F);
            profile.addPlayerVariables(PlayerVariables.ACHIEVEMENT_AMOUNT_5, amount);
        }
    }

    private void updateFishingTaskProgress(
            Player player,
            PlayerProfile profile,
            ItemBase itemBase,
            int amount
    ) {
        if (player == null || profile == null || itemBase == null || amount <= 0) {
            return;
        }

        if (!isCubitFish(itemBase)) {
            return;
        }

        profile.addPlayerVariables(PlayerVariables.FISH_CAUGHT, amount);

        ItemBase questFish = profile.getQuestFish();

        if (questFish == null || questFish != itemBase) {
            return;
        }

        int currentAmount = profile.getPlayerVariable(PlayerVariables.FISHING_QUEST_AMOUNT);
        int targetAmount = profile.getPlayerVariable(PlayerVariables.FISHING_QUEST_TARGET_AMOUNT);

        if (targetAmount <= 0 || currentAmount >= targetAmount) {
            return;
        }

        int newAmount = Math.min(targetAmount, currentAmount + amount);
        int amountToAdd = newAmount - currentAmount;

        if (amountToAdd <= 0) {
            return;
        }

        profile.addPlayerVariables(PlayerVariables.FISHING_QUEST_AMOUNT, amountToAdd);

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8F, 1.4F);

        if (newAmount >= targetAmount) {
            TaskRewardUtil.notifyFishingTaskComplete(player);
            tryGiveFishingTaskPirateKey(player, profile);
        }
    }

    private boolean isCubitFish(ItemBase itemBase) {
        return itemBase == ItemBase.FISH_CARP
                || itemBase == ItemBase.FISH_CHUB
                || itemBase == ItemBase.FISH_CHUB_TITANIC
                || itemBase == ItemBase.FISH_SUNFISH
                || itemBase == ItemBase.FISH_MOONFISH
                || itemBase == ItemBase.FISH_SHROOMA_RED
                || itemBase == ItemBase.FISH_SHROOMA_BROWN
                || itemBase == ItemBase.FISH_BATFISH
                || itemBase == ItemBase.FISH_CATFISH
                || itemBase == ItemBase.FISH_BEASTFIN
                || itemBase == ItemBase.FISH_TETRAMINO
                || itemBase == ItemBase.FISH_SNAD
                || itemBase == ItemBase.FISH_SANDSNAPPER
                || itemBase == ItemBase.FISH_CROWNFISH
                || itemBase == ItemBase.FISH_BLOBFISH
                || itemBase == ItemBase.FISH_FLYING_MAKKO
                || itemBase == ItemBase.FISH_ABYSS_SNAPPER
                || itemBase == ItemBase.FISH_VOID_SQUID
                || itemBase == ItemBase.FISH_PHOENIX_FISH
                || itemBase == ItemBase.FISH_COMMON_BLUBHORSE
                || itemBase == ItemBase.FISH_PETITE_BLUBHORSE
                || itemBase == ItemBase.FISH_TIDAL_SHELLFISH;





    }

    private void updateQuestFishProgress(
            Player player,
            PlayerProfile profile,
            ItemBase itemBase,
            int amount
    ) {
        if (player == null || profile == null || itemBase == null || amount <= 0) {
            return;
        }

        if (profile.getQuestFish() == null || profile.getQuestFish() != itemBase) {
            return;
        }

        updateQuestSlot(player, profile, amount,
                PlayerVariables.QUEST_AMOUNT_1,
                PlayerVariables.QUEST_TARGET_AMOUNT_1);

        updateQuestSlot(player, profile, amount,
                PlayerVariables.QUEST_AMOUNT_2,
                PlayerVariables.QUEST_TARGET_AMOUNT_2);

        updateQuestSlot(player, profile, amount,
                PlayerVariables.QUEST_AMOUNT_3,
                PlayerVariables.QUEST_TARGET_AMOUNT_3);
    }

    private void updateQuestSlot(
            Player player,
            PlayerProfile profile,
            int amount,
            PlayerVariables amountVariable,
            PlayerVariables targetVariable
    ) {
        int currentAmount = profile.getPlayerVariable(amountVariable);
        int targetAmount = profile.getPlayerVariable(targetVariable);

        if (targetAmount <= 0 || currentAmount >= targetAmount) {
            return;
        }

        int remaining = targetAmount - currentAmount;
        int progressToAdd = Math.min(amount, remaining);

        profile.addPlayerVariables(amountVariable, progressToAdd);

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7F, 1.25F);
    }


    private void tryGiveFishingTaskPirateKey(Player player, PlayerProfile profile) {
        if (player == null || profile == null) {
            return;
        }

        // Pirate Key: 1/3 chance when completing a Fishing Task.
        if (ThreadLocalRandom.current().nextInt(3) != 0) {
            return;
        }

        profile.addCubitItem(ItemBase.KEY_PIRATE, 1);

        player.sendMessage(
                ChatColor.GREEN + "Bonus reward! "
                        + ChatColor.GRAY + "You received a "
                        + ChatColor.GOLD + ItemBase.KEY_PIRATE.getName()
                        + ChatColor.GRAY + " for completing your Fishing Task!"
        );

        player.playSound(
                player.getLocation(),
                Sound.BLOCK_AMETHYST_BLOCK_CHIME,
                0.9F,
                1.4F
        );
    }





}