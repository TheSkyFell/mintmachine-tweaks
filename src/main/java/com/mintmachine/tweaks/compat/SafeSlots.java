package com.mintmachine.tweaks.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

/** Copies the slots of an inventory that may be broken. Plain Java, so it can be unit tested. */
public final class SafeSlots {
    private SafeSlots() {
    }

    /**
     * The first {@code max} slots, with {@code empty} where the inventory answers null. Whatever the inventory throws
     * comes out of here, before the caller has used any slot.
     */
    public static <T> List<T> copy(IntSupplier size, IntFunction<T> slot, T empty, int max) {
        int count = Math.min(size.getAsInt(), max);
        List<T> slots = new ArrayList<>(Math.max(count, 0));
        for (int i = 0; i < count; i++) {
            T value = slot.apply(i);
            slots.add(value == null ? empty : value);
        }
        return slots;
    }
}
