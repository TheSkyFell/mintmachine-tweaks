package com.mintmachine.tweaks.storage.client;

import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.storage.StorageContent;
import com.mintmachine.tweaks.storage.StorageContent.Storage;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.BuiltInModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackItemStackRenderer;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedstorage.block.BarrelBlockClientExtensions;
import net.p3pp3rf1y.sophisticatedstorage.block.LimitedBarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.client.GenericWoodStorageTintCache;
import net.p3pp3rf1y.sophisticatedstorage.client.render.ChestItemRenderer;
import net.p3pp3rf1y.sophisticatedstorage.client.render.ShulkerBoxItemRenderer;
import net.p3pp3rf1y.sophisticatedstorage.client.render.TankItemRenderer;
import net.p3pp3rf1y.sophisticatedstorage.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedstorage.item.StorageBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.item.WoodStorageBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.util.GenericWoodStorageHelper;

public final class StorageClient {
    /** Tint numbers of the painted parts in Sophisticated's barrel model. */
    private static final int BARREL_MAIN = 1000;
    private static final int BARREL_ACCENT = 1001;

    private StorageClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(StorageClient::extensions);
        modBus.addListener(StorageClient::blockColors);
        modBus.addListener(StorageClient::itemColors);
        modBus.addListener(StorageClient::tankItemModels);
        if (ModList.get().isLoaded("curios")) {
            modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(WornBackpacks::register));
        }
    }

    /** The trim of one of our chests, or null for any other block. */
    public static Material chestTrim(Block block, ChestType type) {
        String metal = StorageContent.metalOf(block, "chest");
        if (metal == null) {
            return null;
        }
        String side = type == ChestType.SINGLE ? "" : type.getSerializedName() + "_";
        return new Material(
                Sheets.CHEST_SHEET,
                ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "entity/chest/" + side + metal + "_tier"));
    }

    /** The trim of one of our shulker boxes, or null for any other block. */
    public static Material shulkerBoxTrim(Block block) {
        String metal = StorageContent.metalOf(block, "shulker_box");
        return metal == null
                ? null
                : new Material(
                        Sheets.SHULKER_SHEET,
                        ResourceLocation.fromNamespaceAndPath(
                                PackTweaks.MOD_ID, "entity/shulker_box/" + metal + "_tier"));
    }

    public static boolean isOurs(StorageContainerMenuBase<?> menu) {
        var level = Minecraft.getInstance().level;
        if (level != null
                && menu.getBlockPosition()
                        .filter(pos -> BuiltInRegistries.BLOCK
                                .getKey(level.getBlockState(pos).getBlock())
                                .getNamespace()
                                .equals(PackTweaks.MOD_ID))
                        .isPresent()) {
            return true;
        }
        ItemStack stack = menu.getStorageWrapper().getWrappedStorageStack();
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(PackTweaks.MOD_ID);
    }

    private static void extensions(RegisterClientExtensionsEvent event) {
        for (Storage storage : StorageContent.all()) {
            event.registerBlock(new BarrelBlockClientExtensions(storage.barrel().get()), storage.barrel().get());
            event.registerItem(ChestItemRenderer.getItemRenderProperties(), storage.chestItem().get());
            event.registerItem(TankItemRenderer.getItemRenderProperties(), storage.tankItem().get());
            event.registerItem(new BackpackPicture(), storage.backpackItem().get());
        }
        for (LimitedBarrelBlock barrel : StorageContent.limitedBarrels()) {
            event.registerBlock(new BarrelBlockClientExtensions(barrel), barrel);
        }
        event.registerItem(ShulkerBoxItemRenderer.getItemRenderProperties(), StorageContent.shulkerBoxItems());
    }

    private static final class BackpackPicture implements IClientItemExtensions {
        private BlockEntityWithoutLevelRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                Minecraft minecraft = Minecraft.getInstance();
                renderer = new BackpackItemStackRenderer(
                        minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
            }
            return renderer;
        }
    }

    /** Placed storage is painted by the same rules as the netherite step, so those are asked. */
    private static void blockColors(RegisterColorHandlersEvent.Block event) {
        paintAs(event, ModBlocks.NETHERITE_CHEST.get(), StorageContent.blocks(Storage::chest));
        paintAs(event, ModBlocks.NETHERITE_BARREL.get(), StorageContent.blocks(Storage::barrel));
        paintAs(event, ModBlocks.LIMITED_NETHERITE_BARREL_1.get(), StorageContent.limitedBarrels());
        paintAs(event, ModBlocks.NETHERITE_SHULKER_BOX.get(), StorageContent.shulkerBoxes());
        paintAs(
                event,
                net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks.NETHERITE_BACKPACK.get(),
                StorageContent.blocks(Storage::backpack));
    }

    private static void paintAs(RegisterColorHandlersEvent.Block event, Block example, Block[] blocks) {
        var colors = event.getBlockColors();
        var state = example.defaultBlockState();
        event.register((ours, level, pos, tint) -> colors.getColor(state, level, pos, tint), blocks);
    }

    private static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register(StorageClient::barrelColor, StorageContent.items(Storage::barrelItem));
        event.register(StorageClient::barrelColor, StorageContent.limitedBarrelItems());
        event.register(
                (stack, tint) -> tint == 0
                        ? BackpackItem.getMainColor(stack)
                        : tint == 1 ? BackpackItem.getAccentColor(stack) : -1,
                StorageContent.items(Storage::backpackItem));
    }

    private static int barrelColor(ItemStack stack, int tint) {
        if (tint != BARREL_MAIN && tint != BARREL_ACCENT) {
            return -1;
        }
        boolean main = tint == BARREL_MAIN;
        Optional<Integer> paint = main
                ? StorageBlockItem.getMainColorFromComponentHolder(stack)
                : StorageBlockItem.getAccentColorFromComponentHolder(stack);
        if (paint.isPresent()) {
            return paint.get();
        }
        // Woods of other mods have no barrel picture of their own: a plain one is tinted
        return WoodStorageBlockItem.getWoodType(stack)
                .filter(GenericWoodStorageHelper::isGenericWood)
                .map(wood -> main
                        ? GenericWoodStorageTintCache.getMainColor(wood)
                        : GenericWoodStorageTintCache.getAccentColor(wood))
                .orElse(-1);
    }

    /** A tank item is drawn by code, to show its fluid; the model only lends its angles. */
    @SuppressWarnings("deprecation")
    private static void tankItemModels(ModelEvent.ModifyBakingResult event) {
        for (Item tank : StorageContent.items(Storage::tankItem)) {
            event.getModels()
                    .computeIfPresent(
                            ModelResourceLocation.inventory(BuiltInRegistries.ITEM.getKey(tank)),
                            (location, model) -> new BuiltInModel(
                                    model.getTransforms(),
                                    model.getOverrides(),
                                    model.getParticleIcon(ModelData.EMPTY),
                                    model.usesBlockLight()));
        }
    }
}
