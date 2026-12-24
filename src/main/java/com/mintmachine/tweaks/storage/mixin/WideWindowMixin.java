package com.mintmachine.tweaks.storage.mixin;

import com.mintmachine.tweaks.storage.client.StorageClient;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Botania Revived opens its large chests in an 18 column window; with it installed, ours open in the same one. */
@Pseudo
@Mixin(targets = "velrondevs.botania.compat.sophisticated.client.WideStorageLayout", remap = false)
abstract class WideWindowMixin {
    @Inject(method = "isBotania", at = @At("RETURN"), cancellable = true)
    private static void mintmachine$oursToo(StorageContainerMenuBase<?> menu, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && StorageClient.isOurs(menu)) {
            cir.setReturnValue(true);
        }
    }
}
