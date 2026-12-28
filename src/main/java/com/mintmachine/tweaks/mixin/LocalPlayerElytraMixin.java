package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mintmachine.tweaks.client.ElytraKey;

import net.minecraft.client.player.LocalPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Space in midair: "is the player on a ladder" is the last thing the game asks before it tries to open an elytra.
 * Answering yes while the elytra is switched off skips the whole step, Caelus's part for accessory slots included.
 */
@Mixin(LocalPlayer.class)
abstract class LocalPlayerElytraMixin {
    @ModifyExpressionValue(method = "aiStep",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;onClimbable()Z"))
    private boolean mintmachine_tweaks$elytraSwitchedOff(boolean onClimbable) {
        return onClimbable || ElytraKey.keepsClosed((LocalPlayer) (Object) this);
    }
}
