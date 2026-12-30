package com.mintmachine.tweaks.endgame;

import com.mintmachine.tweaks.PackTweaks;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;

import net.neoforged.fml.loading.FMLPaths;

/**
 * {@code config/mintmachine_tweaks/endgame.json}, read when the game starts. A missing file is written with the
 * defaults; a missing or broken value keeps its default.
 */
public final class EndgameSettings {
    private EndgameSettings() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    /** Creative recipes on servers and LAN worlds too (they always work in single player). */
    private static volatile boolean creativeRecipesInMultiplayer = false;
    /** Tell everyone on the server when someone strikes a Sovereign. */
    private static volatile boolean announce = true;

    public static boolean creativeRecipesInMultiplayer() {
        return creativeRecipesInMultiplayer;
    }

    public static boolean announce() {
        return announce;
    }

    static void load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve(PackTweaks.MOD_ID).resolve("endgame.json");
        JsonObject json = null;
        if (Files.isRegularFile(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                json = GSON.fromJson(r, JsonObject.class);
            } catch (Exception e) {
                LOGGER.error("[Endgame] Could not read {}; using the defaults", file, e);
            }
        }
        if (json != null) {
            creativeRecipesInMultiplayer = bool(json, "creative_recipes_in_multiplayer", false);
            announce = bool(json, "announce", true);
            return;
        }
        if (Files.exists(file)) {
            return;
        }
        JsonObject out = new JsonObject();
        out.addProperty(
                "_about",
                "Create: Mint & Machine - Pack Tweaks, the endgame. Striking a Sovereign opens the recipes for the"
                        + " creative items to that player. creative_recipes_in_multiplayer: they always work in single"
                        + " player; true also lets them work on a server and in a world opened to LAN (a server needs a"
                        + " restart). announce: tell everyone on the server when someone strikes a Sovereign.");
        out.addProperty("creative_recipes_in_multiplayer", false);
        out.addProperty("announce", true);
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(out, w);
            }
        } catch (IOException e) {
            LOGGER.warn("[Endgame] Could not write {}", file, e);
        }
    }

    private static boolean bool(JsonObject json, String key, boolean fallback) {
        try {
            return json.has(key) ? json.get(key).getAsBoolean() : fallback;
        } catch (Exception e) {
            LOGGER.warn("[Endgame] settings.json: {} should be true or false", key);
            return fallback;
        }
    }
}
