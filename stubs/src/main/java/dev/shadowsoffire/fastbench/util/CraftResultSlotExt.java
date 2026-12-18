package dev.shadowsoffire.fastbench.util;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;

/** Stand-in: FastWorkbench 9.1.3 (MIT). Signatures only. */
public class CraftResultSlotExt extends ResultSlot {
    public CraftResultSlotExt(Player player, CraftingContainer matrix, ResultContainer inv, int slotIndex, int x, int y) {
        super(player, matrix, inv, slotIndex, x, y);
        throw new UnsupportedOperationException("stub");
    }

    @Override
    public ItemStack getItem() {
        throw new UnsupportedOperationException("stub");
    }
}
