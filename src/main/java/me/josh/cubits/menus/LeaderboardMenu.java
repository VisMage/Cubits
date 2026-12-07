package me.josh.cubits.menus;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.cubitdata.CubitStatDisplay;
import me.josh.cubits.menus.shopkeepers.CubitGui;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerProfileManager;
import me.josh.cubits.playerdata.PlayerVariables;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class LeaderboardMenu extends CubitGui {
    public static final int INVENTORY_SIZE = 54;
    public static final int PLAYERS_PER_PAGE = 28;
    public static final String INVENTORY_NAME = ChatColor.DARK_PURPLE + "Leaderboard - page ";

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
            ChatColor.GRAY + "No player profiles found."
    );

    private LeaderboardMenu() {
    }

    public static void openLeaderboardMenu(Main plugin, Player viewer, int page) {
        if (plugin == null || viewer == null) {
            return;
        }

        PlayerProfileManager profileManager = plugin.getPlayerProfileManager();

        if (profileManager == null) {
            viewer.sendMessage(ChatColor.RED + "Player profiles are not loaded.");
            return;
        }

        List<PlayerProfile> profiles = getSortedProfiles(profileManager);

        int totalPages = Math.max(1, (int) Math.ceil(profiles.size() / (double) PLAYERS_PER_PAGE));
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

        if (profiles.isEmpty()) {
            inventory.setItem(22, EMPTY_ICON);
            viewer.openInventory(inventory);
            return;
        }

        int firstProfileIndex = (fixedPage - 1) * PLAYERS_PER_PAGE;

        for (int i = 0; i < CONTENT_SLOTS.length; i++) {
            int profileIndex = firstProfileIndex + i;

            if (profileIndex >= profiles.size()) {
                break;
            }

            PlayerProfile profile = profiles.get(profileIndex);

            if (profile == null) {
                continue;
            }

            inventory.setItem(CONTENT_SLOTS[i], createPlayerLeaderboardHead(profile));
        }

        viewer.openInventory(inventory);
    }

    public static boolean isLeaderboardTitle(String title) {
        if (title == null) {
            return false;
        }

        String strippedTitle = ChatColor.stripColor(title);

        if (strippedTitle == null) {
            return false;
        }

        return strippedTitle.startsWith("Leaderboard - page ");
    }

    public static int getPageFromTitle(String title) {
        if (title == null) {
            return 1;
        }

        String strippedTitle = ChatColor.stripColor(title);

        if (strippedTitle == null) {
            return 1;
        }

        String prefix = "Leaderboard - page ";

        if (!strippedTitle.startsWith(prefix)) {
            return 1;
        }

        try {
            return Math.max(1, Integer.parseInt(strippedTitle.substring(prefix.length()).trim()));
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

    private static List<PlayerProfile> getSortedProfiles(PlayerProfileManager profileManager) {
        List<PlayerProfile> sortedProfiles = new ArrayList<>();

        if (profileManager.getPlayerProfiles() == null) {
            return sortedProfiles;
        }

        for (PlayerProfile profile : profileManager.getPlayerProfiles()) {
            if (profile == null || profile.getUuid() == null) {
                continue;
            }

            sortedProfiles.add(profile);
        }

        sortedProfiles.sort((first, second) -> {
            int cubitCompare = Integer.compare(
                    getObtainedCubits(second),
                    getObtainedCubits(first)
            );

            if (cubitCompare != 0) {
                return cubitCompare;
            }

            return getProfileName(first).compareToIgnoreCase(getProfileName(second));
        });

        return sortedProfiles;
    }

    private static ItemStack createPlayerLeaderboardHead(PlayerProfile profile) {
        ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD, 1);
        SkullMeta skullMeta = (SkullMeta) playerHead.getItemMeta();

        if (skullMeta == null) {
            return playerHead;
        }

        UUID uuid = profile.getUuid();

        if (uuid != null) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
            skullMeta.setOwningPlayer(offlinePlayer);
        }

        String username = getProfileName(profile);

        skullMeta.setDisplayName(ChatColor.LIGHT_PURPLE + username);
        skullMeta.setLore(createPlayerLore(profile));

        playerHead.setItemMeta(skullMeta);
        return playerHead;
    }

    private static List<String> createPlayerLore(PlayerProfile profile) {
        List<String> lore = new ArrayList<>();

        lore.add(ChatColor.GRAY + "Obtained Cubits: "
                + ChatColor.WHITE + formatNumber(getObtainedCubits(profile)));

        lore.add(ChatColor.GRAY + "Coins: "
                + ChatColor.GOLD + formatNumber(getToken(profile, MiniGameToken.COINS)));

        lore.add(ChatColor.GRAY + "Gems: "
                + ChatColor.AQUA + formatNumber(getToken(profile, MiniGameToken.GEMS)));

        lore.add("");

        Cubit lastEquippedCubit = profile.getLastEquippedCubit();

        if (lastEquippedCubit == null) {
            lore.add(ChatColor.GRAY + "Equipped Cubit: " + ChatColor.WHITE + "None");
            return lore;
        }

        lore.add(ChatColor.GRAY + "Equipped Cubit: "
                + ChatColor.LIGHT_PURPLE + getCubitDisplayName(lastEquippedCubit));

        lore.add(ChatColor.GRAY + "Cubit Stat Levels:");

        for (CubitStat stat : CubitStatDisplay.getVisibleStats()) {
            lore.add(ChatColor.DARK_GRAY + " • "
                    + CubitStatDisplay.getColor(stat)
                    + CubitStatDisplay.getDisplayName(stat)
                    + ChatColor.GRAY
                    + ": "
                    + ChatColor.WHITE
                    + getCubitLevelSafely(lastEquippedCubit, stat));
        }

        return lore;
    }

    private static int getObtainedCubits(PlayerProfile profile) {
        if (profile == null || profile.getCubits() == null) {
            return 0;
        }

        //return profile.getCubits().size();
        return profile.getPlayerVariable(PlayerVariables.OBTAINED_CUBITS);
    }

    private static int getToken(PlayerProfile profile, MiniGameToken token) {
        if (profile == null || token == null || profile.getMiniGameTokens() == null) {
            return 0;
        }

        Integer value = profile.getMiniGameTokens().get(token);

        if (value == null) {
            return 0;
        }

        return Math.max(0, value);
    }

    private static String getProfileName(PlayerProfile profile) {
        if (profile == null) {
            return "Unknown Player";
        }

        String savedUsername = profile.getUsername();

        if (savedUsername != null && !savedUsername.isBlank()) {
            return savedUsername;
        }

        UUID uuid = profile.getUuid();

        if (uuid != null) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
            String offlineName = offlinePlayer.getName();

            if (offlineName != null && !offlineName.isBlank()) {
                return offlineName;
            }
        }

        return "Unknown Player";
    }

    private static String getCubitDisplayName(Cubit cubit) {
        if (cubit == null) {
            return "None";
        }

        if (cubit.getName() != null && !cubit.getName().isBlank()) {
            return cubit.getName();
        }

        CubitBase cubitBase = cubit.getCubitBase();

        if (cubitBase != null && cubitBase.getName() != null && !cubitBase.getName().isBlank()) {
            return cubitBase.getName();
        }

        return "Unknown Cubit";
    }

    private static int getCubitLevelSafely(Cubit cubit, CubitStat stat) {
        if (cubit == null || stat == null) {
            return 1;
        }

        try {
            return Math.max(1, cubit.getCubitLevel(stat));
        } catch (Exception ignored) {
            return 1;
        }
    }

    private static String formatNumber(int number) {
        return NumberFormat.getIntegerInstance(Locale.US).format(Math.max(0, number));
    }

    private static String formatEnumName(String enumName) {
        if (enumName == null || enumName.isBlank()) {
            return "";
        }

        String[] words = enumName.toLowerCase(Locale.ROOT).split("_");
        StringBuilder formattedName = new StringBuilder();

        for (String word : words) {
            if (word.isBlank()) {
                continue;
            }

            if (!formattedName.isEmpty()) {
                formattedName.append(" ");
            }

            formattedName
                    .append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1));
        }

        return formattedName.toString();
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