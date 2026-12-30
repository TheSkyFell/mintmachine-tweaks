package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.compat.CloakInvisibility;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ends the Aether Invisibility Cloak's invisibility when the cloak is taken off. See {@link CloakInvisibility}.
 * Does nothing if the Aether isn't installed or the method changes.
 */
@Pseudo
@Mixin(targets = "com.aetherteam.aether.item.accessories.cape.InvisibilityCloakItem", remap = false)
abstract class AetherInvisibilityCloakMixin {
    @Inject(
            method =
                    "onUnequip(Lnet/minecraft/world/item/ItemStack;Lio/wispforest/accessories/api/slot/SlotReference;)V",
            at = @At("TAIL"),
            require = 0)
    private void mintmachine_tweaks$endInvisibility(ItemStack stack, SlotReference reference, CallbackInfo ci) {
        CloakInvisibility.afterUnequip(reference.entity());
    }
}
