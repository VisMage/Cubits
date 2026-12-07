package me.josh.cubits.playerdata;

import me.josh.cubits.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.Serializable;
import java.util.*;

public class PlayerProfileManager implements Serializable {
    private static final long serialVersionUID = 7;
    private transient final Main plugin;
    private List<PlayerProfile> playerProfiles;


    public PlayerProfileManager(Main plugin) {
        this.plugin = plugin;
        playerProfiles = new ArrayList<>();
    }

    public void addPlayerProfile(UUID uuid, Player player) {
        if (playerProfiles == null) {
            playerProfiles = new ArrayList<>();
        }

        for (PlayerProfile profile : playerProfiles) {
            if (profile != null && uuid.equals(profile.getUuid())) {
                return;
            }
        }

        playerProfiles.add(new PlayerProfile(player));
    }

    public PlayerProfile getProfileOf(Player player){
        return getProfileOf(player.getUniqueId());
    }

    public PlayerProfile getProfileOf(UUID uuid) {
        for(int i = 0; i < playerProfiles.size(); i++) {
            if(uuid.equals(playerProfiles.get(i).getUuid()))
                return playerProfiles.get(i);
        }

        return null;
    }

    public void unequipCubitsOnDisable(){
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerProfile playerProfile = getProfileOf(player.getUniqueId());
            if (playerProfile == null){
                continue;
            }
            if (!playerProfile.getActiveCubitEntity().isActive()){
                continue;
            }

            playerProfile.getActiveCubitEntity().UnequipCubit(playerProfile);
        }

    }

    public void repairProfiles() {
        if (playerProfiles == null) {
            playerProfiles = new ArrayList<>();
            return;
        }

        Map<UUID, PlayerProfile> byUuid = new LinkedHashMap<>();

        for (PlayerProfile profile : playerProfiles) {
            if (profile == null || profile.getUuid() == null) {
                continue;
            }

            profile.ensureDefaults();
            byUuid.putIfAbsent(profile.getUuid(), profile);
        }

        playerProfiles = new ArrayList<>(byUuid.values());
    }

    public List<PlayerProfile> getPlayerProfiles() {
        return playerProfiles;
    }

    public void setPlayerProfile(List<PlayerProfile> playerProfiles){
        this.playerProfiles = playerProfiles;
    }


}
