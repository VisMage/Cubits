package me.josh.cubits.gamemanager;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.CubitDatabase;
import me.josh.cubits.cubitdata.GlobalCubitStatistics;
import me.josh.cubits.cubitentity.Animator;
import me.josh.cubits.cubitentity.CancelCubitGrieve;
import me.josh.cubits.cubitentity.CubitIdleEmoteTask;
import me.josh.cubits.cubitentity.WolfTeleportRadius;
import me.josh.cubits.items.PotionDurationTask;
import me.josh.cubits.listeners.*;
import me.josh.cubits.listeners.bag.BagCategoryListener;
import me.josh.cubits.listeners.bag.BagCookingListener;
import me.josh.cubits.listeners.bag.BagCosmeticListener;
import me.josh.cubits.listeners.bag.BagDummyListener;
import me.josh.cubits.listeners.bag.BagPotionListener;
import me.josh.cubits.listeners.bag.BagTreatListener;
import me.josh.cubits.listeners.bag.BagTrinketListener;
import me.josh.cubits.listeners.index.IndexMenuCosmeticListener;
import me.josh.cubits.listeners.index.IndexMenuCubitListener;
import me.josh.cubits.listeners.index.IndexMenuDummyListener;
import me.josh.cubits.listeners.index.IndexMenuListener;
import me.josh.cubits.listeners.index.IndexMenuTreatsListener;
import me.josh.cubits.menus.shopkeepers.HourlyShopStockRefreshTask;
import me.josh.cubits.menus.shopkeepers.SetDailyShopStock;
import me.josh.cubits.npcs.NpcDialogueRegistry;
import me.josh.cubits.playerdata.PlayerProfileManager;
import me.josh.cubits.shinycharm.ShinyCharmAnimator;
import me.josh.cubits.shinycharm.ShinyCharmListener;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InvalidObjectException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GameManager {
    private final Main plugin;

    private PlayerProfileManager playerProfileManager;
    private GlobalCubitStatistics globalCubitStatistic;
    private InitializePlayersListener cubitListener;
    private ShinyCharmAnimator shinyCharmAnimator;

    private boolean shouldSaveGameData;

    /** 5 minutes at 20 ticks per second. */
    private static final long AUTOSAVE_INTERVAL_TICKS = 20L * 60L * 5L;

    public GameManager(Main plugin) {
        this.plugin = plugin;
        this.shouldSaveGameData = true;
    }

    public boolean init() {
        CubitDatabase.init();

        boolean dataReady;

        if (hasSaveFile()) {
            dataReady = loadSaveFile();
        } else {
            dataReady = newSaveFile();
        }

        if (!dataReady || playerProfileManager == null || globalCubitStatistic == null) {
            shouldSaveGameData = false;
            return false;
        }

        NpcDialogueRegistry.registerDefaults(plugin);

        new SetDailyShopStock();

        shinyCharmAnimator = new ShinyCharmAnimator(plugin);
        shinyCharmAnimator.shinyOnEnable();

        registerListeners();
        runScheduledTasks();

        return true;
    }

    public void registerListeners() {
        registerListener(cubitListener);

        registerListener(new MenuListener(plugin));
        registerListener(new PlayerStatMenuListener(plugin));
        registerListener(new PetMenuListener(plugin));
        registerListener(new FindCubitListener(plugin));
        registerListener(new FindTreatListener(plugin));
        registerListener(new SkillPointGainListener(plugin));
        registerListener(new StarterListener(plugin));
        registerListener(new EnchantMenuListener(plugin));
        registerListener(new SquadMenuListener(plugin));

        registerListener(new CancelCubitGrieve(plugin));
        registerListener(new TeleportOnWorldSwitch(plugin));
        registerListener(new CubitWolfSafetyListener(plugin));
        registerListener(new CubitBuildListener(plugin));
        registerListener(new JoinLeaveListener(plugin));
        registerListener(new ChunkUnloadListener(plugin));
        registerListener(new RightClickCubitListener(plugin));
        registerListener(new NpcDialogueListener(plugin));
        registerListener(new MannequinProtectionListener());

        registerListener(new ShopkeeperListener(plugin));
        registerListener(new SellItemStoreListener(plugin));
        registerListener(new LootboxMenuListener(plugin));

        registerListener(new BagCategoryListener(plugin));
        registerListener(new BagTreatListener(plugin));
        registerListener(new BagDummyListener(plugin));
        registerListener(new BagTrinketListener(plugin));
        registerListener(new BagCosmeticListener(plugin));
        registerListener(new BagCookingListener(plugin));
        registerListener(new BagPotionListener(plugin));

        registerListener(new SummaryListener(plugin));

        registerListener(new IndexMenuListener(plugin));
        registerListener(new IndexMenuTreatsListener(plugin));
        registerListener(new IndexMenuCosmeticListener(plugin));
        registerListener(new IndexMenuDummyListener(plugin));
        registerListener(new IndexMenuCubitListener(plugin));

        registerListener(new RebirthMenuListener(plugin));
        registerListener(new TreasureChestListener(plugin));
        registerListener(new FindTokenListener(plugin));
        registerListener(new FindTreasureChestListener(plugin));
        registerListener(new SigilAltarListener(plugin));

        registerListener(new FishingListener(plugin));
        registerListener(new FishingBaitMenuListener(plugin));
        registerListener(new FishingBaitListener(plugin));
        registerListener(new QuestListener(plugin));
        registerListener(new QuestMenuListener(plugin));
        registerListener(new SlayerMenuListener(plugin));
        registerListener(new SlayerUpgradeMenuListener(plugin));
        registerListener(new FishermanMenuListener(plugin));
        registerListener(new FishingUpgradeMenuListener(plugin));
        registerListener(new LeaderboardMenuListener(plugin));

        registerListener(new PotionListener(plugin));
        registerListener(new RibbonMenuListener(plugin));
        registerListener(new AchievementMenuListener(plugin));
        registerListener(new AchievementListener(plugin));
        registerListener(new ShinyCharmListener(plugin));
        registerListener(new TreasureTrackerMenuListener(plugin));
    }

    public void registerListener(Listener listener) {
        if (listener == null) {
            plugin.getLogger().warning("Skipped registering a null listener.");
            return;
        }

        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }

    private boolean newSaveFile() {
        plugin.getLogger().info("Creating new Save Data");

        try {
            playerProfileManager = new PlayerProfileManager(plugin);
            globalCubitStatistic = new GlobalCubitStatistics();

            cubitListener = new InitializePlayersListener(plugin);
            shouldSaveGameData = true;

            if (!saveGameData()) {
                plugin.getLogger().severe("New save data was created in memory, but could not be written to disk.");
                shouldSaveGameData = false;
                return false;
            }

            createTimestampedBackup("new-save");

            return true;
        } catch (Exception e) {
            plugin.getLogger().severe("Creating new save data failed.");
            shouldSaveGameData = false;
            e.printStackTrace();
            return false;
        }
    }

    private boolean loadSaveFile() {
        plugin.getLogger().info("Loading Save Data");

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(getSaveFile()))) {
            SaveData saveData = (SaveData) in.readObject();

            if (saveData == null) {
                throw new InvalidObjectException("SaveData was null.");
            }

            if (saveData.playerProfileManager == null) {
                throw new InvalidObjectException("SaveData was missing PlayerProfileManager.");
            }

            if (saveData.globalCubitStatistic == null) {
                throw new InvalidObjectException("SaveData was missing GlobalCubitStatistics.");
            }

            playerProfileManager = saveData.playerProfileManager;
            globalCubitStatistic = saveData.globalCubitStatistic;

            playerProfileManager.repairProfiles();
            globalCubitStatistic.repair();

            /*
             * Keep a copy of the exact file we just loaded, before this run of the
             * plugin ever overwrites it. If anything goes wrong later, the previous
             * good save is always in plugins/Cubits/backups.
             */
            createTimestampedBackup("startup");

            cubitListener = new InitializePlayersListener(plugin);
            shouldSaveGameData = true;

            return true;
        } catch (Exception e) {
            plugin.getLogger().severe("Loading game data failed. Save disabled to avoid overwriting the existing file.");
            shouldSaveGameData = false;
            e.printStackTrace();

            return false;
        }
    }

    public void runScheduledTasks() {
        new WolfTeleportRadius(plugin).runTaskTimer(plugin, 0L, 20L);

        Bukkit.getScheduler().scheduleSyncRepeatingTask(
                plugin,
                () -> new Animator(plugin).runGlobalAnimation(),
                0L,
                2L
        );

        new PotionDurationTask(plugin).runTaskTimer(plugin, 20L, 20L);
        new CubitIdleEmoteTask(plugin).runTaskTimer(plugin, 100L, 100L);

        HourlyShopStockRefreshTask.schedule(plugin);

        /*
         * Autosave. Previously the save was only written on a clean shutdown, so a
         * crash lost everything since the last restart. Uses the same safe
         * write-to-temp-then-rename path as the shutdown save.
         */
        Bukkit.getScheduler().runTaskTimer(
                plugin,
                this::saveGameData,
                AUTOSAVE_INTERVAL_TICKS,
                AUTOSAVE_INTERVAL_TICKS
        );
    }

    private boolean hasSaveFile() {
        return Files.exists(getSaveFile().toPath());
    }

    private File getSaveFile() {
        return new File(plugin.getDataFolder(), "SavedData");
    }

    public boolean saveGameData() {
        if (!shouldSaveGameData) {
            return false;
        }

        if (playerProfileManager == null || globalCubitStatistic == null) {
            plugin.getLogger().warning("Skipped saving Cubits data because managers were not loaded.");
            return false;
        }

        File saveFile = getSaveFile();
        File saveFolder = saveFile.getParentFile();
        File tempFile = new File(saveFolder, saveFile.getName() + ".tmp");

        if (!saveFolder.exists() && !saveFolder.mkdirs()) {
            plugin.getLogger().severe("Could not create save folder: " + saveFolder.getAbsolutePath());
            return false;
        }

        playerProfileManager.repairProfiles();
        globalCubitStatistic.repair();

        SaveData saveData = new SaveData();
        saveData.playerProfileManager = playerProfileManager;
        saveData.globalCubitStatistic = globalCubitStatistic;

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(tempFile))) {
            out.writeObject(saveData);
        } catch (Exception e) {
            plugin.getLogger().severe("Saving Cubits data failed. Existing save was not replaced.");
            e.printStackTrace();

            deleteTempFileQuietly(tempFile);
            return false;
        }

        try {
            Files.move(
                    tempFile.toPath(),
                    saveFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );

            return true;
        } catch (AtomicMoveNotSupportedException ignored) {
            try {
                Files.move(
                        tempFile.toPath(),
                        saveFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING
                );

                return true;
            } catch (IOException e) {
                plugin.getLogger().severe("Could not replace Cubits save file.");
                e.printStackTrace();

                deleteTempFileQuietly(tempFile);
                return false;
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Could not replace Cubits save file.");
            e.printStackTrace();

            deleteTempFileQuietly(tempFile);
            return false;
        }
    }

    private void createTimestampedBackup(String reason) {
        File saveFile = getSaveFile();

        if (!saveFile.exists()) {
            plugin.getLogger().warning("Could not create backup because the save file does not exist yet.");
            return;
        }

        File backupFolder = new File(plugin.getDataFolder(), "backups");

        if (!backupFolder.exists() && !backupFolder.mkdirs()) {
            plugin.getLogger().severe("Could not create backup folder: " + backupFolder.getAbsolutePath());
            return;
        }

        String safeReason = reason == null || reason.isBlank()
                ? "backup"
                : reason.replaceAll("[^a-zA-Z0-9_-]", "_");

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS")
        );

        File backupFile = new File(
                backupFolder,
                "SavedData-" + timestamp + "-" + safeReason + ".bak"
        );

        try {
            Files.copy(
                    saveFile.toPath(),
                    backupFile.toPath(),
                    StandardCopyOption.COPY_ATTRIBUTES
            );

            plugin.getLogger().info("Created Cubits save backup: " + backupFile.getName());
        } catch (IOException e) {
            plugin.getLogger().severe("Could not create Cubits save backup.");
            e.printStackTrace();
        }
    }

    private void deleteTempFileQuietly(File tempFile) {
        if (tempFile == null) {
            return;
        }

        try {
            Files.deleteIfExists(tempFile.toPath());
        } catch (IOException ignored) {
            // Nothing else to do here. The next save can overwrite this temp file.
        }
    }

    public PlayerProfileManager getPlayerProfileManager() {
        return playerProfileManager;
    }

    public GlobalCubitStatistics getGlobalCubitStatistic() {
        return globalCubitStatistic;
    }
}