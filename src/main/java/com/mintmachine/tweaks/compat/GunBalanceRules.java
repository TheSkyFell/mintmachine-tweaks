package com.mintmachine.tweaks.compat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * The edits {@link TaczGunBalance} makes to one TaCZ gun data file, in plain Gson so they can be unit tested.
 * <p>
 * Each balance entry may set:
 * <ul>
 * <li>{@code damage}: the bullet's damage ({@code bullet.damage}). Its distance fall-off ({@code bullet.extra_damage.
 * damage_adjust}) gives absolute damage per distance band, so each band is scaled by the same factor, keeping the
 * gun's fall-off shape. For a shotgun this is the whole shot, which TaCZ splits across the pellets.</li>
 * <li>{@code armor_ignore}: the share of each hit that ignores armour ({@code bullet.extra_damage.armor_ignore}).</li>
 * <li>{@code head_shot_multiplier}: {@code bullet.extra_damage.head_shot_multiplier}.</li>
 * <li>{@code melee_damage}: the gun's stock or bayonet hit ({@code melee.default.damage}); only where the gun has
 * one.</li>
 * <li>{@code explosion_damage}: the blast of an explosive round ({@code bullet.explosion.damage}); only where the gun
 * has an explosion.</li>
 * </ul>
 * Missing sections are created for the first three; a missing melee or explosion is left missing.
 * <p>
 * Several balance files are combined by {@link #merge}: in order of their {@code "priority"} (default 0), then their
 * id, each file's fields override the earlier ones gun by gun, so a server's own file only needs the numbers it
 * changes.
 */
public final class GunBalanceRules {
    private GunBalanceRules() {
    }

    /** The balance files combined: gun id to the fields to set, and the boss settings (null where no file sets one). */
    public record Merged(Map<String, JsonObject> guns, Double bossMultiplier, String bossTag) {}

    /**
     * Combines balance files (id to the file's JSON) in order of {@code "priority"} (a number, default 0), then id.
     * For each gun, a later file's fields replace the same fields of an earlier one and keep the rest; a later
     * {@code "boss_bullet_multiplier"} or {@code "boss_tag"} replaces an earlier one.
     */
    public static Merged merge(Map<String, JsonObject> files) {
        List<Map.Entry<String, JsonObject>> order = new ArrayList<>(files.entrySet());
        order.sort(Comparator.<Map.Entry<String, JsonObject>>comparingDouble(e -> {
            Double p = number(e.getValue(), "priority");
            return p == null ? 0.0 : p;
        }).thenComparing(Map.Entry::getKey));
        Map<String, JsonObject> guns = new LinkedHashMap<>();
        Double multiplier = null;
        String tag = null;
        for (Map.Entry<String, JsonObject> file : order) {
            JsonObject root = file.getValue();
            if (root.get("guns") instanceof JsonObject list) {
                for (Map.Entry<String, JsonElement> e : list.entrySet()) {
                    if (e.getValue() instanceof JsonObject fields) {
                        JsonObject merged = guns.computeIfAbsent(e.getKey(), k -> new JsonObject());
                        for (Map.Entry<String, JsonElement> f : fields.entrySet()) {
                            merged.add(f.getKey(), f.getValue().deepCopy());
                        }
                    }
                }
            }
            Double m = number(root, "boss_bullet_multiplier");
            if (m != null) {
                multiplier = m;
            }
            if (root.get("boss_tag") instanceof JsonPrimitive t && t.isString()) {
                tag = t.getAsString();
            }
        }
        return new Merged(guns, multiplier, tag);
    }

    /** Applies {@code entry} to {@code gun} in place and returns a short description of each change made. */
    public static List<String> patch(JsonObject gun, JsonObject entry) {
        List<String> changes = new ArrayList<>();
        JsonObject bullet = child(gun, "bullet", true);
        if (number(entry, "damage") != null) {
            double target = number(entry, "damage");
            Double old = number(bullet, "damage");
            bullet.addProperty("damage", target);
            changes.add("damage " + fmt(old) + " -> " + fmt(target));
            JsonObject extra = child(bullet, "extra_damage", false);
            if (extra != null && extra.get("damage_adjust") instanceof JsonArray bands && old != null && old > 0) {
                double factor = target / old;
                for (JsonElement band : bands) {
                    if (band instanceof JsonObject o && number(o, "damage") != null) {
                        o.addProperty("damage", round(number(o, "damage") * factor));
                    }
                }
                changes.add("fall-off x" + fmt(round(factor)));
            }
        }
        if (number(entry, "armor_ignore") != null) {
            JsonObject extra = child(bullet, "extra_damage", true);
            Double old = number(extra, "armor_ignore");
            extra.addProperty("armor_ignore", number(entry, "armor_ignore"));
            changes.add("armour ignore " + fmt(old) + " -> " + fmt(number(entry, "armor_ignore")));
        }
        if (number(entry, "head_shot_multiplier") != null) {
            JsonObject extra = child(bullet, "extra_damage", true);
            Double old = number(extra, "head_shot_multiplier");
            extra.addProperty("head_shot_multiplier", number(entry, "head_shot_multiplier"));
            changes.add("headshot " + fmt(old) + " -> " + fmt(number(entry, "head_shot_multiplier")));
        }
        if (number(entry, "melee_damage") != null) {
            JsonObject melee = child(gun, "melee", false);
            JsonObject standard = melee == null ? null : child(melee, "default", false);
            if (standard != null) {
                Double old = number(standard, "damage");
                standard.addProperty("damage", number(entry, "melee_damage"));
                changes.add("melee " + fmt(old) + " -> " + fmt(number(entry, "melee_damage")));
            } else {
                changes.add("melee skipped (the gun has no melee)");
            }
        }
        if (number(entry, "explosion_damage") != null) {
            JsonObject explosion = child(bullet, "explosion", false);
            if (explosion != null) {
                Double old = number(explosion, "damage");
                explosion.addProperty("damage", number(entry, "explosion_damage"));
                changes.add("blast " + fmt(old) + " -> " + fmt(number(entry, "explosion_damage")));
            } else {
                changes.add("blast skipped (the gun has no explosion)");
            }
        }
        return changes;
    }

    private static JsonObject child(JsonObject parent, String key, boolean create) {
        if (parent.get(key) instanceof JsonObject o) {
            return o;
        }
        if (!create) {
            return null;
        }
        JsonObject o = new JsonObject();
        parent.add(key, o);
        return o;
    }

    static Double number(JsonObject o, String key) {
        return o != null && o.get(key) instanceof JsonPrimitive p && p.isNumber() ? p.getAsDouble() : null;
    }

    private static double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }

    private static String fmt(Double v) {
        return v == null ? "none" : String.format(Locale.ROOT, "%.3f", v).replaceAll("\\.?0+$", "");
    }
}
