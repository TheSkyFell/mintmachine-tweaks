package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.gear.GearTraces;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** See {@link GearTraces}. These two methods are how recipes carry an item's data over to another item. */
@Mixin(ItemStack.class)
abstract class GearTracesMixin {
    @Shadow
    public abstract Item getItem();

    @Shadow
    public abstract DataComponentPatch getComponentsPatch();

    @ModifyVariable(
            method = "applyComponents(Lnet/minecraft/core/component/DataComponentPatch;)V",
            at = @At("HEAD"),
            argsOnly = true)
    private DataComponentPatch mintmachine_tweaks$leaveGearBehind(DataComponentPatch patch) {
        return GearTraces.without(patch, getItem());
    }

    @Inject(
            method = "transmuteCopy(Lnet/minecraft/world/level/ItemLike;I)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"),
            cancellable = true)
    private void mintmachine_tweaks$leaveGearBehind(ItemLike to, int count, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack made = cir.getReturnValue();
        DataComponentPatch all = getComponentsPatch();
        DataComponentPatch kept = GearTraces.without(all, made.getItem());
        if (kept != all && !made.isEmpty()) {
            cir.setReturnValue(new ItemStack(made.getItemHolder(), made.getCount(), kept));
        }
    }
}
