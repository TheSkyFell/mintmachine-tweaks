package com.mintmachine.tweaks.mixin;

import java.util.Map;

import com.google.gson.JsonElement;
import com.mintmachine.tweaks.compat.TaczGunBalance;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import org.apache.logging.log4j.Marker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hands TaCZ's gun data files to {@link TaczGunBalance} before TaCZ parses them. TaCZ uses one data-loader class for
 * guns, attachments, blocks and indexes; the gun data loader is the one whose log marker is {@code GunDataLoader}.
 * Without TaCZ the target doesn't exist and nothing applies.
 */
@Pseudo
@Mixin(targets = "com.tacz.guns.resource.manager.JsonDataManager", remap = false)
abstract class TaczGunDataMixin {
    @Shadow
    public abstract Marker getMarker();

    @Inject(
            method =
                    "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"),
            require = 0)
    private void mintmachine_tweaks$balance(
            Map<ResourceLocation, JsonElement> files,
            ResourceManager resources,
            ProfilerFiller profiler,
            CallbackInfo ci) {
        Marker marker = getMarker();
        if (marker != null && "GunDataLoader".equals(marker.getName())) {
            TaczGunBalance.applyTo(files, resources);
        }
    }
}
