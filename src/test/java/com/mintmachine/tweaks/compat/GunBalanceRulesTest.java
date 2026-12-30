package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

class GunBalanceRulesTest {
    private static JsonObject json(String s) {
        return JsonParser.parseString(s).getAsJsonObject();
    }

    @Test
    void damageScalesFallOff() {
        JsonObject gun = json("{\"bullet\":{\"damage\":9,\"extra_damage\":{\"armor_ignore\":0.25,"
                + "\"damage_adjust\":[{\"distance\":30,\"damage\":9},{\"distance\":60,\"damage\":7.5},"
                + "{\"distance\":\"infinite\",\"damage\":6}]}}}");
        GunBalanceRules.patch(gun, json("{\"damage\":1.5}"));
        JsonObject bullet = gun.getAsJsonObject("bullet");
        assertEquals(1.5, bullet.get("damage").getAsDouble(), 1e-9);
        var bands = bullet.getAsJsonObject("extra_damage").getAsJsonArray("damage_adjust");
        assertEquals(1.5, bands.get(0).getAsJsonObject().get("damage").getAsDouble(), 1e-9);
        assertEquals(1.25, bands.get(1).getAsJsonObject().get("damage").getAsDouble(), 1e-9);
        assertEquals(1.0, bands.get(2).getAsJsonObject().get("damage").getAsDouble(), 1e-9);
        assertEquals("infinite", bands.get(2).getAsJsonObject().get("distance").getAsString());
        assertEquals(0.25, bullet.getAsJsonObject("extra_damage").get("armor_ignore").getAsDouble(), 1e-9);
    }

    @Test
    void armourHeadshotMeleeAndBlast() {
        JsonObject gun = json("{\"bullet\":{\"damage\":10,\"explosion\":{\"explode\":true,\"damage\":50}},"
                + "\"melee\":{\"cooldown\":0.5,\"default\":{\"damage\":13}}}");
        List<String> changes = GunBalanceRules.patch(gun, json("{\"armor_ignore\":0.3,\"head_shot_multiplier\":1.5,"
                + "\"melee_damage\":9,\"explosion_damage\":9.4}"));
        JsonObject extra = gun.getAsJsonObject("bullet").getAsJsonObject("extra_damage");
        assertEquals(0.3, extra.get("armor_ignore").getAsDouble(), 1e-9);
        assertEquals(1.5, extra.get("head_shot_multiplier").getAsDouble(), 1e-9);
        assertEquals(9, gun.getAsJsonObject("melee").getAsJsonObject("default").get("damage").getAsDouble(), 1e-9);
        assertEquals(9.4, gun.getAsJsonObject("bullet").getAsJsonObject("explosion").get("damage").getAsDouble(), 1e-9);
        assertEquals(10, gun.getAsJsonObject("bullet").get("damage").getAsDouble(), 1e-9);
        assertEquals(4, changes.size());
    }

    @Test
    void noMeleeOrBlastLeftAlone() {
        JsonObject gun = json("{\"bullet\":{\"damage\":18}}");
        List<String> changes = GunBalanceRules.patch(gun, json("{\"melee_damage\":7,\"explosion_damage\":5}"));
        assertFalse(gun.has("melee"));
        assertFalse(gun.getAsJsonObject("bullet").has("explosion"));
        assertTrue(changes.get(0).contains("skipped"));
        assertTrue(changes.get(1).contains("skipped"));
    }

    @Test
    void damageWithoutFallOff() {
        JsonObject gun = json("{\"bullet\":{\"damage\":75,\"extra_damage\":{\"armor_ignore\":0.75}}}");
        GunBalanceRules.patch(gun, json("{\"damage\":8.4}"));
        assertEquals(8.4, gun.getAsJsonObject("bullet").get("damage").getAsDouble(), 1e-9);
        assertFalse(gun.getAsJsonObject("bullet").getAsJsonObject("extra_damage").has("damage_adjust"));
    }

    @Test
    void laterFilesOverrideFieldByField() {
        Map<String, JsonObject> files = new LinkedHashMap<>();
        files.put("zz:server/custom", json("{\"priority\":100,\"guns\":{\"a:gun\":{\"damage\":4}},"
                + "\"boss_bullet_multiplier\":0.5}"));
        files.put("mintmachine:pack/tacz", json("{\"guns\":{\"a:gun\":{\"damage\":2,\"armor_ignore\":0.2},"
                + "\"b:gun\":{\"damage\":7}},\"boss_bullet_multiplier\":0.6,\"boss_tag\":\"c:bosses\"}"));
        files.put("kubejs:early/one", json("{\"guns\":{\"b:gun\":{\"damage\":1,\"melee_damage\":3}}}"));
        GunBalanceRules.Merged m = GunBalanceRules.merge(files);
        // priority 100 comes last, whatever its id; same priority goes by id (kubejs before mintmachine)
        assertEquals(4.0, m.guns().get("a:gun").get("damage").getAsDouble(), 1e-9);
        assertEquals(0.2, m.guns().get("a:gun").get("armor_ignore").getAsDouble(), 1e-9);
        assertEquals(7.0, m.guns().get("b:gun").get("damage").getAsDouble(), 1e-9);
        assertEquals(3.0, m.guns().get("b:gun").get("melee_damage").getAsDouble(), 1e-9);
        assertEquals(0.5, m.bossMultiplier(), 1e-9);
        assertEquals("c:bosses", m.bossTag());
        // the files themselves are not changed
        assertEquals(2.0, files.get("mintmachine:pack/tacz").getAsJsonObject("guns").getAsJsonObject("a:gun")
                .get("damage").getAsDouble(), 1e-9);
    }

    @Test
    void noFilesMeansNoChanges() {
        GunBalanceRules.Merged m = GunBalanceRules.merge(Map.of());
        assertTrue(m.guns().isEmpty());
        assertEquals(null, m.bossMultiplier());
        assertEquals(null, m.bossTag());
    }
}
