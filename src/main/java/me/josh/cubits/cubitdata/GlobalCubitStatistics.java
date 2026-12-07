package me.josh.cubits.cubitdata;

import me.josh.cubits.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.io.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class GlobalCubitStatistics implements Serializable {
    private static final long serialVersionUID = 5;
    private transient Map<CubitBase, Integer> cubitsObtainedByCubitBase;
    private transient Map<CubitBase, UUID> firstPlayerByCubitBase;
    /*
     * SAVE SAFETY: entries whose Cubit name is no longer known. Kept (by raw name)
     * and written back on save instead of being dropped.
     */
    private transient Map<String, Integer> unresolvedObtainedByName;
    private transient Map<String, UUID> unresolvedFirstPlayerByName;

    public GlobalCubitStatistics(){
        cubitsObtainedByCubitBase = new HashMap<>();
        firstPlayerByCubitBase = new HashMap<>();
    }

    public void AddCubitStatistic(Player player, CubitBase cubitBase) {
        if (cubitBase == null || player == null) {
            return;
        }

        cubitsObtainedByCubitBase.putIfAbsent(cubitBase, 0);
        cubitsObtainedByCubitBase.put(
                cubitBase,
                cubitsObtainedByCubitBase.get(cubitBase) + 1
        );

        firstPlayerByCubitBase.putIfAbsent(cubitBase, player.getUniqueId()); // Change from .getName()
    }

    // Serialization Methods
    @Serial
    private void writeObject(ObjectOutputStream oos) throws IOException {
        repair();
        oos.defaultWriteObject();
        oos.writeInt(cubitsObtainedByCubitBase.size() + unresolvedObtainedByName.size());
        for(Map.Entry<CubitBase, Integer> entry : cubitsObtainedByCubitBase.entrySet()){
            oos.writeUTF(entry.getKey().getName());
            oos.writeInt(entry.getValue());
        }
        for(Map.Entry<String, Integer> entry : unresolvedObtainedByName.entrySet()){
            oos.writeUTF(entry.getKey());
            oos.writeInt(entry.getValue());
        }

        oos.writeInt(firstPlayerByCubitBase.size() + unresolvedFirstPlayerByName.size());
        for(Map.Entry<CubitBase, UUID> entry : firstPlayerByCubitBase.entrySet()){
            oos.writeUTF(entry.getKey().getName());
            oos.writeObject(entry.getValue());
        }
        for(Map.Entry<String, UUID> entry : unresolvedFirstPlayerByName.entrySet()){
            oos.writeUTF(entry.getKey());
            oos.writeObject(entry.getValue());
        }

    }

    @Serial
    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();
        cubitsObtainedByCubitBase = new HashMap<>();
        firstPlayerByCubitBase = new HashMap<>();
        unresolvedObtainedByName = new LinkedHashMap<>();
        unresolvedFirstPlayerByName = new LinkedHashMap<>();

        int cubitsObtainedByCubitBaseSize = ois.readInt();
        for(int i = 0; i < cubitsObtainedByCubitBaseSize; i++){
            String name = ois.readUTF();
            CubitBase cubitBase = CubitDatabase.getCubitBase(name);
            Integer amount = ois.readInt();
            if (cubitBase == null) {
                unresolvedObtainedByName.put(name, amount);
            } else {
                cubitsObtainedByCubitBase.put(cubitBase, amount);
            }
        }

        int firstPlayerByCubitBaseSize = ois.readInt();
        for(int i = 0; i < firstPlayerByCubitBaseSize; i++) {
            String name = ois.readUTF();
            CubitBase cubitBase = CubitDatabase.getCubitBase(name);
            UUID uuid = (UUID) ois.readObject();
            if (cubitBase == null) {
                if (uuid != null) {
                    unresolvedFirstPlayerByName.put(name, uuid);
                }
            } else {
                firstPlayerByCubitBase.put(cubitBase, uuid);
            }
        }

    }

    public void repair() {
        if (cubitsObtainedByCubitBase == null) {
            cubitsObtainedByCubitBase = new HashMap<>();
        }

        if (firstPlayerByCubitBase == null) {
            firstPlayerByCubitBase = new HashMap<>();
        }

        if (unresolvedObtainedByName == null) {
            unresolvedObtainedByName = new LinkedHashMap<>();
        }

        if (unresolvedFirstPlayerByName == null) {
            unresolvedFirstPlayerByName = new LinkedHashMap<>();
        }

        cubitsObtainedByCubitBase.entrySet().removeIf(entry ->
                entry.getKey() == null || entry.getValue() == null
        );

        firstPlayerByCubitBase.entrySet().removeIf(entry ->
                entry.getKey() == null || entry.getValue() == null
        );
    }

    public Map<String, Integer> getUnresolvedObtainedByName() {
        repair();
        return Collections.unmodifiableMap(unresolvedObtainedByName);
    }

    public Map<CubitBase, Integer> getCubitsObtainedByCubitBase() {
        return cubitsObtainedByCubitBase;
    }

    public Map<CubitBase, UUID> getFirstPlayerByCubitBase() {
        return firstPlayerByCubitBase;
    }



}
