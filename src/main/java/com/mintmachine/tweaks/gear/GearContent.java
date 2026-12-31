package com.mintmachine.tweaks.gear;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.item.MainPartItem;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearTypes;

import java.util.Set;

/**
 * A shape Silent Gear lacks: the scythe, with its blade. What it does is in {@link GearScytheItem}; its numbers,
 * recipes and how it is cast are in the pack's data. Its pictures are where Silent Gear looks for them
 * ({@code assets/silentgear/textures/item/scythe}). Also the ingredient types {@link BuiltGearIngredient} and
 * {@link ShownPartIngredient}. Only loaded with Silent Gear.
 */
public final class GearContent {
    private static final DeferredRegister<GearType> TYPES =
            DeferredRegister.create(SgRegistries.GEAR_TYPE_KEY, PackTweaks.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PackTweaks.MOD_ID);

    public static final DeferredHolder<GearType, GearType> SCYTHE_TYPE = TYPES.register("scythe",
            () -> GearType.Builder.of(GearTypes.MELEE_WEAPON).toolActions(Set.of(ItemAbilities.SWORD_SWEEP)).build());
    public static final DeferredItem<GearScytheItem> SCYTHE =
            ITEMS.register("scythe", () -> new GearScytheItem(SCYTHE_TYPE::value));
    public static final DeferredItem<MainPartItem> SCYTHE_BLADE = ITEMS.register("scythe_blade",
            () -> new MainPartItem(SCYTHE_TYPE::value, new Item.Properties().stacksTo(1).setNoRepair()));

    private static final DeferredRegister<IngredientType<?>> INGREDIENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, PackTweaks.MOD_ID);
    public static final DeferredHolder<IngredientType<?>, IngredientType<BuiltGearIngredient>> BUILT_GEAR =
            INGREDIENTS.register("built_gear",
                    () -> new IngredientType<>(BuiltGearIngredient.CODEC, BuiltGearIngredient.STREAM_CODEC));

    public static final DeferredHolder<IngredientType<?>, IngredientType<ShownPartIngredient>> SHOWN_PART =
            INGREDIENTS.register("shown_part",
                    () -> new IngredientType<>(ShownPartIngredient.CODEC, ShownPartIngredient.STREAM_CODEC));

    private GearContent() {
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        ITEMS.register(modBus);
        INGREDIENTS.register(modBus);
        GearScytheItem.register();
        FinishedGear.register();
    }
}
