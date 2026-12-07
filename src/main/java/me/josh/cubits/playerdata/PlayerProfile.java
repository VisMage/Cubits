package me.josh.cubits.playerdata;

import me.josh.cubits.Main;
import me.josh.cubits.cubitdata.*;
import me.josh.cubits.cubitentity.CubitEntity;
import me.josh.cubits.cubitentity.CubitReactionManager;
import me.josh.cubits.items.CubitItemStack;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.items.ItemType;
import me.josh.cubits.potions.PotionEffectManager;
import me.josh.cubits.utils.LevelingUtil;
import me.josh.cubits.utils.SoundUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.*;

import java.io.*;
import java.util.*;

public class PlayerProfile implements Serializable {
    private static final long serialVersionUID = 1;

    private int exp;
    private UUID uuid;
    private String username;
    private List<Cubit> cubits;
    private Cubit lastEquippedCubit;
    private transient CubitEntity activeCubitEntity;
    private HashMap<MiniGameToken, Integer> miniGameTokens;
    private HashMap<PlayerVariables, Integer> playerVariables;
    private HashMap<PlayerStat, Integer> stats;
    private HashMap<PlayerUpgrades, Boolean> upgrades;
    private HashSet<String> npcDialogueFlags;
    private List<String> shinyCharms;
    private List<String> equippedEnchantIdentifiers;
    private CubitPlayerInventory cubitPlayerInventory;
    private transient EntityType slayerMob;
    private transient EntityType slayerBlock;
    private transient EntityType questMob1;
    private transient EntityType questMob2;
    private transient EntityType questMob3;
    private transient ItemBase questFish;
    private transient ItemBase questFishBlocked;
    private boolean tradeReady;
    private boolean ach1;
    private boolean ach2;
    private boolean ach3;
    private boolean ach4;
    private boolean ach5;
    private CubitStat ach1Stat;
    private transient ItemBase ach2ItemBase;
    private transient EntityType ach3Mob;
    private transient Material ach4Block;
    private transient Material ach4BlockAlt;
    private transient ItemBase ach5Fish;
    private String achievementRewards;
    private boolean achievementLast;
    private boolean activateFishingFrenzy;
    private boolean activateDoubleHaul;
    private int treasureTrackerStep;
    private int profileVersion;
    private String equippedFishingBaitIdentifier;
    public static final int MAX_SQUAD_SLOTS = 3;
    private List<UUID> squadCubitUuids;
    private boolean squadAutoSetupDone;


    public PlayerProfile(){}

