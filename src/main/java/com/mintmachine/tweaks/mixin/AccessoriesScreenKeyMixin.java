package com.mintmachine.tweaks.mixin;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Client only. The accessories screen closes on its own key, but looks at the key alone and not at Alt, Shift or Ctrl.
 * The pack has it on Alt + 2, so a plain 2, which swaps the item under the mouse with hotbar slot 2, closed it as well.
 */
@Pseudo
@Mixin(targets = "io.wispforest.accessories.client.gui.AccessoriesExperimentalScreen", remap = false)
abstract class AccessoriesScreenKeyMixin {
    @Redirect(method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;matches(II)Z"), require = 0)
    private boolean mintmachine_tweaks$withModifier(KeyMapping openKey, int keyCode, int scanCode) {
        return openKey.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode));
    }
}
