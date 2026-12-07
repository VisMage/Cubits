package me.josh.cubits.menus;

import me.josh.cubits.Main;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.menus.shopkeepers.CubitGui;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.sigil.SigilAltarOpeningManager;
import me.josh.cubits.sigil.SigilstoneManager;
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

public final class SigilAltarMenu extends CubitGui {
    public static final int INVENTORY_SIZE = 54;
    public static final int SIGILSTONES_PER_PAGE = 28;
    public static final String INVENTORY_NAME = ChatColor.DARK_PURPLE + "Sigil Altar - page ";

    private static final int BACK_SLOT = 0;
    private static final int NEXT_SLOT = 8;
    private static final int CLOSE_SLOT = 49;

    private static final int[] CONTENT_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private SigilAltarMenu() {
    }

    public static void openSigilAltar(Main plugin, Player player, int page) {
        if (plugin == null || player == null) {
            return;
        }

        if (SigilAltarOpeningManager.isSummoning(player)) {
            player.sendMessage(ChatColor.RED + "The altar is still summoning your Cubit!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            return;
        }

        List<CubitItemStack> sigilstones = SigilstoneManager.getOwnedSigilstoneStacks(profile);

        int totalPages = Math.max(1, (int) Math.ceil(sigilstones.size() / (double) SIGILSTONES_PER_PAGE));
        int fixedPage = Math.max(1, Math.min(page, totalPages));

        Inventory inventory = Bukkit.createInventory(
                null,
                INVENTORY_SIZE,
                INVENTORY_NAME + fixedPage
        );

        addBorderTrim(inventory);

        if (fixedPage > 1) {
            inventory.setItem(BACK_SLOT, createSimpleIcon(Material.ARROW, ChatColor.YELLOW + "Previous Page"));
        }

        if (fixedPage < totalPages) {
            inventory.setItem(NEXT_SLOT, createSimpleIcon(Material.ARROW, ChatColor.YELLOW + "Next Page"));
        }

        inventory.setItem(CLOSE_SLOT, createSimpleIcon(Material.BARRIER, ChatColor.RED + "Back"));

        if (sigilstones.isEmpty()) {
            inventory.setItem(22, createSimpleIcon(Material.PAPER, ChatColor.GRAY + "No Sigilstones found."));
            player.openInventory(inventory);
            return;
        }

        int firstIndex = (fixedPage - 1) * SIGILSTONES_PER_PAGE;

        for (int i = 0; i < CONTENT_SLOTS.length; i++) {
            int sigilstoneIndex = firstIndex + i;

            if (sigilstoneIndex >= sigilstones.size()) {
                break;
            }

            CubitItemStack stack = sigilstones.get(sigilstoneIndex);

            if (stack == null || stack.getItemBase() == null) {
                continue;
            }

            inventory.setItem(CONTENT_SLOTS[i], createSigilstoneIcon(plugin, stack));
        }

        player.openInventory(inventory);
    }

    public static boolean isSigilAltarTitle(String title) {
        if (title == null) {
            return false;
        }

        String strippedTitle = ChatColor.stripColor(title);

        return strippedTitle != null && strippedTitle.startsWith("Sigil Altar - page ");
    }

    public static int getPageFromTitle(String title) {
        if (title == null) {
            return 1;
        }

        String strippedTitle = ChatColor.stripColor(title);

        if (strippedTitle == null) {
            return 1;
        }

        String prefix = "Sigil Altar - page ";

        if (!strippedTitle.startsWith(prefix)) {
            return 1;
        }

        try {
            return Math.max(1, Integer.parseInt(strippedTitle.substring(prefix.length()).trim()));
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

    private static ItemStack createSigilstoneIcon(Main plugin, CubitItemStack stack) {
        ItemBase sigilstone = stack.getItemBase();

        ItemStack itemStack = new ItemStack(Material.CLOCK, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        itemMeta.setDisplayName(ChatColor.LIGHT_PURPLE + sigilstone.getName());
        itemMeta.setCustomModelData(sigilstone.getCustomModelData());

        NamespacedKey key = new NamespacedKey(plugin, "itemIdentifier");

        itemMeta.getPersistentDataContainer().set(
                key,
                PersistentDataType.STRING,
                sigilstone.getIdentifier()
        );

        List<String> lore = new ArrayList<>();

        lore.add(ChatColor.GRAY + sigilstone.getDescription());
        lore.add("");
        lore.add(ChatColor.WHITE + "Amount: " + ChatColor.AQUA + stack.getAmount());
        lore.add("");
        lore.add(ChatColor.YELLOW + "Click to summon this Cubit.");
        lore.add(ChatColor.DARK_GRAY + "Consumes one Sigilstone.");

        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);

        return itemStack;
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