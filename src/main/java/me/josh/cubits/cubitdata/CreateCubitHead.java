package me.josh.cubits.cubitdata;

import me.josh.cubits.Main;
import me.josh.cubits.cubitentity.CreateHead;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.utils.LevelingUtil;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CreateCubitHead {
    private final Main plugin;

    public CreateCubitHead(Main plugin) {
        this.plugin = plugin;
    }

    public ItemStack NewCubitHead(Player player, Cubit cubit) {
        if (cubit == null || cubit.getCubitBase() == null) {
            return null;
        }

        String skin = cubit.getAltSkin() == null || cubit.getAltSkin().isBlank()
                ? cubit.getCubitBase().getDefaultSkin()
                : cubit.getAltSkin();

        ItemStack cubitHead = CreateHead.createHead(skin);
        ItemMeta itemMeta = cubitHead.getItemMeta();

        if (itemMeta == null) {
            return cubitHead;
        }

        NamespacedKey uuidKey = new NamespacedKey(plugin, "uuid");

        if (cubit.getUuid() != null) {
            itemMeta.getPersistentDataContainer().set(
                    uuidKey,
                    PersistentDataType.STRING,
                    cubit.getUuid().toString()
            );
        }

        itemMeta.setDisplayName(createDisplayName(cubit));
        itemMeta.setCustomModelData(293);
        itemMeta.setLore(createLore(cubit));

        cubitHead.setItemMeta(itemMeta);
        return cubitHead;
    }

    private String createDisplayName(Cubit cubit) {
        String sizePrefix = "";

        if (cubit.getSize() == 2) {
            sizePrefix = "Huge ";
        } else if (cubit.getSize() == 3) {
            sizePrefix = "Titanic ";
        }

        String starterIcon = cubit.getStarter() == 1 ? "⭐ " : "";
        String shinyIcon = cubit.getShiny() == 1 ? "✦ " : "";

        return ChatColor.BLUE + sizePrefix + cubit.getName() + " " + starterIcon + shinyIcon;
    }

    private List<String> createLore(Cubit cubit) {
        List<String> lore = new ArrayList<>();

        lore.add(ChatColor.LIGHT_PURPLE + cubit.getCubitBase().getDescription());
        lore.add(ChatColor.AQUA + "Ability: " + ChatColor.WHITE + cubit.getCubitBase().getAbility());
        lore.add("");
        lore.add(ChatColor.GOLD + "Stats:");

        for (CubitStat stat : CubitStatDisplay.getVisibleStats()) {
            addStatLore(lore, cubit, stat);
        }

        lore.add("");

        ItemBase heldItem = cubit.getHeldItem();

        lore.add(ChatColor.GRAY + "Item: "
                + ChatColor.WHITE
                + (heldItem == null ? ItemBase.NONE.getName() : heldItem.getName()));

        lore.add(ChatColor.GRAY + "Trait: "
                + ChatColor.WHITE
                + safeText(cubit.getTrait(), "---"));

        lore.add(ChatColor.GRAY + "Rebirth: "
                + ChatColor.WHITE
                + cubit.getRebirth());

        lore.add(ChatColor.GRAY + "OG Owner: "
                + ChatColor.WHITE
                + safeText(cubit.getOriginalOwnerName(), "Unknown")
                + ChatColor.GRAY
                + " #"
                + cubit.getSerialNumber());

        return lore;
    }

    private void addStatLore(List<String> lore, Cubit cubit, CubitStat stat) {
        int exp = cubit.getCubitStatExp(stat);
        int level = cubit.getCubitLevel(stat);
        int expIntoLevel = cubit.getCubitStatExpIntoCurrentLevel(stat);
        int expRemaining = cubit.getCubitStatExpRemainingUntilNextLevel(stat);
        int expNeededForLevel = expIntoLevel + expRemaining;

        String grade = getGradeLetter(cubit, stat);
        ChatColor color = CubitStatDisplay.getColor(stat);

        lore.add(
                color
                        + CubitStatDisplay.getDisplayName(stat)
                        + ChatColor.GRAY
                        + ": "
                        + ChatColor.WHITE
                        + "Lv. "
                        + level
                        + ChatColor.GRAY
                        + " | "
                        + ChatColor.WHITE
                        + grade
                        + ChatColor.GRAY
                        + " ("
                        + exp
                        + " XP)"
        );

        lore.add(createProgressBar(expIntoLevel, expNeededForLevel, level));
    }

    private String createProgressBar(int expIntoLevel, int expNeededForLevel, int level) {
        int filledSegments;

        if (level >= LevelingUtil.getMaxLevel() || expNeededForLevel <= 0) {
            filledSegments = 10;
        } else {
            filledSegments = (int) Math.floor((expIntoLevel / (double) expNeededForLevel) * 10.0D);
        }

        filledSegments = Math.max(0, Math.min(10, filledSegments));

        StringBuilder bar = new StringBuilder();

        bar.append(ChatColor.DARK_GRAY).append("[");
        bar.append(ChatColor.GOLD);

        for (int i = 0; i < filledSegments; i++) {
            bar.append("■");
        }

        bar.append(ChatColor.GRAY);

        for (int i = filledSegments; i < 10; i++) {
            bar.append("■");
        }

        bar.append(ChatColor.DARK_GRAY).append("]");

        return bar.toString();
    }

    private String getGradeLetter(Cubit cubit, CubitStat stat) {
        Map<CubitStat, Integer> grades = cubit.getGrades();

        int grade = grades == null ? 0 : grades.getOrDefault(stat, 0);

        return switch (grade) {
            case 0 -> "E";
            case 1 -> "D";
            case 2 -> "C";
            case 3 -> "B";
            case 4 -> "A";
            default -> "S";
        };
    }

    private ChatColor getStatColor(CubitStat stat) {
        if (stat == null) {
            return ChatColor.WHITE;
        }

        return switch (stat) {
            case STAMINA -> ChatColor.GOLD;
            case POWER -> ChatColor.RED;
            case SWIM -> ChatColor.DARK_AQUA;
            case RUN -> ChatColor.GREEN;
            case FLY -> ChatColor.LIGHT_PURPLE;
            case MYSTIC -> ChatColor.DARK_PURPLE;
            case DARK_MAGIC -> ChatColor.DARK_GRAY;
            case LUCK -> ChatColor.AQUA;
        };
    }

    private String formatStatName(CubitStat stat) {
        if (stat == null) {
            return "Unknown";
        }

        return switch (stat) {
            case STAMINA -> "Stamina";
            case POWER -> "Power";
            case SWIM -> "Swim";
            case RUN -> "Run";
            case FLY -> "Fly";
            case MYSTIC -> "Mystic";
            case DARK_MAGIC -> "Dark Magic";
            case LUCK -> "Luck";
        };
    }

    private String safeText(String text, String fallback) {
        if (text == null || text.isBlank()) {
            return fallback;
        }

        return text;
    }
}