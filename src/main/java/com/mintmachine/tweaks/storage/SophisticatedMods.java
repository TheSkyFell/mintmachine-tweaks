package com.mintmachine.tweaks.storage;

import java.util.stream.Stream;
import net.neoforged.fml.loading.LoadingModList;

/**
 * Whether the mods the storage is made with are there. Mixins ask before the game's classes may load, so nothing else
 * goes in here.
 */
public final class SophisticatedMods {
    private SophisticatedMods() {}

    public static boolean areInstalled() {
        return Stream.of("sophisticatedcore", "sophisticatedstorage", "sophisticatedbackpacks")
                .allMatch(mod -> LoadingModList.get().getModFileById(mod) != null);
    }
}
