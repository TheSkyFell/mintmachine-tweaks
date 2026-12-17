package io.wispforest.accessories.api.slot;

import net.minecraft.world.entity.LivingEntity;

/** Stub of Accessories 1.1.0-beta.54+1.21.1 (only what the mods use). */
public interface SlotReference {
    String slotName();

    LivingEntity entity();

    int slot();
}
