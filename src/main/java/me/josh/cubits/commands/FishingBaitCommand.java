package me.josh.cubits.commands;

import me.josh.cubits.Main;
import me.josh.cubits.menus.FishingBaitMenu;
import me.josh.cubits.utils.Utils;
import org.bukkit.entity.Player;

public class FishingBaitCommand implements SubCommand {
    private static final String NAME = "Bait";
    private static final String DESCRIPTION = "Opens the fishing bait menu.";

    @Override
    public void executeCommand(Main plugin, Player player, String[] args) {
        int page = 1;

        if (args.length >= 2) {
            try {
                page = Integer.parseInt(args[1]);
            } catch (NumberFormatException ignored) {
                Utils.msg(player, "&cCommand parameters: /cb Bait <Page Number>");
                return;
            }
        }

        FishingBaitMenu.openFishingBaitMenu(plugin, player, page);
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
