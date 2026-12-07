package me.josh.cubits.savecompat;

import org.junit.jupiter.api.Test;

import java.io.ObjectStreamClass;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards the class "shapes" that existing SavedData files depend on. If one of these fails,
 * do NOT update the expected values: undo the code change instead, or old saves stop loading.
 */
class LegacySaveClassesTest {

    /** Serial IDs of the anonymous lists in PlayerProfile, as found in existing saves. */
    @Test
    void anonymousListClassesInPlayerProfileAreUnchanged() throws Exception {
        assertLegacyList("me.josh.cubits.playerdata.PlayerProfile$1", 6539038664895207417L);
        assertLegacyList("me.josh.cubits.playerdata.PlayerProfile$2", 4697557498139756251L);
        assertLegacyList("me.josh.cubits.playerdata.PlayerProfile$3", 2560059386180282242L);
    }

    private static void assertLegacyList(String className, long expectedSerialId) throws Exception {
        Class<?> type = Class.forName(className);
        assertTrue(type.isAnonymousClass(), className + " must stay an anonymous class");
        assertEquals(ArrayList.class, type.getSuperclass(), className + " must stay an ArrayList");
        assertEquals(expectedSerialId, ObjectStreamClass.lookup(type).getSerialVersionUID(), className);
    }

    @Test
    void savedClassesKeepTheirSerialIds() throws Exception {
        assertSerialId("me.josh.cubits.gamemanager.SaveData", 6);
        assertSerialId("me.josh.cubits.playerdata.PlayerProfileManager", 7);
        assertSerialId("me.josh.cubits.playerdata.PlayerProfile", 1);
        assertSerialId("me.josh.cubits.playerdata.CubitPlayerInventory", 2);
        assertSerialId("me.josh.cubits.items.CubitItemStack", 3);
        assertSerialId("me.josh.cubits.cubitdata.Cubit", 4);
        assertSerialId("me.josh.cubits.cubitdata.GlobalCubitStatistics", 5);
    }

    private static void assertSerialId(String className, long expected) throws Exception {
        assertEquals(expected, ObjectStreamClass.lookup(Class.forName(className)).getSerialVersionUID(), className);
    }

