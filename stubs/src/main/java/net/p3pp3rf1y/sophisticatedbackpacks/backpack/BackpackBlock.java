package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Stub of Sophisticated Backpacks 3.26.27 (only the public signatures the mod uses). */
public class BackpackBlock extends Block implements EntityBlock {
    public BackpackBlock(float explosionResistance) {
        super(Properties.of());
        throw new AssertionError("stub");
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        throw new AssertionError("stub");
    }
}
