package com.mintmachine.tweaks.modules;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.neoforged.fml.loading.FMLPaths;

/**
 * Whether Create: Central Kitchen turns Farmer's Delight knife recipes into Mechanical Saw recipes
 * ({@code convertCuttingBoardRecipesToSawingRecipes} in its common config, true by default). Read from the file,
 * since the recipe pass runs before the game reads anything; a test can replace {@link #SAWS_KNIFE_RECIPES}.
 */
final class CentralKitchen {
    private CentralKitchen() {}

    private static final Pattern SAWING =
            Pattern.compile("(?m)^\\s*convertCuttingBoardRecipesToSawingRecipes\\s*=\\s*(true|false)");

    static BooleanSupplier SAWS_KNIFE_RECIPES = CentralKitchen::readConfig;

    private static boolean readConfig() {
        try {
            Path file = FMLPaths.CONFIGDIR.get().resolve("create_central_kitchen-common.toml");
            if (!Files.exists(file)) {
                return true; // the mod's default
            }
            Matcher m = SAWING.matcher(Files.readString(file));
            return !m.find() || Boolean.parseBoolean(m.group(1));
        } catch (IOException | RuntimeException | LinkageError e) {
            return true; // no config to read (or no FML, in a unit test): the mod's default
        }
    }
}