    public PlayerProfile(Player player){
        profileVersion = 1;

        this.uuid = player.getUniqueId();
        username = player.getName();
        /*
         * SAVE COMPATIBILITY - DO NOT CHANGE THESE THREE "new ArrayList<..>() {}" LINES.
         * Each "{}" makes an anonymous class (PlayerProfile$1, $2, $3), and existing
         * SavedData files contain objects of exactly those classes. Removing them,
         * reordering them, or adding another anonymous class ("new X() { ... }") above
         * them in this file renames/changes those classes and old saves stop loading.
         * ensureDefaults() converts them to plain ArrayLists, so new saves no longer
         * depend on them; the classes only need to exist to read older saves.
         * Guarded by LegacySaveClassesTest.
         */
        cubits = new ArrayList<Cubit>() {};
        lastEquippedCubit = null;
        activeCubitEntity = new CubitEntity();
        stats = new HashMap<>();
        for(PlayerStat stat : PlayerStat.values()) {
            stats.put(stat, 0);
        }
        miniGameTokens = new HashMap<>();
        for(MiniGameToken token : MiniGameToken.values()) {
            miniGameTokens.put(token, 0);
        }

        upgrades = new HashMap<>();
        for(PlayerUpgrades setupgrade : PlayerUpgrades.values()) {
            upgrades.put(setupgrade, false);
        }

        //npcDialogueFlags = new HashMap<>();

        shinyCharms = new ArrayList<String>() {};
        equippedEnchantIdentifiers = new ArrayList<String>() {};

        playerVariables = new HashMap<>();
        for(PlayerVariables token : PlayerVariables.values()) {
            playerVariables.put(token, 0);
            playerVariables.put(PlayerVariables.ACHIEVEMENT_TIER, 1);
            playerVariables.put(PlayerVariables.ACHIEVEMENT_TARGET_AMOUNT_1, 1000);
            playerVariables.put(PlayerVariables.ACHIEVEMENT_TARGET_AMOUNT_2, 30);
            playerVariables.put(PlayerVariables.ACHIEVEMENT_TARGET_AMOUNT_3, 50);
            playerVariables.put(PlayerVariables.ACHIEVEMENT_TARGET_AMOUNT_4, 100);
            playerVariables.put(PlayerVariables.ACHIEVEMENT_TARGET_AMOUNT_5, 10);
        }

        cubitPlayerInventory = new CubitPlayerInventory();

        // Give Starting Recipes and Gold
        miniGameTokens.put(MiniGameToken.COINS, 100);
        cubitPlayerInventory.addItem(ItemBase.HONEYBUN, 1);
        cubitPlayerInventory.addItem(ItemBase.SAPPLEBERRY_PIE, 1);
        cubitPlayerInventory.addItem(ItemBase.BREAD, 1);
        cubitPlayerInventory.addItem(ItemBase.COBBLEROLL, 1);


        cubitPlayerInventory.addItem(ItemBase.LEMONADE, 1);
        cubitPlayerInventory.addItem(ItemBase.STRAWBERRY_CAKE, 1);
        cubitPlayerInventory.addItem(ItemBase.FRUIT_SALAD, 1);
        cubitPlayerInventory.addItem(ItemBase.CROISSANT, 1);
        cubitPlayerInventory.addItem(ItemBase.SPICY_CURRY, 1);
        cubitPlayerInventory.addItem(ItemBase.BURGER, 1);
        cubitPlayerInventory.addItem(ItemBase.BURRITO, 1);
        cubitPlayerInventory.addItem(ItemBase.FRUIT_SANDWICH, 1);
        cubitPlayerInventory.addItem(ItemBase.RAMEN, 1);
        cubitPlayerInventory.addItem(ItemBase.DRAGON_FRUIT_PIE, 1);
        cubitPlayerInventory.addItem(ItemBase.TUNA_SUSHI, 1);
        cubitPlayerInventory.addItem(ItemBase.SUSHI_ROLL, 1);


        cubitPlayerInventory.addItem(ItemBase.LUCKY_POTION, 1);
        cubitPlayerInventory.addItem(ItemBase.SHINY_POTION, 1);
        cubitPlayerInventory.addItem(ItemBase.BOUNTIFUL_POTION, 1);
        cubitPlayerInventory.addItem(ItemBase.PROSPECTOR_POTION, 1);
        cubitPlayerInventory.addItem(ItemBase.ANGLER_POTION, 1);


        tradeReady = false;

        //slayerMob = EntityType.ZOMBIE;
        slayerMob = null;
        slayerBlock = null;
        questMob1 = null;
        questMob2 = null;
        questMob3 = null;
        questFish = null;
        questFishBlocked = null;
        ach1 = false;
        ach2 = false;
        ach3 = false;
        ach4 = false;
        ach5 = false;
        ach1Stat = CubitStat.STAMINA;
        ach2ItemBase = ItemBase.WHEAT;
        ach3Mob = EntityType.SPIDER;
        ach4Block = Material.COAL_ORE;
        ach4BlockAlt = Material.DEEPSLATE_COAL_ORE;
        ach5Fish = ItemBase.FISH_CARP;
        achievementRewards = "100 Coins, 20 Sappleberries, 10 Fishy Crackers";
        achievementLast = false;
        activateFishingFrenzy = false;
        activateDoubleHaul = false;
        treasureTrackerStep = 0;
        equippedFishingBaitIdentifier = null;


        ensurePlayerVariables();
        ensureDefaults();
    }

    private void ensureLevelData() {
        if (stats == null) {
            stats = new HashMap<>();
        }

        for (PlayerStat stat : PlayerStat.values()) {
            stats.putIfAbsent(stat, 0);
        }
    }

    public void addCubit(Cubit cubit) {
        ensureDefaults();

        if (cubit == null) {
            return;
        }

        cubits.add(cubit);
        ensureSquadData();
    }

