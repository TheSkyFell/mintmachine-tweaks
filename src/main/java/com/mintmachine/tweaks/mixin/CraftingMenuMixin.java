package com.mintmachine.tweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * The crafting table and the inventory grid work out their result here, for a known player, but the recipe never
 * hears who. NeoForge already names the crafting player while the result is taken; this names them while it is
 * worked out too, so {@code SovereignCraftingRecipe} can check them (FastWorkbench's own update: {@code
 * FastBenchUtilMixin}). The previous value is put back afterwards.
 */
@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
    @WrapMethod(method = "slotChangedCraftingGrid")
    private static void mintmachine_tweaks$withCraftingPlayer(AbstractContainerMenu menu, Level level, Player player,
            CraftingContainer craftSlots, ResultContainer resultSlots, RecipeHolder<CraftingRecipe> recipe,
            Operation<Void> original) {
        Player before = CommonHooks.getCraftingPlayer();
        CommonHooks.setCraftingPlayer(player);
        try {
            original.call(menu, level, player, craftSlots, resultSlots, recipe);
        } finally {
            CommonHooks.setCraftingPlayer(before);
        }
    }
}
