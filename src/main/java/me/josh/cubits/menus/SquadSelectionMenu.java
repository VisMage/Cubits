package me.josh.cubits.menus;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CreateCubitHead;
import me.josh.cubits.cubitdata.Cubit;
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
import java.util.UUID;

public final class SquadSelectionMenu {
    public static final int INVENTORY_SIZE = 54;
    public static final int CUBITS_PER_PAGE = 28;
    public static final String TITLE_PREFIX = ChatColor.DARK_PURPLE + "Select Squad Cubit - Slot ";

    private static final int BACK_PAGE_SLOT = 0;
    private static final int NEXT_PAGE_SLOT = 8;
    private static final int BACK_SLOT = 49;

    private static final int[] CONTENT_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private SquadSelectionMenu() {
    }

    public static void openSelectionMenu(Main plugin, Player player, int squadSlot, int page) {
        if (plugin == null || player == null) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerProfileManager()
                .getProfileOf(player.getUniqueId());

        if (profile == null) {
            player.sendMessage(ChatColor.RED + "Your player profile could not be found.");
            return;
        }

        if (squadSlot < 0 || squadSlot >= PlayerProfile.MAX_SQUAD_SLOTS) {
            player.sendMessage(ChatColor.RED + "Invalid squad slot.");
            return;
        }

        profile.ensureSquadData();

        List<Cubit> availableCubits = getAvailableCubits(profile);

        int totalPages = Math.max(1, (int) Math.ceil(availableCubits.size() / (double) CUBITS_PER_PAGE));
        int fixedPage = Math.max(1, Math.min(page, totalPages));

        Inventory inventory = Bukkit.createInventory(
                player,
                INVENTORY_SIZE,
                createTitle(squadSlot, fixedPage)
        );

        fillBorder(inventory);

        if (fixedPage > 1) {
            inventory.setItem(BACK_PAGE_SLOT, createSimpleIcon(Material.ARROW, ChatColor.YELLOW + "Previous Page"));
        }

        if (fixedPage < totalPages) {
            inventory.setItem(NEXT_PAGE_SLOT, createSimpleIcon(Material.ARROW, ChatColor.YELLOW + "Next Page"));
        }

        inventory.setItem(BACK_SLOT, createSimpleIcon(Material.BARRIER, ChatColor.RED + "Back to Squad"));

        if (availableCubits.isEmpty()) {
            inventory.setItem(22, createSimpleIcon(Material.PAPER, ChatColor.GRAY + "No available Cubits."));
            player.openInventory(inventory);
            return;
        }

        int firstIndex = (fixedPage - 1) * CUBITS_PER_PAGE;

        for (int i = 0; i < CONTENT_SLOTS.length; i++) {
            int cubitIndex = firstIndex + i;

            if (cubitIndex >= availableCubits.size()) {
                break;
            }

            Cubit cubit = availableCubits.get(cubitIndex);

            if (cubit == null) {
                continue;
            }

            inventory.setItem(
                    CONTENT_SLOTS[i],
                    createCubitIcon(plugin, player, cubit)
            );
        }

        player.openInventory(inventory);
    }

    public static boolean isSelectionTitle(String title) {
        if (title == null) {
            return false;
        }

        String stripped = ChatColor.stripColor(title);

        return stripped != null && stripped.startsWith("Select Squad Cubit - Slot ");
    }

    public static int getSquadSlotFromTitle(String title) {
        String stripped = ChatColor.stripColor(title);

        if (stripped == null) {
            return 0;
        }

        try {
            String withoutPrefix = stripped.replace("Select Squad Cubit - Slot ", "");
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

    public static UUID getCubitUuidFromIcon(Main plugin, ItemStack itemStack) {
        if (plugin == null || itemStack == null || !itemStack.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return null;
        }

        NamespacedKey key = new NamespacedKey(plugin, "squad_cubit_uuid");

        String uuidString = itemMeta.getPersistentDataContainer().get(
                key,
                PersistentDataType.STRING
        );

        if (uuidString == null || uuidString.isBlank()) {
            return null;
        }

        try {
            return UUID.fromString(uuidString);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static List<Cubit> getAvailableCubits(PlayerProfile profile) {
        List<Cubit> availableCubits = new ArrayList<>();

        if (profile.getCubits() == null) {
            return availableCubits;
        }

        for (Cubit cubit : profile.getCubits()) {
            if (cubit == null || cubit.getUuid() == null) {
                continue;
            }

            if (profile.isCubitInSquad(cubit)) {
                continue;
            }

            availableCubits.add(cubit);
        }

        return availableCubits;
    }

    private static String createTitle(int squadSlot, int page) {
        return TITLE_PREFIX + (squadSlot + 1) + ChatColor.DARK_PURPLE + " - page " + page;
    }

    private static ItemStack createCubitIcon(Main plugin, Player player, Cubit cubit) {
        ItemStack itemStack = new CreateCubitHead(plugin).NewCubitHead(player, cubit);

        if (itemStack == null) {
            itemStack = new ItemStack(Material.PLAYER_HEAD, 1);
        }

        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta == null) {
            return itemStack;
        }

        NamespacedKey key = new NamespacedKey(plugin, "squad_cubit_uuid");

        itemMeta.getPersistentDataContainer().set(
                key,
                PersistentDataType.STRING,
                cubit.getUuid().toString()
        );

        List<String> lore = itemMeta.hasLore() && itemMeta.getLore() != null
                ? new ArrayList<>(itemMeta.getLore())
                : new ArrayList<>();

        lore.add("");
        lore.add(ChatColor.YELLOW + "Click to assign to this squad slot.");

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
