package net.p3pp3rf1y.sophisticatedstorage.block;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public abstract class StorageBlockBase extends Block implements EntityBlock {
    protected StorageBlockBase(Properties properties) {
        super(properties);
    }

    @Override
    public abstract StorageBlockEntity newBlockEntity(BlockPos pos, BlockState state);

    public void addCreativeTabItems(Consumer<ItemStack> output) {
        throw new AssertionError("stub");
    }

    public int getNumberOfInventorySlots() {
        throw new AssertionError("stub");
    }

    public int getNumberOfUpgradeSlots() {
        throw new AssertionError("stub");
    }
}
