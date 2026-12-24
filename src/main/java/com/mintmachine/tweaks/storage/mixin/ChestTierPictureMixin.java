package com.mintmachine.tweaks.storage.mixin;

import com.mintmachine.tweaks.storage.client.StorageClient;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The metal trim drawn over a chest. */
@Mixin(targets = "net.p3pp3rf1y.sophisticatedstorage.client.render.ChestRenderer$ChestSubRenderer", remap = false)
abstract class ChestTierPictureMixin {
    @Shadow
    @Final
    private ChestType chestType;

    @Inject(method = "getTierMaterial", at = @At("HEAD"), cancellable = true)
    private void mintmachine$trim(Block block, CallbackInfoReturnable<Material> cir) {
        Material trim = StorageClient.chestTrim(block, chestType);
        if (trim != null) {
            cir.setReturnValue(trim);
        }
    }
}
