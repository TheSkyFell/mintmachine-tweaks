package com.mintmachine.tweaks.mobs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class BossEditRulesTest {
    static JsonObject json(String s) {
        return JsonParser.parseString(s.replace('\'', '"')).getAsJsonObject();
    }

    @Test
    void readsAFullFile() {
        var e = BossEditRules.parse("t", json("{'requires_mods':['friendsandfoes'],'entity':'friendsandfoes:wildfire',"
                + "'max_health':250,'experience':500,'boss_bar':{'color':'Yellow','overlay':'notched_10','range':48}}"));
        assertEquals(List.of("friendsandfoes:wildfire"), e.entities());
        assertEquals(List.of("friendsandfoes"), e.requiresMods());
        assertEquals(250.0, e.maxHealth());
        assertEquals(500, e.experience());
        assertEquals(new BossEditRules.Bar("yellow", "notched_10", 48), e.bar());
    }

    @Test
    void everythingButTheMobIsOptional() {
        var e = BossEditRules.parse("t", json("{'entities':['a:b','c:d']}"));
        assertEquals(List.of("a:b", "c:d"), e.entities());
        assertEquals(-1.0, e.maxHealth());
        assertEquals(-1, e.experience());
        assertNull(e.bar());
        assertEquals(new BossEditRules.Bar("purple", "progress", 64),
                BossEditRules.parse("t", json("{'entity':'a:b','boss_bar':true}")).bar());
    }

    @Test
    void rejectsBadValues() {
        assertThrows(IllegalArgumentException.class, () -> BossEditRules.parse("t", json("{'max_health':10}")));
        assertThrows(IllegalArgumentException.class, () -> BossEditRules.parse("t", json("{'entity':'a:b','max_health':0}")));
        assertThrows(IllegalArgumentException.class, () -> BossEditRules.parse("t", json("{'entity':'a:b','experience':-5}")));
        assertThrows(IllegalArgumentException.class,
                () -> BossEditRules.parse("t", json("{'entity':'a:b','boss_bar':{'color':'orange'}}")));
        assertThrows(IllegalArgumentException.class,
                () -> BossEditRules.parse("t", json("{'entity':'a:b','boss_bar':{'overlay':'notched_7'}}")));
    }

    @Test
    void healthKeepsItsShare() {
        assertEquals(250f, BossEditRules.scaledHealth(120f, 120, 250));
        assertEquals(125f, BossEditRules.scaledHealth(60f, 120, 250));
        assertEquals(1f, BossEditRules.scaledHealth(0.1f, 120, 250), 0.6f);
        assertEquals(0f, BossEditRules.scaledHealth(0f, 120, 250));
        assertEquals(250f, BossEditRules.scaledHealth(500f, 120, 250));
    }

    @Test
    void progressStaysBetweenZeroAndOne() {
        assertEquals(0.5f, BossEditRules.progress(125, 250));
        assertEquals(1f, BossEditRules.progress(300, 250));
        assertEquals(0f, BossEditRules.progress(5, 0));
    }
}
