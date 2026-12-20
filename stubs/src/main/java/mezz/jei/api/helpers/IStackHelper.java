package mezz.jei.api.helpers;

import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;

/** Stub of JEI 19.76.1.484 (only the methods the mods use). */
public interface IStackHelper {
    Object getUidForStack(ItemStack stack, UidContext context);
}
