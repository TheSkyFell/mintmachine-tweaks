package com.mintmachine.tweaks.terrain;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.mintmachine.tweaks.PackTweaks;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Whether the pack's two optional terrain mods are switched on. Each one is switched with its own setting:
 * <ul>
 * <li>Tectonic: {@code general.mod_enabled} in {@code config/tectonic.json}. Read from Tectonic itself (MIT), which
 * also decides with it whether to load its terrain; the file is the fallback. Tectonic's own default is on.</li>
 * <li>Streams Reflowing: {@code streamDimensions} and {@code generateStreams} in
 * {@code config/streamsreflowing.properties}, its public settings file. On when it carves streams into at least one
 * dimension. Its defaults are on.</li>
 * </ul>
 */
public final class TerrainSwitches {
    public static final String TECTONIC = "tectonic";
    public static final String STREAMS = "streamsreflowing";
    private static final Pattern MOD_ENABLED = Pattern.compile("\"mod_enabled\"\\s*:\\s*(true|false)");

    private TerrainSwitches() {}

    public static boolean tectonicInstalled() {
        return ModList.get().isLoaded(TECTONIC);
    }

    public static boolean streamsInstalled() {
        return ModList.get().isLoaded(STREAMS);
    }

    /** True when Tectonic is installed and switched on. */
    public static boolean tectonicOn() {
        if (!tectonicInstalled()) {
            return false;
        }
        try {
            Object holder = Class.forName("dev.worldgen.tectonic.Tectonic").getField("CONFIG").get(null);
            Object state = holder.getClass().getMethod("getState").invoke(holder);
            return (Boolean) state.getClass().getMethod("enabled").invoke(state);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            PackTweaks.LOG.warn(
                    "Terrain: couldn't ask Tectonic whether it's on ({}); reading config/tectonic.json", e.toString());
        }
        Path file = FMLPaths.CONFIGDIR.get().resolve("tectonic.json");
        try {
            Matcher m = MOD_ENABLED.matcher(Files.readString(file, StandardCharsets.UTF_8));
            return !m.find() || Boolean.parseBoolean(m.group(1));
        } catch (IOException e) {
            return true;
        }
    }

    /** True when Streams Reflowing is installed and carves streams into at least one dimension. */
    public static boolean streamsOn() {
        if (!streamsInstalled()) {
            return false;
        }
        Properties p = new Properties();
        Path file = FMLPaths.CONFIGDIR.get().resolve("streamsreflowing.properties");
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            return true;
        }
        boolean streams = !"false".equalsIgnoreCase(p.getProperty("generateStreams", "true").trim());
        String dimensions = p.getProperty("streamDimensions", "minecraft:overworld").trim();
        return streams && !dimensions.isEmpty();
    }
}
