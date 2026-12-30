package com.mintmachine.tweaks.compat;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * Botania's Invisibility Cloak gives Invisibility while worn and means to take it away when the cloak comes off or
 * runs out of mana. It marks its effect with amplifier -42 and only removes an effect with that amplifier, but since
 * Minecraft 1.20.5 an effect's amplifier is clamped to 0-255, so the mark became 0 and the effect was never removed:
 * the wearer kept Invisibility for Integer.MAX_VALUE ticks (about 29,826 hours) after taking the cloak off.
 * {@code mixin/BotaniaInvisibilityCloakMixin} makes the cloak's effect infinite instead (shown as infinite) and calls
 * {@link #afterUnequip} once Botania's own removal has run.
 */
public final class BotaniaCloakEffect {
    /**
     * Longer than any potion or beacon gives: only the cloak's own renewals (Integer.MAX_VALUE ticks) last this long.
     */
    static final int CLOAK_LENGTH = 1_000_000_000;

    private BotaniaCloakEffect() {}

    /**
     * Whether an Invisibility effect is the cloak's: ambient (as the cloak gives it) and either infinite (this pack)
     * or longer than anything but the cloak gives (left over from before this fix).
     */
    public static boolean isCloakEffect(boolean ambient, boolean infinite, int duration) {
        return ambient && (infinite || duration > CLOAK_LENGTH);
    }

    /** After the cloak comes off (or runs dry): take away the cloak's Invisibility, and only the cloak's. */
    public static void afterUnequip(LivingEntity entity) {
        if (entity.level().isClientSide()) {
            return;
        }
        MobEffectInstance effect = entity.getEffect(MobEffects.INVISIBILITY);
        if (effect != null && isCloakEffect(effect.isAmbient(), effect.isInfiniteDuration(), effect.getDuration())) {
            entity.removeEffect(MobEffects.INVISIBILITY);
        }
    }
}
