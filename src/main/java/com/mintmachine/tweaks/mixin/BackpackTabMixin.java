package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mintmachine.tweaks.compat.WornBackpackWalk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Yukami's Sophisticated Backpack Tab looks for the worn backpack again when its tab is clicked, and does nothing if it
 * finds two that match. A backpack in an accessory slot is listed twice, by Accessories and by Curios through the
 * layer, so the tab never opened. The Curios repeat is now passed over the way the mod passes over the main inventory
 * ({@link WornBackpackWalk}). Client only.
 */
@Pseudo
@Mixin(targets = "com.yukami.backpacktab.client.tabs.BackpackTab", remap = false)
abstract class BackpackTabMixin {
    @Unique
    private WornBackpackWalk mintmachine_tweaks$walk = new WornBackpackWalk();

    @Inject(method = "resolveCurrentLocation", at = @At("HEAD"), require = 0)
    private void mintmachine_tweaks$startWalk(CallbackInfoReturnable<Object> cir) {
        this.mintmachine_tweaks$walk = new WornBackpackWalk();
    }

    /** The first check in the walk is {@code "main".equals(handlerName)}: true skips the entry. */
    @WrapOperation(method = "lambda$resolveCurrentLocation$0", at = @At(value = "INVOKE",
            target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z", ordinal = 0), require = 0)
    private boolean mintmachine_tweaks$skipRepeat(String main, Object handlerName, Operation<Boolean> original) {
        return original.call(main, handlerName) || this.mintmachine_tweaks$walk.repeats((String) handlerName);
    }
}
