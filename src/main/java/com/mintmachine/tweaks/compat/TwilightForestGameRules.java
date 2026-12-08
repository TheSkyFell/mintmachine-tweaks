package com.mintmachine.tweaks.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Registers Twilight Forest's game rules on the main thread. Its own {@code register()} would hand them to background
 * threads at the same time; {@code TwilightForestGameRulesMixin} skips that and passes the rules here.
 */
public final class TwilightForestGameRules {
    private static volatile Set<Supplier<GameRules.Key<?>>> deferred;

    private TwilightForestGameRules() {
    }

    /** Called from the mixin when Twilight Forest's own registration was skipped. */
    public static void defer(Set<Supplier<GameRules.Key<?>>> rules) {
        deferred = rules;
    }

    /** Called from the mod constructor when Twilight Forest is installed. */
    public static void register(IEventBus modBus) {
        modBus.addListener(TwilightForestGameRules::commonSetup);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        // Deferred work runs on the main thread, one task at a time, after the parallel setup listeners
        event.enqueueWork(TwilightForestGameRules::registerNow);
    }

    static void registerNow() {
        Set<Supplier<GameRules.Key<?>>> rules = deferred;
        if (rules == null) {
            return; // Twilight Forest registers its rules itself (newer versions), nothing to do
        }
        List<String> names = new ArrayList<>();
        for (Supplier<GameRules.Key<?>> rule : rules) {
            names.add(rule.get().getId());
        }
        PackTweaks.LOG.info("[Pack Tweaks] Twilight Forest game rules registered on the main thread: {}", names);
    }
}
