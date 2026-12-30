package com.mintmachine.tweaks.loot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * The plain work of {@link StripItemsModifier} and {@link BuiltGearModifier}, kept free of game classes so it can be
 * tested on its own.
 */
public final class LootFilter {
    private LootFilter() {}

    /** Removes every entry the test matches, keeping the rest in order; returns how many went. */
    public static <T> int strip(List<T> loot, Predicate<T> test) {
        int before = loot.size();
        loot.removeIf(test);
        return before - loot.size();
    }

    /** The same share of wear on an item with another durability; never quite worn out. */
    public static int wear(int damage, int max, int newMax) {
        if (max <= 0 || newMax <= 0) {
            return 0;
        }
        return Math.min(Math.round(newMax * Math.min(1f, damage / (float) max)), (int) (newMax * 0.95));
    }

    /** The same map with every value the test matches moved to the end; the rest keeps its order. */
    public static <K, V> Map<K, V> last(Map<K, V> all, Predicate<V> test) {
        Map<K, V> out = new LinkedHashMap<>();
        all.forEach((k, v) -> {
            if (!test.test(v)) {
                out.put(k, v);
            }
        });
        all.forEach(out::putIfAbsent);
        return out;
    }
}
