package com.mintmachine.tweaks.gear;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.item.CompoundPartItem;
import net.silentchaos512.gear.util.GearData;

import java.util.stream.Stream;

/**
 * Ingredient type mintmachine_tweaks:built_gear: any piece of Silent Gear gear of the same shape and main metal as
 * {@code gear}. Wear, repairs and enchantments don't matter, which NeoForge's own components ingredient can't say:
 * Silent Gear counts repairs in the same component as the parts.
 * <pre>
 * {"type": "mintmachine_tweaks:built_gear", "gear": {"id": "silentgear:chestplate", "components": {...}}}
 * </pre>
 */
public final class BuiltGearIngredient implements ICustomIngredient {
    public static final MapCodec<BuiltGearIngredient> CODEC =
            ItemStack.CODEC.fieldOf("gear").xmap(BuiltGearIngredient::new, i -> i.gear);
    public static final StreamCodec<RegistryFriendlyByteBuf, BuiltGearIngredient> STREAM_CODEC =
            ItemStack.STREAM_CODEC.map(BuiltGearIngredient::new, i -> i.gear);

    private final ItemStack gear;

    public BuiltGearIngredient(ItemStack gear) {
        this.gear = gear;
    }

    @Override
    public boolean test(ItemStack stack) {
        if (!stack.is(gear.getItem())) {
            return false;
        }
        ResourceLocation metal = mainMetal(gear);
        return metal != null && metal.equals(mainMetal(stack));
    }

    /** The first material of a gear item's main part, or null. */
    private static ResourceLocation mainMetal(ItemStack stack) {
        PartInstance part = GearData.getConstruction(stack).getPrimaryPart();
        MaterialInstance material = part == null ? null : CompoundPartItem.getPrimaryMaterial(part.getItem());
        return material == null ? null : material.getId();
    }

    @Override
    public Stream<ItemStack> getItems() {
        return Stream.of(FinishedGear.finish(gear).copy());
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return GearContent.BUILT_GEAR.get();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof BuiltGearIngredient other && ItemStack.isSameItemSameComponents(gear, other.gear);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(gear);
    }
}
