package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WornBackpackWalkTest {
    @Test
    void curiosRepeatsWhatAccessoriesListed() {
        WornBackpackWalk walk = new WornBackpackWalk();
        assertFalse(walk.repeats("main"));
        assertFalse(walk.repeats("accessories"));
        assertTrue(walk.repeats("curios"));
    }

    @Test
    void twoWornBackpacksStayTwo() {
        WornBackpackWalk walk = new WornBackpackWalk();
        assertFalse(walk.repeats("accessories"));
        assertFalse(walk.repeats("accessories"));
        assertTrue(walk.repeats("curios"));
        assertTrue(walk.repeats("curios"));
    }

    @Test
    void curiosAloneStillCounts() {
        WornBackpackWalk walk = new WornBackpackWalk();
        assertFalse(walk.repeats("main"));
        assertFalse(walk.repeats("curios"));
        assertFalse(walk.repeats("curios"));
    }
}