    public void addCubit(CubitBase cubitBase) {
        ensureDefaults();

        if (cubitBase == null) {
            return;
        }

        Player player = Bukkit.getPlayer(uuid);

        if (player == null) {
            Main.getInstance().getLogger().warning("Tried to generate a Cubit for offline profile: " + uuid);
            return;
        }

        if (Main.getInstance() == null || Main.getInstance().getGlobalCubitStatistics() == null) {
            Main.getInstance().getLogger().warning("Tried to generate a Cubit before GlobalCubitStatistics was ready.");
            return;
        }

        addPlayerVariables(PlayerVariables.OBTAINED_CUBITS, 1);
        Main.getInstance().getGlobalCubitStatistics().AddCubitStatistic(player, cubitBase);

        Cubit cubit = new Cubit(cubitBase, player);

        cubit.setOriginalOwnerUUID(uuid);
        cubit.setOriginalOwnerName(player.getName());

        int serialNumber = Main.getInstance().getGlobalCubitStatistics().getCubitsObtainedByCubitBase().getOrDefault(cubitBase, 1);

        cubit.setSerialNumber(serialNumber);

        if (getPlayerVariable(PlayerVariables.IF_STARTER) == 1) {
            cubit.setStarter(0);
            Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "" + ChatColor.ITALIC + ChatColor.GREEN + player.getName() + ChatColor.LIGHT_PURPLE + " found a " + cubitBase.getName() + "!");
            SoundUtil.PlaySoundAll(Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
            cubit.setTrait(Traits.getRandomEntry(player));
        } else {
            cubit.setStarter(1);
            cubit.setTrait("Fledgling");
        }

        int shinyCharmBonus = getPlayerVariables()
                .getOrDefault(PlayerVariables.SHINY_CHARMS, 0) * 10;

        if (PotionEffectManager.rollShiny(player, this, shinyCharmBonus)) {
            cubit.setShiny(1);
            SoundUtil.PlaySoundAll(Sound.ENTITY_GENERIC_EXPLODE, 1, 1);
        }

        addCubit(cubit);
        CubitReactionManager.playCubitFound(Main.getInstance(), player, this);
    }

    public void removeCubit(Cubit cubit) {
        cubits.remove(cubit);
    }

    public Cubit getCubitByUUID(UUID uuid){
        for(int i = 0; i < cubits.size(); i++) {
            if(uuid.equals(cubits.get(i).getUuid()))
                return cubits.get(i);
        }
        return null;
    }

    public void equipActiveCubit(Main plugin, Player player, Cubit selectedCubit) {
        for(Cubit cubitElement : cubits){
            if(selectedCubit == cubitElement){
                activeCubitEntity.EquipCubit(plugin, player, selectedCubit);
                PlayerProfile playerProfile = plugin.getPlayerProfileManager().getProfileOf(player.getUniqueId());
                playerProfile.setLastEquippedCubit(selectedCubit);
            }
        }
    }

    public void addCubitItem(ItemBase itemBase, int amount) {
        ensureDefaults();
        cubitPlayerInventory.addItem(itemBase, amount);
    }

    public void removeCubitItem(ItemBase itemBase, int amount) {
        ensureDefaults();
        cubitPlayerInventory.removeItem(itemBase, amount);
    }

    public List<CubitItemStack> getCubitItemByType(ItemType itemType) {
        ensureDefaults();
        return cubitPlayerInventory.getByType(itemType);
    }

    public CubitItemStack getCubitItemByIdentifier(String identifier) {
        ensureDefaults();
        return cubitPlayerInventory.getByIdentifier(identifier);
    }

    public boolean containsCubitItem(ItemBase itemBase) {
        ensureDefaults();
        return cubitPlayerInventory.containsItem(itemBase);
    }

    public int getPlayerLevel(PlayerStat stat) {
        ensureLevelData();

        if (stat == null) {
            return 1;
        }

        int currentExp = stats.getOrDefault(stat, 0);
        return LevelingUtil.getLevelFromExp(currentExp);
    }

    public int getPlayerStatExp(PlayerStat stat) {
        ensureLevelData();

        if (stat == null) {
            return 0;
        }

        return Math.max(0, stats.getOrDefault(stat, 0));
    }

    public int getPlayerStatExpIntoCurrentLevel(PlayerStat stat) {
        return LevelingUtil.getExpIntoCurrentLevel(getPlayerStatExp(stat));
    }

    public int getPlayerStatExpRemainingUntilNextLevel(PlayerStat stat) {
        return LevelingUtil.getExpRemainingUntilNextLevel(getPlayerStatExp(stat));
    }

    //Hashmap Getters and Setters
    public void addMiniGameTokens(MiniGameToken tokenType, int amt) {
        amt = amt < 0 ? 0 : amt;
        miniGameTokens.replace(tokenType, amt + miniGameTokens.get(tokenType));
    }

    public void removeMiniGameTokens(MiniGameToken tokenType, int amt) {
        amt = amt < 0 ? 0 : amt;
        int tokenValue = miniGameTokens.get(tokenType) - amt >= 0 ? miniGameTokens.get(tokenType) - amt : 0;
        //miniGameTokens.replace(tokenType, amt + miniGameTokens.get(tokenType));
        miniGameTokens.replace(tokenType, tokenValue);
    }

    public int getPlayerVariable(PlayerVariables variable) {
        ensureDefaults();
        return playerVariables.getOrDefault(variable, 0);
    }

