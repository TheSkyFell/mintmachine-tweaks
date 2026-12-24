package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Let's Do: Create Filter 0.2.9 looks for the results of Meadow's cookpot and cooking frame in a sixth slot, but they
 * have five. A hopper or chute below them crashed the game on that slot, and again on each load. A slot past the end is
 * now empty.
 */
@Pseudo
@Mixin(targets = "dev.yassou.letsdocreatefilter.compat.MachineItemHandler$Output", remap = false)
abstract class LetsDoFilterOutputMixin {
    @WrapOperation(method = "extractableStack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/Container;getItem(I)Lnet/minecraft/world/item/ItemStack;"), require = 0)
    private ItemStack mintmachine_tweaks$emptyPastTheEnd(Container container, int slot, Operation<ItemStack> original) {
        return slot < 0 || slot >= container.getContainerSize() ? ItemStack.EMPTY : original.call(container, slot);
    }
}
