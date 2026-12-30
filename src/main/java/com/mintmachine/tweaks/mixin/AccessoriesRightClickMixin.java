package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mintmachine.tweaks.compat.RightClickEquip;

import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.slot.SlotReference;
import it.unimi.dsi.fastutil.Pair;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A right-click in the air puts an accessory on. With Accessories' Curios layer, Botania's backpacks went on while they
 * opened, and Curios items that look at the player (Ars Elemental's focuses and bangles, among others) no longer went
 * on at all ({@link RightClickEquip}).
 */
@Pseudo
@Mixin(targets = "io.wispforest.accessories.impl.AccessoriesEventHandler", remap = false)
abstract class AccessoriesRightClickMixin {
    @WrapOperation(
            method = "attemptEquipFromUse",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lio/wispforest/accessories/api/Accessory;canEquipFromUse(Lnet/minecraft/world/item/ItemStack;)Z"),
            require = 0)
    private static boolean mintmachine_tweaks$mayEquip(
            Accessory accessory, ItemStack stack, Operation<Boolean> original, @Local Pair<SlotReference, ?> target) {
        if (RightClickEquip.opensInstead(stack)) {
            return false;
        }
        return original.call(accessory, stack) || RightClickEquip.curioAgrees(accessory, stack, target.left());
    }
}
