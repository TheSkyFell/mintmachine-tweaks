package com.mintmachine.tweaks.compat;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * The Aether 1.5.10's Invisibility Cloak makes its wearer invisible from its accessory tick, and only that tick turns
 * it off again. Taking the cloak off stops the tick, so the player stayed invisible (no held or worn light, no worn
 * items shown) until some potion effect changed. When the cloak comes off, the player's invisibility goes back to
 * whatever their effects say ({@code mixin/AetherInvisibilityCloakMixin}). Entity flags sync to every client.
 */
public final class CloakInvisibility {
    private CloakInvisibility() {}

    /** After the cloak is unequipped: visible again unless an Invisibility effect says otherwise. */
    public static void afterUnequip(LivingEntity entity) {
        if (entity instanceof Player player && !player.level().isClientSide() && player.isInvisible()
                && !player.hasEffect(MobEffects.INVISIBILITY)) {
            player.setInvisible(false);
        }
    }
}
