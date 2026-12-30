package com.mintmachine.tweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import dev.shadowsoffire.fastbench.util.CraftingInventoryExt;
import dev.shadowsoffire.fastbench.util.FastBenchUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * FastWorkbench replaces the crafting table's and inventory grid's result update (it runs a tick later) and checks
 * the recipe again while shift-crafting, both without naming the crafting player. Named here, as for the vanilla
 * grid ({@code CraftingMenuMixin}), so {@code SovereignCraftingRecipe} can check who is crafting. Does nothing if
 * FastWorkbench isn't installed or the methods change.
 */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.fastbench.util.FastBenchUtil", remap = false)
public abstract class FastBenchUtilMixin {
    @WrapMethod(method = "slotChangedCraftingGrid", require = 0)
    private static void mintmachine_tweaks$withCraftingPlayer(Level world, Player player, CraftingInventoryExt inv,
            ResultContainer result, Operation<Void> original) {
        Player before = CommonHooks.getCraftingPlayer();
        CommonHooks.setCraftingPlayer(player);
        try {
            original.call(world, player, inv, result);
        } finally {
            CommonHooks.setCraftingPlayer(before);
        }
    }

    @WrapMethod(
            method =
                    "handleShiftCraft(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/inventory/Slot;Ldev/shadowsoffire/fastbench/util/CraftingInventoryExt;Lnet/minecraft/world/inventory/ResultContainer;Ldev/shadowsoffire/fastbench/util/FastBenchUtil$OutputMover;)Lnet/minecraft/world/item/ItemStack;",
            require = 0)
    private static ItemStack mintmachine_tweaks$shiftCraftAsPlayer(
            Player player,
            AbstractContainerMenu container,
            Slot resultSlot,
            CraftingInventoryExt craftMatrix,
            ResultContainer craftResult,
            FastBenchUtil.OutputMover mover,
            Operation<ItemStack> original) {
        Player before = CommonHooks.getCraftingPlayer();
        CommonHooks.setCraftingPlayer(player);
        try {
            return original.call(player, container, resultSlot, craftMatrix, craftResult, mover);
        } finally {
            CommonHooks.setCraftingPlayer(before);
        }
    }
}
