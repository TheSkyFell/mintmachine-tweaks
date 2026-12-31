package mezz.jei.api.registration;

import java.util.List;

import mezz.jei.api.recipe.RecipeType;

/** Stub of JEI 19.76.1.484 (only the methods the mods use). */
public interface IRecipeRegistration {
    <T> void addRecipes(RecipeType<T> recipeType, List<T> recipes);
}
