package com.mintmachine.tweaks.gear.client;

import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.gear.FinishedGear;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.item.CompoundPartItem;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Every part and every piece of gear that can be made here, metal by metal, for JEI. Silent Gear shows one recipe for
 * each shape, with an example of no real metal, so a search for "iron pickaxe" found nothing.
 */
final class GearCatalogue {
    /** By item, then by metal or wood. */
    private final Map<Item, Map<ResourceLocation, ItemStack>> stacks = new LinkedHashMap<>();
    private final List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();

    /** Reads the recipes the server sent: what they make of a real material is what can be made. */
    static GearCatalogue of(Level level) {
        GearCatalogue all = new GearCatalogue();
        HolderLookup.Provider registries = level.registryAccess();
        for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
            all.add(resultOf(holder, registries));
        }
        for (RecipeHolder<CraftingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            CraftingRecipe recipe = holder.value();
            if (!recipe.getIngredients().isEmpty() && resultOf(holder, registries).getItem() instanceof GearItem) {
                all.build(recipe, level);
            }
        }
        return all;
    }

    private static ItemStack resultOf(RecipeHolder<?> holder, HolderLookup.Provider registries) {
        try {
            ItemStack result = holder.value().getResultItem(registries);
            return result == null ? ItemStack.EMPTY : result;
        } catch (RuntimeException e) {
            return ItemStack.EMPTY; // a recipe whose result depends on its inputs
        }
    }

    private void add(ItemStack made) {
        ResourceLocation material = realMaterial(made);
        if (material != null) {
            stacks.computeIfAbsent(made.getItem(), i -> new TreeMap<>())
                    .putIfAbsent(material, FinishedGear.finish(made.copyWithCount(1)));
        }
    }

    /** Puts one piece of gear together for each metal its head is cast from, with a stick and string. */
    private void build(CraftingRecipe recipe, Level level) {
        List<Ingredient> parts = recipe.getIngredients();
        Item head = Stream.of(parts.getFirst().getItems()).map(ItemStack::getItem).findFirst().orElse(Items.AIR);
        for (Map.Entry<ResourceLocation, ItemStack> cast : List.copyOf(of(head).entrySet())) {
            List<ItemStack> grid = new ArrayList<>(List.of(cast.getValue()));
            NonNullList<Ingredient> shown = NonNullList.create();
            shown.add(Ingredient.of(cast.getValue()));
            for (Ingredient part : parts.subList(1, parts.size())) {
                boolean handle = part.test(new ItemStack(Items.STICK));
                grid.add(new ItemStack(handle ? Items.STICK : Items.STRING));
                shown.add(handle ? handles(part) : part);
            }
            CraftingInput input = CraftingInput.of(grid.size(), 1, grid);
            if (recipe.matches(input, level)) {
                ItemStack gear = recipe.assemble(input, level.registryAccess());
                add(gear);
                String path = "built_gear/" + BuiltInRegistries.ITEM.getKey(gear.getItem()).getPath() + "/"
                        + cast.getKey().getPath();
                recipes.add(new RecipeHolder<>(
                        ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, path),
                        new ShapelessRecipe("", CraftingBookCategory.EQUIPMENT, gear, shown)));
            }
        }
    }

    /** A stick, or a handle of any wood. */
    private Ingredient handles(Ingredient part) {
        return Ingredient.of(Stream.concat(
                Stream.of(new ItemStack(Items.STICK)),
                stacks.values().stream().flatMap(m -> m.values().stream()).filter(part)));
    }

    private Map<ResourceLocation, ItemStack> of(Item item) {
        return stacks.getOrDefault(item, Map.of());
    }

    Collection<ItemStack> items() {
        return stacks.values().stream().flatMap(m -> m.values().stream()).toList();
    }

    List<RecipeHolder<CraftingRecipe>> recipes() {
        return recipes;
    }

    /** Silent Gear's own blank parts and example gear, of which the catalogue has the real ones. */
    boolean replaces(ItemStack stack) {
        return stacks.containsKey(stack.getItem()) && realMaterial(stack) == null;
    }

    static boolean isGearOrPart(Item item) {
        return item instanceof GearItem || item instanceof CompoundPartItem;
    }

    /** The pack turns all of Silent Gear's own materials off. */
    private static ResourceLocation realMaterial(ItemStack stack) {
        ResourceLocation material = isGearOrPart(stack.getItem()) ? FinishedGear.mainMetal(stack) : null;
        return material == null || material.getNamespace().equals("silentgear") ? null : material;
    }
}
