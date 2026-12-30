package com.mintmachine.tweaks.compat;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.PackTweaks;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.slf4j.Logger;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.ReloadCommand;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Firearms switches for server operators, as the {@code /firearms} command (permission level 2):
 * <ul>
 * <li>{@code /firearms}: shows the switches.</li>
 * <li>{@code /firearms blockbreaking on|off}: TaCZ's {@code ExplosiveAmmoDestroysBlock} and {@code DestroyGlass}
 * (explosive rounds and bullets breaking blocks).</li>
 * <li>{@code /firearms burning on|off}: TaCZ's {@code IgniteBlock} and {@code ExplosiveAmmoFire} (rounds and blasts
 * setting blocks alight).</li>
 * <li>{@code /firearms blastingprotocol on|off}: whether the Blasting Protocol refit can be made
 * ({@link FirearmsSettings}); reloads the data packs so the recipe appears or goes.</li>
 * </ul>
 * TaCZ reads its settings each time a round hits, so the first two take effect at once; they are saved in TaCZ's
 * {@code config/tacz-common.toml}. TaCZ is reached by reflection, so Pack Tweaks needs no TaCZ at compile time.
 * <p>
 * Also registers the recipe condition {@code mintmachine_tweaks:firearms_setting} ({@code "setting"}: a
 * {@link FirearmsSettings} switch), which holds whether or not TaCZ is installed.
 */
public final class Firearms {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String AMMO_CONFIG = "com.tacz.guns.config.common.AmmoConfig";
    private static final List<String> BLOCK_BREAKING = List.of("EXPLOSIVE_AMMO_DESTROYS_BLOCK", "DESTROY_GLASS");
    private static final List<String> BURNING = List.of("IGNITE_BLOCK", "EXPLOSIVE_AMMO_FIRE");

    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, PackTweaks.MOD_ID);

    static {
        CONDITIONS.register("firearms_setting", () -> SettingCondition.CODEC);
    }

    private Firearms() {
    }

    /** {@code {"type": "mintmachine_tweaks:firearms_setting", "setting": "blasting_protocol"}}: true while it's on. */
    public record SettingCondition(String setting) implements ICondition {
        public static final MapCodec<SettingCondition> CODEC = RecordCodecBuilder.mapCodec(
                i -> i.group(Codec.STRING.fieldOf("setting").forGetter(SettingCondition::setting))
                        .apply(i, SettingCondition::new));

        @Override
        public boolean test(IContext context) {
            return FirearmsSettings.isOn(setting);
        }

        @Override
        public MapCodec<? extends ICondition> codec() {
            return CODEC;
        }
    }

    /** Called from the mod constructor. */
    public static void register(IEventBus modBus) {
        CONDITIONS.register(modBus);
        load();
        if (ModList.get().isLoaded("tacz")) {
            NeoForge.EVENT_BUS.addListener(Firearms::onRegisterCommands);
        }
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(PackTweaks.MOD_ID).resolve("firearms.json");
    }

    private static void load() {
        Path file = file();
        JsonObject json = null;
        if (Files.isRegularFile(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                json = GSON.fromJson(r, JsonObject.class);
            } catch (Exception e) {
                LOGGER.error("[Firearms] Could not read {}; using the defaults", file, e);
            }
        }
        FirearmsSettings.read(json);
        if ((json == null && !Files.exists(file)) || (json != null && !FirearmsSettings.hasAll(json))) {
            save();
        }
    }

    private static boolean save() {
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(FirearmsSettings.write(), w);
            }
            return true;
        } catch (IOException e) {
            LOGGER.warn("[Firearms] Could not write {}", file, e);
            return false;
        }
    }

    private static ModConfigSpec.BooleanValue tacz(String field) throws ReflectiveOperationException {
        return (ModConfigSpec.BooleanValue) Class.forName(AMMO_CONFIG).getField(field).get(null);
    }

    /** "on", "off" or "partly on" for TaCZ's switches in {@code fields}; null if they can't be read. */
    private static String taczState(List<String> fields) {
        try {
            int on = 0;
            for (String f : fields) {
                if (tacz(f).get()) {
                    on++;
                }
            }
            return on == fields.size() ? "on" : on == 0 ? "off" : "partly on";
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("[Firearms] Could not read TaCZ's {}: {}", fields, e.toString());
            return null;
        }
    }

    private static boolean setTacz(List<String> fields, boolean on) {
        try {
            for (String f : fields) {
                ModConfigSpec.BooleanValue v = tacz(f);
                v.set(on);
                v.save();
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("[Firearms] Could not change TaCZ's {}: {}", fields, e.toString());
            return false;
        }
    }

    private static String word(String state) {
        return state == null ? "unknown" : state;
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("firearms")
                .requires(s -> s.hasPermission(2))
                .executes(c -> status(c.getSource()))
                .then(switchNode("blockbreaking", on -> taczSwitch(on, BLOCK_BREAKING,
                        "Explosive rounds and bullets now break blocks: explosions where a round or refit asks for it,"
                                + " bullets on glass.",
                        "Explosive rounds and bullets no longer break blocks.")))
                .then(switchNode("burning", on -> taczSwitch(on, BURNING,
                        "Rounds and blasts now set blocks alight.",
                        "Rounds and blasts no longer set blocks alight.")))
                .then(switchNode("blastingprotocol", Firearms::blastingProtocol)));
    }

    private record Result(boolean ok, String message) {}

    private static LiteralArgumentBuilder<CommandSourceStack> switchNode(
            String name, Function<Boolean, Result> action) {
        LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal(name);
        for (boolean on : new boolean[] {true, false}) {
            node.then(Commands.literal(on ? "on" : "off").executes(c -> {
                Result r = action.apply(on);
                if (r.ok()) {
                    c.getSource().sendSuccess(() -> Component.literal(r.message()), true);
                    if (name.equals("blastingprotocol")) {
                        ReloadCommand.reloadPacks(c.getSource().getServer().getPackRepository().getSelectedIds(),
                                c.getSource());
                    }
                    return 1;
                }
                c.getSource().sendFailure(Component.literal(r.message()));
                return 0;
            }));
        }
        return node;
    }

    private static Result taczSwitch(boolean on, List<String> fields, String onText, String offText) {
        return setTacz(fields, on) ? new Result(true, on ? onText : offText)
                : new Result(false, "Couldn't change TaCZ's settings; see the log.");
    }

    private static Result blastingProtocol(boolean on) {
        FirearmsSettings.set("blasting_protocol", on);
        if (!save()) {
            return new Result(false, "Couldn't save config/" + PackTweaks.MOD_ID + "/firearms.json; see the log.");
        }
        String text = on ? "The Blasting Protocol refit can now be made. Reloading data..."
                : "The Blasting Protocol refit can no longer be made. Reloading data...";
        if (on && !"on".equals(taczState(BLOCK_BREAKING))) {
            text += " It only breaks blocks while /firearms blockbreaking is on.";
        }
        return new Result(true, text);
    }

    private static int status(CommandSourceStack source) {
        String text = "Firearms: block breaking " + word(taczState(BLOCK_BREAKING))
                + ", burning " + word(taczState(BURNING))
                + ", Blasting Protocol " + (FirearmsSettings.isOn("blasting_protocol") ? "on" : "off")
                + ". Change with /firearms blockbreaking|burning|blastingprotocol on|off.";
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
