package net.p3pp3rf1y.sophisticatedbackpacks.util;

import net.minecraft.world.item.ItemStack;

/** Stub of Sophisticated Backpacks 3.26.27 (only the public signature the mods use). */
public class PlayerInventoryProvider {
    public interface BackpackInventorySlotConsumer {
        boolean accept(ItemStack backpack, String inventoryHandlerName, String identifier, int slot);
    }
}
