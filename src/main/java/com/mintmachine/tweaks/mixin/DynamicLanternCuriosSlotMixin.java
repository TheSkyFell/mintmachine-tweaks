package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.compat.DynamicLanternSlot;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Dynamic Lantern's Curios Lantern slot modifier when the Accessories Compatibility Layer is installed, so a
 * player gets one Lantern slot instead of two (see {@link DynamicLanternSlot}). Dynamic Lantern's Accessories side
 * still adds the slot, clears its cache and syncs the client. Does nothing if Dynamic Lantern isn't installed or the
 * method changes.
 */
@Pseudo
@Mixin(targets = "org.com.dynamiclantern.compat.curios.CuriosSlotAccess", remap = false)
abstract class DynamicLanternCuriosSlotMixin {
    @Inject(method = "sync(Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"), cancellable = true,
            require = 0)
    private static void mintmachine_tweaks$oneLanternSlot(Player player, CallbackInfo ci) {
        if (DynamicLanternSlot.skipCuriosSync()) {
            ci.cancel();
        }
    }
}
