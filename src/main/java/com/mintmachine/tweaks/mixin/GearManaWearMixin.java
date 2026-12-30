package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.gear.ManaWear;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;

/** Gear built from Botania's metals wears out the mana its holder carries first, as Botania's own gear does. */
@Pseudo
@Mixin(targets = "net.silentchaos512.gear.util.GearHelper", remap = false)
abstract class GearManaWearMixin {
    @ModifyVariable(method = "damageItem", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
    private static int mintmachine$manaFirst(
            int amount, ItemStack stack, int sameAmount, LivingEntity holder, Consumer<?> onBroken) {
        return ManaWear.pay(stack, amount, holder);
    }
}
