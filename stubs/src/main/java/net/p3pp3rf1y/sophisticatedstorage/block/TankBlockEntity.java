package net.p3pp3rf1y.sophisticatedstorage.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public class TankBlockEntity extends StorageBlockEntity {
    public TankBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, null);
        throw new AssertionError("stub");
    }

    public Optional<TankBlockEntity> getPrimary() {
        throw new AssertionError("stub");
    }

    public boolean canChangeTier(TankTier tier) {
        throw new AssertionError("stub");
    }

    public boolean changeTier(TankBlock tank) {
        throw new AssertionError("stub");
    }
}
