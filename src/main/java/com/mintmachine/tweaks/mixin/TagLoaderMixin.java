package com.mintmachine.tweaks.mixin;

import java.util.List;
import java.util.Map;

import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.tags.TagPass;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Each registry's tag files, just gathered and not yet built: the tag edits are added here.
 *
 * <p>The edits go into the map {@code load} already returns, not into a new one: setting a new return value would end
 * {@code load} at this point and skip every other mod's hook at its end (up to 1.4.2 it did, and so skipped KubeJS's
 * custom tags, owo-lib's tag injection and the Accessories Compatibility Layer's copy of Curios tags into Accessories
 * tags). Only if the map can't be changed is it replaced, with a warning.
 */
@Mixin(TagLoader.class)
abstract class TagLoaderMixin {
    @Unique
    private static boolean mintmachine_tweaks$warned;

    @Shadow
    @Final
    private String directory;

    @Inject(method = "load(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;", at = @At("RETURN"),
            cancellable = true)
    private void mintmachine_tweaks$tagEdits(ResourceManager resources,
            CallbackInfoReturnable<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> cir) {
        Map<ResourceLocation, List<TagLoader.EntryWithSource>> loaded = cir.getReturnValue();
        Map<ResourceLocation, List<TagLoader.EntryWithSource>> changed = TagPass.afterLoad(directory, resources,
                loaded);
        if (changed == null) {
            return;
        }
        try {
            loaded.putAll(changed);
        } catch (UnsupportedOperationException e) {
            if (!mintmachine_tweaks$warned) {
                mintmachine_tweaks$warned = true;
                PackTweaks.LOG.warn("[Pack Tweaks] another mod made the loaded tag map read-only; the tag edits "
                        + "replace it, so tag hooks that run after this one are skipped");
            }
            cir.setReturnValue(changed);
        }
    }
}