    public void setPlayerVariable(PlayerVariables variable, int amount) {
        ensureDefaults();
        playerVariables.put(variable, Math.max(0, amount));
    }

    public void addPlayerVariables(PlayerVariables variable, int amount) {
        if (amount <= 0) {
            return;
        }

        ensureDefaults();
        playerVariables.put(variable, getPlayerVariable(variable) + amount);
    }

    public HashMap<PlayerVariables, Integer> getPlayerVariables() {
        return playerVariables;
    }

    public void removePlayerVariables(PlayerVariables variable, int amount) {
        if (amount <= 0) {
            return;
        }

        int newValue = Math.max(0, getPlayerVariable(variable) - amount);
        playerVariables.put(variable, newValue);
    }

    public void ensurePlayerVariables() {
        if (playerVariables == null) {
            playerVariables = new HashMap<>();
        }

        for (PlayerVariables variable : PlayerVariables.values()) {
            playerVariables.putIfAbsent(variable, 0);
        }
    }


    public static final int MAX_ENCHANT_SLOTS = 5;

    public void ensureEnchantData() {
        if (equippedEnchantIdentifiers == null) {
            equippedEnchantIdentifiers = new ArrayList<>();
        }

        while (equippedEnchantIdentifiers.size() < MAX_ENCHANT_SLOTS) {
            equippedEnchantIdentifiers.add(null);
        }

        while (equippedEnchantIdentifiers.size() > MAX_ENCHANT_SLOTS) {
            equippedEnchantIdentifiers.remove(equippedEnchantIdentifiers.size() - 1);
        }

        for (int i = 0; i < equippedEnchantIdentifiers.size(); i++) {
            String identifier = equippedEnchantIdentifiers.get(i);

            if (identifier != null && identifier.isBlank()) {
                equippedEnchantIdentifiers.set(i, null);
            }
        }
    }

    public int getUnlockedEnchantSlots() {
        int storedSlots = getPlayerVariable(PlayerVariables.ENCHANT_SLOTS);

        /*
         * Existing saves will have ENCHANT_SLOTS = 0, but players should start
         * with one usable slot.
         */
        return Math.max(1, Math.min(MAX_ENCHANT_SLOTS, storedSlots));
    }

    public List<String> getEquippedEnchantIdentifiers() {
        ensureEnchantData();
        return equippedEnchantIdentifiers;
    }

    public String getEquippedEnchantIdentifier(int slot) {
        ensureEnchantData();

        if (slot < 0 || slot >= MAX_ENCHANT_SLOTS) {
            return null;
        }

        return equippedEnchantIdentifiers.get(slot);
    }

    public void setEquippedEnchantIdentifier(int slot, String identifier) {
        ensureEnchantData();

        if (slot < 0 || slot >= MAX_ENCHANT_SLOTS) {
            return;
        }

        if (identifier == null || identifier.isBlank()) {
            equippedEnchantIdentifiers.set(slot, null);
            return;
        }

        equippedEnchantIdentifiers.set(slot, identifier);
    }

    public void clearEquippedEnchantIdentifier(int slot) {
        setEquippedEnchantIdentifier(slot, null);
    }



    // Serialization Methods

    private static void writeEntityType(ObjectOutputStream oos, EntityType type) throws IOException {
        oos.writeUTF(type == null ? "" : type.name());
    }

    private static void writeItemBase(ObjectOutputStream oos, ItemBase item) throws IOException {
        oos.writeUTF(item == null ? "" : item.getIdentifier());
    }

    private static void writeMaterial(ObjectOutputStream oos, Material material) throws IOException {
        oos.writeUTF(material == null ? "" : material.name());
    }

    private void writeObject(ObjectOutputStream oos) throws IOException {
        oos.defaultWriteObject();

        writeEntityType(oos, slayerMob);
        writeEntityType(oos, slayerBlock);
        writeEntityType(oos, questMob1);
        writeEntityType(oos, questMob2);
        writeEntityType(oos, questMob3);

        writeItemBase(oos, questFish);
        writeItemBase(oos, questFishBlocked);

        writeEntityType(oos, ach3Mob);
        writeItemBase(oos, ach2ItemBase);
        writeItemBase(oos, ach5Fish);
        writeMaterial(oos, ach4Block);
        writeMaterial(oos, ach4BlockAlt);
    }

