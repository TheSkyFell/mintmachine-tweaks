package com.mintmachine.tweaks.loot;

import java.util.List;
import java.util.function.Predicate;

/** The list work of {@link StripItemsModifier}, kept free of game classes so it can be tested on its own. */
public final class LootFilter {
    private LootFilter() {}

    /** Removes every entry the test matches, keeping the rest in order; returns how many went. */
    public static <T> int strip(List<T> loot, Predicate<T> test) {
        int before = loot.size();
        loot.removeIf(test);
        return before - loot.size();
    }
}
