package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BotaniaCloakEffectTest {
    @Test
    void theCloaksEffectIsAmbientAndInfiniteOrHuge() {
        assertTrue(BotaniaCloakEffect.isCloakEffect(true, true, -1));
        // Left over from before the fix: Integer.MAX_VALUE ticks, counting down
        assertTrue(BotaniaCloakEffect.isCloakEffect(true, false, Integer.MAX_VALUE - 1200));
    }

    @Test
    void potionsAndOtherSourcesAreLeftAlone() {
        // An 8-minute potion, ambient or not
        assertFalse(BotaniaCloakEffect.isCloakEffect(false, false, 9600));
        assertFalse(BotaniaCloakEffect.isCloakEffect(true, false, 9600));
        // Infinite but not ambient: some other mod's or a command's
        assertFalse(BotaniaCloakEffect.isCloakEffect(false, true, -1));
    }
}