    private static EntityType readEntityType(ObjectInputStream ois) throws IOException {
        String name = ois.readUTF();

        if (name == null || name.isBlank()) {
            return null;
        }

        /*
         * SAVE SAFETY: Minecraft updates sometimes rename entity types. valueOf() would
         * throw and stop the ENTIRE save from loading, so treat an unknown name as
         * "no value" (these are quest/achievement targets that get re-rolled).
         */
        try {
            return EntityType.valueOf(name);
        } catch (IllegalArgumentException e) {
            java.util.logging.Logger.getLogger("Cubits").warning(
                    "Saved entity type '" + name + "' no longer exists in this Minecraft version. Ignoring it."
            );
            return null;
        }
    }

    private static ItemBase readItemBase(ObjectInputStream ois) throws IOException {
        String identifier = ois.readUTF();

        if (identifier == null || identifier.isBlank()) {
            return null;
        }

        return CubitDatabase.getAllItem(identifier);
    }

    private static Material readMaterial(ObjectInputStream ois) throws IOException {
        String name = ois.readUTF();
        return name == null || name.isBlank() ? null : Material.getMaterial(name);
    }

    private void readObject(ObjectInputStream ois)
            throws IOException, ClassNotFoundException {
        ois.defaultReadObject();

        slayerMob = readEntityType(ois);
        slayerBlock = readEntityType(ois);
        questMob1 = readEntityType(ois);
        questMob2 = readEntityType(ois);
        questMob3 = readEntityType(ois);

        questFish = readItemBase(ois);
        questFishBlocked = readItemBase(ois);

        ach3Mob = readEntityType(ois);
        ach2ItemBase = readItemBase(ois);
        ach5Fish = readItemBase(ois);
        ach4Block = readMaterial(ois);
        ach4BlockAlt = readMaterial(ois);

        activeCubitEntity = new CubitEntity();
        ensurePlayerVariables();
        ensureLevelData();
        ensureDefaults();
    }



    public void ensureDefaults() {
        if (cubits == null) {
            cubits = new ArrayList<>();
        }

        /*
         * Convert the legacy anonymous list classes (and any other list type) into
         * plain ArrayLists so that new saves only contain standard JDK classes.
         * Same elements, same order, same Cubit objects.
         */
        cubits = asPlainArrayList(cubits);
        shinyCharms = asPlainArrayList(shinyCharms);
        equippedEnchantIdentifiers = asPlainArrayList(equippedEnchantIdentifiers);
        squadCubitUuids = asPlainArrayList(squadCubitUuids);

        cubits.removeIf(Objects::isNull);

        if (activeCubitEntity == null) {
            activeCubitEntity = new CubitEntity();
        }

        if (cubitPlayerInventory == null) {
            cubitPlayerInventory = new CubitPlayerInventory();
        }

        cubitPlayerInventory.sanitize();

        if (stats == null) {
            stats = new HashMap<>();
        }

        for (PlayerStat stat : PlayerStat.values()) {
            stats.putIfAbsent(stat, 0);
        }

        if (miniGameTokens == null) {
            miniGameTokens = new HashMap<>();
        }

        for (MiniGameToken token : MiniGameToken.values()) {
            miniGameTokens.putIfAbsent(token, 0);
        }

        if (playerVariables == null) {
            playerVariables = new HashMap<>();
        }

        for (PlayerVariables variable : PlayerVariables.values()) {
            playerVariables.putIfAbsent(variable, 0);
        }

        if (upgrades == null) {
            upgrades = new HashMap<>();
        }

        for (PlayerUpgrades upgrade : PlayerUpgrades.values()) {
            upgrades.putIfAbsent(upgrade, false);
        }

        if (shinyCharms == null) {
            shinyCharms = new ArrayList<>();
        }

        if (ach2ItemBase == null) {
            ach2ItemBase = ItemBase.WHEAT;
        }

        if (ach3Mob == null) {
            ach3Mob = EntityType.SPIDER;
        }

        if (ach4Block == null) {
            ach4Block = Material.COAL_ORE;
        }

        if (ach4BlockAlt == null) {
            ach4BlockAlt = Material.DEEPSLATE_COAL_ORE;
        }

        if (ach5Fish == null) {
            ach5Fish = ItemBase.FISH_CARP;
        }

        if (equippedFishingBaitIdentifier != null && equippedFishingBaitIdentifier.isBlank()) {
            equippedFishingBaitIdentifier = null;
        }

        ensureNpcDialogueFlags();
        ensureEnchantData();
        ensureSquadData();

    }

    private static <T> List<T> asPlainArrayList(List<T> list) {
        if (list == null || list.getClass() == ArrayList.class) {
            return list;
        }

        return new ArrayList<>(list);
    }

    public String getEquippedFishingBaitIdentifier() {
        return equippedFishingBaitIdentifier;
    }

