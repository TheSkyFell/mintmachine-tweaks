package net.p3pp3rf1y.sophisticatedstorage.item;

import java.util.Optional;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.extensions.IDataComponentHolderExtension;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public class StorageBlockItem extends BlockItem {
    public StorageBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public static Optional<Integer> getMainColorFromComponentHolder(IDataComponentHolderExtension holder) {
        throw new AssertionError("stub");
    }

    public static Optional<Integer> getAccentColorFromComponentHolder(IDataComponentHolderExtension holder) {
        throw new AssertionError("stub");
    }
}
