package net.frostytrix.fletcherstrestle.recipe;

import java.util.Optional;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/** Fletcher's Trestle 1.21.1-2.10.1 */
public class ModularWeaponRecipe {
    public ModularWeaponRecipe(Optional<Ingredient> first, Optional<Ingredient> second, Optional<Ingredient> third, ItemStack result) {
        throw new UnsupportedOperationException();
    }

    public boolean matches(FletchingRecipeInput input, Level level) {
        throw new UnsupportedOperationException();
    }

    public ItemStack assemble(FletchingRecipeInput input, HolderLookup.Provider provider) {
        throw new UnsupportedOperationException();
    }
}
