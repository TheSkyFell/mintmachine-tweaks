package com.mintmachine.tweaks.storage;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.p3pp3rf1y.sophisticatedstorage.item.BarrelBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.item.ChestBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.item.StorageBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.item.WoodStorageBlockItem;

/**
 * Chest and barrel items. A stack that names neither a wood nor colours (from a command, say) gets a wood, so that it
 * has a picture.
 */
final class WoodenItems {
    static final WoodType FALLBACK_WOOD = WoodType.OAK;

    private WoodenItems() {}

    private static void giveWood(ItemStack stack) {
        boolean painted = StorageBlockItem.getMainColorFromComponentHolder(stack).isPresent()
                && StorageBlockItem.getAccentColorFromComponentHolder(stack).isPresent();
        if (!painted && WoodStorageBlockItem.getWoodType(stack).isEmpty()) {
            WoodStorageBlockItem.setWoodType(stack, FALLBACK_WOOD);
        }
    }

    static final class Chest extends ChestBlockItem {
        Chest(Block block, Properties properties) {
            super(block, properties);
        }

        @Override
        public void verifyComponentsAfterLoad(ItemStack stack) {
            super.verifyComponentsAfterLoad(stack);
            giveWood(stack);
        }
    }

    static final class Barrel extends BarrelBlockItem {
        Barrel(Block block, Properties properties) {
            super(block, properties);
        }

        @Override
        public void verifyComponentsAfterLoad(ItemStack stack) {
            super.verifyComponentsAfterLoad(stack);
            giveWood(stack);
        }
    }
}
