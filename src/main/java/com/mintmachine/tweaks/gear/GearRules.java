package com.mintmachine.tweaks.gear;

/** The numbers of {@link GearPowers}, {@link GearScytheItem} and {@link KnifeCleaver}, free of game classes so they can be tested. */
public final class GearRules {
    /** Blocks a scythe reaches to each side, by tier (I to V): 5x5, 7x7, 11x11, 13x13, 17x17, as Mystical Agriculture's best of each tier. */
    private static final int[] REACH = {2, 3, 5, 6, 8};

    private GearRules() {
    }

    public static int scytheReach(int tier) {
        return REACH[Math.max(1, Math.min(REACH.length, tier)) - 1];
    }

    /** Wear for a sweep of a scythe: one for every four crops, at least one. */
    public static int scytheWear(int crops) {
        return crops <= 0 ? 0 : (crops + 3) / 4;
    }

    /** Half as much meat again, rounded up, as Hearth and Harvest's cleavers. */
    public static int extraMeat(int meat) {
        return meat <= 0 ? 0 : (meat + 1) / 2;
    }

    /** Points of wear that mana mends in one go. */
    public static int mended(int damage, int most) {
        return Math.max(0, Math.min(damage, most));
    }

    /** Ticks before a blade can send another beam: nearly a full swing, so a client can't ask for more. */
    public static int beamCooldown(float ticksPerSwing) {
        return Math.max(4, Math.round(ticksPerSwing * 0.85F));
    }
}
