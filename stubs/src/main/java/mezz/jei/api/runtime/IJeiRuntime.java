package mezz.jei.api.runtime;

import mezz.jei.api.helpers.IJeiHelpers;

/** Stub of JEI 19.76.1.484 (only the methods the mods use). */
public interface IJeiRuntime {
    IIngredientManager getIngredientManager();

    IJeiHelpers getJeiHelpers();
}
