package com.mintmachine.tweaks.storage;

import com.mintmachine.tweaks.PackTweaks;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import net.p3pp3rf1y.sophisticatedcore.upgrades.stack.StackUpgradeItem;
import net.p3pp3rf1y.sophisticatedstorage.block.BarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankTier;
import net.p3pp3rf1y.sophisticatedstorage.item.TankBlockItem;

/** Everything the pack's storage registers: one {@link Storage} for each metal, and the items that upgrade placed storage. */
public final class StorageContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PackTweaks.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PackTweaks.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PackTweaks.MOD_ID);

    private static final Map<StorageMetal, Storage> STORAGE = new EnumMap<>(StorageMetal.class);
    private static final Map<StorageMetal, DeferredItem<StorageUpgradeItem>> UPGRADES = new EnumMap<>(StorageMetal.class);
    /** The pack leaves Botania's Manasteel step out; Manasteel storage that players already have can still go on. */
    private static final DeferredItem<StorageUpgradeItem> TO_ELEMENTIUM = upgrade(StorageFamily.ELEMENTIUM, StorageFamily.NETHERITE, StorageFamily.MANASTEEL);

    /** The blocks and items of one metal. The stack upgrade is null for a metal that has none. */
    public record Storage(
            DeferredBlock<ChestBlock> chest, DeferredItem<BlockItem> chestItem,
            DeferredBlock<BarrelBlock> barrel, DeferredItem<BlockItem> barrelItem,
            DeferredBlock<TankBlock> tank, DeferredItem<TankBlockItem> tankItem,
            DeferredBlock<BackpackBlock> backpack, DeferredItem<BackpackItem> backpackItem,
            DeferredItem<StackUpgradeItem> stackUpgrade) {}

    private static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("storage", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.mintmachine_tweaks.storage"))
            .icon(() -> STORAGE.get(StorageMetal.NOCTITE).stackUpgrade().toStack())
            .displayItems((parameters, output) -> {
                STORAGE.forEach((metal, storage) -> {
                    if (!metal.isObtainable()) {
                        return;
                    }
                    storage.chest().get().addCreativeTabItems(output::accept);
                    storage.barrel().get().addCreativeTabItems(output::accept);
                    output.accept(storage.tank());
                    storage.backpackItem().get().addCreativeTabItems(output::accept);
                    if (storage.stackUpgrade() != null) {
                        output.accept(storage.stackUpgrade());
                    }
                    output.accept(UPGRADES.get(metal));
                });
                if (ModList.get().isLoaded("botania")) {
                    output.accept(TO_ELEMENTIUM);
                }
            }).build());

    private StorageContent() {}

    static void register(IEventBus modBus) {
        for (StorageMetal metal : StorageMetal.values()) {
            STORAGE.put(metal, storage(metal));
            UPGRADES.put(metal, upgrade(StorageFamily.of(metal), metal.before()));
        }
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
    }

    private static Storage storage(StorageMetal metal) {
        String id = metal.id();
        DeferredBlock<ChestBlock> chest = BLOCKS.register(id + "_chest", () -> new ChestBlock(
                () -> StorageSettings.chestSlots(metal), () -> StorageSettings.chestUpgrades(metal), StorageMetal.BLAST_RESISTANCE));
        DeferredBlock<BarrelBlock> barrel = BLOCKS.register(id + "_barrel", () -> new BarrelBlock(
                () -> StorageSettings.chestSlots(metal), () -> StorageSettings.chestUpgrades(metal), StorageMetal.BLAST_RESISTANCE));
        DeferredBlock<TankBlock> tank = BLOCKS.register(id + "_tank", () -> new TankBlock(TankTier.valueOf(metal.name())));
        DeferredBlock<BackpackBlock> backpack = BLOCKS.register(id + "_backpack", () -> new BackpackBlock(StorageMetal.BLAST_RESISTANCE));
        return new Storage(
                chest, ITEMS.register(id + "_chest", () -> new WoodenItems.Chest(chest.get(), fireproof())),
                barrel, ITEMS.register(id + "_barrel", () -> new WoodenItems.Barrel(barrel.get(), fireproof())),
                tank, ITEMS.register(id + "_tank", () -> new TankBlockItem(tank.get(), fireproof())),
                backpack, ITEMS.register(id + "_backpack", () -> new BackpackItem(
                        () -> StorageSettings.backpackSlots(metal), () -> StorageSettings.backpackUpgrades(metal), backpack, Item.Properties::fireResistant)),
                metal.hasStackUpgrade() ? ITEMS.register(id + "_stack_upgrade", () -> new StackUpgradeItem(metal.step.stackMultiplier, NoLimit.INSTANCE)) : null);
    }

    private static DeferredItem<StorageUpgradeItem> upgrade(StorageFamily to, StorageFamily... from) {
        return ITEMS.register(from[0].metal() + "_to_" + to.metal() + "_tier_upgrade",
                () -> new StorageUpgradeItem(List.of(from), to, new Item.Properties().fireResistant()));
    }

    private static Item.Properties fireproof() {
        return new Item.Properties().fireResistant();
    }

    public static Iterable<Storage> all() {
        return STORAGE.values();
    }

    @SafeVarargs
    public static Block[] blocks(java.util.function.Function<Storage, ? extends Supplier<? extends Block>>... parts) {
        List<Block> blocks = new ArrayList<>();
        for (Storage storage : STORAGE.values()) {
            for (var part : parts) {
                blocks.add(part.apply(storage).get());
            }
        }
        return blocks.toArray(Block[]::new);
    }

    @SafeVarargs
    public static Item[] items(java.util.function.Function<Storage, ? extends Supplier<? extends Item>>... parts) {
        List<Item> items = new ArrayList<>();
        for (Storage storage : STORAGE.values()) {
            for (var part : parts) {
                items.add(part.apply(storage).get());
            }
        }
        return items.toArray(Item[]::new);
    }

    /** The metal's id for one of our blocks, or null. */
    public static String metalOf(Block block, String kind) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return id.getNamespace().equals(PackTweaks.MOD_ID) && id.getPath().endsWith("_" + kind)
                ? id.getPath().substring(0, id.getPath().length() - kind.length() - 1) : null;
    }

    /** Our stack upgrades can be used as many times as there are upgrade slots. */
    private enum NoLimit implements IUpgradeCountLimitConfig {
        INSTANCE;

        @Override
        public int getMaxUpgradesPerStorage(String storageType, ResourceLocation upgrade) {
            return Integer.MAX_VALUE;
        }

        @Override
        public int getMaxUpgradesInGroupPerStorage(String storageType, UpgradeGroup group) {
            return Integer.MAX_VALUE;
        }
    }
}
