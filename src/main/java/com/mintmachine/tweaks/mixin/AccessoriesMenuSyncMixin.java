package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mintmachine.tweaks.compat.AccessoriesResend;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The client gets the current slots before the accessories menu that is built from them ({@link AccessoriesResend}).
 */
@Pseudo
@Mixin(targets = "io.wispforest.accessories.neoforge.AccessoriesInternalsImpl", remap = false)
abstract class AccessoriesMenuSyncMixin {
    @Inject(method = "openAccessoriesMenu", at = @At("HEAD"), require = 0)
    private static void mintmachine_tweaks$sendSlotsFirst(CallbackInfo ci, @Local(argsOnly = true) Player player,
                                                          @Local(argsOnly = true) LivingEntity target) {
        AccessoriesResend.beforeMenu(player, target);
    }
}
