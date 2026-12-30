package com.mintmachine.tweaks.compat;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipFile;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

/**
 * Lets TaCZ (Timeless and Classics Zero) load gun packs from the {@code shaderpacks} and {@code resourcepacks} folders
 * as well as its own {@code tacz} folder.
 * <p>
 * A gun pack is a CurseForge "Customization" project, so a modpack can list it in its manifest like a mod, but the
 * CurseForge app installs such files into {@code shaderpacks}, where TaCZ never looks. With this, the pack can
 * reference a gun pack from CurseForge instead of copying it into its overrides. Only zip files with a {@code
 * gunpack.meta.json} at their root count, so shader packs and resource packs in those folders are left alone. A gun
 * pack whose file name or pack name is already loaded from {@code tacz} is skipped, so a pack in both places loads
 * once.
 * <p>
 * {@code TaczGunPackLoaderMixin} calls {@link #extraPacks} after TaCZ has scanned its own folder. TaCZ's own loader
 * ({@code GunPackLoader.fromZipPath}) reads each extra zip, through reflection, so the packs load exactly as they would
 * from {@code tacz}. Pack Tweaks doesn't compile against TaCZ; without TaCZ nothing here runs.
 */
public final class TaczGunPackFolders {
    /** Folders under the game directory searched after {@code tacz}, in this order. */
    public static final List<String> FOLDERS = List.of("shaderpacks", "resourcepacks");
    private static final String META = "gunpack.meta.json";

    private TaczGunPackFolders() {
    }

    /** Created on first use, so the plain-Java tests run without Minecraft's logging on the class path. */
    private static final class Log {
        static final Logger LOGGER = LogUtils.getLogger();
    }

    /**
     * The gun packs to add to TaCZ's list from the extra folders. Empty unless {@code scanned} is the game directory's
     * {@code tacz} folder.
     *
     * @param scanned  the folder TaCZ just scanned
     * @param gameDir  the game directory
     * @param existing the packs TaCZ found there (TaCZ's {@code GunPack} records)
     */
    public static List<Object> extraPacks(Path scanned, Path gameDir, List<?> existing) {
        Path tacz = gameDir.resolve("tacz");
        if (!sameFile(scanned, tacz)) {
            return List.of();
        }
        Set<String> names = new HashSet<>();
        Set<String> files = new HashSet<>();
        for (Object pack : existing) {
            String name = packName(pack);
            if (name != null) {
                names.add(name);
            }
            Path path = packPath(pack);
            if (path != null && path.getFileName() != null) {
                files.add(path.getFileName().toString().toLowerCase(Locale.ROOT));
            }
        }
        List<Path> folders = new ArrayList<>();
        for (String folder : FOLDERS) {
            folders.add(gameDir.resolve(folder));
        }
        List<Object> added = new ArrayList<>();
        for (Path zip : gunPackZips(folders, files)) {
            Object pack = load(zip);
            if (pack == null) {
                continue;
            }
            String name = packName(pack);
            if (name != null && !names.add(name)) {
                Log.LOGGER.info("Pack Tweaks: skipped gun pack {}: a pack named {} is already loaded", zip, name);
                continue;
            }
            Log.LOGGER.info("Pack Tweaks: added gun pack {} from {}", zip.getFileName(), zip.getParent().getFileName());
            added.add(pack);
        }
        return added;
    }

    /**
     * The zip files in {@code folders} (in folder order, then by file name) that hold a {@code gunpack.meta.json} at
     * their root, leaving out any whose file name (any case) is in {@code skipFileNames} or was already found in an
     * earlier folder. Missing folders are skipped.
     */
    public static List<Path> gunPackZips(List<Path> folders, Set<String> skipFileNames) {
        Set<String> seen = new HashSet<>(skipFileNames);
        List<Path> result = new ArrayList<>();
        for (Path folder : folders) {
            if (!Files.isDirectory(folder)) {
                continue;
            }
            List<Path> zips = new ArrayList<>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.{zip,ZIP}")) {
                for (Path path : stream) {
                    if (Files.isRegularFile(path)) {
                        zips.add(path);
                    }
                }
            } catch (IOException e) {
                Log.LOGGER.warn("Pack Tweaks: couldn't list {} for gun packs: {}", folder, e.toString());
                continue;
            }
            zips.sort((a, b) -> a.getFileName().toString().compareToIgnoreCase(b.getFileName().toString()));
            for (Path zip : zips) {
                String key = zip.getFileName().toString().toLowerCase(Locale.ROOT);
                if (!seen.contains(key) && hasGunPackMeta(zip)) {
                    seen.add(key);
                    result.add(zip);
                }
            }
        }
        return result;
    }

    static boolean hasGunPackMeta(Path zip) {
        try (ZipFile file = new ZipFile(zip.toFile())) {
            return file.getEntry(META) != null;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean sameFile(Path a, Path b) {
        return a.toAbsolutePath().normalize().equals(b.toAbsolutePath().normalize());
    }

    private static Object load(Path zip) {
        try {
            Class<?> loader = Class.forName("com.tacz.guns.resource.GunPackLoader");
            Method fromZip = loader.getDeclaredMethod("fromZipPath", Path.class);
            fromZip.setAccessible(true);
            return fromZip.invoke(null, zip);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.LOGGER.warn("Pack Tweaks: couldn't load gun pack {} through TaCZ: {}", zip, e.toString());
            return null;
        }
    }

    private static String packName(Object pack) {
        Object value = call(pack, "name");
        return value == null ? null : value.toString();
    }

    private static Path packPath(Object pack) {
        return call(pack, "path") instanceof Path path ? path : null;
    }

    private static Object call(Object target, String method) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(method);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
