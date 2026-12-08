package me.josh.cubits.minigame.common;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

/**
 * A minigame that the shared protection layer guards.
 *
 * The shared {@link MinigameProtectionListener} handles everything every game needs
 * (no block changes, no item drops, no deaths, command lock, quit handling). A host only
 * answers who is playing and reacts to the few game-specific moments.
 */
public interface MinigameHost {

    /** True if the player is currently inside this game (including its countdown). */
    boolean isParticipant(Player player);

    /** True if this location is inside an area that must not be edited right now (e.g. a track during a race). */
    boolean isProtected(Location location);

    /** True if non-players should be kept out of this location right now. */
    boolean keepsOutsiders(Location location);

    /** A participant took damage. The event is already cancelled; the game decides what happens (e.g. return to checkpoint). */
    void onParticipantDamaged(Player player, EntityDamageEvent event);

    /** A participant hit another entity. The damage is already cancelled. */
    void onParticipantAttack(Player attacker, Entity target);

    /** True if this teleport is one the game itself started (so it must not be blocked). */
    boolean isOwnTeleport(Player player, PlayerTeleportEvent event);

    /** Player must leave the game now and be restored (quit, kick, foreign teleport, world change). */
    void removeAndRestore(Player player, String reason);

    /** Player died anyway (e.g. /kill). Remove them without restoring; the shared layer restores on respawn. */
    void removeAfterDeath(Player player);

    /** Commands a participant may still use, lower case, without the slash (e.g. "cb race leave"). */
    boolean isCommandAllowed(Player player, String commandLine);
}
