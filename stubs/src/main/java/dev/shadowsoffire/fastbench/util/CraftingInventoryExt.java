package dev.shadowsoffire.fastbench.util;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;

/** Stand-in: FastWorkbench 9.1.3 (MIT). Signatures only. */
public class CraftingInventoryExt extends TransientCraftingContainer {
    public boolean checkChanges = true;

    public CraftingInventoryExt(AbstractContainerMenu container, int width, int height) {
        super(container, width, height);
        throw new UnsupportedOperationException("stub");
    }
}
