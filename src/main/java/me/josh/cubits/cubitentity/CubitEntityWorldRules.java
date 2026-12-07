package me.josh.cubits.cubitentity;

import org.bukkit.World;

import java.util.Locale;
import java.util.Set;

public final class CubitEntityWorldRules {
    /*
     * Add world folder names here.
     *
     * These are examples from your current plugin logic.
     * Remove or add names as needed.
     */
    private static final Set<String> CUBIT_ENTITY_DISABLED_WORLDS = Set.of(
            "sg_world",
            "minegame_world"
    );

    private CubitEntityWorldRules() {
    }

    public static boolean canSpawnCubitEntity(World world) {
        if (world == null) {
            return false;
        }

        String worldName = world.getName().toLowerCase(Locale.ROOT);

        return !CUBIT_ENTITY_DISABLED_WORLDS.contains(worldName);
    }
}