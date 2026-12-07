package me.josh.cubits.savecompat;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Save-compatibility tool. Uses only reflection, so the same class works against
 * ANY build of Cubits (an old Cubits.jar or the current code).
 *
 * <pre>
 *   java SaveDump dump      SavedData  out.txt    load a save and write a readable, canonical dump
 *   java SaveDump roundtrip SavedData  NewSaved   load a save exactly like the plugin does and save it again
 * </pre>
 *
 * The dump lists every saved value (players, cubits, stats, items, tokens, ...) in a
 * stable order, so two dumps can be compared with a plain text diff.
 */
public final class SaveDump {

    private SaveDump() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.err.println("usage: SaveDump dump|roundtrip <in> <out>");
            System.exit(2);
        }

        Object saveData = load(Path.of(args[1]));

        switch (args[0]) {
            case "dump" -> Files.writeString(Path.of(args[2]), dump(saveData));
            case "roundtrip" -> {
                repairLikeThePlugin(saveData);
                write(saveData, Path.of(args[2]));
            }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }

    public static void initDatabase() throws Exception {
        Class.forName("me.josh.cubits.cubitdata.CubitDatabase").getMethod("init").invoke(null);
    }

    public static Object load(Path file) throws Exception {
        initDatabase();

        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            return in.readObject();
        }
    }

    public static Object read(byte[] bytes) throws Exception {
        initDatabase();

        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return in.readObject();
        }
    }

    public static byte[] toBytes(Object saveData) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(saveData);
        }

        return bytes.toByteArray();
    }

    public static void write(Object saveData, Path file) throws IOException {
        Files.write(file, toBytes(saveData));
    }

    /** Same calls GameManager makes after loading and before every save. */
    public static void repairLikeThePlugin(Object saveData) throws Exception {
        Object profiles = field(saveData, "playerProfileManager");
        Object global = field(saveData, "globalCubitStatistic");
        profiles.getClass().getMethod("repairProfiles").invoke(profiles);
        global.getClass().getMethod("repair").invoke(global);
    }

    // ------------------------------------------------------------------ dump

    public static String dump(Object root) {
        StringBuilder sb = new StringBuilder();
        dumpValue(sb, root, "", new IdentityHashMap<>());
        return sb.toString();
    }

    private static void dumpValue(StringBuilder sb, Object value, String indent, IdentityHashMap<Object, Boolean> path) {
        if (value == null) {
            sb.append("null");
            return;
        }

        Class<?> type = value.getClass();

        if (value instanceof String s) {
            sb.append('"').append(s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")).append('"');
            return;
        }

        if (value instanceof Number || value instanceof Boolean || value instanceof Character
                || value instanceof UUID) {
            sb.append(value);
            return;
        }

        if (value instanceof Enum<?> e) {
            sb.append(e.getDeclaringClass().getSimpleName()).append('.').append(e.name());
            return;
        }

        String name = type.getName();

        // Game content objects: identified by their stable save identifier, not their contents.
        if (name.startsWith("me.josh.cubits.items.") && hasMethod(type, "getIdentifier")
                && !name.equals("me.josh.cubits.items.CubitItemStack")) {
            sb.append("Item(").append(invoke(value, "getIdentifier")).append(')');
            return;
        }

        if (name.equals("me.josh.cubits.cubitdata.CubitBase")) {
            sb.append("CubitBase(").append(invoke(value, "getName")).append(')');
            return;
        }

        if (name.startsWith("org.bukkit.") && hasMethod(type, "name")) {
            sb.append(type.getSimpleName()).append('.').append(invoke(value, "name"));
            return;
        }

        if (path.containsKey(value)) {
            sb.append("<cycle ").append(type.getSimpleName()).append('>');
            return;
        }

        path.put(value, Boolean.TRUE);

        try {
            if (value instanceof Collection<?> collection) {
                List<String> parts = new ArrayList<>();

                for (Object element : collection) {
                    StringBuilder part = new StringBuilder();
                    dumpValue(part, element, indent + "  ", path);
                    parts.add(part.toString());
                }

                if (value instanceof Set<?>) {
                    Collections.sort(parts);
                }

                // List implementation class is deliberately NOT part of the dump.
                sb.append(value instanceof Set<?> ? "set[" : "list[");
                appendParts(sb, parts, indent);
                sb.append(']');
                return;
            }

            if (value instanceof Map<?, ?> map) {
                List<String> parts = new ArrayList<>();

                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    StringBuilder part = new StringBuilder();
                    dumpValue(part, entry.getKey(), indent + "  ", path);
                    part.append(" = ");
                    dumpValue(part, entry.getValue(), indent + "  ", path);
                    parts.add(part.toString());
                }

                Collections.sort(parts);
                sb.append("map{");
                appendParts(sb, parts, indent);
                sb.append('}');
                return;
            }

            sb.append(type.getSimpleName()).append(" {\n");

            for (Field field : savedFields(type)) {
                Object fieldValue;

                try {
                    field.setAccessible(true);
                    fieldValue = field.get(value);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }

                if (isEmpty(fieldValue)) {
                    continue; // null and empty collections are equivalent for the save
                }

                sb.append(indent).append("  ").append(field.getName()).append(" = ");
                dumpValue(sb, fieldValue, indent + "  ", path);
                sb.append('\n');
            }

            sb.append(indent).append('}');
        } finally {
            path.remove(value);
        }
    }

    private static void appendParts(StringBuilder sb, List<String> parts, String indent) {
        if (parts.isEmpty()) {
            return;
        }

        sb.append('\n');

        for (String part : parts) {
            sb.append(indent).append("  ").append(part).append('\n');
        }

        sb.append(indent);
    }

    private static boolean isEmpty(Object value) {
        return value == null
                || (value instanceof Collection<?> c && c.isEmpty())
                || (value instanceof Map<?, ?> m && m.isEmpty());
    }

    /**
     * Every instance field that ends up in (or is rebuilt from) the save. Skips runtime-only
     * objects (the spawned entity, the plugin instance) and compiler-generated fields.
     */
    private static List<Field> savedFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();

        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            if (c.getName().startsWith("java.")) {
                break;
            }

            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }

                String fieldType = field.getType().getName();

                if (fieldType.equals("me.josh.cubits.Main")
                        || fieldType.equals("me.josh.cubits.cubitentity.CubitEntity")) {
                    continue;
                }

                fields.add(field);
            }
        }

        fields.sort(Comparator.comparing(Field::getName));
        return fields;
    }

    public static Object field(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                // keep looking in the superclass
            }
        }

        throw new NoSuchFieldException(name);
    }

    public static void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                // keep looking in the superclass
            }
        }

        throw new NoSuchFieldException(name);
    }

    private static boolean hasMethod(Class<?> type, String name) {
        try {
            type.getMethod(name);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Object invoke(Object target, String name) {
        try {
            Method method = target.getClass().getMethod(name);
            method.setAccessible(true);
            return method.invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
