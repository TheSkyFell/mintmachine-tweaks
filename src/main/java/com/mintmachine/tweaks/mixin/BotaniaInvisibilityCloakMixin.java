package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.compat.BotaniaCloakEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Botania's Invisibility Cloak: its Invisibility is infinite while worn (Botania renewed it every tick at
 * Integer.MAX_VALUE ticks, shown as about 29,826 hours), and it is taken away when the cloak comes off or runs out of
 * mana, which Botania's own check no longer manages on 1.21. See {@link BotaniaCloakEffect}. Does nothing if Botania
 * isn't installed or the methods change.
 */
@Pseudo
@Mixin(targets = "velrondevs.botania.common.item.equipment.bauble.InvisibilityCloakItem", remap = false)
abstract class BotaniaInvisibilityCloakMixin {
    @ModifyConstant(
            method = "onWornTick(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V",
            constant = @Constant(intValue = Integer.MAX_VALUE),
            require = 0)
    private int mintmachine_tweaks$infiniteDuration(int duration) {
        return MobEffectInstance.INFINITE_DURATION;
    }

    @Inject(method = "onUnequipped(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At("TAIL"), require = 0)
    private void mintmachine_tweaks$removeEffect(ItemStack stack, LivingEntity entity, CallbackInfo ci) {
        BotaniaCloakEffect.afterUnequip(entity);
    }
}
