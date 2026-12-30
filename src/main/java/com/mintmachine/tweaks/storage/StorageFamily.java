package com.mintmachine.tweaks.storage;

import com.mintmachine.tweaks.PackTweaks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.p3pp3rf1y.sophisticatedstorage.block.BarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.LimitedBarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ShulkerBoxBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlock;

/**
 * All the storage of one step, of any mod: the ids share the metal's name. Botania's steps are half Botania's, half
 * ours ({@link StorageMetal#isBotanias()}).
 */
public record StorageFamily(String namespace, String metal) {
    static final StorageFamily NETHERITE = new StorageFamily("sophisticatedstorage", "netherite");
    static final StorageFamily MANASTEEL = new StorageFamily("botania", "manasteel");

    private static final String LIMITED_BARREL = "limited_barrel_";
    private static final String SHULKER_BOX = "shulker_box";

    static StorageFamily of(StorageMetal metal) {
        return new StorageFamily(metal.isBotanias() ? "botania" : PackTweaks.MOD_ID, metal.id());
    }

    /** What a block is, whichever metal it has; null if it is no storage. */
    static String kindOf(Block block) {
        return switch (block) {
            case LimitedBarrelBlock barrel -> LIMITED_BARREL + barrel.getNumberOfInventorySlots();
            case BarrelBlock barrel -> "barrel";
            case ChestBlock chest -> "chest";
            case ShulkerBoxBlock box -> SHULKER_BOX;
            case TankBlock tank -> "tank";
            default -> null;
        };
    }

    /** Kinds that Botania has none of. */
    static boolean isMissingInBotania(String kind) {
        return kind.startsWith(LIMITED_BARREL) || kind.equals(SHULKER_BOX);
    }

    /** Air if the family has no such block. */
    Block block(String kind) {
        String path = kind.startsWith(LIMITED_BARREL)
                ? "limited_" + metal + "_barrel_" + kind.substring(LIMITED_BARREL.length())
                : metal + "_" + kind;
        String owner = namespace.equals("botania") && isMissingInBotania(kind) ? PackTweaks.MOD_ID : namespace;
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(owner, path));
    }

    Component title() {
        return Component.translatable("mintmachine_tweaks.storage.metal." + metal);
    }
}
