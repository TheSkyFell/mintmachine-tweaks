package com.mintmachine.tweaks.mixin;

import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create's Mechanical Mixer also makes shapeless crafting recipes, but hands out the recipe's plain result without
 * looking at what went in. Silent Gear's gear takes its metal and wood from the parts, so a mixer would make blank
 * gear. It leaves those recipes alone; the crafting grid and Mechanical Crafters make them properly.
 */
@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity", remap = false)
public abstract class MixerBuiltGearMixin {
    @Inject(method = "matchStaticFilters", at = @At("HEAD"), cancellable = true, remap = false)
    private void mintmachine$leaveGearAlone(RecipeHolder<?> recipe, CallbackInfoReturnable<Boolean> cir) {
        if (recipe.value().getClass().getName().startsWith("net.silentchaos512.gear.")) {
            cir.setReturnValue(false);
        }
    }
}
