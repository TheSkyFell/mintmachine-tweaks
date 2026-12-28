package com.mintmachine.tweaks.bosses;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BossMathTest {
    @Test
    void oneHitIsLimited() {
        assertEquals(25.0F, BossMath.hit(400.0F, 25.0F, 1.0));
        assertEquals(12.0F, BossMath.hit(12.0F, 25.0F, 1.0));
        assertEquals(400.0F, BossMath.hit(400.0F, 0.0F, 1.0));
    }

    @Test
    void healthPastTheGamesLimitCountsAsLessDamage() {
        assertEquals(1.5, BossMath.hiddenHealth(1536.0, 1024.0));
        assertEquals(1.0, BossMath.hiddenHealth(875.0, 875.0));
        assertEquals(10.0F, BossMath.hit(15.0F, 25.0F, 1.5));
    }

    @Test
    void playersComingAndGoingChangeNothing() {
        float health = 300.0F;
        for (int i = 0; i < 10; i++) {
            health = BossMath.keepShare(health, 500.0F, 625.0F);
            health = BossMath.keepShare(health, 625.0F, 500.0F);
        }
        assertEquals(300.0F, health, 0.01F);
        assertEquals(0.0F, BossMath.keepShare(0.0F, 500.0F, 625.0F));
    }

    @Test
    void eachPlayerAfterTheFirstAddsItsShare() {
        assertEquals(1.0, BossMath.multiplier(0L, 0.25));
        assertEquals(1.0, BossMath.multiplier(1L, 0.25));
        assertEquals(1.75, BossMath.multiplier(4L, 0.25));
    }
}
