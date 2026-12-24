package com.mintmachine.tweaks.storage.mixin;

import com.mintmachine.tweaks.storage.StorageContent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sophisticated only makes a shulker box from a chest when both are of one of its own metals. Our recipes name the
 * right chest for each box, so for our boxes there is nothing left to compare.
 */
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.crafting.ShulkerBoxFromChestRecipe", remap = false)
abstract class ShulkerBoxFromChestMixin {
    @Inject(method = "tiersMatch", at = @At("HEAD"), cancellable = true)
    private void mintmachine$ourMetals(ItemStack one, ItemStack other, CallbackInfoReturnable<Boolean> cir) {
        if (StorageContent.isShulkerBox(one) || StorageContent.isShulkerBox(other)) {
            cir.setReturnValue(true);
        }
    }
}
