package com.mintmachine.tweaks.endgame;

/** In-game days, counted the way players count them: the first day is day 1. */
public final class GameDays {
    private GameDays() {}

    /** The day number for a level's day time (24,000 ticks a day). */
    public static long dayOf(long dayTime) {
        return Math.max(0L, dayTime) / 24000L + 1L;
    }
}
