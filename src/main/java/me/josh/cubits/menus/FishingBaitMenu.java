package me.josh.cubits.menus;

import me.josh.cubits.Main;
import me.josh.cubits.fishing.FishingBaitManager;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.menus.shopkeepers.CubitGui;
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

public final class FishingBaitMenu extends CubitGui {
    public static final int INVENTORY_SIZE = 54;
    public static final int BAIT_PER_PAGE = 28;
    public static final String INVENTORY_NAME = ChatColor.DARK_PURPLE + "Fishing Bait - page ";

    private static final int BACK_SLOT = 0;
    private static final int NEXT_SLOT = 8;
    private static final int CLOSE_SLOT = 49;

    private static final int[] CONTENT_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private static final ItemStack BACK_ICON = createSimpleIcon(
            Material.ARROW,
            ChatColor.YELLOW + "Previous Page"
    );

    private static final ItemStack NEXT_ICON = createSimpleIcon(
            Material.ARROW,
            ChatColor.YELLOW + "Next Page"
    );

    private static final ItemStack CLOSE_ICON = createSimpleIcon(
            Material.BARRIER,
            ChatColor.RED + "Back"
    );

    private static final ItemStack EMPTY_ICON = createSimpleIcon(
            Material.PAPER,
            ChatColor.GRAY + "No bait found."
    );

    private FishingBaitMenu() {
    }

    public static void openFishingBaitMenu(Main plugin, Player player, int page) {
        if (plugin == null || player == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
            return;
        }

        List<CubitItemStack> baitStacks = FishingBaitManager.getOwnedBaitStacks(profile);

        int totalPages = Math.max(1, (int) Math.ceil(baitStacks.size() / (double) BAIT_PER_PAGE));
        int fixedPage = Math.max(1, Math.min(page, totalPages));

        Inventory inventory = Bukkit.createInventory(
                null,
                INVENTORY_SIZE,
                INVENTORY_NAME + fixedPage
        );

        addBorderTrim(inventory);

        if (fixedPage > 1) {
            inventory.setItem(BACK_SLOT, BACK_ICON);
        }

        if (fixedPage < totalPages) {
            inventory.setItem(NEXT_SLOT, NEXT_ICON);
        }

        inventory.setItem(CLOSE_SLOT, CLOSE_ICON);

        if (baitStacks.isEmpty()) {
            inventory.setItem(22, EMPTY_ICON);
            player.openInventory(inventory);
            return;
        }

        int firstIndex = (fixedPage - 1) * BAIT_PER_PAGE;

        for (int i = 0; i < CONTENT_SLOTS.length; i++) {
            int baitIndex = firstIndex + i;

            if (baitIndex >= baitStacks.size()) {
                break;
            }

            CubitItemStack baitStack = baitStacks.get(baitIndex);

            if (baitStack == null || baitStack.getItemBase() == null) {
                continue;
            }

            inventory.setItem(
                    CONTENT_SLOTS[i],
                    createBaitIcon(plugin, profile, baitStack)
            );
        }

        player.openInventory(inventory);
    }

    public static boolean isFishingBaitMenuTitle(String title) {
        if (title == null) {
            return false;
        }

        String strippedTitle = ChatColor.stripColor(title);

        if (strippedTitle == null) {
            return false;
        }

        return strippedTitle.startsWith("Fishing Bait - page ");
    }

    public static int getPageFromTitle(String title) {
        if (title == null) {
            return 1;
        }

        String strippedTitle = ChatColor.stripColor(title);

        if (strippedTitle == null) {
            return 1;
        }

        String prefix = "Fishing Bait - page ";

        if (!strippedTitle.startsWith(prefix)) {
            return 1;
        }

        try {
            return Math.max(1, Integer.parseInt(strippedTitle.substring(prefix.length()).trim()));
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

    private static ItemStack createBaitIcon(
            Main plugin,
            PlayerProfile profile,
            CubitItemStack baitStack
    ) {
        ItemBase bait = baitStack.getItemBase();

        ItemStack itemStack = new ItemStack(Material.CLOCK, 1);
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        boolean equipped = FishingBaitManager.isEquipped(profile, bait);

        itemMeta.setDisplayName(
                (equipped ? ChatColor.GREEN + "Equipped: " : ChatColor.AQUA.toString())
                        + bait.getName()
        );

        itemMeta.setCustomModelData(bait.getCustomModelData());

        NamespacedKey key = new NamespacedKey(plugin, "itemIdentifier");

        itemMeta.getPersistentDataContainer().set(
                key,
                PersistentDataType.STRING,
                bait.getIdentifier()
        );

        List<String> lore = new ArrayList<>();

        lore.add(ChatColor.GRAY + bait.getDescription());
        lore.add("");
        lore.add(ChatColor.WHITE + "Amount: " + ChatColor.AQUA + baitStack.getAmount());

        if (equipped) {
            lore.add(ChatColor.WHITE + "Status: " + ChatColor.GREEN + "Equipped");
            lore.add("");
            lore.add(ChatColor.YELLOW + "Click to unequip this bait.");
        } else {
            lore.add(ChatColor.WHITE + "Status: " + ChatColor.GRAY + "Not Equipped");
            lore.add("");
            lore.add(ChatColor.YELLOW + "Click to equip this bait.");
        }

        lore.add(ChatColor.DARK_GRAY + "One bait is consumed per successful catch.");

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