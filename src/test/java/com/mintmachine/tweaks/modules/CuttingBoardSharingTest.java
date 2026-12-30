package com.mintmachine.tweaks.modules;

import static com.mintmachine.tweaks.modules.EveryCompatShapesTest.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class CuttingBoardSharingTest {
    /** Farm & Charm 1.1.31's chicken parts, as shipped. */
    static final String FC_CHICKEN = "{'type':'farm_and_charm:cutting_board','ingredient':{'item':'minecraft:chicken'},"
            + "'result':{'id':'farm_and_charm:chicken_parts','count':3},"
            + "'byproducts':[{'id':'minecraft:feather','count':1}],'experience':0.1}";
    /** Farmer's Delight 1.3.4's smoked ham, as shipped. */
    static final String FD_HAM =
            "{'type':'farmersdelight:cutting','ingredients':[{'item':'farmersdelight:smoked_ham'}],"
                + "'result':[{'item':{'count':2,'id':'minecraft:cooked_porkchop'}},{'item':{'count':1,'id':'minecraft:bone'}}],"
                + "'tool':[{'type':'farmersdelight:item_ability','action':'knife_dig'},{'tag':'c:tools/knife'}]}";

    static final String FD_STRIP = "{'type':'farmersdelight:cutting','ingredients':[{'item':'minecraft:oak_log'}],"
        + "'result':[{'item':{'count':1,'id':'minecraft:stripped_oak_log'}},{'item':{'count':1,'id':'farmersdelight:tree_bark'}}],"
        + "'sound':{'sound_id':'minecraft:item.axe.strip'},"
        + "'tool':[{'type':'farmersdelight:item_ability','action':'axe_strip'},{'tag':'minecraft:axes'}]}";

    private static JsonElement any(String s) {
        return JsonParser.parseString(s.replace('\'', '"'));
    }

    private static EveryCompatShapesTest.Set_ run(String... idThenJson) {
        EveryCompatShapesTest.Set_ s = new EveryCompatShapesTest.Set_();
        for (int i = 0; i < idThenJson.length; i += 2) {
            s.add(idThenJson[i], json(idThenJson[i + 1]));
        }
        new CuttingBoardSharing().run(s);
        return s;
    }

    @AfterEach
    void resetKitchen() {
        CentralKitchen.SAWS_KNIFE_RECIPES = () -> true;
    }

    @Test
    void farmAndCharmRecipeBecomesAKnifeRecipeWithItsByproduct() {
        JsonObject r = run("farm_and_charm:cutting_board/chicken_parts", FC_CHICKEN)
                .get("mintmachine:shared/farmersdelight_cutting/farm_and_charm/cutting_board/chicken_parts");
        assertNotNull(r);
        assertEquals("farmersdelight:cutting", r.get("type").getAsString());
        assertEquals(json("{'item':'minecraft:chicken'}"), r.getAsJsonArray("ingredients").get(0));
        JsonArray results = r.getAsJsonArray("result");
        assertEquals(json("{'item':{'id':'farm_and_charm:chicken_parts','count':3}}"), results.get(0));
        assertEquals(json("{'item':{'id':'minecraft:feather','count':1}}"), results.get(1));
        assertTrue(CuttingBoardSharing.usesKnife(r.get("tool")));
    }

    @Test
    void farmersDelightKnifeRecipeBecomesAFarmAndCharmOne() {
        JsonObject r = run("farmersdelight:cutting/smoked_ham", FD_HAM)
                .get("mintmachine:shared/farm_and_charm_cutting/farmersdelight/cutting/smoked_ham");
        assertNotNull(r);
        assertEquals("farm_and_charm:cutting_board", r.get("type").getAsString());
        assertEquals(json("{'item':'farmersdelight:smoked_ham'}"), r.get("ingredient"));
        assertEquals(json("{'id':'minecraft:cooked_porkchop','count':2}"), r.get("result"));
        assertEquals(any("[{'id':'minecraft:bone','count':1}]"), r.get("byproducts"));
        assertEquals(0.1, r.get("experience").getAsDouble(), 1e-9);
    }

    @Test
    void axeAndShovelRecipesStayOnFarmersDelightsBoard() {
        EveryCompatShapesTest.Set_ s = run("farmersdelight:cutting/oak_log", FD_STRIP);
        assertEquals(1, s.map.size());
    }

    @Test
    void anInputTheOtherBoardAlreadyCutsKeepsItsOwnRecipe() {
        // Farm & Charm already cuts the ham (key order differs from Farmer's Delight's, on purpose)
        String fcHam = "{'type':'farm_and_charm:cutting_board','result':{'count':1,'id':'farm_and_charm:bacon'},"
                + "'ingredient':{'item':'farmersdelight:smoked_ham'},'experience':0.1}";
        EveryCompatShapesTest.Set_ s = run("farmersdelight:cutting/smoked_ham", FD_HAM,
                "farm_and_charm:cutting_board/ham", fcHam);
        assertNull(s.get("mintmachine:shared/farm_and_charm_cutting/farmersdelight/cutting/smoked_ham"));
        assertNull(s.get("mintmachine:shared/farmersdelight_cutting/farm_and_charm/cutting_board/ham"));
        assertEquals(2, s.map.size());
    }

    @Test
    void extrasThatOnlyComeByChanceAreLeftOff() {
        String withChance = FD_HAM.replace("{'item':{'count':1,'id':'minecraft:bone'}}",
                "{'item':{'count':1,'id':'minecraft:bone'},'chance':0.5}");
        JsonObject r = run("farmersdelight:cutting/smoked_ham", withChance)
                .get("mintmachine:shared/farm_and_charm_cutting/farmersdelight/cutting/smoked_ham");
        assertNotNull(r);
        assertFalse(r.has("byproducts"));
    }

    @Test
    void aRecipeWhoseMainResultIsAChanceIsNotShared() {
        String chanceFirst = FD_HAM.replace("{'item':{'count':2,'id':'minecraft:cooked_porkchop'}}",
                "{'item':{'count':2,'id':'minecraft:cooked_porkchop'},'chance':0.5}");
        assertEquals(1, run("farmersdelight:cutting/smoked_ham", chanceFirst).map.size());
    }

    @Test
    void conditionsComeAlong() {
        String conditional = FC_CHICKEN.replace("{'type'",
                "{'neoforge:conditions':[{'type':'neoforge:mod_loaded','modid':'naturalist'}],'type'");
        JsonObject r = run("x:cutting_board/chicken", conditional)
                .get("mintmachine:shared/farmersdelight_cutting/x/cutting_board/chicken");
        assertEquals(any("[{'type':'neoforge:mod_loaded','modid':'naturalist'}]"), r.get("neoforge:conditions"));
    }

    @Test
    void letsDoLeavesTheSawToCentralKitchenWhenItSawsKnifeRecipes() {
        CentralKitchen.SAWS_KNIFE_RECIPES = () -> true;
        EveryCompatShapesTest.Set_ s = run("farm_and_charm:cutting_board/chicken_parts", FC_CHICKEN);
        new LetsDoCreate().run(s);
        assertNull(s.get("kubejs:letsdo/cutting/farm_and_charm_cutting_board_chicken_parts"));
    }

    @Test
    void letsDoKeepsItsSawCopyWhenCentralKitchenDoesnt() {
        CentralKitchen.SAWS_KNIFE_RECIPES = () -> false;
        EveryCompatShapesTest.Set_ s = run("farm_and_charm:cutting_board/chicken_parts", FC_CHICKEN);
        new LetsDoCreate().run(s);
        assertNotNull(s.get("kubejs:letsdo/cutting/farm_and_charm_cutting_board_chicken_parts"));
    }
}
