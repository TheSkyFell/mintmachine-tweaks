package com.mintmachine.tweaks.recipe;

import java.util.function.Predicate;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Checks a recipe's {@code neoforge:conditions} before the game does, so the recipe modules can skip recipes that won't
 * load: mod_loaded, item_exists, not, and, or, true, false. Any other condition counts as passing. Plain Java (Gson
 * only), so it can be tested without the game.
 */
public final class Conditions {
    private Conditions() {}

    public static final String KEY = "neoforge:conditions";

    public static boolean met(JsonObject json, Predicate<String> modLoaded, Predicate<String> itemExists) {
        JsonElement c = json.get(KEY);
        if (c == null || !c.isJsonArray()) {
            return true;
        }
        for (JsonElement e : c.getAsJsonArray()) {
            if (!test(e, modLoaded, itemExists)) {
                return false;
            }
        }
        return true;
    }

    static boolean test(JsonElement e, Predicate<String> modLoaded, Predicate<String> itemExists) {
        if (!e.isJsonObject()) {
            return true;
        }
        JsonObject o = e.getAsJsonObject();
        String type = RecipeJson.string(o, "type");
        if (type == null) {
            return true;
        }
        return switch (type) {
            case "neoforge:true" -> true;
            case "neoforge:false" -> false;
            case "neoforge:mod_loaded" -> o.has("modid") && modLoaded.test(o.get("modid").getAsString());
            case "neoforge:item_exists" -> o.has("item") && itemExists.test(o.get("item").getAsString());
            case "neoforge:not" -> o.has("value") && !test(o.get("value"), modLoaded, itemExists);
            case "neoforge:and" -> all(o.getAsJsonArray("values"), modLoaded, itemExists);
            case "neoforge:or" -> any(o.getAsJsonArray("values"), modLoaded, itemExists);
            default -> true;
        };
    }

    /** neoforge:and: true without a list. */
    private static boolean all(JsonArray values, Predicate<String> modLoaded, Predicate<String> itemExists) {
        if (values != null) {
            for (JsonElement x : values) {
                if (!test(x, modLoaded, itemExists)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** neoforge:or: true without a list. */
    private static boolean any(JsonArray values, Predicate<String> modLoaded, Predicate<String> itemExists) {
        if (values == null) {
            return true;
        }
        for (JsonElement x : values) {
            if (test(x, modLoaded, itemExists)) {
                return true;
            }
        }
        return false;
    }
}
