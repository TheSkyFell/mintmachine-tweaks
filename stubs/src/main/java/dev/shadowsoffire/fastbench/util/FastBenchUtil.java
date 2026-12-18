package dev.shadowsoffire.fastbench.util;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Stand-in: FastWorkbench 9.1.3 (MIT). Signatures only. */
public class FastBenchUtil {
    public static void slotChangedCraftingGrid(Level world, Player player, CraftingInventoryExt inv, ResultContainer result) {
        throw new UnsupportedOperationException("stub");
    }

    public static ItemStack handleShiftCraft(Player player, AbstractContainerMenu container, Slot resultSlot,
            CraftingInventoryExt craftMatrix, ResultContainer craftResult, OutputMover mover) {
        throw new UnsupportedOperationException("stub");
    }

    public interface OutputMover {
        boolean merge(AbstractContainerMenu menu, ItemStack stack);
    }
}
