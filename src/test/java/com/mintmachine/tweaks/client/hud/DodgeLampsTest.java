package com.mintmachine.tweaks.client.hud;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class DodgeLampsTest {
    @Test
    void readyChargesAreLitAndTheRechargingOneFills() {
        // Bosses'Rise keeps them sorted: ready (0), the one recharging, then those still waiting at 1
        assertArrayEquals(new float[] {1, 0.75f, 0}, DodgeLamps.lit(List.of(0f, 0.25f, 1f)), 1e-6f);
    }

    @Test
    void allReadyOrNone() {
        assertArrayEquals(new float[] {1, 1}, DodgeLamps.lit(List.of(0f, 0f)), 1e-6f);
        assertArrayEquals(new float[0], DodgeLamps.lit(List.of()), 1e-6f);
    }

    @Test
    void outOfRangeCooldownsAreClamped() {
        assertArrayEquals(new float[] {1, 0}, DodgeLamps.lit(List.of(-0.1f, 1.5f)), 1e-6f);
    }

    @Test
    void aStartedRechargeShowsARowAndOnlyAReadyLampIsFull() {
        assertEquals(0, DodgeLamps.rows(0, 5));
        assertEquals(1, DodgeLamps.rows(0.01f, 5));
        assertEquals(2, DodgeLamps.rows(0.5f, 5));
        assertEquals(4, DodgeLamps.rows(0.99f, 5));
        assertEquals(5, DodgeLamps.rows(1, 5));
    }
}
