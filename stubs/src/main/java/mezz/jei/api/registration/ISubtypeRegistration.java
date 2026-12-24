package mezz.jei.api.registration;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Stub of JEI 19.76.1.484 (only the public signatures the mod uses). */
public interface ISubtypeRegistration {
    default void registerSubtypeInterpreter(Item item, mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter<ItemStack> interpreter) {
        throw new AssertionError("stub");
    }
}
