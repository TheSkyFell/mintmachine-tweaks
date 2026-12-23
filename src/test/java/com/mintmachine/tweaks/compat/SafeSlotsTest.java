package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class SafeSlotsTest {
    @Test
    void copiesSlotsAndReplacesNull() {
        String[] slots = {"uranium", null, "dirt"};
        assertEquals(List.of("uranium", "", "dirt"), SafeSlots.copy(() -> 3, i -> slots[i], "", 256));
    }

    @Test
    void stopsAtTheLimit() {
        assertEquals(List.of(0, 1), SafeSlots.copy(() -> 1000, i -> i, -1, 2));
        assertEquals(List.of(), SafeSlots.copy(() -> -1, i -> i, -1, 2));
    }

    @Test
    void failuresReachTheCaller() {
        assertThrows(NullPointerException.class, () -> SafeSlots.copy(() -> {
            throw new NullPointerException();
        }, i -> i, 0, 256));
        assertThrows(IllegalStateException.class, () -> SafeSlots.copy(() -> 2, i -> {
            throw new IllegalStateException();
        }, 0, 256));
    }
}
