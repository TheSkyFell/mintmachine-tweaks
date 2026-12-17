package com.mintmachine.tweaks.compat;

import com.mintmachine.tweaks.PackTweaks;

import net.neoforged.fml.ModList;

/**
 * Dynamic Lantern 2.0.0 gives each player its Lantern slot through every equipment system it finds: one slot modifier
 * through Curios ({@code dynamiclantern:lantern_slot}) and one through Accessories
 * ({@code dynamiclantern:accessories_lantern_slot}). With the Accessories Compatibility Layer, Curios slots are
 * Accessories slots, so both modifiers land on the same slot and players get two Lantern slots. When the layer is
 * installed, the Curios one is skipped ({@code mixin/DynamicLanternCuriosSlotMixin}) and the Accessories one gives
 * the single slot. Without the layer nothing changes.
 */
public final class DynamicLanternSlot {
    private DynamicLanternSlot() {}

    private static volatile Boolean skip;
    private static volatile boolean logged;

    /** True when Dynamic Lantern's Curios slot sync should be skipped. */
    public static boolean skipCuriosSync() {
        Boolean value = skip;
        if (value == null) {
            value = ModList.get().isLoaded("accessories_compat_layer");
            skip = value;
        }
        if (value && !logged) {
            logged = true;
            PackTweaks.LOG.info("[Pack Tweaks] Dynamic Lantern's Lantern slot comes from Accessories only (the Curios "
                    + "copy would be a second slot through the Accessories Compatibility Layer)");
        }
        return value;
    }
}
