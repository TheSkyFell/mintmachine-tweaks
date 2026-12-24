package net.p3pp3rf1y.sophisticatedstorage.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public abstract class WoodStorageBlockEntity extends StorageBlockEntity {
    protected WoodStorageBlockEntity(BlockPos pos, BlockState state, BlockEntityType<? extends StorageBlockEntity> type) {
        super(pos, state, type);
    }

    public boolean isPacked() {
        throw new AssertionError("stub");
    }
}
