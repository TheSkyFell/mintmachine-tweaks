package com.mintmachine.tweaks.compat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mintmachine.tweaks.PackTweaks;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IStackHelper;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * Hides TaCZ items that no recipe makes from JEI (owner, 2026-12-20: "hide the uncraftable items from tacz in jei").
 * TaCZ lists every gun, round, attachment and ammo box of every gun pack, each as its own JEI entry (by GunId, AmmoId,
 * AttachmentId, box level). The pack makes only Create Armorer's guns and a few dozen attachments, so most entries
 * can't be had. An entry stays when some recipe's result is the same JEI entry, so turning recipes back on (the
 * firearms customisation script, {@code /firearms blastingprotocol on}) brings their items back after the reload.
 * Off with {@code "jei_hide_uncraftable": false} in {@code config/mintmachine_tweaks/firearms.json}. TaCZ's creative
 * tab and {@code /give} are untouched.
 */
@JeiPlugin
public final class TaczJeiHide implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "tacz_hide_uncraftable");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        if (!FirearmsSettings.isOn("jei_hide_uncraftable")) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        try {
            IStackHelper helper = runtime.getJeiHelpers().getStackHelper();
            Set<Object> made = new HashSet<>();
            int recipes = 0;
            for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
                ItemStack result;
                try {
                    result = holder.value().getResultItem(level.registryAccess());
                } catch (RuntimeException e) {
                    continue;
                }
                if (result != null && !result.isEmpty() && isTacz(result)) {
                    made.add(helper.getUidForStack(result, UidContext.Ingredient));
                    recipes++;
                }
            }
            IIngredientManager ingredients = runtime.getIngredientManager();
            List<ItemStack> hide = new ArrayList<>();
            Collection<ItemStack> all = ingredients.getAllIngredients(VanillaTypes.ITEM_STACK);
            for (ItemStack stack : all) {
                if (isTacz(stack) && !made.contains(helper.getUidForStack(stack, UidContext.Ingredient))) {
                    hide.add(stack);
                }
            }
            if (!hide.isEmpty()) {
                ingredients.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hide);
            }
            PackTweaks.LOG.info(
                    "[Pack Tweaks] JEI: hid {} TaCZ entries that no recipe makes ({} recipes make TaCZ items)",
                    hide.size(),
                    recipes);
        } catch (RuntimeException e) {
            PackTweaks.LOG.warn("[Pack Tweaks] JEI: could not hide uncraftable TaCZ entries", e);
        }
    }

    private static boolean isTacz(ItemStack stack) {
        return "tacz".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
    }
}
