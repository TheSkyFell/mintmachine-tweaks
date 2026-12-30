package com.mintmachine.tweaks.mixin;

import java.util.Optional;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.neoforged.neoforge.common.ItemAbilities;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Loot tables of some 30 mods ask for the item minecraft:shears by name (leaves, vines, wild crops), and the pack makes
 * shears from parts. Any other working shears pass such a check when plain ones with the same enchantments would.
 */
@Mixin(MatchTool.class)
public abstract class MatchToolShearsMixin {
    @Shadow
    @Final
    private Optional<ItemPredicate> predicate;

    @Inject(
            method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z",
            at = @At("RETURN"),
            cancellable = true)
    private void mintmachine$anyShears(LootContext context, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || predicate.isEmpty()) {
            return;
        }
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        if (tool != null
                && tool.getItem() instanceof ShearsItem
                && !tool.is(Items.SHEARS)
                && tool.canPerformAction(ItemAbilities.SHEARS_DIG)
                && predicate.get().test(tool.transmuteCopy(Items.SHEARS, 1))) {
            cir.setReturnValue(true);
        }
    }
}
