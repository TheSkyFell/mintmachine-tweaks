package com.mintmachine.tweaks.bosses;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

class ArenaRulesTest {
    private static JsonObject json(String s) {
        return JsonParser.parseString(s).getAsJsonObject();
    }

    @Test
    void aLaterFileChangesOnlyWhatItNames() {
        Map<String, JsonObject> merged = ArenaRules.merge(
                Map.of(
                        "a:own", json("{priority:10,arenas:{'x:boss':{hours:48}}}"),
                        "z:pack",
                                json(
                                        "{arenas:{'x:boss':{returns:'altar',structures:['x:lair'],blocks:['x:altar'],offering:'x:gift'}}}")));
        ArenaRules.Rule rule = ArenaRules.parse(merged.get("x:boss"));
        assertEquals(
                new ArenaRules.Rule(
                        ArenaRules.Kind.ALTAR,
                        List.of("x:lair"),
                        List.of("x:altar"),
                        "x:gift",
                        48.0,
                        "",
                        "",
                        List.of(),
                        Map.of(),
                        ""),
                rule);
    }

    @Test
    void aBossCanBeSwitchedOff() {
        assertNull(ArenaRules.parse(json("{structures:['x:lair'],enabled:false}")));
        assertNull(ArenaRules.parse(json("{hours:3}")));
    }

    @Test
    void configLines() {
        assertEquals(Map.entry("cataclysm:ignis", 1.5), ArenaRules.hoursLine("cataclysm:ignis = 1.5"));
        assertNull(ArenaRules.hoursLine("cataclysm:ignis"));
        assertNull(ArenaRules.hoursLine("cataclysm:ignis=-1"));
        assertNull(ArenaRules.hoursLine("cataclysm:ignis=soon"));
    }

    @Test
    void clock() {
        assertEquals("24:00:00", ArenaRules.clock(1728000L));
        assertEquals("23:59:59", ArenaRules.clock(1727980L));
        assertEquals("59:59", ArenaRules.clock(71980L));
        assertEquals("0:01", ArenaRules.clock(1L));
        assertEquals("0:00", ArenaRules.clock(-5L));
    }
}
