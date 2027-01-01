package com.mintmachine.tweaks.threads.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mintmachine.tweaks.threads.TroughCache;
import com.mintmachine.tweaks.threads.TroughPlayers;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Quark keeps one list of animals on their way to a feeding trough, and one of the stand-in players that hold the food.
 * Tessellate ticks animals on several threads, and two of them in those lists at once can hang or crash the server.
 * Tessellate has a patch for this, but leaves it out for a Quark newer than it knows (1.4.5 stops at Quark 4.1-491).
 * Applied after Tessellate's (higher priority), this one steps aside when Tessellate's is there.
 */
@Pseudo
@Mixin(targets = "org.violetmoon.quark.content.automation.module.FeedingTroughModule", remap = false, priority = 1500)
abstract class FeedingTroughMixin {
    @Shadow
    @Final
    @Mutable
    private static WeakHashMap<Animal, Object> NEARBY_TROUGH_CACHE;

    @Shadow
    @Final
    @Mutable
    private static Set<Object> FREE_FAKE_PLAYERS;

    @Inject(method = "<clinit>", at = @At("TAIL"), require = 0)
    private static void mintmachine_tweaks$shareBetweenThreads(CallbackInfo ci) {
        if (NEARBY_TROUGH_CACHE.getClass() == WeakHashMap.class) {
            NEARBY_TROUGH_CACHE = new TroughCache<>();
            FREE_FAKE_PLAYERS = new TroughPlayers<>();
        }
    }

    @WrapOperation(method = "modifyTempt", require = 0,
            at = @At(value = "INVOKE", target = "Ljava/util/WeakHashMap;entrySet()Ljava/util/Set;"))
    private static Set<Map.Entry<Animal, Object>> mintmachine_tweaks$onlyOwnTrough(WeakHashMap<Animal, Object> cache,
            Operation<Set<Map.Entry<Animal, Object>>> original, @Local(argsOnly = true) Animal animal) {
        return cache instanceof TroughCache<Animal, Object> shared
                ? shared.entriesFor(animal, Entity::isRemoved)
                : original.call(cache);
    }
}
