package com.mintmachine.tweaks.mixin;

import java.util.Set;
import java.util.function.Supplier;

import com.mintmachine.tweaks.compat.TwilightForestGameRules;

import net.minecraft.world.level.GameRules;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Twilight Forest 4.8.3345 and older register their three game rules on background threads, all at once, into
 * vanilla's game rule map, which isn't thread-safe; now and then one of them fails (a NullPointerException in
 * {@code TreeMap.put}) and Twilight Forest crashes later when it uses that rule. Its {@code register()} is skipped
 * here and {@link TwilightForestGameRules} registers the same rules on the main thread in common setup instead, as
 * Twilight Forest itself does since its 2026-08-07 fix. Newer versions have {@code register(FMLCommonSetupEvent)}
 * instead, so this injection finds nothing there and does nothing.
 */
@Pseudo
@Mixin(targets = "twilightforest.init.TFGameRules", remap = false)
abstract class TwilightForestGameRulesMixin {
    @Shadow
    @Final
    private static Set<Supplier<GameRules.Key<?>>> GAME_RULES;

    @Inject(method = "register()V", at = @At("HEAD"), cancellable = true, require = 0)
    private static void mintmachine_tweaks$registerLater(CallbackInfo ci) {
        TwilightForestGameRules.defer(GAME_RULES);
        ci.cancel();
    }
}
