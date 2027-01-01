package com.mintmachine.tweaks.threads.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mintmachine.tweaks.threads.DrainedList;

import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * TaCZ notes every entity whose gun data changed in one list, goes through it at the end of each server tick and then
 * clears it. Tessellate ticks mobs on other threads, and one of them adding to the list at that moment crashed the
 * server (ConcurrentModificationException in SyncedEntityDataEvent.onServerTick). No gun is needed for it.
 */
@Pseudo
@Mixin(targets = "com.tacz.guns.entity.sync.core.SyncedEntityData", remap = false)
abstract class TaczChangedEntitiesMixin {
    @Shadow
    @Final
    @Mutable
    private List<Entity> dirtyEntities;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mintmachine_tweaks$shareBetweenThreads(CallbackInfo ci) {
        dirtyEntities = new DrainedList<>();
    }

    /** An entity added while the list was being gone through must not wait for the next change somewhere. */
    @ModifyReturnValue(method = "isDirty", at = @At("RETURN"))
    private boolean mintmachine_tweaks$untilEmpty(boolean dirty) {
        return dirty || !dirtyEntities.isEmpty();
    }
}
