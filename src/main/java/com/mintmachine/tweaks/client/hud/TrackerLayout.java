package com.mintmachine.tweaks.client.hud;

/**
 * Where the trackers go on screen, in GUI pixels from the screen's bottom centre. With Raven's RPG Resource Orbs at its
 * default layout (health orb at x -153..-90, food orb at +90..+153, both 66 high at the bottom): the stamina gauge
 * right of the food orb, the dodge lamps above it, the elytra badge above the health orb. Without it, all three sit
 * right of the hotbar. Each group can be moved with the settings' offsets.
 */
public final class TrackerLayout {
    private TrackerLayout() {
    }

    public record Spot(int x, int y) {
    }

    public static final int GAUGE_W = 11;
    public static final int GAUGE_H = 50;
    public static final int PLATE_H = 13;
    public static final int BADGE = 13;

    /** Width of the dodge plate for this many lamps. */
    public static int plateWidth(int lamps) {
        return 7 + 10 * Math.max(1, lamps);
    }

    public static Spot gauge(boolean orbs, int width, int height) {
        int cx = width / 2;
        return orbs ? new Spot(cx + 153, height - 58) : new Spot(cx + 94, height - 51);
    }

    public static Spot plate(boolean orbs, int width, int height, int lamps) {
        int cx = width / 2;
        return orbs
                ? new Spot(cx + 116 - plateWidth(lamps) / 2, height - 75)
                : new Spot(cx + 107, height - PLATE_H - 1);
    }

    public static Spot badge(boolean orbs, int width, int height) {
        int cx = width / 2;
        return orbs ? new Spot(cx - 117 - BADGE / 2, height - 75) : new Spot(cx + 107, height - 29);
    }
}
