package com.mintmachine.tweaks.bosses;

/** The numbers behind {@link BossFights} and {@link AshOfSinScaling}, without the game. */
public final class BossMath {
    private BossMath() {
    }

    /** What a hit does: at most {@code cap} (0 or less: no cap), then less again for health the boss can't show. */
    public static float hit(float amount, float cap, double hiddenHealth) {
        float capped = cap > 0.0F ? Math.min(amount, cap) : amount;
        return hiddenHealth > 1.0 ? (float) (capped / hiddenHealth) : capped;
    }

    /** Ash Of Sin's rule: each player after the first adds {@code perPlayer}. */
    public static double multiplier(long players, double perPlayer) {
        return players < 2L ? 1.0 : 1.0 + perPlayer * (players - 1L);
    }

    /** The same share of the new maximum as of the old one, so players coming and going never heal or hurt a boss. */
    public static float keepShare(float health, float oldMax, float newMax) {
        if (health <= 0.0F || oldMax <= 0.0F) {
            return health;
        }
        return Math.min(newMax, health * newMax / oldMax);
    }

    /** How many times over the shown maximum the boss's real health is; 1 when the game can show all of it. */
    public static double hiddenHealth(double wanted, double shown) {
        return shown > 0.0 && wanted > shown ? wanted / shown : 1.0;
    }
}
