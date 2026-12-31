package com.mintmachine.tweaks.gear;

import com.mintmachine.tweaks.PackTweaks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.item.CompoundPartItem;
import net.silentchaos512.gear.util.GearData;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Finished Silent Gear pieces as recipe results. The pack casts armor in one go, so its casting recipes give a piece
 * that names its parts. Silent Gear works out the numbers, name and look of a piece when it is crafted, which never
 * happens here. This does it for every such recipe once a reload has brought the materials and the tags, so that the
 * casting tables, JEI and the players all get the complete piece. The recipe files leave out
 * {@code silentgear:properties} ({@code "!silentgear:properties": {}}), which marks a piece as not worked out yet.
 */
public final class FinishedGear {
    private static RecipeManager loading;

    private FinishedGear() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
                loading = event.getServerResources().getRecipeManager());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, FinishedGear::tagsUpdated);
    }

    private static void tagsUpdated(TagsUpdatedEvent event) {
        RecipeManager recipes = loading;
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD || recipes == null) {
            return;
        }
        loading = null;
        int finished = 0;
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            try {
                ItemStack shown = holder.value().getResultItem(event.getRegistryAccess());
                if (shown != null && shown.getItem() instanceof GearItem && finishResult(holder.value())) {
                    finished++;
                }
            } catch (RuntimeException | ReflectiveOperationException e) {
                PackTweaks.LOG.error("[Pack Tweaks] the gear made by {} stays unfinished", holder.id(), e);
            }
        }
        if (finished > 0) {
            PackTweaks.LOG.info("[Pack Tweaks] worked out the gear that {} recipes make", finished);
        }
    }

    /** Finishes a gear stack in place, if it isn't yet; other items are left alone. */
    public static ItemStack finish(ItemStack stack) {
        if (stack.getItem() instanceof GearItem) {
            GearData.getProperties(stack); // works them out if there are none
        }
        return stack;
    }

    /** The first material of a cast part, or of a gear item's main part; null for other items and blank ones. */
    public static ResourceLocation mainMetal(ItemStack stack) {
        ItemStack part = stack;
        if (stack.getItem() instanceof GearItem) {
            PartInstance main = GearData.getConstruction(stack).getPrimaryPart();
            part = main == null ? ItemStack.EMPTY : main.getItem();
        }
        MaterialInstance material =
                part.getItem() instanceof CompoundPartItem ? CompoundPartItem.getPrimaryMaterial(part) : null;
        return material == null ? null : material.getId();
    }

    /** Recipes only hand out copies of their result, so the stack they keep is found in their fields. */
    private static boolean finishResult(Recipe<?> recipe) throws ReflectiveOperationException {
        boolean found = false;
        for (Class<?> type = recipe.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                Object value = read(field, recipe);
                if (value instanceof ItemStack stack) {
                    found |= finish(stack).getItem() instanceof GearItem;
                } else if (value != null && holdsResult(value.getClass(), recipe.getClass())) {
                    found |= finishIn(value);
                }
            }
        }
        return found;
    }

    /** Casting mods keep the result in a small class of their own. */
    private static boolean holdsResult(Class<?> holder, Class<?> recipe) {
        return holder.getModule() == recipe.getModule() && !holder.isEnum();
    }

    private static boolean finishIn(Object holder) throws ReflectiveOperationException {
        boolean found = false;
        for (Field field : holder.getClass().getDeclaredFields()) {
            if (read(field, holder) instanceof ItemStack stack) {
                found |= finish(stack).getItem() instanceof GearItem;
            }
        }
        return found;
    }

    private static Object read(Field field, Object owner) throws ReflectiveOperationException {
        if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) {
            return null;
        }
        field.setAccessible(true);
        return field.get(owner);
    }
}
