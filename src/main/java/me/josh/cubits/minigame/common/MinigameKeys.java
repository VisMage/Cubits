package me.josh.cubits.minigame.common;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

import java.util.Locale;

/**
 * Keys shared by every Cubits minigame.
 *
 * Every attribute modifier a minigame adds uses a key in the "cubits" namespace whose
 * path starts with {@link #MODIFIER_PREFIX}. Cleanup removes every modifier with that
 * prefix, so it never touches armor, enchantment, or other plugins' modifiers.
 */
public final class MinigameKeys {

    public static final String MODIFIER_PREFIX = "minigame_";

    private static NamespacedKey minigameItemKey;
    private static NamespacedKey minigameMarkerKey;
    private static Plugin plugin;

    private MinigameKeys() {
    }

    public static void init(Plugin owningPlugin) {
        plugin = owningPlugin;
        minigameItemKey = new NamespacedKey(owningPlugin, "minigame_item");
        minigameMarkerKey = new NamespacedKey(owningPlugin, "minigame_active");
    }

    /** Key for a temporary attribute modifier, e.g. modifier("rally", "run") = cubits:minigame_rally_run. */
    public static NamespacedKey modifier(String game, String name) {
        return new NamespacedKey(plugin, (MODIFIER_PREFIX + game + "_" + name).toLowerCase(Locale.ROOT));
    }

    public static boolean isMinigameModifier(NamespacedKey key) {
        return key != null
                && plugin != null
                && key.getNamespace().equals(plugin.getName().toLowerCase(Locale.ROOT))
                && key.getKey().startsWith(MODIFIER_PREFIX);
    }

    /** Tag stored on every item a minigame hands out. Such items are never allowed to leave a game. */
    public static NamespacedKey minigameItem() {
        return minigameItemKey;
    }

    /** Tag stored on the player while they are in a minigame (survives a crash). */
    public static NamespacedKey minigameMarker() {
        return minigameMarkerKey;
    }
}
