package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.slot.SlotReference;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Accessories' Curios layer tells Curios mods that every item fits every slot. Quark's Totem of Holding trusts that
 * when it puts worn items back on after a death, so rings ended up in the focus slot and tools in the backpack slot.
 * The layer now answers with Accessories' own rule for the slot, and turns down items that don't fit, as Curios does.
 * Accessories' cosmetic armour slots ({@code accessories:chest} and so on), which Curios doesn't have, take nothing
 * from Curios mods: an elytra put back there wouldn't fly.
 */
@Pseudo
@Mixin(
        targets = "io.wispforest.accessories_compat.curios.wrapper.AccessoriesBasedStackHandler$HandlerImpl",
        remap = false)
abstract class CuriosSlotCheckMixin {
    @Shadow
    @Final
    public AccessoriesContainer container;

    @ModifyReturnValue(method = "isItemValid", at = @At("RETURN"), require = 0)
    private boolean mintmachine_tweaks$fitsSlot(boolean valid, int slot, ItemStack stack) {
        return valid && this.mintmachine_tweaks$fits(slot, stack);
    }

    @Inject(method = "insertItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void mintmachine_tweaks$onlyWhatFits(int slot, ItemStack stack, boolean simulate,
                                                 CallbackInfoReturnable<ItemStack> cir) {
        if (!this.mintmachine_tweaks$fits(slot, stack)) {
            cir.setReturnValue(stack);
        }
    }

    @Unique
    private boolean mintmachine_tweaks$fits(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        SlotReference reference = this.container.createReference(slot);
        return !reference.slotName().startsWith("accessories:") && AccessoriesAPI.canInsertIntoSlot(stack, reference);
    }
}
