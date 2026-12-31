package mezz.jei.api.runtime;

import mezz.jei.api.helpers.IJeiHelpers;

/** Stub of JEI 19.76.1.484 (only the methods the mods use). */
public interface IJeiRuntime {
    mezz.jei.api.recipe.IRecipeManager getRecipeManager();

    IIngredientManager getIngredientManager();

    IJeiHelpers getJeiHelpers();
}
