package net.frostytrix.fletcherstrestle.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** Fletcher's Trestle 1.21.1-2.10.1 */
public record FletchingRecipeInput(ItemStack riser, ItemStack topLimb, ItemStack bottomLimb, ItemStack string) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int size() {
        throw new UnsupportedOperationException();
    }
}
