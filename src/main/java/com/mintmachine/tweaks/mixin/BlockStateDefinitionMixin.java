package com.mintmachine.tweaks.mixin;

import java.util.function.Function;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mintmachine.tweaks.compat.SplitTheAtomBrine;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Runs as each block builds its state definition, after {@code createBlockStateDefinition} (and anything other mods
 * add around it) and before the states are made. {@link SplitTheAtomBrine} uses it to leave out Split the Atom's
 * {@code brinelogged} property.
 */
@Mixin(Block.class)
abstract class BlockStateDefinitionMixin {
    @WrapOperation(
            method = "<init>",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/block/state/StateDefinition$Builder;create(Ljava/util/function/Function;Lnet/minecraft/world/level/block/state/StateDefinition$Factory;)Lnet/minecraft/world/level/block/state/StateDefinition;"))
    private StateDefinition<Block, BlockState> mintmachine_tweaks$beforeStatesAreMade(
            StateDefinition.Builder<Block, BlockState> builder,
            Function<Block, BlockState> defaultState,
            StateDefinition.Factory<Block, BlockState> factory,
            Operation<StateDefinition<Block, BlockState>> original) {
        SplitTheAtomBrine.beforeStatesAreMade(
                ((StateDefinitionBuilderAccessor) builder).mintmachine_tweaks$properties());
        return original.call(builder, defaultState, factory);
    }
}
