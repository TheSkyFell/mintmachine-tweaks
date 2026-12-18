package com.mintmachine.tweaks.endgame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CreativeRuleTest {
    @Test
    void singlePlayerAlwaysCrafts() {
        assertTrue(CreativeRule.loaded(false, false));
        assertTrue(CreativeRule.craftable(false, false, false));
    }

    @Test
    void multiplayerOnlyWhenAllowed() {
        assertFalse(CreativeRule.loaded(true, false));
        assertFalse(CreativeRule.craftable(true, false, false));
        assertFalse(CreativeRule.craftable(false, true, false), "a world opened to LAN counts as multiplayer");
        assertTrue(CreativeRule.loaded(true, true));
        assertTrue(CreativeRule.craftable(true, false, true));
        assertTrue(CreativeRule.craftable(false, true, true));
    }

    @Test
    void daysCountFromOne() {
        assertEquals(1, GameDays.dayOf(0));
        assertEquals(1, GameDays.dayOf(23999));
        assertEquals(2, GameDays.dayOf(24000));
        assertEquals(43, GameDays.dayOf(42 * 24000L + 6000));
        assertEquals(1, GameDays.dayOf(-5));
    }
}
