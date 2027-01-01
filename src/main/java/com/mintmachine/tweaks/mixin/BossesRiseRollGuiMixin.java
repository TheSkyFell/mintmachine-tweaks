package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.client.hud.HudTrackers;

import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Bosses'Rise's dodge counter (an icon and a number right of the hotbar) isn't drawn while the HUD's dodge lamps can
 * show the same charges ({@link HudTrackers#drawsDodgeLamps()}). Does nothing if Bosses'Rise isn't installed or the
 * method changes, and the counter comes back whenever the lamps can't read the charges.
 */
@Pseudo
@Mixin(targets = "net.unusual.block_factorys_bosses.event.ClientEvents", remap = false)
abstract class BossesRiseRollGuiMixin {
    @Inject(method = "renderGUI(Lnet/neoforged/neoforge/client/event/RenderGuiEvent$Pre;)V", at = @At("HEAD"),
            cancellable = true, require = 0)
    private static void mintmachine_tweaks$lampsInstead(RenderGuiEvent.Pre event, CallbackInfo ci) {
        if (HudTrackers.drawsDodgeLamps()) {
            ci.cancel();
        }
    }
}
