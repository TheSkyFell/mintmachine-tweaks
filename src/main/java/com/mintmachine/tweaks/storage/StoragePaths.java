package com.mintmachine.tweaks.storage;

import com.mintmachine.tweaks.storage.client.StorageClient;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackLinkedStorageResolver;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedstorage.block.TankItemStorageWrapper;
import net.p3pp3rf1y.sophisticatedstorage.init.ModBlocks;

/**
 * Chests, barrels, tanks and backpacks after netherite, made with Sophisticated Storage's and Backpacks' own block kinds:
 * the pack's Tech and Boss paths and the last step of its Magic path ({@link StorageMetal}). Only with both mods.
 */
public final class StoragePaths {
    private StoragePaths() {}

    public static void register(IEventBus modBus, ModContainer container, boolean client) {
        container.registerConfig(ModConfig.Type.SERVER, StorageSettings.SPEC, "mintmachine_tweaks-storage-server.toml");
        StorageContent.register(modBus);
        modBus.addListener(StoragePaths::joinBlockEntities);
        modBus.addListener(StoragePaths::capabilities);
        modBus.addListener(StoragePaths::commonSetup);
        if (client) {
            StorageClient.init(modBus);
        }
    }

    /** Our blocks keep their contents in Sophisticated's own block entities. */
    private static void joinBlockEntities(BlockEntityTypeAddBlocksEvent event) {
        event.modify(ModBlocks.CHEST_BLOCK_ENTITY_TYPE.get(), StorageContent.blocks(StorageContent.Storage::chest));
        event.modify(ModBlocks.BARREL_BLOCK_ENTITY_TYPE.get(), StorageContent.blocks(StorageContent.Storage::barrel));
        event.modify(ModBlocks.TANK_BLOCK_ENTITY_TYPE.get(), StorageContent.blocks(StorageContent.Storage::tank));
        event.modify(net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks.BACKPACK_TILE_TYPE.get(), StorageContent.blocks(StorageContent.Storage::backpack));
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        var backpacks = StorageContent.items(StorageContent.Storage::backpackItem);
        var tanks = StorageContent.items(StorageContent.Storage::tankItem);
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> TankItemStorageWrapper.getCapability(stack), tanks);
        event.registerItem(Capabilities.ItemHandler.ITEM, (stack, context) -> {
            IBackpackWrapper wrapper = wrapper(stack);
            // A backpack that was never opened has nowhere to put items yet
            return wrapper.getContentsUuid().isPresent() ? wrapper.getInventoryForInputOutput() : EmptyItemHandler.INSTANCE;
        }, backpacks);
        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, context) -> wrapper(stack).getEnergyStorage().orElse(null), backpacks);
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) ->
                net.p3pp3rf1y.sophisticatedbackpacks.Config.SERVER.itemFluidHandlerEnabled.get()
                        ? BackpackWrapper.getCapabilityFluidHandler(stack).orElse(null) : null, backpacks);
    }

    private static IBackpackWrapper wrapper(net.minecraft.world.item.ItemStack stack) {
        return BackpackLinkedStorageResolver.resolveServerCanonicalHost(stack).orElseGet(() -> BackpackWrapper.fromStack(stack));
    }

    /** Dispensers place our backpacks and cauldrons wash them, as they do Sophisticated's own: the same behaviour objects. */
    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            var model = net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems.NETHERITE_BACKPACK.get();
            var dispense = DispenserBlock.DISPENSER_REGISTRY.get(model);
            CauldronInteraction wash = CauldronInteraction.WATER.map().get(model);
            for (var backpack : StorageContent.items(StorageContent.Storage::backpackItem)) {
                if (dispense != null) {
                    DispenserBlock.registerBehavior(backpack, dispense);
                }
                if (wash != null) {
                    CauldronInteraction.WATER.map().put(backpack, wash);
                }
            }
        });
    }
}
