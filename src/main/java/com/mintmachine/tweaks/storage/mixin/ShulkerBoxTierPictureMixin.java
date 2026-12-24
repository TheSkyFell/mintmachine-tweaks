package com.mintmachine.tweaks.storage.mixin;

import com.mintmachine.tweaks.storage.client.StorageClient;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The metal trim drawn over a shulker box. */
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.client.render.ShulkerBoxRenderer", remap = false)
abstract class ShulkerBoxTierPictureMixin {
    @Inject(method = "getTierMaterial", at = @At("HEAD"), cancellable = true)
    private void mintmachine$trim(Block block, CallbackInfoReturnable<Material> cir) {
        Material trim = StorageClient.shulkerBoxTrim(block);
        if (trim != null) {
            cir.setReturnValue(trim);
        }
    }
}
