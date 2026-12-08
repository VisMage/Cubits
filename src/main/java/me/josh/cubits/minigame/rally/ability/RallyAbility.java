package me.josh.cubits.minigame.rally.ability;

import me.josh.cubits.cubitdata.CubitBase;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Each Cubit family's race ability. This is also the family's official ability text.
 *
 * This is code only: nothing here is saved, so it can change freely without touching saves.
 */
public enum RallyAbility {
    RIPTIDE("Riptide", AbilityTemplate.DASH, "A big burst of speed, twice as strong in water."),
    SPIKE_MINE("Spike Mine", AbilityTemplate.TRAP, "Drops a mine that slows and pops up whoever touches it."),
    STING_FIELD("Sting Field", AbilityTemplate.DEBUFF, "Slows every racer close to you."),
    INK_CLOUD("Ink Cloud", AbilityTemplate.DISRUPT, "Racers right behind you can barely see for a few seconds."),
    WING_GLIDE("Wing Glide", AbilityTemplate.LEAP, "Launch forward and glide."),
    SUPER_HOP("Super Hop", AbilityTemplate.LEAP, "A huge jump, perfect for shortcuts."),
    POLLEN_RUSH("Pollen Rush", AbilityTemplate.DASH, "A burst of speed that leaves a slowing pollen trail."),
    GOO_PUDDLE("Goo Puddle", AbilityTemplate.TRAP, "Leaves a sticky puddle that slows anyone crossing it."),
    BLOCK_WALL("Block Wall", AbilityTemplate.TRAP, "Builds a short wall behind you. Strong racers push through faster."),
    VINE_SNARE("Vine Snare", AbilityTemplate.DEBUFF, "Roots the racer just ahead of you in place."),
    SHELL_GUARD("Shell Guard", AbilityTemplate.SHIELD, "Blocks the next trap or debuff that hits you."),
    REGROW("Regrow", AbilityTemplate.SHIELD, "Clears your debuffs and gives a small burst of speed."),
    WOOL_BOUNCE("Wool Bounce", AbilityTemplate.LEAP, "Places a bounce pad that launches anyone who steps on it."),
    PINCH("Pinch", AbilityTemplate.DISRUPT, "Shoves nearby racers to the side."),
    FAKE_CRATE("Fake Crate", AbilityTemplate.TRAP, "Drops a fake prize crate that stuns whoever grabs it."),
    FROST_PATCH("Frost Patch", AbilityTemplate.TRAP, "Leaves an icy patch that sends racers sliding."),
    SONIC_PULSE("Sonic Pulse", AbilityTemplate.DISRUPT, "Knocks back and briefly blinds every racer near you."),
    REBIRTH_FLAME("Rebirth Flame", AbilityTemplate.DASH, "Burst forward, and skip the wait on your next respawn."),
    BLAST("Blast", AbilityTemplate.DISRUPT, "After a short fuse, blasts nearby racers away."),
    CUBIT_DASH("Cubit Dash", AbilityTemplate.DASH, "A quick burst of speed.");

    private final String displayName;
    private final AbilityTemplate template;
    private final String description;

    RallyAbility(String displayName, AbilityTemplate template, String description) {
        this.displayName = displayName;
        this.template = template;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public AbilityTemplate getTemplate() {
        return template;
    }

    public String getDescription() {
        return description;
    }

    // ------------------------------------------------------------- family lookup

    /** Family prefixes of CubitBase field names, checked in order. */
    private static final String[][] FAMILY_PREFIXES = {
            {"FLOPPER", "RIPTIDE"},
            {"PUFFER", "SPIKE_MINE"},
            {"JELLY", "STING_FIELD"},
            {"BLOOP", "INK_CLOUD"},
            {"DRAKE", "WING_GLIDE"},
            {"FROGGO", "SUPER_HOP"},
            {"CUBEE", "POLLEN_RUSH"},
            {"GOOBER", "GOO_PUDDLE"},
            {"BLOCKBUG", "BLOCK_WALL"},
            {"ROOTLING", "VINE_SNARE"},
            {"SHELLY", "SHELL_GUARD"},
            {"AXIE", "REGROW"},
            {"SHEEP", "WOOL_BOUNCE"},
            {"CRABBY", "PINCH"},
            {"MIMIC", "FAKE_CRATE"},
            {"FROSTY", "FROST_PATCH"},
            {"PENGIN", "FROST_PATCH"},
            {"WARDEN", "SONIC_PULSE"},
            {"PHOENIX", "REBIRTH_FLAME"},
            {"CREEPER", "BLAST"},
    };

    private static Map<CubitBase, RallyAbility> byBase;

    /** The race ability of a species. Unlisted families get Cubit Dash. */
    public static RallyAbility of(CubitBase base) {
        if (base == null) {
            return CUBIT_DASH;
        }

        if (byBase == null) {
            byBase = buildMap();
        }

        return byBase.getOrDefault(base, CUBIT_DASH);
    }

    /** Field name of a species, e.g. FLOPPER_KOI. Null if unknown. */
    public static String fieldNameOf(CubitBase base) {
        if (base == null) {
            return null;
        }

        try {
            for (Field field : CubitBase.class.getFields()) {
                if (field.getType().equals(CubitBase.class) && field.get(null) == base) {
                    return field.getName();
                }
            }
        } catch (IllegalAccessException ignored) {
        }

        return null;
    }

    private static Map<CubitBase, RallyAbility> buildMap() {
        Map<CubitBase, RallyAbility> map = new HashMap<>();

        try {
            for (Field field : CubitBase.class.getFields()) {
                if (!field.getType().equals(CubitBase.class)) {
                    continue;
                }

                CubitBase base = (CubitBase) field.get(null);
                String name = field.getName().toUpperCase(Locale.ROOT);

                for (String[] pair : FAMILY_PREFIXES) {
                    if (name.equals(pair[0]) || name.startsWith(pair[0] + "_")) {
                        map.put(base, RallyAbility.valueOf(pair[1]));
                        break;
                    }
                }
            }
        } catch (IllegalAccessException ignored) {
        }

        return map;
    }
}
