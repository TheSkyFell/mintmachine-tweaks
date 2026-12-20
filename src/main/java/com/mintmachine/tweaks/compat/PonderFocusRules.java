package com.mintmachine.tweaks.compat;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Which Ponder lesson to open first for an item whose kind lives in its data rather than its id. Every TaCZ gun is one
 * item ({@code tacz:modern_kinetic_gun}) and every round another ({@code tacz:ammo}), so Ponder lists all of their lessons
 * together and starts at the first. A lesson whose id path is a rule's prefix followed by {@link #key} of the item's
 * {@code GunId} or {@code AmmoId} is opened instead (the pack's {@code kubejs/client_scripts/firearms_ponder.js} names
 * them that way, e.g. {@code firearms_gun_create_armorer_pistol_revolver_torque}). Pure, so it can be unit tested;
 * {@code client.PonderFocus} applies it to Ponder's screen.
 */
public final class PonderFocusRules {
    /** An item, the custom data field that says which one it is, and the lesson id prefix. */
    public record Rule(String item, String dataKey, String scenePrefix) {
    }

    public static final List<Rule> RULES = List.of(
            new Rule("tacz:modern_kinetic_gun", "GunId", "firearms_gun_"),
            new Rule("tacz:ammo", "AmmoId", "firearms_ammo_"));

    private PonderFocusRules() {
    }

    /** A resource id as it appears in a lesson id: lower case, anything but a-z, 0-9 and _ turned into _. */
    public static String key(String id) {
        return id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
    }

    /**
     * The lesson id path the item asks for, or null.
     *
     * @param itemId the item's registry id
     * @param data   the item's custom data, field name to string value (null when missing or not a string)
     */
    public static String wanted(String itemId, Function<String, String> data) {
        for (Rule rule : RULES) {
            if (rule.item().equals(itemId)) {
                String value = data.apply(rule.dataKey());
                if (value != null && !value.isEmpty()) {
                    return rule.scenePrefix() + key(value);
                }
            }
        }
        return null;
    }

    /** Where the wanted lesson is among the lesson id paths, or -1. */
    public static int indexOf(List<String> scenePaths, String wanted) {
        return wanted == null ? -1 : scenePaths.indexOf(wanted);
    }
}
