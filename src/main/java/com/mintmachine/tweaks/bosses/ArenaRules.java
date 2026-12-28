package com.mintmachine.tweaks.bosses;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * The boss arena files ({@code data/<namespace>/mintmachine_tweaks/boss_arenas/*.json}), in plain Gson so they can be
 * unit tested. Each has {@code "arenas"}: boss id to its rule. Files are combined in order of {@code "priority"}
 * (default 0), then id; a later file's fields replace the same fields of an earlier one, boss by boss, so a server's own
 * file (or one a KubeJS script writes with {@code ServerEvents.generateData}) needs only what it changes, for example
 * {@code {"priority": 10, "arenas": {"cataclysm:ignis": {"hours": 48}}}}.
 */
public final class ArenaRules {
    private ArenaRules() {
    }

    /** How a boss comes back. */
    public enum Kind {
        /** The boss itself appears where it first stood. */
        ENTITY,
        /** The arena's own spawner, seal or altar blocks are put back; the arena does the rest. */
        BLOCKS,
        /** A player right-clicks the arena's altar; no item needed. */
        ALTAR,
        /** The whole structure is built again (the Kraken's ship). */
        REBUILD
    }

    /**
     * @param structures the structures that count as this boss's arena
     * @param blocks     the blocks to remember (BLOCKS) or to right-click (ALTAR); with ENTITY, treasure chests that lock
     *                   and fill again, if they are empty, when the boss returns
     * @param leftover   blocks of the mod's own way back that turn into a running clock (Cataclysm's Boss Respawner)
     * @param offering   the item the mod itself wants on the altar, or empty when the altar needs none
     * @param hours      this boss's own time, or null for the config's
     * @param nbt        entity data set on the boss when it returns, as SNBT, or empty
     * @param attributes base values set on the boss when it first appears in its arena, for a mod whose own config
     *                   doesn't reach a boss its arena calls (the Kraken)
     * @param loot       with ENTITY, the loot table its treasure chest rolls again, or empty for the same items
     * @param clear      a block to clear in a column above the remembered blocks before they return, or empty
     */
    public record Rule(Kind kind, List<String> structures, List<String> blocks, String offering, Double hours,
            String nbt, String clear, List<String> leftover, Map<String, Double> attributes, String loot) {
    }

    public static Map<String, JsonObject> merge(Map<String, JsonObject> files) {
        List<Map.Entry<String, JsonObject>> order = new ArrayList<>(files.entrySet());
        order.sort(Comparator.<Map.Entry<String, JsonObject>>comparingDouble(e -> number(e.getValue(), "priority", 0.0))
                .thenComparing(Map.Entry::getKey));
        Map<String, JsonObject> arenas = new LinkedHashMap<>();
        for (Map.Entry<String, JsonObject> file : order) {
            if (file.getValue().get("arenas") instanceof JsonObject list) {
                for (Map.Entry<String, JsonElement> e : list.entrySet()) {
                    if (e.getValue() instanceof JsonObject fields) {
                        JsonObject merged = arenas.computeIfAbsent(e.getKey(), k -> new JsonObject());
                        fields.entrySet().forEach(f -> merged.add(f.getKey(), f.getValue().deepCopy()));
                    }
                }
            }
        }
        return arenas;
    }

    /** The rule in {@code json}, or null when it is switched off ({@code "enabled": false}) or names no structure. */
    public static Rule parse(JsonObject json) {
        if (json.get("enabled") instanceof JsonPrimitive on && on.isBoolean() && !on.getAsBoolean()) {
            return null;
        }
        List<String> structures = strings(json, "structures");
        if (structures.isEmpty()) {
            return null;
        }
        Kind kind = Kind.valueOf(string(json, "returns", "entity").toUpperCase(java.util.Locale.ROOT));
        Double hours = json.has("hours") ? (Double) number(json, "hours", 24.0) : null;
        return new Rule(kind, structures, strings(json, "blocks"), string(json, "offering", ""), hours,
                string(json, "nbt", ""), string(json, "clear", ""), strings(json, "leftover"),
                numbers(json, "attributes"), string(json, "loot", ""));
    }

    /** A config line {@code boss=hours}; null when it isn't one. */
    public static Map.Entry<String, Double> hoursLine(String line) {
        int at = line.indexOf('=');
        if (at < 1) {
            return null;
        }
        try {
            double hours = Double.parseDouble(line.substring(at + 1).trim());
            return hours >= 0.0 && Double.isFinite(hours) ? Map.entry(line.substring(0, at).trim(), hours) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Ticks as h:mm:ss, or m:ss below an hour. A started second counts whole, so it ends at 0:01, not 0:00. */
    public static String clock(long ticks) {
        long seconds = Math.max(0L, (ticks + 19L) / 20L);
        long hours = seconds / 3600L;
        long minutes = seconds / 60L % 60L;
        return hours > 0L ? String.format(java.util.Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds % 60L)
                : String.format(java.util.Locale.ROOT, "%d:%02d", minutes, seconds % 60L);
    }

    private static List<String> strings(JsonObject json, String name) {
        List<String> found = new ArrayList<>();
        if (json.get(name) instanceof JsonArray list) {
            list.forEach(e -> found.add(e.getAsString()));
        } else if (json.get(name) instanceof JsonPrimitive one) {
            found.add(one.getAsString());
        }
        return found;
    }

    private static Map<String, Double> numbers(JsonObject json, String name) {
        Map<String, Double> found = new java.util.TreeMap<>();
        if (json.get(name) instanceof JsonObject list) {
            list.entrySet().forEach(e -> found.put(e.getKey(), e.getValue().getAsDouble()));
        }
        return found;
    }

    private static String string(JsonObject json, String name, String fallback) {
        return json.get(name) instanceof JsonPrimitive p ? p.getAsString() : fallback;
    }

    private static double number(JsonObject json, String name, double fallback) {
        return json.get(name) instanceof JsonPrimitive p && p.isNumber() ? p.getAsDouble() : fallback;
    }
}
