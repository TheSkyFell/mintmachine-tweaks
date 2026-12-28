package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.bosses.AshOfSinScaling;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ash Of Sin's bosses scale by the players really there, and don't heal from it ({@link AshOfSinScaling}). */
@Pseudo
@Mixin(targets = "com.windrinn.ash_of_sin_soul_like_boss_battle.events.SoulLikeBossBattleEvent", remap = false)
abstract class AshOfSinScalingMixin {
    @Inject(method = "adjustBossAttributesHP", at = @At("HEAD"), cancellable = true, require = 0)
    private static void mintmachine_tweaks$scaleHealth(LivingEntity boss, double multiplier, CallbackInfo callback) {
        AshOfSinScaling.scaleHealth(boss);
        callback.cancel();
    }

    @Inject(method = "adjustBossAttributesDMG", at = @At("HEAD"), cancellable = true, require = 0)
    private static void mintmachine_tweaks$scaleDamage(LivingEntity boss, double multiplier, CallbackInfo callback) {
        AshOfSinScaling.scaleDamage(boss);
        callback.cancel();
    }

    /** Whether everyone fighting a boss is dead: players far above or below it count too. */
    @ModifyConstant(method = {"onPlayerDeath", "allNearbyPlayerDied"}, constant = @Constant(doubleValue = 8.0),
            require = 0)
    private static double mintmachine_tweaks$fullHeight(double blocks) {
        return AshOfSinScaling.height();
    }
}
