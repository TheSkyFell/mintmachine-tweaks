package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mintmachine.tweaks.compat.BrokenInventories;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A chest with a broken inventory counts as having none, for every mod that asks ({@link BrokenInventories}). */
@Mixin(value = BlockCapability.class, remap = false)
abstract class BlockCapabilityMixin {
    @WrapOperation(method = "getCapability", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/capabilities/IBlockCapabilityProvider;getCapability("
                    + "Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;"
                    + "Lnet/minecraft/world/level/block/state/BlockState;"
                    + "Lnet/minecraft/world/level/block/entity/BlockEntity;Ljava/lang/Object;)Ljava/lang/Object;"),
            require = 0)
    private Object mintmachine_tweaks$checkInventory(IBlockCapabilityProvider<?, ?> provider, Level level, BlockPos pos,
            BlockState state, BlockEntity entity, Object context, Operation<Object> original) {
        return BrokenInventories.check(() -> original.call(provider, level, pos, state, entity, context), level, pos,
                state);
    }
}
