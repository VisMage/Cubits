package me.josh.cubits.savecompat;

import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.cubitdata.GlobalCubitStatistics;
import me.josh.cubits.gamemanager.SaveData;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.CubitPlayerInventory;
import me.josh.cubits.playerdata.PlayerProfile;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Proves that saves written by older Cubits builds load with every value intact, and that
 * saving them again loses nothing. Run with: mvn test
 *
 * To also check a real server save (read-only, the file is never modified):
 * mvn test -Dcubits.realSave="C:/path/to/plugins/Cubits/SavedData"
 */
class SaveCompatibilityTest {

    private static final String FIXTURE = "/savecompat/legacy-2026-05-24.SavedData";
    private static final String FIXTURE_DUMP = "/savecompat/legacy-2026-05-24.dump.txt";

    private static byte[] resource(String path) throws Exception {
        try (InputStream in = SaveCompatibilityTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing test resource " + path);
            return in.readAllBytes();
        }
    }

    @Test
    void oldSaveLoadsWithEveryValueIntact() throws Exception {
        Object loaded = SaveDump.read(resource(FIXTURE));
        // Normalise line endings: git (core.autocrlf) may check the dump out with CRLF.
        String expected = new String(resource(FIXTURE_DUMP), StandardCharsets.UTF_8).replace("\r\n", "\n");

        // The expected dump was produced by the OLD plugin build reading this same file.
        assertEquals(expected, SaveDump.dump(loaded));
    }

    @Test
    void savingAnOldSaveAgainChangesNothing() throws Exception {
        Object loaded = SaveDump.read(resource(FIXTURE));
        String before = SaveDump.dump(loaded);

        SaveDump.repairLikeThePlugin(loaded);
        Object reloaded = SaveDump.read(SaveDump.toBytes(loaded));

        assertEquals(before, SaveDump.dump(reloaded));

        // And a second save/load cycle is stable too.
        SaveDump.repairLikeThePlugin(reloaded);
        assertEquals(before, SaveDump.dump(SaveDump.read(SaveDump.toBytes(reloaded))));
    }

    @Test
    void newSavesNoLongerContainLegacyAnonymousListClasses() throws Exception {
        byte[] original = resource(FIXTURE);
        assertTrue(new String(original, StandardCharsets.ISO_8859_1).contains("PlayerProfile$1"),
                "fixture should contain the legacy classes, otherwise this test proves nothing");

        Object loaded = SaveDump.read(original);
        SaveDump.repairLikeThePlugin(loaded);
        byte[] resaved = SaveDump.toBytes(loaded);

        assertFalse(new String(resaved, StandardCharsets.ISO_8859_1).contains("PlayerProfile$"));
    }

    @Test
    void lastEquippedCubitIsStillTheSameObjectAsInTheCubitList() throws Exception {
        SaveData loaded = (SaveData) SaveDump.read(resource(FIXTURE));
        SaveDump.repairLikeThePlugin(loaded);
        SaveData reloaded = (SaveData) SaveDump.read(SaveDump.toBytes(loaded));

        PlayerProfile alice = reloaded.playerProfileManager.getProfileOf(LegacyFixtureGenerator.ALICE);
        assertNotNull(alice.getLastEquippedCubit());
        assertTrue(alice.getCubits().stream().anyMatch(c -> c == alice.getLastEquippedCubit()),
                "equipping by identity (PlayerProfile.equipActiveCubit) relies on this");
    }

    // ------------------------------------------------------ unknown data is kept

    @Test
    void unknownInventoryItemIsKeptAndWrittenBack() throws Exception {
        SaveData saveData = LegacyFixtureGenerator.build();
        PlayerProfile alice = saveData.playerProfileManager.getProfileOf(LegacyFixtureGenerator.ALICE);

        // Simulate an item that existed when the save was written but was later renamed/removed:
        // write it under an identifier the item database does not know.
        CubitItemStack stack = alice.getCubitItemByIdentifier("BRAMBLE_FRUIT");
        assertEquals(42, stack.getAmount());
        byte[] bytes = replaceUtf(SaveDump.toBytes(saveData), "BRAMBLE_FRUIT", "REMOVED_FRUIT");

        SaveData loaded = (SaveData) SaveDump.read(bytes);
        PlayerProfile loadedAlice = loaded.playerProfileManager.getProfileOf(LegacyFixtureGenerator.ALICE);
        CubitPlayerInventory inventory = (CubitPlayerInventory) SaveDump.field(loadedAlice, "cubitPlayerInventory");

        // Not visible to the rest of the plugin (no null items in menus)...
        assertNull(loadedAlice.getCubitItemByIdentifier("REMOVED_FRUIT"));
        assertTrue(inventory.getInventory().stream().allMatch(s -> s.getItemBase() != null));
        // ...but kept, with its amount.
        assertEquals(1, inventory.getUnresolvedItems().size());
        assertEquals("REMOVED_FRUIT", inventory.getUnresolvedItems().get(0).getUnresolvedIdentifier());
        assertEquals(42, inventory.getUnresolvedItems().get(0).getAmount());

        // Saving again keeps it. Rename the item "back" to show it returns to the inventory.
        SaveDump.repairLikeThePlugin(loaded);
        byte[] resaved = replaceUtf(SaveDump.toBytes(loaded), "REMOVED_FRUIT", "BRAMBLE_FRUIT");
        SaveData restored = (SaveData) SaveDump.read(resaved);
        PlayerProfile restoredAlice = restored.playerProfileManager.getProfileOf(LegacyFixtureGenerator.ALICE);

        assertEquals(42, restoredAlice.getCubitItemByIdentifier("BRAMBLE_FRUIT").getAmount());
    }

