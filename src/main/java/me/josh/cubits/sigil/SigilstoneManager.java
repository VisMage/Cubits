package me.josh.cubits.sigil;

import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.PlayerProfile;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class SigilstoneManager {
    private static final String SIGILSTONE_PREFIX = "SIGILSTONE_";

    private SigilstoneManager() {
    }

    public static boolean isSigilstone(ItemBase itemBase) {
        if (itemBase == null || itemBase.getIdentifier() == null) {
            return false;
        }

        return itemBase.getIdentifier().startsWith(SIGILSTONE_PREFIX);
    }

    public static List<ItemBase> getAllSigilstones() {
        List<ItemBase> sigilstones = new ArrayList<>();

        for (Field field : ItemBase.class.getFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                continue;
            }

            if (!ItemBase.class.isAssignableFrom(field.getType())) {
                continue;
            }

            try {
                Object value = field.get(null);

                if (!(value instanceof ItemBase itemBase)) {
                    continue;
                }

                if (isSigilstone(itemBase)) {
                    sigilstones.add(itemBase);
                }
            } catch (IllegalAccessException ignored) {
                // Ignore inaccessible fields.
            }
        }

        sigilstones.sort(Comparator.comparing(ItemBase::getName, String.CASE_INSENSITIVE_ORDER));
        return sigilstones;
    }

    public static List<CubitItemStack> getOwnedSigilstoneStacks(PlayerProfile profile) {
        List<CubitItemStack> ownedSigilstones = new ArrayList<>();

        if (profile == null) {
            return ownedSigilstones;
        }

        for (ItemBase sigilstone : getAllSigilstones()) {
            CubitItemStack stack = profile.getCubitItemByIdentifier(sigilstone.getIdentifier());

            if (stack != null && stack.getAmount() > 0) {
                ownedSigilstones.add(stack);
            }
        }

        return ownedSigilstones;
    }

    public static CubitBase getCubitBaseForSigilstone(ItemBase sigilstone) {
        if (!isSigilstone(sigilstone)) {
            return null;
        }

        String cubitBaseFieldName = sigilstone.getIdentifier()
                .substring(SIGILSTONE_PREFIX.length());

        if (cubitBaseFieldName.isBlank()) {
            return null;
        }

        // First try matching the actual CubitBase static field name.
        // Example: SIGILSTONE_AXIE_CRYSTAL -> CubitBase.AXIE_CRYSTAL
        try {
            Field field = CubitBase.class.getField(cubitBaseFieldName);

            Object value = field.get(null);

            if (value instanceof CubitBase cubitBase) {
                return cubitBase;
            }
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // Fall through to display-name lookup below.
        }

        // Fallback for sigilstones where the identifier maps directly to display name.
        CubitBase directMatch = CubitDatabase.getCubitBase(cubitBaseFieldName);

        if (directMatch != null) {
            return directMatch;
        }

        // Second fallback:
        // SIGILSTONE_AXIE_CRYSTAL -> "Axie Crystal"
        String displayNameGuess = formatEnumName(cubitBaseFieldName);

        return CubitDatabase.getCubitBase(displayNameGuess);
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

            if (formattedName.length() > 0) {
                formattedName.append(" ");
            }

            formattedName
                    .append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1));
        }

        return formattedName.toString();
    }

}
