package dev.lopyluna.slag.content.blocks.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Slag n' Embers 1.2b (MIT). */
public abstract class FluidMultiBlockEntity extends BlockEntity {
    protected FluidMultiBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
