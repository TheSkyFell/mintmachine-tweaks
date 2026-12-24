package net.p3pp3rf1y.sophisticatedstorage.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public class ShulkerBoxBlock extends StorageBlockBase {
    public ShulkerBoxBlock(Supplier<Integer> slots, Supplier<Integer> upgradeSlots, float explosionResistance) {
        super(Properties.of());
        throw new AssertionError("stub");
    }

    @Override
    public StorageBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        throw new AssertionError("stub");
    }
}
