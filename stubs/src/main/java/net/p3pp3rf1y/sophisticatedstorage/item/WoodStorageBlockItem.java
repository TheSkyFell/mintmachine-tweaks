package net.p3pp3rf1y.sophisticatedstorage.item;

import java.util.Optional;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.common.extensions.IDataComponentHolderExtension;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public class WoodStorageBlockItem extends StorageBlockItem {
    public WoodStorageBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public static Optional<WoodType> getWoodType(IDataComponentHolderExtension holder) {
        throw new AssertionError("stub");
    }

    public static ItemStack setWoodType(ItemStack stack, WoodType wood) {
        throw new AssertionError("stub");
    }
}
