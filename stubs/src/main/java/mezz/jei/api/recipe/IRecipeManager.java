package mezz.jei.api.recipe;

import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

/** Stub of JEI 19.76.1.484 (only the methods the mods use). */
public interface IRecipeManager {
    Optional<RecipeType<?>> getRecipeType(ResourceLocation recipeUid);

    void hideRecipeCategory(RecipeType<?> recipeType);
}
