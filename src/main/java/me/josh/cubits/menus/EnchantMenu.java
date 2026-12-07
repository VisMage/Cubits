package me.josh.cubits.menus;

import me.josh.cubits.Main;
import me.josh.cubits.enchants.EnchantManager;
import me.josh.cubits.items.ItemBase;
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

public final class EnchantMenu {
    public static final String INVENTORY_NAME = ChatColor.DARK_PURPLE + "Enchants";
    public static final int INVENTORY_SIZE = 54;

    private static final int BACK_SLOT = 49;
    private static final int INFO_SLOT = 4;

    private static final int[] ENCHANT_SLOTS = {
            20, 21, 22, 23, 24
    };

    private EnchantMenu() {
    }

    public static void openEnchantMenu(Main plugin, Player player) {
        if (plugin == null || player == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            return;
        }

        profile.ensureEnchantData();

        Inventory inventory = Bukkit.createInventory(
                player,
                INVENTORY_SIZE,
                INVENTORY_NAME
        );

        fillBorder(inventory);
        inventory.setItem(INFO_SLOT, createInfoIcon(profile));
        inventory.setItem(BACK_SLOT, createSimpleIcon(Material.BARRIER, ChatColor.RED + "Back to Cubits"));

        int unlockedSlots = EnchantManager.getUnlockedSlots(profile);

        for (int slot = 0; slot < ENCHANT_SLOTS.length; slot++) {
            inventory.setItem(
                    ENCHANT_SLOTS[slot],
                    createEnchantSlotIcon(plugin, profile, slot, slot < unlockedSlots)
            );
        }

        player.openInventory(inventory);
    }

    public static ItemStack createPetMenuIcon(Main plugin) {
        ItemStack itemStack = new ItemStack(Material.ENCHANTED_BOOK, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        itemMeta.setDisplayName(ChatColor.LIGHT_PURPLE + "Enchants");

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Equip Spellbooks for passive effects.");
        lore.add("");
        lore.add(ChatColor.YELLOW + "Click to open.");

        itemMeta.setLore(lore);

        NamespacedKey actionKey = new NamespacedKey(plugin, "menu_action");
        itemMeta.getPersistentDataContainer().set(
                actionKey,
                PersistentDataType.STRING,
                "enchants"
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

        return "enchants".equalsIgnoreCase(action);
    }

    public static boolean isEnchantMenuTitle(String title) {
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

        NamespacedKey slotKey = new NamespacedKey(plugin, "enchant_slot");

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

        itemMeta.setDisplayName(ChatColor.LIGHT_PURPLE + "Equipped Spellbooks");

        int lucky = EnchantManager.countEquipped(profile, ItemBase.SPELLBOOK_LUCKY1);
        int graceful = EnchantManager.countEquipped(profile, ItemBase.SPELLBOOK_GRACEFUL);
        int plunder = EnchantManager.countEquipped(profile, ItemBase.SPELLBOOK_PLUNDER1);

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Unlocked Slots: "
                + ChatColor.WHITE + EnchantManager.getUnlockedSlots(profile)
                + ChatColor.GRAY + "/5");
        lore.add("");
        lore.add(ChatColor.WHITE + "Lucky I: " + ChatColor.AQUA + lucky);
        lore.add(ChatColor.DARK_GRAY + "  +3% Cubit find odds per book");
        lore.add(ChatColor.WHITE + "Graceful: " + ChatColor.AQUA + graceful);
        lore.add(ChatColor.DARK_GRAY + "  Parkour completion stat EXP chance");
        lore.add(ChatColor.WHITE + "Plunder I: " + ChatColor.AQUA + plunder);
        lore.add(ChatColor.DARK_GRAY + "  +3% fishing treasure odds per book");

        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    private static ItemStack createEnchantSlotIcon(
            Main plugin,
            PlayerProfile profile,
            int slot,
            boolean unlocked
    ) {
        String equippedIdentifier = profile.getEquippedEnchantIdentifier(slot);
        ItemBase equippedSpellbook = EnchantManager.getSpellbookByIdentifier(equippedIdentifier);

        Material material;
        String displayName;
        List<String> lore = new ArrayList<>();

        if (!unlocked) {
            material = Material.RED_STAINED_GLASS_PANE;
            displayName = ChatColor.RED + "Locked Enchant Slot " + (slot + 1);
            lore.add(ChatColor.GRAY + "Unlock more enchant slots to use this.");
        } else if (equippedSpellbook == null) {
            material = Material.BOOK;
            displayName = ChatColor.YELLOW + "Empty Enchant Slot " + (slot + 1);
            lore.add(ChatColor.GRAY + "Click to choose a Spellbook.");
        } else {
            material = Material.ENCHANTED_BOOK;
            displayName = ChatColor.LIGHT_PURPLE + "Slot " + (slot + 1) + ": " + equippedSpellbook.getName();
            lore.add(ChatColor.GRAY + equippedSpellbook.getDescription());
            lore.add("");
            lore.add(ChatColor.YELLOW + "Click to unequip this Spellbook.");
        }

        ItemStack itemStack = new ItemStack(material, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        itemMeta.setDisplayName(displayName);
        itemMeta.setLore(lore);

        NamespacedKey slotKey = new NamespacedKey(plugin, "enchant_slot");
        itemMeta.getPersistentDataContainer().set(
                slotKey,
                PersistentDataType.INTEGER,
                slot
        );

        itemStack.setItemMeta(itemMeta);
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