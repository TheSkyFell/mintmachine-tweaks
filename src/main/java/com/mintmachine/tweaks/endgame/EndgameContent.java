package com.mintmachine.tweaks.endgame;

import com.mintmachine.tweaks.PackTweaks;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Everything the mod registers. */
public final class EndgameContent {
    private EndgameContent() {}

    private static final String ID = PackTweaks.MOD_ID;
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ID);
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Engraving>> ENGRAVING =
            COMPONENTS.registerComponentType("engraving",
                    b -> b.persistent(Engraving.CODEC).networkSynchronized(Engraving.STREAM_CODEC));

    /** Which boss a Boss Trophy shows (an entity type id). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> TROPHY_OF =
            COMPONENTS.registerComponentType("trophy_of",
                    b -> b.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));

    /** The five Seals, one for each part of the pack, in the order the Master Mint takes them. */
    public static final List<String> SEAL_NAMES = List.of("machine", "stars", "arcane", "frontier", "hearth");
    public static final List<DeferredItem<Item>> SEALS = SEAL_NAMES.stream()
            .map(n -> ITEMS.registerSimpleItem("seal_of_the_" + n, sealProps()))
            .toList();

    public static final DeferredItem<Item> SOVEREIGN_BLANK = ITEMS.registerSimpleItem("sovereign_blank",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    /** The Master Mint's half-struck Sovereign (Create's sequenced assembly carries its progress). */
    public static final DeferredItem<Item> INCOMPLETE_SOVEREIGN = ITEMS.registerSimpleItem("incomplete_sovereign",
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

    public static final DeferredBlock<SovereignBlock> SOVEREIGN = BLOCKS.register("sovereign",
            () -> new SovereignBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(5.0f, 1200.0f)
                    .sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion()));
    public static final DeferredItem<SovereignItem> SOVEREIGN_ITEM = ITEMS.register("sovereign",
            () -> new SovereignItem(SOVEREIGN.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
                    .fireResistant()));

    public static final DeferredBlock<BossTrophyBlock> BOSS_TROPHY = BLOCKS.register("boss_trophy",
            () -> new BossTrophyBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0f, 1200.0f)
                    .sound(SoundType.STONE).requiresCorrectToolForDrops().noOcclusion()));
    public static final DeferredItem<BossTrophyItem> BOSS_TROPHY_ITEM = ITEMS.register("boss_trophy",
            () -> new BossTrophyItem(BOSS_TROPHY.get(), new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)
                    .fireResistant()));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SovereignBlockEntity>> SOVEREIGN_BE =
            BLOCK_ENTITIES.register("sovereign",
                    () -> BlockEntityType.Builder.of(SovereignBlockEntity::new, SOVEREIGN.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BossTrophyBlockEntity>> BOSS_TROPHY_BE =
            BLOCK_ENTITIES.register("boss_trophy",
                    () -> BlockEntityType.Builder.of(BossTrophyBlockEntity::new, BOSS_TROPHY.get()).build(null));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SovereignCraftingRecipe>>
            SOVEREIGN_CRAFTING = SERIALIZERS.register("sovereign_crafting", SovereignCraftingRecipe.Serializer::new);

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<CreativeRecipesCondition>>
            CREATIVE_RECIPES = CONDITIONS.register("creative_recipes", () -> CreativeRecipesCondition.CODEC);

    static {
        TABS.register("endgame", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + ID + ".endgame"))
                .icon(() -> new ItemStack(SOVEREIGN_ITEM.get()))
                .displayItems((params, out) -> {
                    SEALS.forEach(s -> out.accept(s.get()));
                    out.accept(SOVEREIGN_BLANK.get());
                    out.accept(SOVEREIGN_ITEM.get());
                    params.holders().lookup(Registries.ENTITY_TYPE)
                            .flatMap(l -> l.get(BossTrophies.DROPS_TROPHY))
                            .ifPresent(set -> set.forEach(h -> out.accept(BossTrophyItem.of(h.value()))));
                })
                .build());
    }

    private static Item.Properties sealProps() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()
                .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
    }

    static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
        SERIALIZERS.register(modBus);
        CONDITIONS.register(modBus);
        TABS.register(modBus);
    }
}
