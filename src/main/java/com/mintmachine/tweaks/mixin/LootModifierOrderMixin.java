package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.loot.LootFilter;
import com.mintmachine.tweaks.loot.PackLootModifier;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifierManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge collects global loot modifiers in a HashMap, so the order of global_loot_modifiers.json is lost and a mod's
 * modifier can add loot after the pack's own filters ran. The pack's modifiers are moved to the end here.
 */
@Mixin(LootModifierManager.class)
abstract class LootModifierOrderMixin {
    @Shadow
    private Map<ResourceLocation, IGlobalLootModifier> registeredLootModifiers;

    @Inject(
            method =
                    "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("TAIL"))
    private void mintmachine_tweaks$packModifiersLast(
            Map<?, ?> json, ResourceManager manager, ProfilerFiller profiler, CallbackInfo ci) {
        registeredLootModifiers = LootFilter.last(registeredLootModifiers, m -> m instanceof PackLootModifier);
    }
}
