package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.gear.GearTraits;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Boots built from Ignitium walk on lava, as Cataclysm's do; sneaking sinks in. */
@Mixin(LivingEntity.class)
abstract class LavaWalkerMixin {
    @Inject(method = "canStandOnFluid", at = @At("HEAD"), cancellable = true)
    private void mintmachine$walkOnLava(FluidState fluid, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (fluid.is(FluidTags.LAVA)
                && !self.isShiftKeyDown()
                && GearTraits.wears(self, EquipmentSlot.FEET, GearTraits.LAVA_WALKER)) {
            cir.setReturnValue(true);
        }
    }
}
