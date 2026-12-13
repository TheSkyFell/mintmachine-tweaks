package com.mintmachine.tweaks.mobs;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.tags.TagEdits;

/**
 * The plain-Java part of {@link BossEdits}: reading a boss edit file, and the sums the game side uses. No game classes,
 * so it is unit-tested.
 * <pre>
 * {
 *   "requires_mods": ["friendsandfoes"],          // skip the file unless these are loaded (optional)
 *   "entity": "friendsandfoes:wildfire",          // or "entities": [...]
 *   "max_health": 250,                            // new base max health (optional)
 *   "experience": 500,                            // experience dropped when a player kills it (optional)
 *   "boss_bar": {"color": "yellow", "overlay": "progress", "range": 64}   // a boss bar (optional)
 * }
 * </pre>
 */
public final class BossEditRules {
    public static final Set<String> COLORS = Set.of("pink", "blue", "red", "green", "yellow", "purple", "white");
    public static final Set<String> OVERLAYS = Set.of("progress", "notched_6", "notched_10", "notched_12", "notched_20");

    private BossEditRules() {}

    /** A parsed file. maxHealth and experience are -1 when the file doesn't change them; bar is null without a bar. */
    public record Edit(List<String> entities, List<String> requiresMods, double maxHealth, int experience, Bar bar) {}

    public record Bar(String color, String overlay, double range) {}

    public static Edit parse(String name, JsonObject o) {
        List<String> entities = new ArrayList<>(TagEdits.strings(o.get("entities")));
        if (o.has("entity")) {
            entities.add(o.get("entity").getAsString());
        }
        if (entities.isEmpty()) {
            throw new IllegalArgumentException(name + ": no \"entity\"");
        }
        double health = o.has("max_health") ? o.get("max_health").getAsDouble() : -1;
        if (o.has("max_health") && !(health > 0 && health <= 1024)) {
            throw new IllegalArgumentException(name + ": max_health must be over 0 and at most 1024");
        }
        int xp = o.has("experience") ? o.get("experience").getAsInt() : -1;
        if (o.has("experience") && xp < 0) {
            throw new IllegalArgumentException(name + ": experience can't be negative");
        }
        Bar bar = null;
        JsonElement b = o.get("boss_bar");
        if (b != null && b.isJsonObject()) {
            JsonObject bo = b.getAsJsonObject();
            String color = bo.has("color") ? bo.get("color").getAsString().toLowerCase(Locale.ROOT) : "purple";
            String overlay = bo.has("overlay") ? bo.get("overlay").getAsString().toLowerCase(Locale.ROOT) : "progress";
            double range = bo.has("range") ? bo.get("range").getAsDouble() : 64;
            if (!COLORS.contains(color)) {
                throw new IllegalArgumentException(name + ": unknown boss bar color " + color);
            }
            if (!OVERLAYS.contains(overlay)) {
                throw new IllegalArgumentException(name + ": unknown boss bar overlay " + overlay);
            }
            if (!(range > 0 && range <= 256)) {
                throw new IllegalArgumentException(name + ": boss bar range must be over 0 and at most 256");
            }
            bar = new Bar(color, overlay, range);
        } else if (b != null && b.isJsonPrimitive() && b.getAsBoolean()) {
            bar = new Bar("purple", "progress", 64);
        }
        return new Edit(List.copyOf(entities), TagEdits.strings(o.get("requires_mods")), health, xp, bar);
    }

    /**
     * The health a mob keeps when its max health changes from oldMax to newMax: the same share of the new maximum, so
     * an unhurt mob stays at full health and a hurt one stays as hurt.
     */
    public static float scaledHealth(float health, double oldMax, double newMax) {
        if (oldMax <= 0) {
            return (float) newMax;
        }
        double share = Math.max(0, Math.min(1, health / oldMax));
        return (float) Math.max(Math.min(newMax, share * newMax), health > 0 ? 1 : 0);
    }

    /** Boss bar fill, 0 to 1. */
    public static float progress(float health, float max) {
        return max <= 0 ? 0 : Math.max(0, Math.min(1, health / max));
    }
}