    @Test
    void unknownHeldItemIsKeptAndWrittenBack() throws Exception {
        SaveData saveData = LegacyFixtureGenerator.build();
        byte[] bytes = replaceUtf(SaveDump.toBytes(saveData), "WHITE_PARTY_HAT", "GONE_PARTY_HAT_");

        SaveData loaded = (SaveData) SaveDump.read(bytes);
        Cubit sheep = loaded.playerProfileManager.getProfileOf(LegacyFixtureGenerator.ALICE).getCubits().get(0);
        assertEquals(ItemBase.NONE, sheep.getHeldItem());
        assertEquals("GONE_PARTY_HAT_", sheep.getUnresolvedHeldItemIdentifier());

        SaveDump.repairLikeThePlugin(loaded);
        byte[] restoredBytes = replaceUtf(SaveDump.toBytes(loaded), "GONE_PARTY_HAT_", "WHITE_PARTY_HAT");
        SaveData restored = (SaveData) SaveDump.read(restoredBytes);
        Cubit restoredSheep = restored.playerProfileManager.getProfileOf(LegacyFixtureGenerator.ALICE).getCubits().get(0);

        assertEquals(ItemBase.WHITE_PARTY_HAT, restoredSheep.getHeldItem());
    }

    @Test
    void unknownCubitStatisticIsKeptAndWrittenBack() throws Exception {
        GlobalCubitStatistics global = new GlobalCubitStatistics();
        global.AddCubitStatistic(TestPlayers.player(UUID.randomUUID(), "Carol"), CubitBase.COOKIE);

        String realName = CubitBase.COOKIE.getName();
        String removedName = "X".repeat(realName.length()); // same length keeps the stream valid
        byte[] bytes = replaceUtf(SaveDump.toBytes(global), realName, removedName);

        GlobalCubitStatistics loaded = (GlobalCubitStatistics) SaveDump.read(bytes);
        assertTrue(loaded.getCubitsObtainedByCubitBase().isEmpty());
        assertEquals(Map.of(removedName, 1), loaded.getUnresolvedObtainedByName());

        byte[] restoredBytes = replaceUtf(SaveDump.toBytes(loaded), removedName, realName);
        GlobalCubitStatistics restored = (GlobalCubitStatistics) SaveDump.read(restoredBytes);

        assertEquals(Map.of(CubitBase.COOKIE, 1), restored.getCubitsObtainedByCubitBase());
        assertEquals(1, restored.getFirstPlayerByCubitBase().size());
    }

    @Test
    void renamedMinecraftEntityTypeDoesNotStopTheSaveLoading() throws Exception {
        SaveData saveData = LegacyFixtureGenerator.build();
        // Simulate a Minecraft update that renamed ZOMBIE.
        byte[] bytes = replaceUtf(SaveDump.toBytes(saveData), "ZOMBIE", "ZOMBlE");

        SaveData loaded = (SaveData) SaveDump.read(bytes);
        PlayerProfile alice = loaded.playerProfileManager.getProfileOf(LegacyFixtureGenerator.ALICE);

        assertNull(alice.getSlayerMob());
        assertEquals(2, alice.getCubits().size(), "everything else still loads");
    }

    // ----------------------------------------------------------- real save file

    @Test
    void realServerSaveLoadsAndResavesIdentically() throws Exception {
        String path = System.getProperty("cubits.realSave");
        assumeTrue(path != null && !path.isBlank(), "set -Dcubits.realSave to check a real save");

        Path realSave = Path.of(path);
        String hashBefore = sha256(realSave);

        Object loaded = SaveDump.load(realSave);
        String before = SaveDump.dump(loaded);

        SaveDump.repairLikeThePlugin(loaded);
        Object reloaded = SaveDump.read(SaveDump.toBytes(loaded));

        assertEquals(before, SaveDump.dump(reloaded));
        assertEquals(hashBefore, sha256(realSave), "the real save file must never be modified");
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Replace a string written with writeUTF in a serialized stream. Both strings must have the
     * same length so the stream layout stays valid.
     */
    static byte[] replaceUtf(byte[] data, String from, String to) {
        assertEquals(from.length(), to.length(), "replacement must keep the same length");

        byte[] needle = utf(from);
        byte[] replacement = utf(to);
        byte[] out = data.clone();
        List<Integer> hits = new ArrayList<>();

        outer:
        for (int i = 0; i <= out.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (out[i + j] != needle[j]) {
                    continue outer;
                }
            }

            hits.add(i);
        }

        assertFalse(hits.isEmpty(), "'" + from + "' not found in save bytes");

        for (int hit : hits) {
            System.arraycopy(replacement, 0, out, hit, replacement.length);
        }

        return out;
    }

    private static byte[] utf(String s) {
        byte[] body = s.getBytes(StandardCharsets.UTF_8);
        byte[] withLength = new byte[body.length + 2];
        withLength[0] = (byte) (body.length >> 8);
        withLength[1] = (byte) body.length;
        System.arraycopy(body, 0, withLength, 2, body.length);
        return withLength;
    }

    private static String sha256(Path file) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
