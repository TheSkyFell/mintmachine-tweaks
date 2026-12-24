package io.wispforest.accessories_compat.curios.wrapper;

import java.util.Optional;

import io.wispforest.accessories.api.Accessory;

import net.minecraft.world.item.ItemStack;

import top.theillusivec4.curios.api.type.capability.ICurio;

/** Stub of Accessories Compatibility Layer 0.1.13+1.21.1 (only what the mods use). */
public class AccessoryFromCurio implements Accessory {
    public Optional<ICurio> iCurio(ItemStack stack) {
        throw new UnsupportedOperationException("stub");
    }
}
