package me.josh.cubits.minigame.rally;

import me.josh.cubits.cubitentity.CreateHead;
import me.josh.cubits.minigame.common.MinigameKeys;
import me.josh.cubits.minigame.rally.ability.RallyAbility;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/** The race hotbar. Every item is tagged as a minigame item, so it can never leave a race. */
public final class RallyItems {

    public enum Kind { BOOST, ABILITY, CRATE, CHECKPOINT, LEAVE }

    public static final int SLOT_BOOST = 0;
    public static final int SLOT_ABILITY = 1;
    public static final int SLOT_CRATE = 2;
    public static final int SLOT_CHECKPOINT = 7;
    public static final int SLOT_LEAVE = 8;

    /** Crate pickups from the track. Rare ones get likelier with Luck. */
    public enum CrateItem {
        BURST("Turbo Feather", Material.GOLDEN_CARROT, "A big burst of speed.", 40, false),
        SHIELD("Bubble Shield", Material.HEART_OF_THE_SEA, "Blocks the next trap or debuff.", 20, false),
        GOO_BOMB("Goo Bomb", Material.SLIME_BALL, "Drops a sticky puddle behind you.", 20, false),
        SNARE_AHEAD("Homing Vine", Material.VINE, "Roots the racer ahead of you.", 10, true),
        TRIPLE_BURST("Triple Turbo", Material.NETHER_STAR, "Three bursts of speed.", 6, true);

        private final String displayName;
        private final Material material;
        private final String description;
        private final int weight;
        private final boolean rare;

        CrateItem(String displayName, Material material, String description, int weight, boolean rare) {
            this.displayName = displayName;
            this.material = material;
            this.description = description;
            this.weight = weight;
            this.rare = rare;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Material getMaterial() {
            return material;
        }

        public String getDescription() {
            return description;
        }

        public double weight(double luckMultiplier) {
            return rare ? weight * luckMultiplier : weight;
        }
    }

    private RallyItems() {
    }

    public static ItemStack boost() {
        return item(Material.FEATHER, Kind.BOOST, ChatColor.GOLD + "Boost " + ChatColor.GRAY + "(right-click)",
                "Spend boost meter for a burst of speed.", "Your XP bar is the meter. Stamina makes it bigger.");
    }

    public static ItemStack ability(RallyAbility ability, String skinUrl) {
        ItemStack head = skinUrl == null ? new ItemStack(Material.PLAYER_HEAD) : CreateHead.createHead(skinUrl);
        return tag(head, Kind.ABILITY, ChatColor.LIGHT_PURPLE + ability.getDisplayName() + ChatColor.GRAY + " (right-click)",
                ability.getDescription(), "Mystic shortens the cooldown. Dark Magic strengthens debuffs.");
    }

    public static ItemStack crate(CrateItem crateItem) {
        return item(crateItem.getMaterial(), Kind.CRATE, ChatColor.AQUA + crateItem.getDisplayName() + ChatColor.GRAY + " (right-click)",
                crateItem.getDescription());
    }

    public static ItemStack checkpoint() {
        return item(Material.CLOCK, Kind.CHECKPOINT, ChatColor.YELLOW + "Back to checkpoint",
                "Return to your last checkpoint.");
    }

    public static ItemStack leave() {
        return item(Material.BARRIER, Kind.LEAVE, ChatColor.RED + "Leave race",
                "Leave and get your items back.");
    }

    public static Kind kindOf(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }

        String value = item.getItemMeta().getPersistentDataContainer().get(MinigameKeys.minigameItem(), PersistentDataType.STRING);

        if (value == null || !value.startsWith("rally:")) {
            return null;
        }

        try {
            return Kind.valueOf(value.substring("rally:".length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static ItemStack item(Material material, Kind kind, String name, String... lore) {
        return tag(new ItemStack(material), kind, name, lore);
    }

    private static ItemStack tag(ItemStack item, Kind kind, String name, String... lore) {
        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return item;
        }

        meta.setDisplayName(name);
        List<String> lines = new ArrayList<>();

        for (String line : lore) {
            lines.add(ChatColor.GRAY + line);
        }

        meta.setLore(lines);
        meta.getPersistentDataContainer().set(MinigameKeys.minigameItem(), PersistentDataType.STRING, "rally:" + kind.name());
        item.setItemMeta(meta);
        return item;
    }
}
