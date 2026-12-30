package com.mintmachine.tweaks.modules;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.recipe.RecipeJson;
import com.mintmachine.tweaks.recipe.RecipeModule;
import com.mintmachine.tweaks.recipe.RecipeSet;

/**
 * Farmer's Delight's and Farm &amp; Charm's cutting boards cut each other's recipes, so a player can use whichever
 * board they built:
 * <pre>
 *   farm_and_charm:cutting_board            -> farmersdelight:cutting, with a knife (byproducts become extra results)
 *   farmersdelight:cutting with a knife     -> farm_and_charm:cutting_board (extra results become byproducts;
 *                                              results that only come by chance are left off)
 * </pre>
 * An ingredient the other board already cuts keeps that board's own recipe. Farmer's Delight recipes that need an
 * axe, pickaxe or shovel (stripping logs, digging blocks) aren't kitchen work and aren't shared.
 * <p>
 * The cooking pots aren't handled here: [Let's Do Addon] Compat already shares them both ways. With Create: Central
 * Kitchen, the shared Farmer's Delight recipes can also be done by a Deployer or Mechanical Saw (it converts knife
 * recipes as they're looked up), and {@link LetsDoCreate} leaves out its own saw copy for those inputs.
 * <p>
 * Runs before {@link LetsDoCreate}; Almost Unified merges the items afterwards. Ids:
 * mintmachine:shared/farmersdelight_cutting/&lt;source id&gt; and mintmachine:shared/farm_and_charm_cutting/&lt;source
 * id&gt;.
 */
public final class CuttingBoardSharing implements RecipeModule {
    static final String FD = "farmersdelight:cutting";
    static final String FC = "farm_and_charm:cutting_board";
    static final double FC_EXPERIENCE = 0.1; // what every Farm & Charm board recipe gives

    @Override
    public String name() {
        return "Cutting boards shared";
    }

    @Override
    public String run(RecipeSet recipes) {
        if (!recipes.modLoaded("farmersdelight") || !recipes.modLoaded("farm_and_charm")) {
            return "Farmer's Delight or Farm & Charm not installed";
        }
        List<Map.Entry<String, JsonObject>> fd = new ArrayList<>();
        List<Map.Entry<String, JsonObject>> fc = new ArrayList<>();
        Set<String> fdCuts = new HashSet<>();
        Set<String> fcCuts = new HashSet<>();
        for (Map.Entry<String, JsonObject> e : recipes.all()) {
            String type = RecipeJson.type(e.getValue());
            if (!(type.equals(FD) || type.equals(FC)) || !recipes.conditionsMet(e.getValue())) {
                continue;
            }
            JsonElement in = type.equals(FD) ? fdIngredient(e.getValue()) : e.getValue().get("ingredient");
            if (in == null) {
                continue;
            }
            if (type.equals(FD)) {
                fd.add(e);
                fdCuts.add(Json.canonical(in));
            } else {
                fc.add(e);
                fcCuts.add(Json.canonical(in));
            }
        }

        int toFd = 0;
        int toFc = 0;
        int already = 0;
        int chanceLeftOff = 0;
        List<String> skipped = new ArrayList<>();
        // Farm & Charm -> Farmer's Delight
        for (Map.Entry<String, JsonObject> e : fc) {
            JsonObject j = e.getValue();
            JsonElement in = j.get("ingredient");
            if (fdCuts.contains(Json.canonical(in))) {
                already++;
                continue;
            }
            try {
                JsonArray results = new JsonArray();
                results.add(Json.obj("item", stack(j.get("result"))));
                for (JsonElement b : Json.list(j.get("byproducts"))) {
                    results.add(Json.obj("item", stack(b)));
                }
                JsonObject copy = Json.obj(
                        "type", FD,
                        "ingredients", Json.arr(in),
                        "result", results,
                        "tool", knife());
                recipes.add("mintmachine:shared/farmersdelight_cutting/" + e.getKey().replace(':', '/'),
                        Json.withConditionsOf(j, copy));
                toFd++;
            } catch (RuntimeException ex) {
                skipped.add(e.getKey());
            }
        }
        // Farmer's Delight (knife only) -> Farm & Charm
        for (Map.Entry<String, JsonObject> e : fd) {
            JsonObject j = e.getValue();
            if (!usesKnife(j.get("tool"))) {
                continue;
            }
            JsonElement in = fdIngredient(j);
            if (fcCuts.contains(Json.canonical(in))) {
                already++;
                continue;
            }
            JsonArray results = Json.list(j.get("result"));
            if (results.isEmpty() || isChance(results.get(0))) {
                skipped.add(e.getKey());
                continue;
            }
            try {
                JsonObject copy = Json.obj(
                        "type", FC,
                        "ingredient", in,
                        "result", stack(results.get(0).getAsJsonObject().get("item")),
                        "experience", FC_EXPERIENCE);
                JsonArray byproducts = new JsonArray();
                for (int i = 1; i < results.size(); i++) {
                    if (isChance(results.get(i))) {
                        chanceLeftOff++;
                    } else {
                        byproducts.add(stack(results.get(i).getAsJsonObject().get("item")));
                    }
                }
                if (!byproducts.isEmpty()) {
                    copy.add("byproducts", byproducts);
                }
                recipes.add("mintmachine:shared/farm_and_charm_cutting/" + e.getKey().replace(':', '/'),
                        Json.withConditionsOf(j, copy));
                toFc++;
            } catch (RuntimeException ex) {
                skipped.add(e.getKey());
            }
        }
        return toFd + " Farm & Charm board recipes shared to Farmer's Delight's board, " + toFc
                + " Farmer's Delight knife recipes to Farm & Charm's (" + chanceLeftOff
                + " chance-only extras left off); " + already + " inputs the other board already cuts"
                + (skipped.isEmpty() ? "" : "; skipped " + skipped);
    }

    /** A Farmer's Delight cutting recipe's one ingredient, or null if it doesn't have exactly one. */
    static JsonElement fdIngredient(JsonObject j) {
        JsonElement ings = j.get("ingredients");
        if (ings == null) {
            return null;
        }
        JsonArray list = Json.list(ings);
        return list.size() == 1 ? list.get(0) : null;
    }

    /** Whether a Farmer's Delight cutting tool is a knife (the knife tag or the knife_dig ability). */
    static boolean usesKnife(JsonElement tool) {
        for (JsonElement t : Json.list(tool)) {
            if (t.isJsonObject()) {
                JsonObject o = t.getAsJsonObject();
                if ("c:tools/knife".equals(Json.str(o, "tag")) || "knife_dig".equals(Json.str(o, "action"))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isChance(JsonElement result) {
        if (!result.isJsonObject()) {
            return false;
        }
        JsonElement c = result.getAsJsonObject().get("chance");
        return c != null && c.isJsonPrimitive() && c.getAsDouble() < 1.0;
    }

    /** An item stack {"id", "count", and any "components"} from either mod's result format. */
    private static JsonObject stack(JsonElement r) {
        JsonObject o = r.getAsJsonObject();
        JsonObject out = Json.result(o);
        JsonElement components = o.get("components");
        if (components != null) {
            out.add("components", components.deepCopy());
        }
        return out;
    }

    /** Any knife, the way Farmer's Delight writes its own knife recipes. */
    private static JsonArray knife() {
        return Json.arr(
                Json.obj("type", "farmersdelight:item_ability", "action", "knife_dig"),
                Json.obj("tag", "c:tools/knife"));
    }
}
