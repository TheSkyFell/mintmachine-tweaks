package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Stub of Sophisticated Backpacks 3.26.27 (only the public signatures the mod uses). */
public class BackpackItem extends Item {
    public BackpackItem(IntSupplier slots, IntSupplier upgradeSlots, Supplier<BackpackBlock> block, UnaryOperator<Item.Properties> properties) {
        super(new Item.Properties());
        throw new AssertionError("stub");
    }

    public static int getMainColor(ItemStack backpack) {
        throw new AssertionError("stub");
    }

    public static int getAccentColor(ItemStack backpack) {
        throw new AssertionError("stub");
    }

    public void addCreativeTabItems(Consumer<ItemStack> output) {
        throw new AssertionError("stub");
    }
}