    public void setEquippedFishingBaitIdentifier(String equippedFishingBaitIdentifier) {
        if (equippedFishingBaitIdentifier == null || equippedFishingBaitIdentifier.isBlank()) {
            this.equippedFishingBaitIdentifier = null;
            return;
        }

        this.equippedFishingBaitIdentifier = equippedFishingBaitIdentifier;
    }

    public void setEquippedFishingBait(ItemBase bait) {
        if (bait == null) {
            clearEquippedFishingBait();
            return;
        }

        setEquippedFishingBaitIdentifier(bait.getIdentifier());
    }

    public void clearEquippedFishingBait() {
        equippedFishingBaitIdentifier = null;
    }


    public boolean hasNpcDialogueFlag(String flag) {
        ensureNpcDialogueFlags();

        if (flag == null || flag.isBlank()) {
            return false;
        }

        return npcDialogueFlags.contains(flag);
    }

    public void addNpcDialogueFlag(String flag) {
        ensureNpcDialogueFlags();

        if (flag == null || flag.isBlank()) {
            return;
        }

        npcDialogueFlags.add(flag);
    }

    public void removeNpcDialogueFlag(String flag) {
        ensureNpcDialogueFlags();

        if (flag == null || flag.isBlank()) {
            return;
        }

        npcDialogueFlags.remove(flag);
    }

    public Set<String> getNpcDialogueFlags() {
        ensureNpcDialogueFlags();
        return npcDialogueFlags;
    }

    private void ensureNpcDialogueFlags() {
        if (npcDialogueFlags == null) {
            npcDialogueFlags = new HashSet<>();
        }
    }


    // Getters and Setters
    public UUID getUuid() {
        return uuid;
    }

    public List<Cubit> getCubits() {
        return cubits;
    }

    public void setCubits(List<Cubit> cubits) {
        this.cubits = cubits;
    }

    public CubitEntity getActiveCubitEntity() {
        return activeCubitEntity;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setActiveCubitEntity(CubitEntity activeCubitEntity) {
        this.activeCubitEntity = activeCubitEntity;
    }

    public void setMiniGameTokens(HashMap<MiniGameToken, Integer> miniGameTokens) {
        this.miniGameTokens = miniGameTokens;
    }

    public HashMap<MiniGameToken, Integer> getMiniGameTokens() {
        return miniGameTokens;
    }

    public int getExp() {
        return exp;
    }

    public void setExp(int exp) {
        this.exp = exp;
    }

    public CubitPlayerInventory getCubitPlayerInventory() {
        return cubitPlayerInventory;
    }

    public HashMap<PlayerStat, Integer> getStats() {
        ensureLevelData();
        return stats;
    }

    public void setStats(HashMap<PlayerStat, Integer> stats) {
        this.stats = stats == null ? new HashMap<>() : stats;
        ensureLevelData();
    }

    public void addStats(PlayerStat stat, int amount) {
        if (stat == null || amount <= 0) {
            return;
        }

        ensureLevelData();

        int current = stats.getOrDefault(stat, 0);
        long updated = (long) current + amount;

        stats.put(stat, updated > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) updated);
    }

    public void removeStats(PlayerStat stat, int amount) {
        if (stat == null || amount <= 0) {
            return;
        }

        ensureLevelData();

        int current = stats.getOrDefault(stat, 0);
        stats.put(stat, Math.max(0, current - amount));
    }

    public EntityType getQuestMob1() {
        return questMob1;
    }

    public void setQuestMob1(EntityType questMob1) {
        this.questMob1 = questMob1;
    }

    public EntityType getQuestMob2() {
        return questMob2;
    }

    public void setQuestMob2(EntityType questMob2) {
        this.questMob2 = questMob2;
    }

    public EntityType getQuestMob3() {
        return questMob3;
    }

    public void setQuestMob3(EntityType questMob3) {
        this.questMob3 = questMob3;
    }

    public EntityType getSlayerMob() {
        return slayerMob;
    }

    public void setSlayerMob(EntityType slayerMob) {
        this.slayerMob = slayerMob;
    }

    public EntityType getSlayerBlock() {
        return slayerBlock;
    }

    public void setSlayerBlock(EntityType slayerBlock) {
        this.slayerBlock = slayerBlock;
    }

    public ItemBase getQuestFish() {
        return questFish;
    }

    public void setQuestFish(ItemBase questFish) {
        this.questFish = questFish;
    }

    public ItemBase getQuestFishBlocked() {
        return questFishBlocked;
    }

    public void setQuestFishBlocked(ItemBase questFishBlocked) {
        this.questFishBlocked = questFishBlocked;
    }

    public boolean isAch5() {
        return ach5;
    }

    public void setAch5(boolean ach5) {
        this.ach5 = ach5;
    }

