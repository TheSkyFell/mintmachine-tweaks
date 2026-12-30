package com.mintmachine.tweaks.bosses;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** {@code config/mintmachine_tweaks-bosses-server.toml}. */
final class ArenaConfig {
    static final ModConfigSpec.BooleanValue ENABLED;
    static final ModConfigSpec.DoubleValue HOURS;
    static final ModConfigSpec.ConfigValue<List<? extends String>> BOSS_HOURS;
    static final ModConfigSpec.BooleanValue COUNTDOWN;
    static final ModConfigSpec.IntValue COUNTDOWN_RANGE;
    static final ModConfigSpec.IntValue WAKE_RANGE;
    static final ModConfigSpec.IntValue WARNING;
    private static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        ENABLED = b.comment("Bosses with an arena come back there some time after they die.").define("enabled", true);
        HOURS = b.comment("Hours of server time until a boss returns. The clock runs while the server runs,",
                "whether or not anyone is near. Changing it doesn't change clocks already running.")
                .defineInRange("hours", 24.0, 0.0, 10000.0);
        BOSS_HOURS = b.comment(
                        "Other times for single bosses, as \"boss=hours\", for example",
                        "[\"cataclysm:ignis=48\", \"twilightforest:naga=6\"]. These win over the time in a boss arena"
                                + " data file.")
                .defineListAllowEmpty(
                        "boss_hours",
                        List.of(),
                        () -> "minecraft:example=24",
                        o -> o instanceof String s && ArenaRules.hoursLine(s) != null);
        COUNTDOWN = b.comment("Show the countdown floating over the arena.").define("countdown", true);
        COUNTDOWN_RANGE =
                b.comment("Blocks from which the countdown is shown.").defineInRange("countdown_range", 64, 8, 128);
        WAKE_RANGE = b.comment("Once the time is up, the boss returns when a player is this close.")
                .defineInRange("wake_range", 32, 4, 128);
        WARNING = b.comment("Seconds of warning before it does.").defineInRange("warning_seconds", 10, 0, 120);
        SPEC = b.build();
    }

    private ArenaConfig() {
    }

    static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "mintmachine_tweaks-bosses-server.toml");
    }

    static double hours(String boss, ArenaRules.Rule rule) {
        Map<String, Double> own = new HashMap<>();
        for (String line : BOSS_HOURS.get()) {
            Map.Entry<String, Double> entry = ArenaRules.hoursLine(line);
            if (entry != null) {
                own.put(entry.getKey(), entry.getValue());
            }
        }
        Double hours = own.get(boss);
        return hours != null ? hours : rule.hours() != null ? rule.hours() : HOURS.get();
    }
}
