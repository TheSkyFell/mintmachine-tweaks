package net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper;

import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** Stub of Sophisticated Backpacks 3.26.27 (only the public signatures the mod uses). */
public abstract class BackpackWrapper implements IBackpackWrapper {
    public static IBackpackWrapper fromStack(ItemStack stack) {
        throw new AssertionError("stub");
    }

    public static Optional<IFluidHandlerItem> getCapabilityFluidHandler(ItemStack stack) {
        throw new AssertionError("stub");
    }
}
