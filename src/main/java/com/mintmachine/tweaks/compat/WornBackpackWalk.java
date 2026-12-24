package com.mintmachine.tweaks.compat;

/**
 * One walk over a player's backpacks, telling apart a second backpack from a second listing of the same one. With
 * Accessories and its Curios layer, everything worn is listed by Accessories and then again by Curios. Plain Java, so
 * it can be unit tested.
 */
public final class WornBackpackWalk {
    private boolean fromAccessories;

    /** Whether this entry only repeats what Accessories already listed. Call once per entry, in order. */
    public boolean repeats(String handlerName) {
        if ("accessories".equals(handlerName)) {
            this.fromAccessories = true;
        }
        return this.fromAccessories && "curios".equals(handlerName);
    }
}
