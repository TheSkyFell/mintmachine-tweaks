package com.mintmachine.tweaks.modules;

import static com.mintmachine.tweaks.modules.EveryCompatShapesTest.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;

class LetsDoCreateTest {
    /** HerbalBrews 1.1.4's green tea, as shipped. */
    static final String GREEN_TEA = "{'type':'herbalbrews:kettle_brewing','experience':1.0,'fluid_amount':10,"
            + "'heat_amount':40,'ingredients':[{'item':'herbalbrews:dried_green_tea'},"
            + "{'item':'minecraft:glass_bottle'}],'result':{'id':'herbalbrews:green_tea'},"
            + "'effect':'herbalbrews:balanced','effect_duration':1800,'crafting_duration':300}";

    private static JsonObject made(String sourceId, String source) {
        EveryCompatShapesTest.Set_ s = new EveryCompatShapesTest.Set_();
        s.add(sourceId, json(source));
        new LetsDoCreate().run(s);
        return s.get("kubejs:letsdo/heated_mixing/" + sourceId.replaceFirst(":", "_").replace('/', '_'));
    }

    @Test
    void createMadeTeaGetsTheKettlesEffect() {
        JsonObject recipe = made("herbalbrews:green_tea", GREEN_TEA);
        assertEquals("create:mixing", recipe.get("type").getAsString());
        assertEquals("heated", recipe.get("heat_requirement").getAsString());
        JsonObject result = recipe.getAsJsonArray("results").get(0).getAsJsonObject();
        assertEquals("herbalbrews:green_tea", result.get("id").getAsString());
        // The same component Let's Do Create Compat's tea filling recipes give, so the teas stack
        assertEquals(json("{'minecraft:potion_contents':{'custom_effects':"
                + "[{'id':'herbalbrews:balanced','duration':1800}]}}"), result.get("components"));
    }

    @Test
    void aKettleRecipeWithoutAnEffectGivesThePlainItem() {
        JsonObject recipe = made("herbalbrews:plain", GREEN_TEA.replace("'effect':'herbalbrews:balanced',", "")
                .replace("'effect_duration':1800,", ""));
        JsonObject result = recipe.getAsJsonArray("results").get(0).getAsJsonObject();
        assertFalse(result.has("components"));
    }
}
