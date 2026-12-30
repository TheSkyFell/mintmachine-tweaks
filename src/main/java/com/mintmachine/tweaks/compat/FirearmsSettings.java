package com.mintmachine.tweaks.compat;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * The pack's own firearms switches, kept in {@code config/mintmachine_tweaks/firearms.json}. Plain Gson, so the reading
 * and writing can be unit tested; {@link Firearms} loads and saves the file.
 * <p>
 * {@code blasting_protocol}: whether Create Armorer's Blasting Protocol refit (which lets the Salamander's blasts break
 * blocks) can be made. Recipes that should only exist while a switch is on carry the condition
 * {@code {"type": "mintmachine_tweaks:firearms_setting", "setting": "blasting_protocol"}}.
 * <p>
 * {@code jei_hide_uncraftable}: whether JEI leaves out the TaCZ items that no recipe makes ({@link TaczJeiHide}); read
 * by each player's own game.
 * <p>
 * TaCZ's own block switches (explosions and bullets breaking blocks, rounds setting blocks alight) live in TaCZ's
 * {@code config/tacz-common.toml}; {@link Firearms} changes those directly.
 */
public final class FirearmsSettings {
    /** Every switch and its default. */
    public static final Map<String, Boolean> DEFAULTS;

    static {
        Map<String, Boolean> d = new LinkedHashMap<>();
        d.put("blasting_protocol", false);
        d.put("jei_hide_uncraftable", true);
        DEFAULTS = Collections.unmodifiableMap(d);
    }

    private static final Map<String, Boolean> VALUES = new LinkedHashMap<>(DEFAULTS);

    private FirearmsSettings() {
    }

    public static synchronized boolean isOn(String setting) {
        return VALUES.getOrDefault(setting.toLowerCase(Locale.ROOT), false);
    }

    public static synchronized void set(String setting, boolean on) {
        if (!DEFAULTS.containsKey(setting)) {
            throw new IllegalArgumentException("Unknown firearms setting " + setting);
        }
        VALUES.put(setting, on);
    }

    /** Whether the file's JSON has every switch (an older file is written again with the new ones). */
    public static boolean hasAll(JsonObject json) {
        return json != null && DEFAULTS.keySet().stream().allMatch(json::has);
    }

    /** Reads the switches from the file's JSON; missing or broken values keep their defaults. */
    public static synchronized void read(JsonObject json) {
        VALUES.clear();
        VALUES.putAll(DEFAULTS);
        if (json == null) {
            return;
        }
        for (String key : DEFAULTS.keySet()) {
            JsonElement e = json.get(key);
            if (e instanceof JsonPrimitive p && p.isBoolean()) {
                VALUES.put(key, p.getAsBoolean());
            }
        }
    }

    /** The file's JSON: an explanation, then each switch. */
    public static synchronized JsonObject write() {
        JsonObject out = new JsonObject();
        out.addProperty(
                "_about",
                "Create: Mint & Machine - Pack Tweaks, firearms. Change these with the /firearms command (operators):"
                    + " /firearms blastingprotocol on|off. blasting_protocol: whether the Salamander's Blasting"
                    + " Protocol refit can be made (it only does something while /firearms blockbreaking is on)."
                    + " jei_hide_uncraftable: whether JEI leaves out TaCZ guns, rounds and attachments that no recipe"
                    + " makes (each player's own file; change it here and restart).");
        VALUES.forEach(out::addProperty);
        return out;
    }
}
