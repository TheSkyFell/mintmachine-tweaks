package com.mintmachine.tweaks.client.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TrackerLayoutTest {
    // GUI scale 3 on a 1280 x 720 window
    private static final int W = 426;
    private static final int H = 240;

    @Test
    void withTheOrbsTheGaugeStandsRightOfTheFoodOrb() {
        TrackerLayout.Spot gauge = TrackerLayout.gauge(true, W, H);
        assertTrue(gauge.x() >= W / 2 + 153, "clear of the food orb (x +90..+153)");
        assertEquals(H - 8, gauge.y() + TrackerLayout.GAUGE_H);
    }

    @Test
    void theLampsAreCentredOverTheFoodOrbAndTheBadgeOverTheHealthOrb() {
        for (int lamps = 1; lamps <= 4; lamps++) {
            TrackerLayout.Spot plate = TrackerLayout.plate(true, W, H, lamps);
            int middle = plate.x() + TrackerLayout.plateWidth(lamps) / 2;
            assertTrue(Math.abs(middle - (W / 2 + 116)) <= 1, lamps + " lamps");
            assertTrue(plate.y() + TrackerLayout.PLATE_H <= H - 61, "above the food orb's ring");
        }
        TrackerLayout.Spot badge = TrackerLayout.badge(true, W, H);
        assertTrue(Math.abs(badge.x() + TrackerLayout.BADGE / 2 - (W / 2 - 117)) <= 1);
    }

    @Test
    void withoutTheOrbsAllThreeSitRightOfTheHotbarApart() {
        TrackerLayout.Spot gauge = TrackerLayout.gauge(false, W, H);
        TrackerLayout.Spot plate = TrackerLayout.plate(false, W, H, 2);
        TrackerLayout.Spot badge = TrackerLayout.badge(false, W, H);
        assertTrue(gauge.x() > W / 2 + 91, "right of the 182-wide hotbar");
        assertTrue(plate.x() >= gauge.x() + TrackerLayout.GAUGE_W);
        assertTrue(badge.y() + TrackerLayout.BADGE <= plate.y(), "badge above the plate");
        assertEquals(H - 1, gauge.y() + TrackerLayout.GAUGE_H);
    }

    @Test
    void thePlateGrowsTenPixelsALamp() {
        assertEquals(27, TrackerLayout.plateWidth(2));
        assertEquals(37, TrackerLayout.plateWidth(3));
        assertEquals(17, TrackerLayout.plateWidth(0));
    }
}
