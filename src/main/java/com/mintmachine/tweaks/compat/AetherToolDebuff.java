package com.mintmachine.tweaks.compat;

/**
 * The Aether's tool debuff turns a non-Aether tool's mining speed on Aether blocks into 1.0, a bare hand's speed. But
 * a correct tool still breaks blocks at the faster "right tool" rate (progress divided by 30, not 100), so a diamond
 * pickaxe mined holystone about three times faster than a bare hand, not at bare-hand pace as the pack's quests say.
 * When the Aether debuffs a tool, the speed becomes 0.3 instead: the same time to break as a bare hand
 * ({@code mixin/AetherToolDebuffMixin}). The block still drops what the tool would get.
 */
public final class AetherToolDebuff {
    private AetherToolDebuff() {}

    /** A bare hand's break rate, for a tool that counts as the right one: 1.0 x 30 / 100. */
    public static final float BARE_HAND_WITH_TOOL = 0.3F;

    /** The speed to use, given the speed before and after the Aether's debuff. */
    public static float adjust(float before, float after) {
        return after != before ? BARE_HAND_WITH_TOOL : after;
    }
}
