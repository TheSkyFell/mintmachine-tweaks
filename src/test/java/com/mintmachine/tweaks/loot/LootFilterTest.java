package com.mintmachine.tweaks.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LootFilterTest {
    @Test
    void removesEveryMatchAndKeepsOrder() {
        List<String> loot = new ArrayList<>(List.of("a", "satchel", "b", "satchel", "c"));
        assertEquals(2, LootFilter.strip(loot, Set.of("satchel")::contains));
        assertEquals(List.of("a", "b", "c"), loot);
    }

    @Test
    void leavesLootAloneWhenNothingMatches() {
        List<String> loot = new ArrayList<>(List.of("a", "b"));
        assertEquals(0, LootFilter.strip(loot, Set.of("satchel")::contains));
        assertEquals(List.of("a", "b"), loot);
    }

    @Test
    void emptyLoot() {
        List<String> loot = new ArrayList<>();
        assertEquals(0, LootFilter.strip(loot, x -> true));
    }

    @Test
    void wearKeepsItsShare() {
        assertEquals(250, LootFilter.wear(125, 250, 500));
        assertEquals(475, LootFilter.wear(250, 250, 500));
        assertEquals(0, LootFilter.wear(5, 0, 500));
    }

    @Test
    void movesMatchesToTheEnd() {
        Map<String, Integer> all = new LinkedHashMap<>();
        all.put("ours", 1);
        all.put("a", 2);
        all.put("ours too", 3);
        all.put("b", 4);
        Map<String, Integer> out = LootFilter.last(all, v -> v % 2 == 1);
        assertEquals(List.of("a", "b", "ours", "ours too"), List.copyOf(out.keySet()));
        assertEquals(all, out);
    }
}
