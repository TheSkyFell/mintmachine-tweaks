package com.mintmachine.tweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

/**
 * Client only. When the accessories screen can't open, it shows its own error screen and is never built. JEI still asks
 * it which parts of the window it covers; that failed, and NeoForge disconnected the player. A screen that was never
 * built covers nothing.
 */
@Pseudo
@Mixin(targets = "io.wispforest.accessories.client.gui.AccessoriesExperimentalScreen", remap = false)
abstract class AccessoriesScreenAreasMixin {
    @Inject(method = "componentsForExclusionAreas", at = @At("HEAD"), cancellable = true, require = 0)
    private void mintmachine_tweaks$nothingYet(CallbackInfoReturnable<Stream<?>> cir) {
        if (((OwoHandledScreenAccessor) (Object) this).mintmachine_tweaks$uiAdapter() == null) {
            cir.setReturnValue(Stream.empty());
        }
    }
}
