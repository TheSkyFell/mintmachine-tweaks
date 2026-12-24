package net.p3pp3rf1y.sophisticatedstorage.block;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public class BarrelBlock extends WoodStorageBlockBase {
    public static final BooleanProperty OPEN = null;

    public BarrelBlock(Supplier<Integer> slots, Supplier<Integer> upgradeSlots, float explosionResistance) {
        super(Properties.of());
        throw new AssertionError("stub");
    }

    @Override
    public StorageBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        throw new AssertionError("stub");
    }

    @Override
    public void addCreativeTabItems(Consumer<ItemStack> output) {
        throw new AssertionError("stub");
    }
}
