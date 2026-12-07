package me.josh.cubits.commands;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.utils.SoundUtil;
import me.josh.cubits.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class GiftCommand implements SubCommand{

    private static final String NAME = "Gift";
    private static final String DESCRIPTION = "Give your equipped Cubit to another player.";

    @Override
    public void executeCommand(Main plugin, Player player, String[] args) {
        if (args.length != 2) {
            Utils.msg(player, "Incorrect syntax. /cb gift [Player]");
            return;
        }

        //Vis_Mage check
        if(!player.getName().equals("Vis_Mage")){
            Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "" + ChatColor.ITALIC + "Shame " + ChatColor.GREEN + player.getName() + ChatColor.LIGHT_PURPLE + ", for shame! Trying to give yourself a Cubit using commands, and thinking no one would be the wiser. I expected better from you. You cheated not only the game, but yourself. You didn't grow. You didn't improve. You took a shortcut and gained nothing. You experienced a hollow victory. Nothing was risked and nothing was gained. It's sad you don't know the difference.");
            SoundUtil.playToPlayer(player, Sound.ENTITY_VILLAGER_NO, 1, 1);
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);

        if (target == null) {
            Utils.msg(player, "Error - Unknown player name.");
            return;
        }

        if (target.getUniqueId().equals(player.getUniqueId())) {
            Utils.msg(player, "You cannot gift a Cubit to yourself.");
            return;
        }

        PlayerProfile senderProfile =
                plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());

        PlayerProfile targetProfile =
                plugin.getPlayerProfileManager().getProfileOf(target.getUniqueId());

        if (senderProfile == null || targetProfile == null) {
            Utils.msg(player, "Error - Missing player profile.");
            return;
        }

        CubitEntity activeCubitEntity = senderProfile.getActiveCubitEntity();

        if (activeCubitEntity == null || activeCubitEntity.getCubit() == null) {
            Utils.msg(player, "You need to equip a Cubit before gifting one.");
            return;
        }

        Cubit giftedCubit = activeCubitEntity.getCubit();

        activeCubitEntity.UnequipCubit(senderProfile);
        senderProfile.removeCubit(giftedCubit);
        targetProfile.addCubit(giftedCubit);
        senderProfile.setLastEquippedCubit(null);

        player.sendMessage(
                ChatColor.LIGHT_PURPLE
                        + "Gifted "
                        + giftedCubit.getName()
                        + " to "
                        + target.getName()
                        + "."
        );

        target.sendMessage(
                ChatColor.LIGHT_PURPLE
                        + player.getName()
                        + " gifted you "
                        + giftedCubit.getName()
                        + "."
        );
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }
}

