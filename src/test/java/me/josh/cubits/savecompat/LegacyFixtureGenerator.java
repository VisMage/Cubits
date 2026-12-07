package me.josh.cubits.savecompat;

import me.josh.cubits.cubitdata.Cubit;
import me.josh.cubits.cubitdata.CubitBase;
import me.josh.cubits.cubitdata.CubitStat;
import me.josh.cubits.cubitdata.GlobalCubitStatistics;
import me.josh.cubits.gamemanager.SaveData;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.playerdata.MiniGameToken;
import me.josh.cubits.playerdata.PlayerProfile;
import me.josh.cubits.playerdata.PlayerProfileManager;
import me.josh.cubits.playerdata.PlayerStat;
import me.josh.cubits.playerdata.PlayerVariables;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Builds a sample save with fake players. Only uses methods that exist in older Cubits
 * builds, so it can be run against an OLD Cubits.jar to produce a genuine old-format save:
 *
 * <pre>java -cp OLD-Cubits.jar:test-classes:deps LegacyFixtureGenerator out.SavedData out.dump.txt</pre>
 *
 * The committed fixture in src/test/resources/savecompat was produced this way from the
 * Cubits.jar running on the test server (2026-05-24 build).
 */
public final class LegacyFixtureGenerator {

    public static final UUID ALICE = UUID.fromString("00000000-0000-4000-8000-00000000a11c");
    public static final UUID BOB = UUID.fromString("00000000-0000-4000-8000-000000000b0b");

    private LegacyFixtureGenerator() {
    }

    public static SaveData build() throws Exception {
        SaveDump.initDatabase();

        Player alice = TestPlayers.player(ALICE, "Alice");
        Player bob = TestPlayers.player(BOB, "Bob");

        PlayerProfileManager manager = new PlayerProfileManager(null);
        manager.addPlayerProfile(ALICE, alice);
        manager.addPlayerProfile(BOB, bob);

        GlobalCubitStatistics global = new GlobalCubitStatistics();

        PlayerProfile a = manager.getProfileOf(ALICE);
        Cubit sheep = new Cubit(CubitBase.SHEEP, alice);
        sheep.setName("Woolly");
        sheep.addStat(CubitStat.POWER, 1234);
        sheep.addGrade(CubitStat.LUCK, 3);
        sheep.setShiny(1);
        sheep.setSerialNumber(7);
        sheep.setHeldItem(ItemBase.WHITE_PARTY_HAT);
        a.getCubits().add(sheep);
        a.setLastEquippedCubit(sheep);
        global.AddCubitStatistic(alice, CubitBase.SHEEP);

        Cubit axie = new Cubit(CubitBase.AXIE, alice);
        axie.setRebirth(2);
        axie.setTrait("Speedy");
        a.getCubits().add(axie);
        global.AddCubitStatistic(alice, CubitBase.AXIE);

        a.addCubitItem(ItemBase.BRAMBLE_FRUIT, 42);
        a.addMiniGameTokens(MiniGameToken.GEMS, 250);
        a.addStats(PlayerStat.FISHING, 900);
        a.setPlayerVariable(PlayerVariables.SLAYER_STREAK, 5);
        a.setSlayerMob(EntityType.ZOMBIE);
        a.setQuestFish(ItemBase.FISH_CARP);
        a.addNpcDialogueFlag("met_guide");
        a.getShinyCharms().add("charm_1");
        a.setEquippedEnchantIdentifier(0, "SOME_ENCHANT");

        PlayerProfile b = manager.getProfileOf(BOB);
        Cubit crab = new Cubit(CubitBase.CRABBY, bob);
        b.getCubits().add(crab);
        global.AddCubitStatistic(bob, CubitBase.CRABBY);

        SaveData saveData = new SaveData();
        saveData.playerProfileManager = manager;
        saveData.globalCubitStatistic = global;
        return saveData;
    }

    public static void main(String[] args) throws Exception {
        SaveData saveData = build();
        SaveDump.write(saveData, Path.of(args[0]));
        Files.writeString(Path.of(args[1]), SaveDump.dump(SaveDump.load(Path.of(args[0]))));
    }
}