    public boolean isAch4() {
        return ach4;
    }

    public void setAch4(boolean ach4) {
        this.ach4 = ach4;
    }

    public boolean isAch3() {
        return ach3;
    }

    public void setAch3(boolean ach3) {
        this.ach3 = ach3;
    }

    public boolean isAch2() {
        return ach2;
    }

    public void setAch2(boolean ach2) {
        this.ach2 = ach2;
    }

    public boolean isAch1() {
        return ach1;
    }

    public void setAch1(boolean ach1) {
        this.ach1 = ach1;
    }

    public boolean isTradeReady() {
        return tradeReady;
    }

    public void setTradeReady(boolean tradeReady) {
        this.tradeReady = tradeReady;
    }

    public ItemBase getAch5Fish() {
        return ach5Fish;
    }

    public void setAch5Fish(ItemBase ach5Fish) {
        this.ach5Fish = ach5Fish;
    }

    public Material getAch4BlockAlt() {
        return ach4BlockAlt;
    }

    public void setAch4BlockAlt(Material ach4BlockAlt) {
        this.ach4BlockAlt = ach4BlockAlt;
    }

    public Material getAch4Block() {
        return ach4Block;
    }

    public void setAch4Block(Material ach4Block) {
        this.ach4Block = ach4Block;
    }

    public EntityType getAch3Mob() {
        return ach3Mob;
    }

    public void setAch3Mob(EntityType ach3Mob) {
        this.ach3Mob = ach3Mob;
    }

    public ItemBase getAch2ItemBase() {
        return ach2ItemBase;
    }

    public void setAch2ItemBase(ItemBase ach2ItemBase) {
        this.ach2ItemBase = ach2ItemBase;
    }

    public CubitStat getAch1Stat() {
        return ach1Stat;
    }

    public void setAch1Stat(CubitStat ach1Stat) {
        this.ach1Stat = ach1Stat;
    }

    public String getAchievementRewards() {
        return achievementRewards;
    }

    public void setAchievementRewards(String achievementRewards) {
        this.achievementRewards = achievementRewards;
    }

    public boolean isAchievementLast() {
        return achievementLast;
    }

    public void setAchievementLast(boolean achievementLast) {
        this.achievementLast = achievementLast;
    }

    public HashMap<PlayerUpgrades, Boolean> getUpgrades() {
        return upgrades;
    }

    public void setUpgrades(PlayerUpgrades upgradeName, boolean value) {
        //amt = amt < 0 ? 0 : amt; // Add to protect against negative values
        upgrades.replace(upgradeName, value);
    }

    public boolean isActivateFishingFrenzy() {
        return activateFishingFrenzy;
    }

    public void setActivateFishingFrenzy(boolean activateFishingFrenzy) {
        this.activateFishingFrenzy = activateFishingFrenzy;
    }

    public boolean isActivateDoubleHaul() {
        return activateDoubleHaul;
    }

    public void setActivateDoubleHaul(boolean activateDoubleHaul) {
        this.activateDoubleHaul = activateDoubleHaul;
    }

    public List<String> getShinyCharms() {
        return shinyCharms;
    }

    public void setShinyCharms(List<String> shinyCharms) {
        this.shinyCharms = shinyCharms;
    }

    public List<String> addShinyCharms(String shinyCharmID) {
        this.shinyCharms.add(shinyCharmID);
        return null;
    }

    public int getTreasureTrackerStep() {
        return treasureTrackerStep;
    }

    public void setTreasureTrackerStep(int treasureTrackerStep) {
        this.treasureTrackerStep = treasureTrackerStep;
    }

    public Cubit getLastEquippedCubit() {
        return lastEquippedCubit;
    }

    public void setLastEquippedCubit(Cubit lastEquippedCubit) {
        this.lastEquippedCubit = lastEquippedCubit;
    }

    public int getProfileVersion() {
        return profileVersion;
    }

    public void setProfileVersion(int profileVersion) {
        this.profileVersion = profileVersion;
    }

    public void ensureSquadData() {
        if (squadCubitUuids == null) {
            squadCubitUuids = new ArrayList<>();
        }

        while (squadCubitUuids.size() < MAX_SQUAD_SLOTS) {
            squadCubitUuids.add(null);
        }

        while (squadCubitUuids.size() > MAX_SQUAD_SLOTS) {
            squadCubitUuids.remove(squadCubitUuids.size() - 1);
        }

        removeInvalidAndDuplicateSquadCubits();

        /*
         * Auto-setup only once.
         *
         * This means:
         * - Old/new players with Cubits get slot 1 filled automatically.
         * - Players with no Cubits can safely have an empty squad.
         * - If a player manually clears their squad later, it stays cleared.
         */
        if (!squadAutoSetupDone && isSquadEmptyRaw() && cubits != null && !cubits.isEmpty()) {
            Cubit defaultCubit = getDefaultSquadCubit();

            if (defaultCubit != null && defaultCubit.getUuid() != null) {
                squadCubitUuids.set(0, defaultCubit.getUuid());
                squadAutoSetupDone = true;
            }
        }
    }

