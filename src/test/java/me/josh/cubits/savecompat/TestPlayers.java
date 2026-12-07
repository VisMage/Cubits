package me.josh.cubits.savecompat;

import org.bukkit.entity.Player;

import java.lang.reflect.Proxy;
import java.util.UUID;

/** Minimal stand-in for a Bukkit Player: only what profile/cubit creation needs. */
public final class TestPlayers {

    private TestPlayers() {
    }

    public static Player player(UUID uuid, String name) {
        return (Player) Proxy.newProxyInstance(
                TestPlayers.class.getClassLoader(),
                new Class<?>[]{Player.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getUniqueId" -> uuid;
                    case "getName", "getDisplayName" -> name;
                    case "hashCode" -> uuid.hashCode();
                    case "equals" -> proxy == args[0];
                    case "toString" -> "TestPlayer(" + name + ")";
                    default -> throw new UnsupportedOperationException(
                            "TestPlayer does not support " + method.getName());
                }
        );
    }
}
