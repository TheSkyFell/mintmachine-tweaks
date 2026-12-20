package com.mintmachine.tweaks.mixin;

import java.util.stream.Stream;

import com.mintmachine.tweaks.compat.AbilityItems;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Farmer's Delight's item-ability ingredient (a cutting-board tool such as "any axe") lists its items by checking every
 * item in the game, for each recipe separately. The same list comes from {@link AbilityItems} here, worked out once per
 * ability. Matching ({@code test}) is unchanged. Without Farmer's Delight the target doesn't exist and nothing applies.
 */
@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.crafting.ingredient.ItemAbilityIngredient", remap = false)
abstract class FarmersDelightAbilityIngredientMixin {
    @Shadow
    @Final
    protected ItemAbility itemAbility;

    @Inject(method = "getItems()Ljava/util/stream/Stream;", at = @At("HEAD"), cancellable = true, require = 0)
    private void mintmachine_tweaks$cachedItems(CallbackInfoReturnable<Stream<ItemStack>> cir) {
        cir.setReturnValue(AbilityItems.of(itemAbility));
    }
}