    public List<UUID> getSquadCubitUuids() {
        ensureSquadData();
        return squadCubitUuids;
    }

    public UUID getSquadCubitUuid(int slot) {
        ensureSquadData();

        if (!isValidSquadSlot(slot)) {
            return null;
        }

        return squadCubitUuids.get(slot);
    }

    public Cubit getSquadCubit(int slot) {
        UUID uuid = getSquadCubitUuid(slot);

        if (uuid == null) {
            return null;
        }

        return getCubitByUUID(uuid);
    }

    public void setSquadCubit(int slot, Cubit cubit) {
        ensureSquadData();

        if (!isValidSquadSlot(slot) || cubit == null || cubit.getUuid() == null) {
            return;
        }

        if (!ownsCubitUuid(cubit.getUuid())) {
            return;
        }

        removeSquadCubitUuid(cubit.getUuid());

        squadCubitUuids.set(slot, cubit.getUuid());
        squadAutoSetupDone = true;
    }

    public void clearSquadCubit(int slot) {
        ensureSquadData();

        if (!isValidSquadSlot(slot)) {
            return;
        }

        squadCubitUuids.set(slot, null);
        squadAutoSetupDone = true;
    }

    public boolean isCubitInSquad(Cubit cubit) {
        if (cubit == null || cubit.getUuid() == null) {
            return false;
        }

        return isCubitUuidInSquad(cubit.getUuid());
    }

    public boolean isCubitUuidInSquad(UUID uuid) {
        ensureSquadData();

        if (uuid == null) {
            return false;
        }

        for (UUID squadUuid : squadCubitUuids) {
            if (uuid.equals(squadUuid)) {
                return true;
            }
        }

        return false;
    }

    private boolean isValidSquadSlot(int slot) {
        return slot >= 0 && slot < MAX_SQUAD_SLOTS;
    }

    private boolean isSquadEmptyRaw() {
        if (squadCubitUuids == null || squadCubitUuids.isEmpty()) {
            return true;
        }

        for (UUID uuid : squadCubitUuids) {
            if (uuid != null) {
                return false;
            }
        }

        return true;
    }

    private void removeSquadCubitUuid(UUID uuid) {
        if (uuid == null || squadCubitUuids == null) {
            return;
        }

        for (int i = 0; i < squadCubitUuids.size(); i++) {
            if (uuid.equals(squadCubitUuids.get(i))) {
                squadCubitUuids.set(i, null);
            }
        }
    }

    private void removeInvalidAndDuplicateSquadCubits() {
        if (squadCubitUuids == null) {
            return;
        }

        Set<UUID> seenUuids = new HashSet<>();

        for (int i = 0; i < squadCubitUuids.size(); i++) {
            UUID uuid = squadCubitUuids.get(i);

            if (uuid == null) {
                continue;
            }

            if (!ownsCubitUuid(uuid)) {
                squadCubitUuids.set(i, null);
                continue;
            }

            if (!seenUuids.add(uuid)) {
                squadCubitUuids.set(i, null);
            }
        }
    }

    private boolean ownsCubitUuid(UUID uuid) {
        if (uuid == null || cubits == null) {
            return false;
        }

        for (Cubit cubit : cubits) {
            if (cubit == null || cubit.getUuid() == null) {
                continue;
            }

            if (uuid.equals(cubit.getUuid())) {
                return true;
            }
        }

        return false;
    }

    private Cubit getDefaultSquadCubit() {
        if (cubits == null || cubits.isEmpty()) {
            return null;
        }

        if (activeCubitEntity != null
                && activeCubitEntity.getCubit() != null
                && ownsCubitUuid(activeCubitEntity.getCubit().getUuid())) {
            return activeCubitEntity.getCubit();
        }

        if (lastEquippedCubit != null
                && lastEquippedCubit.getUuid() != null
                && ownsCubitUuid(lastEquippedCubit.getUuid())) {
            return lastEquippedCubit;
        }

        for (Cubit cubit : cubits) {
            if (cubit != null && cubit.getUuid() != null) {
                return cubit;
            }
        }

        return null;
    }

    // End of Getters/Setters
}
