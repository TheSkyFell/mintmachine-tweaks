package com.mintmachine.tweaks.storage;

import com.mintmachine.tweaks.PackTweaks;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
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
import net.p3pp3rf1y.sophisticatedstorage.block.LimitedBarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ShulkerBoxBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankTier;
import net.p3pp3rf1y.sophisticatedstorage.item.ShulkerBoxItem;
import net.p3pp3rf1y.sophisticatedstorage.item.TankBlockItem;

/**
 * Everything the pack's storage registers: a {@link Storage} for each metal, {@link Boxes} for each metal and Botania's
 * too, and the items that upgrade placed storage.
 */
public final class StorageContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(PackTweaks.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PackTweaks.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PackTweaks.MOD_ID);

    private static final Map<StorageMetal, Storage> STORAGE = new EnumMap<>(StorageMetal.class);
    private static final Map<StorageMetal, Boxes> BOXES = new EnumMap<>(StorageMetal.class);
    private static final Map<StorageMetal, DeferredItem<StorageUpgradeItem>> UPGRADES =
            new EnumMap<>(StorageMetal.class);

    /** The blocks and items of one metal. The stack upgrade is null for a metal that has none. */
    public record Storage(
            DeferredBlock<ChestBlock> chest, DeferredItem<BlockItem> chestItem,
            DeferredBlock<BarrelBlock> barrel, DeferredItem<BlockItem> barrelItem,
            DeferredBlock<TankBlock> tank, DeferredItem<TankBlockItem> tankItem,
            DeferredBlock<BackpackBlock> backpack, DeferredItem<BackpackItem> backpackItem,
            DeferredItem<StackUpgradeItem> stackUpgrade) {}

    /** The limited barrels of one metal, for 1, 2, 3 and 4 kinds of item, and its shulker box. */
    public record Boxes(
            List<DeferredBlock<LimitedBarrelBlock>> limitedBarrels, List<DeferredItem<BlockItem>> limitedBarrelItems,
            DeferredBlock<ShulkerBoxBlock> shulkerBox, DeferredItem<ShulkerBoxItem> shulkerBoxItem) {}

    private static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB =
            TABS.register("storage", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mintmachine_tweaks.storage"))
                    .icon(() -> STORAGE.get(StorageMetal.NOCTITE).stackUpgrade().toStack())
                    .displayItems((parameters, output) -> {
                        BOXES.forEach((metal, boxes) -> {
                            if (!metal.isObtainable()) {
                                return;
                            }
                            Storage storage = STORAGE.get(metal);
                            if (storage != null) {
                                storage.chest().get().addCreativeTabItems(output::accept);
                                storage.barrel().get().addCreativeTabItems(output::accept);
                            }
                            boxes.limitedBarrels()
                                    .forEach(barrel -> barrel.get().addCreativeTabItems(output::accept));
                            boxes.shulkerBox().get().addCreativeTabItems(output::accept);
                            if (storage != null) {
                                output.accept(storage.tank());
                                storage.backpackItem().get().addCreativeTabItems(output::accept);
                                if (storage.stackUpgrade() != null) {
                                    output.accept(storage.stackUpgrade());
                                }
                            }
                            if (UPGRADES.containsKey(metal)) {
                                output.accept(UPGRADES.get(metal));
                            }
                        });
                    })
                    .build());

    private StorageContent() {}

    static void register(IEventBus modBus) {
        for (StorageMetal metal : StorageMetal.values()) {
            if (!metal.isBotanias()) {
                STORAGE.put(metal, storage(metal));
                UPGRADES.put(metal, upgrade(metal, metal.before()));
            }
            BOXES.put(metal, boxes(metal));
        }
        // Botania's other two items also work on our half of its steps (BotaniaUpgradeItems). Its own one for
        // Elementium only takes Manasteel, a step the pack leaves out; Manasteel storage that players already have can
        // still go on
        UPGRADES.put(
                StorageMetal.ELEMENTIUM,
                upgrade(StorageMetal.ELEMENTIUM, StorageFamily.NETHERITE, StorageFamily.MANASTEEL));
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
    }

    private static Storage storage(StorageMetal metal) {
        String id = metal.id();
        DeferredBlock<ChestBlock> chest = BLOCKS.register(
                id + "_chest",
                () -> new ChestBlock(
                        () -> StorageSettings.chestSlots(metal),
                        () -> StorageSettings.chestUpgrades(metal),
                        StorageMetal.BLAST_RESISTANCE));
        DeferredBlock<BarrelBlock> barrel = BLOCKS.register(
                id + "_barrel",
                () -> new BarrelBlock(
                        () -> StorageSettings.chestSlots(metal),
                        () -> StorageSettings.chestUpgrades(metal),
                        StorageMetal.BLAST_RESISTANCE));
        DeferredBlock<TankBlock> tank =
                BLOCKS.register(id + "_tank", () -> new TankBlock(TankTier.valueOf(metal.name())));
        DeferredBlock<BackpackBlock> backpack =
                BLOCKS.register(id + "_backpack", () -> new BackpackBlock(StorageMetal.BLAST_RESISTANCE));
        return new Storage(
                chest,
                ITEMS.register(id + "_chest", () -> new WoodenItems.Chest(chest.get(), fireproof())),
                barrel,
                ITEMS.register(id + "_barrel", () -> new WoodenItems.Barrel(barrel.get(), fireproof())),
                tank,
                ITEMS.register(id + "_tank", () -> new TankBlockItem(tank.get(), fireproof())),
                backpack,
                ITEMS.register(
                        id + "_backpack",
                        () -> new BackpackItem(
                                () -> StorageSettings.backpackSlots(metal),
                                () -> StorageSettings.backpackUpgrades(metal),
                                backpack,
                                Item.Properties::fireResistant)),
                metal.hasStackUpgrade()
                        ? ITEMS.register(
                                id + "_stack_upgrade",
                                () -> new StackUpgradeItem(metal.step.stackMultiplier, NoLimit.INSTANCE))
                        : null);
    }

    private static Boxes boxes(StorageMetal metal) {
        List<DeferredBlock<LimitedBarrelBlock>> barrels = new ArrayList<>();
        List<DeferredItem<BlockItem>> barrelItems = new ArrayList<>();
        for (int kinds = 1; kinds <= metal.step.limitedStacks.length; kinds++) {
            int slots = kinds;
            String id = "limited_" + metal.id() + "_barrel_" + slots;
            DeferredBlock<LimitedBarrelBlock> barrel = BLOCKS.register(
                    id,
                    () -> new LimitedBarrelBlock(
                            slots,
                            () -> StorageSettings.limitedBarrelStacks(metal, slots),
                            () -> StorageSettings.limitedBarrelUpgrades(metal),
                            StorageMetal.BLAST_RESISTANCE));
            barrels.add(barrel);
            barrelItems.add(ITEMS.register(id, () -> new WoodenItems.Barrel(barrel.get(), fireproof())));
        }
        String id = metal.id() + "_shulker_box";
        DeferredBlock<ShulkerBoxBlock> box = BLOCKS.register(
                id,
                () -> new ShulkerBoxBlock(
                        () -> StorageSettings.chestSlots(metal),
                        () -> StorageSettings.chestUpgrades(metal),
                        StorageMetal.BLAST_RESISTANCE));
        return new Boxes(
                barrels,
                barrelItems,
                box,
                ITEMS.register(
                        id, () -> new ShulkerBoxItem(box.get(), fireproof().stacksTo(1))));
    }

    private static DeferredItem<StorageUpgradeItem> upgrade(StorageMetal to, StorageFamily... from) {
        return ITEMS.register(from[0].metal() + "_to_" + to.id() + "_tier_upgrade",
                () -> new StorageUpgradeItem(new StorageUpgrade(List.of(from), StorageFamily.of(to)), fireproof()));
    }

    private static Item.Properties fireproof() {
        return new Item.Properties().fireResistant();
    }

    public static Iterable<Storage> all() {
        return STORAGE.values();
    }

    public static Iterable<Boxes> allBoxes() {
        return BOXES.values();
    }

    public static LimitedBarrelBlock[] limitedBarrels() {
        return BOXES.values().stream()
                .flatMap(boxes -> boxes.limitedBarrels().stream())
                .map(Supplier::get)
                .toArray(LimitedBarrelBlock[]::new);
    }

    public static Item[] limitedBarrelItems() {
        return BOXES.values().stream()
                .flatMap(boxes -> boxes.limitedBarrelItems().stream())
                .map(Supplier::get)
                .toArray(Item[]::new);
    }

    public static Block[] shulkerBoxes() {
        return BOXES.values().stream().map(boxes -> boxes.shulkerBox().get()).toArray(Block[]::new);
    }

    public static boolean isShulkerBox(ItemStack stack) {
        return BOXES.values().stream().anyMatch(boxes -> stack.is(boxes.shulkerBoxItem()));
    }

    public static Item[] shulkerBoxItems() {
        return BOXES.values().stream().map(boxes -> boxes.shulkerBoxItem().get()).toArray(Item[]::new);
    }

    @SafeVarargs
    public static Block[] blocks(Function<Storage, ? extends Supplier<? extends Block>>... parts) {
        List<Block> blocks = new ArrayList<>();
        for (Storage storage : STORAGE.values()) {
            for (var part : parts) {
                blocks.add(part.apply(storage).get());
            }
        }
        return blocks.toArray(Block[]::new);
    }

    @SafeVarargs
    public static Item[] items(Function<Storage, ? extends Supplier<? extends Item>>... parts) {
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
