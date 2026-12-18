package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AetherToolDebuffTest {
    @Test
    void aDebuffedToolMinesAtBareHandPace() {
        // the Aether turns a diamond pickaxe's 8.0 into 1.0
        assertEquals(0.3F, AetherToolDebuff.adjust(8.0F, 1.0F));
        // and a slow tool's 0.8 into 1.0 too
        assertEquals(0.3F, AetherToolDebuff.adjust(0.8F, 1.0F));
    }

    @Test
    void anUntouchedSpeedStays() {
        assertEquals(6.0F, AetherToolDebuff.adjust(6.0F, 6.0F));
    }
}
