package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TaczGunPackFoldersTest {
    @TempDir
    Path game;

    private static Path zip(Path folder, String name, String... entries) throws IOException {
        Files.createDirectories(folder);
        Path file = folder.resolve(name);
        try (OutputStream out = Files.newOutputStream(file); ZipOutputStream zip = new ZipOutputStream(out)) {
            for (String entry : entries) {
                zip.putNextEntry(new ZipEntry(entry));
                zip.write("{}".getBytes());
                zip.closeEntry();
            }
        }
        return file;
    }

    @Test
    void findsOnlyZipsWithGunPackMeta() throws IOException {
        Path shaders = game.resolve("shaderpacks");
        Path gun = zip(shaders, "Create Armorer-v1.2.0.2-for120.zip", "gunpack.meta.json", "data/x.json");
        zip(shaders, "Mintlight.zip", "shaders/composite.fsh");
        zip(shaders, "nested.zip", "inner/gunpack.meta.json");
        Files.createDirectories(shaders.resolve("Folder Shader"));
        assertEquals(List.of(gun), TaczGunPackFolders.gunPackZips(List.of(shaders), Set.of()));
    }

    @Test
    void foldersInOrderAndFileNamesOnce() throws IOException {
        Path shaders = game.resolve("shaderpacks");
        Path resources = game.resolve("resourcepacks");
        Path b = zip(shaders, "B pack.zip", "gunpack.meta.json");
        Path a = zip(shaders, "a pack.zip", "gunpack.meta.json");
        zip(resources, "A PACK.zip", "gunpack.meta.json");
        Path c = zip(resources, "c pack.zip", "gunpack.meta.json");
        assertEquals(List.of(a, b, c), TaczGunPackFolders.gunPackZips(List.of(shaders, resources), Set.of()));
    }

    @Test
    void skipsFileNamesAlreadyInTacz() throws IOException {
        Path shaders = game.resolve("shaderpacks");
        zip(shaders, "Create Armorer.zip", "gunpack.meta.json");
        assertTrue(TaczGunPackFolders.gunPackZips(List.of(shaders), Set.of("create armorer.zip")).isEmpty());
    }

    @Test
    void missingFoldersAndBrokenZips() throws IOException {
        Path shaders = game.resolve("shaderpacks");
        Files.createDirectories(shaders);
        Files.writeString(shaders.resolve("broken.zip"), "not a zip");
        assertTrue(TaczGunPackFolders.gunPackZips(List.of(game.resolve("resourcepacks"), shaders), Set.of()).isEmpty());
        assertFalse(TaczGunPackFolders.hasGunPackMeta(shaders.resolve("broken.zip")));
    }

    @Test
    void onlyAfterTheTaczFolder() throws IOException {
        zip(game.resolve("shaderpacks"), "gun.zip", "gunpack.meta.json");
        assertTrue(TaczGunPackFolders.extraPacks(game.resolve("config"), game, List.of()).isEmpty());
    }
}
