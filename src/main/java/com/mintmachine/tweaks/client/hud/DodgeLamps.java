package com.mintmachine.tweaks.client.hud;

import java.util.List;

/**
 * Bosses'Rise's dodge charges as lamps. It keeps one cooldown per charge, sorted: 0 is ready, otherwise the share of
 * the cooldown still to run (1 just used). Only the first charge that isn't ready recharges; the rest wait at 1.
 */
public final class DodgeLamps {
    private DodgeLamps() {
    }

    /** How lit each lamp is, 0 to 1, ready ones first: 1 ready, between 0 and 1 recharging, 0 waiting. */
    public static float[] lit(List<Float> cooldowns) {
        float[] lamps = new float[cooldowns.size()];
        for (int i = 0; i < lamps.length; i++) {
            float left = cooldowns.get(i);
            lamps[i] = left <= 0 ? 1 : Math.max(0, Math.min(1, 1 - left));
        }
        return lamps;
    }

    /** Rows of a lamp's glass (this many high) to light for a recharging lamp; a started recharge shows a row. */
    public static int rows(float lit, int height) {
        if (lit >= 1) {
            return height;
        }
        if (lit <= 0) {
            return 0;
        }
        return Math.max(1, Math.min(height - 1, (int) (lit * height)));
    }
}
