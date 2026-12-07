package me.josh.cubits.menus;

import me.josh.cubits.Main;
import me.josh.cubits.enchants.EnchantManager;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public final class EnchantSelectionMenu {
    public static final int INVENTORY_SIZE = 54;
    public static final int SPELLBOOKS_PER_PAGE = 28;
    public static final String TITLE_PREFIX = ChatColor.DARK_PURPLE + "Select Spellbook - Slot ";

    private static final int BACK_PAGE_SLOT = 0;
    private static final int NEXT_PAGE_SLOT = 8;
    private static final int BACK_SLOT = 49;

    private static final int[] CONTENT_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private EnchantSelectionMenu() {
    }

    public static void openSelectionMenu(Main plugin, Player player, int enchantSlot, int page) {
        if (plugin == null || player == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            return;
        }

        int unlockedSlots = EnchantManager.getUnlockedSlots(profile);

        if (enchantSlot < 0 || enchantSlot >= unlockedSlots) {
            player.sendMessage(ChatColor.RED + "That enchant slot is locked.");
            return;
        }

        List<CubitItemStack> spellbookStacks = EnchantManager.getOwnedSpellbookStacks(profile);

        int totalPages = Math.max(1, (int) Math.ceil(spellbookStacks.size() / (double) SPELLBOOKS_PER_PAGE));
        int fixedPage = Math.max(1, Math.min(page, totalPages));

        Inventory inventory = Bukkit.createInventory(
                player,
                INVENTORY_SIZE,
                createTitle(enchantSlot, fixedPage)
        );

        fillBorder(inventory);

        if (fixedPage > 1) {
            inventory.setItem(BACK_PAGE_SLOT, createSimpleIcon(Material.ARROW, ChatColor.YELLOW + "Previous Page"));
        }

        if (fixedPage < totalPages) {
            inventory.setItem(NEXT_PAGE_SLOT, createSimpleIcon(Material.ARROW, ChatColor.YELLOW + "Next Page"));
        }

        inventory.setItem(BACK_SLOT, createSimpleIcon(Material.BARRIER, ChatColor.RED + "Back to Enchants"));

        if (spellbookStacks.isEmpty()) {
            inventory.setItem(22, createSimpleIcon(Material.PAPER, ChatColor.GRAY + "No Spellbooks found."));
            player.openInventory(inventory);
            return;
        }

        int firstIndex = (fixedPage - 1) * SPELLBOOKS_PER_PAGE;

        for (int i = 0; i < CONTENT_SLOTS.length; i++) {
            int spellbookIndex = firstIndex + i;

            if (spellbookIndex >= spellbookStacks.size()) {
                break;
            }

            CubitItemStack stack = spellbookStacks.get(spellbookIndex);

            if (stack == null || stack.getItemBase() == null) {
                continue;
            }

            inventory.setItem(
                    CONTENT_SLOTS[i],
                    createSpellbookIcon(plugin, stack)
            );
        }

        player.openInventory(inventory);
    }

    public static boolean isSelectionTitle(String title) {
        if (title == null) {
            return false;
        }

        String stripped = ChatColor.stripColor(title);

        return stripped != null && stripped.startsWith("Select Spellbook - Slot ");
    }

    public static int getEnchantSlotFromTitle(String title) {
        String stripped = ChatColor.stripColor(title);

        if (stripped == null) {
            return 0;
        }

        try {
            String withoutPrefix = stripped.replace("Select Spellbook - Slot ", "");
            String slotPart = withoutPrefix.split(" - page ")[0];

            return Math.max(0, Integer.parseInt(slotPart) - 1);
        } catch (Exception ignored) {
            return 0;
        }
    }

    public static int getPageFromTitle(String title) {
        String stripped = ChatColor.stripColor(title);

        if (stripped == null) {
            return 1;
        }

        try {
            String[] parts = stripped.split(" - page ");
            return Math.max(1, Integer.parseInt(parts[1]));
        } catch (Exception ignored) {
            return 1;
        }
    }

    public static String getSpellbookIdentifier(Main plugin, ItemStack itemStack) {
        if (plugin == null || itemStack == null || !itemStack.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return null;
        }

        NamespacedKey key = new NamespacedKey(plugin, "spellbook_identifier");

        return itemMeta.getPersistentDataContainer().get(
                key,
                PersistentDataType.STRING
        );
    }

    private static String createTitle(int enchantSlot, int page) {
        return TITLE_PREFIX + (enchantSlot + 1) + ChatColor.DARK_PURPLE + " - page " + page;
    }

    private static ItemStack createSpellbookIcon(Main plugin, CubitItemStack stack) {
        ItemBase spellbook = stack.getItemBase();

        ItemStack itemStack = new ItemStack(Material.CLOCK, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        itemMeta.setDisplayName(ChatColor.LIGHT_PURPLE + spellbook.getName());
        itemMeta.setCustomModelData(spellbook.getCustomModelData());

        NamespacedKey key = new NamespacedKey(plugin, "spellbook_identifier");

        itemMeta.getPersistentDataContainer().set(
                key,
                PersistentDataType.STRING,
                spellbook.getIdentifier()
        );

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + spellbook.getDescription());
        lore.add("");
        lore.add(ChatColor.WHITE + "Owned: " + ChatColor.AQUA + stack.getAmount());
        lore.add("");
        lore.add(ChatColor.YELLOW + "Click to equip.");

        itemMeta.setLore(lore);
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