    /**
     * Enum values are stored by name. Renaming or removing one makes every save that uses
     * it fail to load. Adding new values at the end is fine.
     */
    @Test
    void savedEnumValuesStillExist() throws Exception {
        assertEnumHas("me.josh.cubits.playerdata.PlayerStat",
                "FARMING FORAGING ADVENTURING MINING FISHING MAGIC ALCHEMY CRAFTING COOKING SLAYER AGILITY");
        assertEnumHas("me.josh.cubits.playerdata.MiniGameToken",
                "SURVIVAL COMBAT FORAGING FISHING MYTHIC ESSENCE GRACEFUL COINS GEMS SLAYER_TOKENS FISHING_TOKENS "
                        + "RED_IRIS BLUE_IRIS YELLOW_IRIS GREEN_IRIS BLACK_IRIS WHITE_IRIS NOVA_IRIS NULL_IRIS");
        assertEnumHas("me.josh.cubits.playerdata.PlayerUpgrades",
                "SLAYER_UPGRADE_SPIDER_SQUASHER SLAYER_UPGRADE_DRAGON SLAYER_UPGRADE_WITHER "
                        + "SLAYER_UPGRADE_ELDERGUARDIAN SLAYER_UPGRADE_WARDEN SLAYER_UPGRADE_BOSSRUSH "
                        + "SLAYER_UPGRADE_POINTBOOST FISHING_UPGRADE_GEM_FINDER FISHING_UPGRADE_DRESSED_SPINNER "
                        + "FISHING_UPGRADE_TREASURE_LURE FISHING_UPGRADE_DOUBLE_HAUL FISHING_UPGRADE_FISHING_FRENZY "
                        + "FISHING_UPGRADE_SCAVANGER FISHING_UPGRADE_TITANIUM_LURE FISHING_UPGRADE_PRESERVE_LURE");
        assertEnumHas("me.josh.cubits.playerdata.PlayerVariables",
                "SHINY_CHARMS MUSHROOMS_FOUND IF_STARTER OBTAINED_CUBITS ENCHANT_SLOTS STAT_FARMING STAT_FORAGING "
                        + "STAT_ADVENTURING STAT_MINING STAT_FISHING STAT_MAGIC STAT_ALCHEMY STAT_CRAFTING STAT_COOKING "
                        + "STAT_SLAYER FAVOR_FISHERMAN FAVOR_BOBA FAVOR_MUSHROOMMAN FAVOR_MUSHROOM_QUEST "
                        + "FAVOR_GENERALSHOP FAVOR_SELLSHOP FAVOR_DAILY_FISHERMAN FAVOR_DESERT_TRADER "
                        + "FAVOR_TUNDRA_TRADER FAVOR_WANDERING_TRADER FAVOR_CUSIOSITY_SHOP FAVOR_SLAYER_SHOP "
                        + "ACHIEVEMENT_TIER ACHIEVEMENT_AMOUNT_1 ACHIEVEMENT_AMOUNT_2 ACHIEVEMENT_AMOUNT_3 "
                        + "ACHIEVEMENT_AMOUNT_4 ACHIEVEMENT_AMOUNT_5 ACHIEVEMENT_TARGET_AMOUNT_1 "
                        + "ACHIEVEMENT_TARGET_AMOUNT_2 ACHIEVEMENT_TARGET_AMOUNT_3 ACHIEVEMENT_TARGET_AMOUNT_4 "
                        + "ACHIEVEMENT_TARGET_AMOUNT_5 SLAYER_COMPLETED SLAYER_STREAK SLAYER_AMOUNT "
                        + "SLAYER_TARGET_AMOUNT SLAYER_ORIGINAL_TARGET_AMOUNT SLAYER_POINTS_REWARD FISH_CAUGHT "
                        + "FISHING_QUEST_SPECIES FISHING_QUEST_AMOUNT FISHING_QUEST_TARGET_AMOUNT "
                        + "FISHING_QUEST_ORIGINAL_AMOUNT FISHING_QUEST_REWARD FISHING_STREAK FISHING_QUESTS_COMPLETE "
                        + "QUESTS_COMPLETED QUEST_AMOUNT_1 QUEST_TARGET_AMOUNT_1 QUEST_TYPE_1 QUEST_ID_1 "
                        + "QUEST_AMOUNT_2 QUEST_TARGET_AMOUNT_2 QUEST_TYPE_2 QUEST_ID_2 QUEST_AMOUNT_3 "
                        + "QUEST_TARGET_AMOUNT_3 QUEST_TYPE_3 QUEST_ID_3 TREASURE_TRACKER_COMPLETED LUCKY_POTION "
                        + "BOUNTIFUL_POTION MIDUS_POTION CHEF_POTION EXPERIENCE_POTION TREASURE_POTION SHINY_POTION "
                        + "SLAYER_POTION CRUSADER_POTION PROSPECTOR_POTION CHAOS_POTION ANGLER_POTION");
        assertEnumHas("me.josh.cubits.cubitdata.CubitStat",
                "STAMINA FLY SWIM RUN POWER MYSTIC DARK_MAGIC LUCK");
        assertEnumHas("me.josh.cubits.cubitdata.CubitRibbon",
                "LEVEL FRIENDSHIP ANGLER RIBBON4 RIBBON5");
    }

    private static void assertEnumHas(String enumClass, String names) throws Exception {
        Set<String> actual = new TreeSet<>();

        for (Object constant : Class.forName(enumClass).getEnumConstants()) {
            actual.add(((Enum<?>) constant).name());
        }

        List<String> missing = new ArrayList<>();

        for (String name : names.split(" ")) {
            if (!actual.contains(name)) {
                missing.add(name);
            }
        }

        assertTrue(missing.isEmpty(), enumClass + " lost saved values " + missing + " (have " + Arrays.toString(actual.toArray()) + ")");
    }
}
