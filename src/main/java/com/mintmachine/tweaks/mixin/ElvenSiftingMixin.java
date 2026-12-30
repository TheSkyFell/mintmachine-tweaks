package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.gear.ElvenSifting;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Pickaxes built from Elementium clear away cobblestone and the like, as Botania's does. */
@Pseudo
@Mixin(targets = "velrondevs.botania.common.item.equipment.tool.elementium.ElementiumPickaxeItem", remap = false)
abstract class ElvenSiftingMixin {
    @Inject(method = "shouldFilterOut", at = @At("HEAD"), cancellable = true, remap = false)
    private static void mintmachine$builtPickaxe(
            Entity miner, ItemStack tool, ItemStack drop, CallbackInfoReturnable<Boolean> cir) {
        if (ElvenSifting.clears(miner, tool, drop)) {
            cir.setReturnValue(true);
        }
    }
}
