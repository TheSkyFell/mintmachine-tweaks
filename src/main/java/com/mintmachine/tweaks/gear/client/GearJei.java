package com.mintmachine.tweaks.gear.client;

import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.gear.FinishedGear;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.List;

/** Lists gear built with Silent Gear, and its parts, by their metal: see {@link GearCatalogue}. */
@JeiPlugin
public final class GearJei implements IModPlugin {
    private static final ISubtypeInterpreter<ItemStack> BY_METAL = new ISubtypeInterpreter<>() {
        @Override
        public Object getSubtypeData(ItemStack stack, UidContext context) {
            return FinishedGear.mainMetal(stack);
        }

        @Override
        public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
            return String.valueOf(getSubtypeData(stack, context));
        }
    };

    private GearCatalogue catalogue;

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "built_gear");
    }

    private static boolean isOff() {
        return !ModList.get().isLoaded("silentgear");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (isOff()) {
            return;
        }
        for (Item item : BuiltInRegistries.ITEM) {
            if (GearCatalogue.isGearOrPart(item)) {
                registration.registerSubtypeInterpreter(item, BY_METAL);
            }
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (isOff() || Minecraft.getInstance().level == null) {
            return;
        }
        long start = System.nanoTime();
        catalogue = GearCatalogue.of(Minecraft.getInstance().level);
        registration.addRecipes(RecipeTypes.CRAFTING, catalogue.recipes());
        PackTweaks.LOG.info("[Pack Tweaks] {} pieces of gear and parts, {} recipes for JEI ({} ms)",
                catalogue.items().size(), catalogue.recipes().size(), (System.nanoTime() - start) / 1_000_000);
    }

    /** Listed this late because JEI makes an anvil page for every enchantment on every item it knows before. */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        if (catalogue == null) {
            return;
        }
        List<ItemStack> examples = runtime.getIngredientManager().getAllIngredients(VanillaTypes.ITEM_STACK).stream()
                .filter(catalogue::replaces).toList();
        runtime.getIngredientManager().addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, catalogue.items());
        if (!examples.isEmpty()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, examples);
        }
        // one recipe a shape, with an example of no real metal: the ones above are in its place
        runtime.getRecipeManager().getRecipeType(ResourceLocation.fromNamespaceAndPath("silentgear", "gear_crafting"))
                .ifPresent(runtime.getRecipeManager()::hideRecipeCategory);
        catalogue = null;
    }
}
