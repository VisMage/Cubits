package me.josh.cubits.cubitdata;

import me.josh.cubits.items.HeldItem;
import me.josh.cubits.items.ItemBase;
import me.josh.cubits.utils.LevelingUtil;
import org.bukkit.entity.Player;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class Cubit implements Serializable {
    private static final long serialVersionUID = 4;
    private static final int STARTING_EXP = 100;
    private static final double EXP_MULTIPLIER = 0.1;

    private transient CubitBase cubitBase;
    private UUID uuid;
    private String name;
    private String description;
    private int rarity;
    private int starter;
    private int shiny;
    private String trait;
    private String trait2;
    private String trait3;
    private String trait4;
    private String trait5;
    private Map<CubitStat, Integer> grades;
    private Map<CubitStat, Integer> stats;
    private Map<CubitRibbon, Boolean> ribbons;
    private String altSkin;
    private int serialNumber;
    private int rebirth;
    private UUID originalOwnerUUID;
    private String originalOwnerName;
    private transient ItemBase heldItem;
    /*
     * SAVE SAFETY: held item identifier from the save that no longer matches a known
     * held item. Written back unchanged so the held item is not lost. transient, so
     * the save layout is unchanged.
     */
    private transient String unresolvedHeldItemIdentifier;
    private int size;



    public Cubit(CubitBase cubitBase, Player player){
        uuid = UUID.randomUUID();
        this.cubitBase = cubitBase;
        name = cubitBase.getName();
        description = cubitBase.getDescription();
        grades = new HashMap<>();
        stats = new HashMap<>();
        ribbons = new HashMap<>();

        Random rand = new Random(); // nextInt as provided by Random is exclusive of the top value so you need to add 1

        for(CubitStat stat : CubitStat.values()) {
            grades.put(stat, rand.nextInt(5));
        }
        for(CubitStat stat : CubitStat.values()) {
            stats.put(stat, 0);
        }
        for(CubitRibbon ribbon : CubitRibbon.values()) {
            ribbons.put(ribbon, false);
        }
        starter = 0;
        shiny = 0;
        serialNumber = 0;
        rebirth = 0;
        trait = "---";
        trait2 = "---";
        trait3 = "---";
        trait4 = "---";
        trait5 = "---";
        heldItem = ItemBase.NONE;
        originalOwnerUUID = player.getUniqueId();
        originalOwnerName = player.getName();
        size = 1;
    }

    public Cubit(UUID uuid, CubitBase cubitBase){
        this.uuid = uuid;
        this.cubitBase = cubitBase;
        name = cubitBase.getName();
        description = cubitBase.getDescription();
        grades = new HashMap<>();
        stats = new HashMap<>();
        ribbons = new HashMap<>();

        Random rand = new Random(); // nextInt as provided by Random is exclusive of the top value so you need to add 1

        for(CubitStat stat : CubitStat.values()) {
            grades.put(stat, rand.nextInt(5));
        }
        for(CubitStat stat : CubitStat.values()) {
            stats.put(stat, 0);
        }
        for(CubitRibbon ribbon : CubitRibbon.values()) {
            ribbons.put(ribbon, false);
        }
        starter = 0;
        shiny = 0;
        serialNumber = 0;
        rebirth = 0;
        trait = "---";
        trait2 = "---";
        trait3 = "---";
        trait4 = "---";
        trait5 = "---";
        heldItem = ItemBase.NONE;
        size = 1;
        //originalOwner = ;
        ensureDefaults();
    }

    // Serialization Methods
    @Serial
    private void writeObject(ObjectOutputStream oos) throws IOException {
        oos.defaultWriteObject();

        oos.writeUTF(cubitBase == null ? "" : cubitBase.getName());

        if (heldItem == null || heldItem == ItemBase.NONE) {
            oos.writeUTF(unresolvedHeldItemIdentifier == null ? "" : unresolvedHeldItemIdentifier);
        } else {
            oos.writeUTF(heldItem.getIdentifier());
        }
    }

    private void readObject(ObjectInputStream ois)
            throws IOException, ClassNotFoundException {
        ois.defaultReadObject();

        String cubitBaseName = ois.readUTF();
        cubitBase = CubitDatabase.getCubitBase(cubitBaseName);

        if (cubitBase == null) {
            /*
             * Throwing here stops the whole save from loading. GameManager then disables
             * saving, so the file on disk is never overwritten. Never rename a CubitBase
             * name without adding the old name as an alias in CubitDatabase.getCubitBase.
             */
            throw new InvalidObjectException("Unknown CubitBase in save: '" + cubitBaseName
                    + "' (cubit " + uuid + "). Was a Cubit renamed or removed?");
        }

        heldItem = ItemBase.NONE;

        try {
            String heldItemIdentifier = ois.readUTF();

            if (heldItemIdentifier != null
                    && !heldItemIdentifier.isBlank()
                    && !heldItemIdentifier.equalsIgnoreCase("NONE")) {
                ItemBase loadedHeldItem = CubitDatabase.getHeldItem(heldItemIdentifier);

                if (loadedHeldItem != null) {
                    heldItem = loadedHeldItem;
                } else {
                    unresolvedHeldItemIdentifier = heldItemIdentifier;
                    java.util.logging.Logger.getLogger("Cubits").warning(
                            "Cubit " + uuid + " holds unknown item '" + heldItemIdentifier
                                    + "'. Keeping it in the save untouched."
                    );
                }
            }
        } catch (EOFException ignored) {
            heldItem = ItemBase.NONE;
        }

        ensureDefaults();
    }

    private void ensureLevelData() {
        if (stats == null) {
            stats = new HashMap<>();
        }

        for (CubitStat stat : CubitStat.values()) {
            stats.putIfAbsent(stat, 0);
        }

        if (grades == null) {
            grades = new HashMap<>();
        }

        for (CubitStat stat : CubitStat.values()) {
            grades.putIfAbsent(stat, 0);
        }
    }

    public void ensureDefaults() {
        ensureLevelData();

        if (uuid == null) {
            uuid = UUID.randomUUID();
        }

        if (ribbons == null) {
            ribbons = new HashMap<>();
        }

        for (CubitRibbon ribbon : CubitRibbon.values()) {
            ribbons.putIfAbsent(ribbon, false);
        }

        if (heldItem == null) {
            heldItem = ItemBase.NONE;
        }

        if (name == null && cubitBase != null) {
            name = cubitBase.getName();
        }

        if (description == null && cubitBase != null) {
            description = cubitBase.getDescription();
        }

        if (trait == null) {
            trait = "---";
        }

        if (trait2 == null) {
            trait2 = "---";
        }

        if (trait3 == null) {
            trait3 = "---";
        }

        if (trait4 == null) {
            trait4 = "---";
        }

        if (trait5 == null) {
            trait5 = "---";
        }

        if (size <= 0) {
            size = 1;
        }
    }

    public int getCubitStatExp(CubitStat stat) {
        ensureLevelData();

        if (stat == null) {
            return 0;
        }

        return Math.max(0, stats.getOrDefault(stat, 0));
    }

    public int getCubitStatExpIntoCurrentLevel(CubitStat stat) {
        return LevelingUtil.getExpIntoCurrentLevel(getCubitStatExp(stat));
    }

    public int getCubitStatExpRemainingUntilNextLevel(CubitStat stat) {
        return LevelingUtil.getExpRemainingUntilNextLevel(getCubitStatExp(stat));
    }

    // Getters and Setters

    public CubitBase getCubitBase() {
        return cubitBase;
    }

    public void setCubitBase(CubitBase cubitBase) {
        this.cubitBase = cubitBase;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getRarity() {
        return rarity;
    }

    public void setRarity(int rarity) {
        this.rarity = rarity;
    }

    public Map<CubitStat, Integer> getStats() {
        ensureLevelData();
        return stats;
    }

    public void setStats(HashMap<CubitStat, Integer> stats) {
        this.stats = stats == null ? new HashMap<>() : stats;
        ensureLevelData();
    }

    public Map<CubitStat, Integer> getGrades() {
        ensureLevelData();
        return grades;
    }

    public void setGrades(HashMap<CubitStat, Integer> grades) {
        this.grades = grades == null ? new HashMap<>() : grades;
        ensureLevelData();
    }

    public void addStat(CubitStat stat, int amount) {
        if (stat == null || amount <= 0) {
            return;
        }

        ensureLevelData();

        int current = stats.getOrDefault(stat, 0);
        long updated = (long) current + amount;

        stats.put(stat, updated > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) updated);
    }

    public void addGrade(CubitStat stat, int amount) {
        if (stat == null || amount <= 0) {
            return;
        }

        ensureLevelData();

        int current = grades.getOrDefault(stat, 0);
        long updated = (long) current + amount;

        grades.put(stat, updated > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) updated);
    }

    public String getAltSkin() {
        return altSkin;
    }

    public void setAltSkin(String altSkin) {
        this.altSkin = altSkin;
    }

    public int getCubitLevel(CubitStat stat) {
        ensureLevelData();

        if (stat == null) {
            return 1;
        }

        int currentExp = stats.getOrDefault(stat, 0);
        return LevelingUtil.getLevelFromExp(currentExp);
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(int serialNumber) {
        this.serialNumber = serialNumber;
    }

    public UUID getOriginalOwnerUUID() {
        return originalOwnerUUID;
    }

    public void setOriginalOwnerUUID(UUID originalOwnerUUID) {
        this.originalOwnerUUID = originalOwnerUUID;
    }

    public String getOriginalOwnerName() {
        return originalOwnerName;
    }

    public void setOriginalOwnerName(String originalOwnerName) {
        this.originalOwnerName = originalOwnerName;
    }

    public int getRebirth() {
        return rebirth;
    }

    public void setRebirth(int rebirth) {
        this.rebirth = rebirth;
    }

    public int getStarter() {
        return starter;
    }

    public void setStarter(int starter) {
        this.starter = starter;
    }

    public int getShiny() {
        return shiny;
    }

    public void setShiny(int shiny) {
        this.shiny = shiny;
    }

    public String getTrait() {
        return trait;
    }

    public void setTrait(String trait) {
        this.trait = trait;
    }

    public String getTrait2() {
        return trait2;
    }

    public void setTrait2(String trait2) {
        this.trait2 = trait2;
    }

    public String getTrait3() {
        return trait3;
    }

    public void setTrait3(String trait3) {
        this.trait3 = trait3;
    }

    public String getTrait4() {
        return trait4;
    }

    public void setTrait4(String trait4) {
        this.trait4 = trait4;
    }

    public String getTrait5() {
        return trait5;
    }

    public void setTrait5(String trait5) {
        this.trait5 = trait5;
    }

    public ItemBase getHeldItem() {
        return heldItem;
    }

    public void setHeldItem(ItemBase heldItem) {
        this.heldItem = heldItem;
        // The player chose a new held item (or removed it), so forget the unknown one.
        this.unresolvedHeldItemIdentifier = null;
    }

    public String getUnresolvedHeldItemIdentifier() {
        return unresolvedHeldItemIdentifier;
    }

    public Map<CubitRibbon, Boolean> getRibbons() {
        return ribbons;
    }

    public void setRibbons(Map<CubitRibbon, Boolean> ribbons) {
        this.ribbons = ribbons;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    //End of Getters and Setters





    //END
}
