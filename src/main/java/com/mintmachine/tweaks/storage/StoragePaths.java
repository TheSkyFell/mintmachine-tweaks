package com.mintmachine.tweaks.storage;

import com.mintmachine.tweaks.storage.client.StorageClient;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackLinkedStorageResolver;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedstorage.block.TankItemStorageWrapper;
import net.p3pp3rf1y.sophisticatedstorage.init.ModBlocks;

/**
 * Chests, barrels, limited barrels, shulker boxes, tanks and backpacks after netherite, made with Sophisticated
 * Storage's and Backpacks' own block kinds: the pack's Tech and Boss paths and the last step of its Magic path ({@link
 * StorageMetal}). Only with both mods.
 */
public final class StoragePaths {
    private StoragePaths() {}

    public static void register(IEventBus modBus, ModContainer container, boolean client) {
        container.registerConfig(ModConfig.Type.SERVER, StorageSettings.SPEC, "mintmachine_tweaks-storage-server.toml");
        StorageContent.register(modBus);
        modBus.addListener(StoragePaths::joinBlockEntities);
        modBus.addListener(StoragePaths::capabilities);
        modBus.addListener(StoragePaths::afterSetup);
        NeoForge.EVENT_BUS.addListener(BotaniaUpgradeItems::use);
        if (client) {
            StorageClient.init(modBus);
        }
    }

    /** Our blocks keep their contents in Sophisticated's own block entities. */
    private static void joinBlockEntities(BlockEntityTypeAddBlocksEvent event) {
        event.modify(ModBlocks.CHEST_BLOCK_ENTITY_TYPE.get(), StorageContent.blocks(StorageContent.Storage::chest));
        event.modify(ModBlocks.BARREL_BLOCK_ENTITY_TYPE.get(), StorageContent.blocks(StorageContent.Storage::barrel));
        event.modify(ModBlocks.LIMITED_BARREL_BLOCK_ENTITY_TYPE.get(), StorageContent.limitedBarrels());
        event.modify(ModBlocks.SHULKER_BOX_BLOCK_ENTITY_TYPE.get(), StorageContent.shulkerBoxes());
        event.modify(ModBlocks.TANK_BLOCK_ENTITY_TYPE.get(), StorageContent.blocks(StorageContent.Storage::tank));
        event.modify(
                net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks.BACKPACK_TILE_TYPE.get(),
                StorageContent.blocks(StorageContent.Storage::backpack));
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        var backpacks = StorageContent.items(StorageContent.Storage::backpackItem);
        var tanks = StorageContent.items(StorageContent.Storage::tankItem);
        event.registerItem(
                Capabilities.FluidHandler.ITEM, (stack, context) -> TankItemStorageWrapper.getCapability(stack), tanks);
        event.registerItem(
                Capabilities.ItemHandler.ITEM,
                (stack, context) -> {
                    IBackpackWrapper wrapper = wrapper(stack);
                    // A backpack that was never opened has nowhere to put items yet
                    return wrapper.getContentsUuid().isPresent()
                            ? wrapper.getInventoryForInputOutput()
                            : EmptyItemHandler.INSTANCE;
                },
                backpacks);
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, context) -> wrapper(stack).getEnergyStorage().orElse(null),
                backpacks);
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) ->
                Config.SERVER.itemFluidHandlerEnabled.get()
                        ? BackpackWrapper.getCapabilityFluidHandler(stack).orElse(null) : null, backpacks);
    }

    private static IBackpackWrapper wrapper(ItemStack stack) {
        return BackpackLinkedStorageResolver.resolveServerCanonicalHost(stack)
                .orElseGet(() -> BackpackWrapper.fromStack(stack));
    }

    /**
     * Dispensers place our backpacks and shulker boxes, and cauldrons wash dyed storage, as they do Sophisticated's
     * own. After every mod's setup, because Sophisticated and its Create add-on set these up in theirs.
     */
    private static void afterSetup(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            behaveLike(ModItems.NETHERITE_BACKPACK.get(), StorageContent.items(StorageContent.Storage::backpackItem));
            behaveLike(
                    ModBlocks.NETHERITE_CHEST.get().asItem(), StorageContent.items(StorageContent.Storage::chestItem));
            behaveLike(
                    ModBlocks.NETHERITE_BARREL.get().asItem(),
                    StorageContent.items(StorageContent.Storage::barrelItem));
            behaveLike(ModBlocks.LIMITED_NETHERITE_BARREL_1.get().asItem(), StorageContent.limitedBarrelItems());
            behaveLike(ModBlocks.NETHERITE_SHULKER_BOX.get().asItem(), StorageContent.shulkerBoxItems());
            if (ModList.get().isLoaded("create")) {
                MovingChests.register();
            }
        });
    }

    /** Gives items the very same behaviour objects as the example's. */
    private static void behaveLike(Item example, Item[] ours) {
        var dispense = DispenserBlock.DISPENSER_REGISTRY.get(example);
        CauldronInteraction wash = CauldronInteraction.WATER.map().get(example);
        for (Item item : ours) {
            if (dispense != null) {
                DispenserBlock.registerBehavior(item, dispense);
            }
            if (wash != null) {
                CauldronInteraction.WATER.map().put(item, wash);
            }
        }
    }
}
