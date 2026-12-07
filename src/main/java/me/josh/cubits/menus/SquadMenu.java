package me.josh.cubits.menus;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CreateCubitHead;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public final class SquadMenu {
    public static final String INVENTORY_NAME = ChatColor.DARK_PURPLE + "Squad";
    public static final int INVENTORY_SIZE = 54;

    private static final int INFO_SLOT = 4;
    private static final int BACK_SLOT = 49;

    private static final int[] SQUAD_SLOTS = {
            21, 22, 23
    };

    private SquadMenu() {
    }

    public static void openSquadMenu(Main plugin, Player player) {
        if (plugin == null || player == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            return;
        }

        profile.ensureSquadData();

        Inventory inventory = Bukkit.createInventory(
                player,
                INVENTORY_SIZE,
                INVENTORY_NAME
        );

        fillBorder(inventory);

        inventory.setItem(INFO_SLOT, createInfoIcon(profile));
        inventory.setItem(BACK_SLOT, createSimpleIcon(Material.BARRIER, ChatColor.RED + "Back to Cubits"));

        for (int slot = 0; slot < SQUAD_SLOTS.length; slot++) {
            inventory.setItem(
                    SQUAD_SLOTS[slot],
                    createSquadSlotIcon(plugin, player, profile, slot)
            );
        }

        player.openInventory(inventory);
    }

    public static ItemStack createPetMenuIcon(Main plugin) {
        ItemStack itemStack = new ItemStack(Material.PRISMARINE_SHARD, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        itemMeta.setDisplayName(ChatColor.LIGHT_PURPLE + "Squad");

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Choose up to 3 Cubits for your squad.");
        lore.add("");
        lore.add(ChatColor.YELLOW + "Click to open.");

        itemMeta.setLore(lore);

        NamespacedKey actionKey = new NamespacedKey(plugin, "menu_action");
        itemMeta.getPersistentDataContainer().set(
                actionKey,
                PersistentDataType.STRING,
                "squad"
        );

        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public static boolean isPetMenuIcon(Main plugin, ItemStack itemStack) {
        if (plugin == null || itemStack == null || !itemStack.hasItemMeta()) {
            return false;
        }

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return false;
        }

        NamespacedKey actionKey = new NamespacedKey(plugin, "menu_action");

        String action = itemMeta.getPersistentDataContainer().get(
                actionKey,
                PersistentDataType.STRING
        );

        return "squad".equalsIgnoreCase(action);
    }

    public static boolean isSquadMenuTitle(String title) {
        return title != null && title.equals(INVENTORY_NAME);
    }

    public static Integer getSlotFromIcon(Main plugin, ItemStack itemStack) {
        if (plugin == null || itemStack == null || !itemStack.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return null;
        }

        NamespacedKey slotKey = new NamespacedKey(plugin, "squad_slot");

        return itemMeta.getPersistentDataContainer().get(
                slotKey,
                PersistentDataType.INTEGER
        );
    }

    private static ItemStack createInfoIcon(PlayerProfile profile) {
        ItemStack itemStack = new ItemStack(Material.BOOK, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        itemMeta.setDisplayName(ChatColor.LIGHT_PURPLE + "Cubit Squad");

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Assign Cubits to your squad.");
        //lore.add(ChatColor.GRAY + "A Cubit can only be in one slot.");
        lore.add("");

        for (int slot = 0; slot < PlayerProfile.MAX_SQUAD_SLOTS; slot++) {
            Cubit cubit = profile.getSquadCubit(slot);

            lore.add(ChatColor.WHITE + "Slot " + (slot + 1) + ": "
                    + ChatColor.AQUA
                    + (cubit == null ? "Empty" : cubit.getName()));
        }

        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }

    private static ItemStack createSquadSlotIcon(
            Main plugin,
            Player player,
            PlayerProfile profile,
            int slot
    ) {
        Cubit cubit = profile.getSquadCubit(slot);

        ItemStack itemStack;

        if (cubit == null) {
            itemStack = new ItemStack(Material.BOOK, 1);

            ItemMeta itemMeta = itemStack.getItemMeta();

            if (itemMeta != null) {
                itemMeta.setDisplayName(ChatColor.YELLOW + "Empty Squad Slot " + (slot + 1));

                List<String> lore = new ArrayList<>();
                lore.add(ChatColor.GRAY + "Click to choose a Cubit.");
                itemMeta.setLore(lore);

                itemStack.setItemMeta(itemMeta);
            }
        } else {
            itemStack = new CreateCubitHead(plugin).NewCubitHead(player, cubit);

            if (itemStack == null) {
                itemStack = new ItemStack(Material.PLAYER_HEAD, 1);
            }

            ItemMeta itemMeta = itemStack.getItemMeta();

            if (itemMeta != null) {
                List<String> lore = itemMeta.hasLore() && itemMeta.getLore() != null
                        ? new ArrayList<>(itemMeta.getLore())
                        : new ArrayList<>();

                lore.add("");
                lore.add(ChatColor.YELLOW + "Click to remove from Squad Slot " + (slot + 1) + ".");

                itemMeta.setLore(lore);
                itemStack.setItemMeta(itemMeta);
            }
        }

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta != null) {
            NamespacedKey slotKey = new NamespacedKey(plugin, "squad_slot");

            itemMeta.getPersistentDataContainer().set(
                    slotKey,
                    PersistentDataType.INTEGER,
                    slot
            );

            itemStack.setItemMeta(itemMeta);
        }

        return itemStack;
    }

    private static void fillBorder(Inventory inventory) {
        ItemStack border = createSimpleIcon(Material.GRAY_STAINED_GLASS_PANE, " ");

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            boolean top = slot < 9;
            boolean bottom = slot >= inventory.getSize() - 9;
            boolean left = slot % 9 == 0;
            boolean right = slot % 9 == 8;

            if (top || bottom || left || right) {
                inventory.setItem(slot, border);
            }
        }
    }

    private static ItemStack createSimpleIcon(Material material, String displayName) {
        ItemStack itemStack = new ItemStack(material, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta != null) {
            itemMeta.setDisplayName(displayName);
            itemStack.setItemMeta(itemMeta);
        }

        return itemStack;
    }
}
