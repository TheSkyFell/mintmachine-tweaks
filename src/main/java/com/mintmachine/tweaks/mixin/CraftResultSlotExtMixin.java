package com.mintmachine.tweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mintmachine.tweaks.mixin.ResultSlotAccessor;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * FastWorkbench's result slot shows its item only while the recipe still matches, checked each time the slot is read
 * (when the menu syncs, and when the item is taken), without naming the crafting player. Named here: the slot's own
 * player. Taking the item names the player itself but then clears it, which ended a shift-click after one craft; the
 * player named before is put back. Does nothing if FastWorkbench isn't installed or the methods change.
 */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.fastbench.util.CraftResultSlotExt", remap = false)
public abstract class CraftResultSlotExtMixin {
    @WrapMethod(method = "getItem", require = 0)
    private ItemStack mintmachine_tweaks$readAsPlayer(Operation<ItemStack> original) {
        Player before = CommonHooks.getCraftingPlayer();
        CommonHooks.setCraftingPlayer(((ResultSlotAccessor) (Object) this).mintmachine_tweaks$player());
        try {
            return original.call();
        } finally {
            CommonHooks.setCraftingPlayer(before);
        }
    }

    @WrapMethod(method = "onTake", require = 0)
    private void mintmachine_tweaks$keepCraftingPlayer(Player player, ItemStack stack, Operation<Void> original) {
        Player before = CommonHooks.getCraftingPlayer();
        try {
            original.call(player, stack);
        } finally {
            CommonHooks.setCraftingPlayer(before);
        }
    }
}
