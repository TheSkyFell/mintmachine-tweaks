package net.p3pp3rf1y.sophisticatedstorage.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public class ChestBlock extends WoodStorageBlockBase {
    public static final EnumProperty<ChestType> TYPE = null;

    public ChestBlock(Supplier<Integer> slots, Supplier<Integer> upgradeSlots, float explosionResistance) {
        super(Properties.of());
        throw new AssertionError("stub");
    }

    public static Direction getConnectedDirection(BlockState state) {
        throw new AssertionError("stub");
    }

    @Override
    public ChestBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        throw new AssertionError("stub");
    }
}
