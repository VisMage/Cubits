package me.josh.cubits.commands;

import me.josh.cubits.Main;
import me.josh.cubits.menus.EnchantMenu;
import org.bukkit.entity.Player;

public class EnchantCommand implements SubCommand {
    private static final String NAME = "Enchant";
    private static final String DESCRIPTION = "Opens the enchant menu.";

    @Override
    public void executeCommand(Main plugin, Player player, String[] args) {
        EnchantMenu.openEnchantMenu(plugin, player);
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