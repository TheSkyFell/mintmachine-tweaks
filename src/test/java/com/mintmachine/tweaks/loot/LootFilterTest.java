package com.mintmachine.tweaks.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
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
}
