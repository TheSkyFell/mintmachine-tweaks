package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.compat.LootrOffThread;

import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Loot containers opened from another thread than the server's go to Lootr's queue. See {@link LootrOffThread}. */
@Mixin(RandomizableContainer.class)
interface RandomizableContainerMixin {
    @Inject(method = "unpackLootTable", at = @At("HEAD"), cancellable = true)
    private void mintmachine_tweaks$leaveToLootr(Player player, CallbackInfo ci) {
        if (LootrOffThread.leaveToLootr(this)) {
            ci.cancel();
        }
    }
}
