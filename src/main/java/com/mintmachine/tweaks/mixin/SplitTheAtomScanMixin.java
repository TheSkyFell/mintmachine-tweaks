package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mintmachine.tweaks.compat.RadiationScan;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** A block with a broken inventory no longer crashes Split the Atom's radiation scan ({@link RadiationScan}). */
@Pseudo
@Mixin(targets = "net.multyfora.sta.radiation.SourceCache", remap = false)
abstract class SplitTheAtomScanMixin {
    @WrapOperation(method = "scanBlockEntities",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getCapability("
                    + "Lnet/neoforged/neoforge/capabilities/BlockCapability;Lnet/minecraft/core/BlockPos;"
                    + "Lnet/minecraft/world/level/block/state/BlockState;"
                    + "Lnet/minecraft/world/level/block/entity/BlockEntity;Ljava/lang/Object;)Ljava/lang/Object;"),
            require = 0)
    private static Object mintmachine_tweaks$readSafely(ServerLevel level, BlockCapability<?, ?> capability,
            BlockPos pos, BlockState state, BlockEntity entity, Object context, Operation<Object> original) {
        return RadiationScan.read(() -> original.call(level, capability, pos, state, entity, context), level, pos,
                state);
    }
}
