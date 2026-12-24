package com.mintmachine.tweaks.compat;

import java.util.Set;

import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.accessories_compat.curios.wrapper.AccessoryFromCurio;
import io.wispforest.accessories_compat.curios.wrapper.CuriosConversionUtils;

import net.minecraft.world.item.ItemStack;

/** What a right-click in the air may put on, where Accessories and its Curios layer get it wrong. */
public final class RightClickEquip {
    private static final String BACKPACK_ITEM = "net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem";
    private static final String CURIO_WRAPPER = "io.wispforest.accessories_compat.curios.wrapper.AccessoryFromCurio";

    private RightClickEquip() {
    }

    /** A Sophisticated backpack of any mod: a right-click opens it, so it must not put it on as well. */
    public static boolean opensInstead(ItemStack stack) {
        return isOrExtends(stack.getItem().getClass(), Set.of(BACKPACK_ITEM));
    }

    /**
     * Asks a Curios item again, with the slot and the player. The layer asks with neither, and takes the error that
     * some items answer with as a no.
     */
    public static boolean curioAgrees(Accessory accessory, ItemStack stack, SlotReference slot) {
        return isOrExtends(accessory.getClass(), Set.of(CURIO_WRAPPER)) && Layer.agrees(accessory, stack, slot);
    }

    static boolean isOrExtends(Class<?> type, Set<String> names) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            if (names.contains(c.getName())) {
                return true;
            }
        }
        return false;
    }

    /** Loaded only with the layer. */
    private static final class Layer {
        static boolean agrees(Accessory accessory, ItemStack stack, SlotReference slot) {
            return ((AccessoryFromCurio) accessory).iCurio(stack)
                    .map(curio -> curio.canEquipFromUse(CuriosConversionUtils.objectsConvertToC(slot)))
                    .orElse(false);
        }
    }
}
