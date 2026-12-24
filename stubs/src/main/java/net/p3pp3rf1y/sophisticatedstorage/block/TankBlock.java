package net.p3pp3rf1y.sophisticatedstorage.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public class TankBlock extends StorageBlockBase {
    public TankBlock(TankTier tier) {
        super(Properties.of());
        throw new AssertionError("stub");
    }

    public TankTier getTier() {
        throw new AssertionError("stub");
    }

    @Override
    public TankBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        throw new AssertionError("stub");
    }
}
