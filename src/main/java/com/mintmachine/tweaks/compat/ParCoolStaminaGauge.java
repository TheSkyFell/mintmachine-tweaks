package com.mintmachine.tweaks.compat;

import com.alrex.parcool.api.client.gui.ParCoolHUDEvent;
import com.alrex.parcool.api.client.gui.StaminaDisplayContext;
import com.mintmachine.tweaks.client.hud.HudTrackers;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;

/**
 * ParCool's stamina shown by the HUD's gauge (HudTrackers) instead of ParCool's own bar. Only touched when ParCool is
 * there. ParCool asks before drawing its bar (a cancellable event, after its own show and hide rules), so the gauge
 * appears and fades exactly when the bar would, and ParCool's settings for that still apply. Its Long Jump and Charge
 * Jump build-up (the "status indicator") comes from its other event and shows in the gauge too.
 */
public final class ParCoolStaminaGauge {
    private static final ResourceLocation INEXHAUSTIBLE = ResourceLocation.fromNamespaceAndPath("parcool", "inexhaustible");

    private static float status = -1;
    private static float oldStatus = -1;
    private static long statusTick = Long.MIN_VALUE;
    private static Holder<MobEffect> inexhaustible;
    private static boolean lookedForEffect;

    private ParCoolStaminaGauge() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ParCoolHUDEvent.Update.StatusIndicatorValue.class, e -> {
            oldStatus = status;
            // ParCool eases the value over two ticks the same way
            status = e.shouldShowIndicator() ? (e.getStatusValue() + Math.max(0, oldStatus)) / 2 : -1;
            statusTick = tick();
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, ParCoolHUDEvent.Render.Stamina.Pre.class,
                ParCoolStaminaGauge::render);
    }

    private static void render(ParCoolHUDEvent.Render.Stamina.Pre event) {
        if (!HudTrackers.showsStamina()) {
            return;
        }
        event.setCanceled(true);
        if (Minecraft.getInstance().options.hideGui) {
            return;
        }
        StaminaDisplayContext now = event.getCurrentContext();
        StaminaDisplayContext before = event.getOldContext();
        float partial = event.getPartialTick();
        double max = now.maxValue();
        float share = max > 0 ? (float) (Mth.lerp(partial, before.value(), now.value()) / max) : 1;
        float charge = tick() - statusTick <= 2 && status >= 0
                ? Mth.lerp(partial, Math.max(0, oldStatus), status)
                : 0;
        HudTrackers.drawStamina(event.getGraphics(), Mth.clamp(share, 0, 1), now.exhausted(), hasInexhaustible(),
                now.justFilled(), Mth.clamp(charge, 0, 1));
    }

    private static boolean hasInexhaustible() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        if (!lookedForEffect) {
            lookedForEffect = true;
            inexhaustible = BuiltInRegistries.MOB_EFFECT.getHolder(INEXHAUSTIBLE).orElse(null);
        }
        return inexhaustible != null && player.hasEffect(inexhaustible);
    }

    private static long tick() {
        var level = Minecraft.getInstance().level;
        return level == null ? 0 : level.getGameTime();
    }
}
