package io.wispforest.accessories.api.events;

import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import io.wispforest.accessories.api.slot.SlotReference;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.world.item.ItemStack;

/** Stub of Accessories 1.1.0-beta.54+1.21.1 (only what the mods use). */
public interface AdjustAttributeModifierCallback {
    Event<AdjustAttributeModifierCallback> EVENT = stub();

    void adjustAttributes(ItemStack stack, SlotReference reference, AccessoryAttributeBuilder builder);

    private static Event<AdjustAttributeModifierCallback> stub() {
        throw new AssertionError("stub");
    }
}
