package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.compat.WornBackpackWalk;

import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Sophisticated Backpacks shows a player's backpacks to its add-ons one by one. With Accessories' Curios layer a worn
 * backpack came up twice, from Accessories and from Curios: the backpack tab couldn't pick one and did nothing, and air
 * and mana kept in the backpack counted double. The Curios repeat is now left out ({@link WornBackpackWalk}).
 */
@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider", remap = false)
abstract class WornBackpacksMixin {
    @ModifyVariable(method = "runOnBackpacks", at = @At("HEAD"), argsOnly = true, require = 0)
    private PlayerInventoryProvider.BackpackInventorySlotConsumer mintmachine_tweaks$once(
            PlayerInventoryProvider.BackpackInventorySlotConsumer consumer) {
        WornBackpackWalk walk = new WornBackpackWalk();
        return (backpack, handlerName, identifier, slot) ->
                !walk.repeats(handlerName) && consumer.accept(backpack, handlerName, identifier, slot);
    }
}
