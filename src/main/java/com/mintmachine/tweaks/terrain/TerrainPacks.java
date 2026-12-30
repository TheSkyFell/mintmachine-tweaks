package com.mintmachine.tweaks.terrain;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Lets the rest of the pack follow the two terrain switches ({@link TerrainSwitches}). Both mods ship switched off,
 * and with both off the world generates as it would without them. Two built-in data packs, each always on while it's
 * offered, decided once at start-up (the switches need a restart):
 * <ul>
 * <li>{@code classic_overworld}: the pack's own Overworld terrain ({@code minecraft:overworld} noise settings), offered
 * while Tectonic is off or not installed. With Tectonic on it would replace Tectonic's terrain, so it stays out.</li>
 * <li>{@code streams_off}: offered while Streams Reflowing is installed but off. It puts Minecraft's water and lava
 * springs back (Streams Reflowing turns them into no-ops whatever its settings, as its streams take their place) and
 * turns its five biome modifiers into no-ops, so the other features in those biomes keep the places they'd have
 * without it.</li>
 * </ul>
 */
public final class TerrainPacks {
    private TerrainPacks() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(TerrainPacks::addPacks);
    }

    private static void addPacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        boolean tectonic = TerrainSwitches.tectonicOn();
        boolean streamsInstalled = TerrainSwitches.streamsInstalled();
        boolean streams = TerrainSwitches.streamsOn();
        PackTweaks.LOG.info("Terrain: Tectonic {}, Streams Reflowing {}",
                !TerrainSwitches.tectonicInstalled() ? "not installed" : tectonic ? "on" : "off",
                !streamsInstalled ? "not installed" : streams ? "on" : "off");
        if (!tectonic) {
            add(event, "classic_overworld", "Mint & Machine: the pack's Overworld terrain (Tectonic off)");
        }
        if (streamsInstalled && !streams) {
            add(event, "streams_off", "Mint & Machine: Streams Reflowing switched off");
        }
    }

    private static void add(AddPackFindersEvent event, String name, String title) {
        Path root = ModList.get().getModFileById(PackTweaks.MOD_ID).getFile().findResource("terrain_packs", name);
        if (!Files.isDirectory(root)) {
            PackTweaks.LOG.error("Terrain: built-in pack {} is missing from the mod", name);
            return;
        }
        PackLocationInfo info = new PackLocationInfo(PackTweaks.MOD_ID + "_" + name, Component.literal(title),
                PackSource.BUILT_IN, Optional.empty());
        Pack pack = Pack.readMetaAndCreate(
                info,
                new PathPackResources.PathResourcesSupplier(root),
                PackType.SERVER_DATA,
                new PackSelectionConfig(true, Pack.Position.TOP, false));
        if (pack == null) {
            PackTweaks.LOG.error("Terrain: couldn't read built-in pack {}", name);
            return;
        }
        event.addRepositorySource(consumer -> consumer.accept(pack));
    }
}
