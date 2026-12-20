package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.client.PonderFocus;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ponder (bundled with Create) builds its lesson screen for an item with {@code PonderUI.of(ItemStack)}, by item id
 * alone. For a TaCZ gun or round the screen is then turned to that gun's or round's own lesson ({@link PonderFocus}).
 * Client only; without Ponder the target doesn't exist and nothing applies.
 */
@Pseudo
@Mixin(targets = "net.createmod.ponder.foundation.ui.PonderUI", remap = false)
abstract class PonderUIFocusMixin {
    @Inject(method = "of(Lnet/minecraft/world/item/ItemStack;)Lnet/createmod/ponder/foundation/ui/PonderUI;",
            at = @At("RETURN"), require = 0)
    private static void mintmachine_tweaks$focus(ItemStack item, CallbackInfoReturnable<Object> cir) {
        PonderFocus.focus(cir.getReturnValue(), item);
    }
}
