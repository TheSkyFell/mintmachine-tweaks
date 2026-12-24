package com.mintmachine.tweaks.storage;

import com.mintmachine.tweaks.PackTweaks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

/** The chest, barrel and tank of one step, of any mod: they share the start of their id. */
public record StorageFamily(String namespace, String metal) {
    static final StorageFamily NETHERITE = new StorageFamily("sophisticatedstorage", "netherite");
    static final StorageFamily MANASTEEL = new StorageFamily("botania", "manasteel");
    static final StorageFamily ELEMENTIUM = new StorageFamily("botania", "elementium");
    static final StorageFamily GAIA = new StorageFamily("botania", "gaia");

    static StorageFamily of(StorageMetal metal) {
        return new StorageFamily(PackTweaks.MOD_ID, metal.id());
    }

    /** Air if the family has no such block. */
    Block block(String kind) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(namespace, metal + "_" + kind));
    }

    Component title() {
        return Component.translatable("mintmachine_tweaks.storage.metal." + metal);
    }
}
