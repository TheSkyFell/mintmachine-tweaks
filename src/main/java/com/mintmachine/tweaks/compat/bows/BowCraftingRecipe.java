package com.mintmachine.tweaks.compat.bows;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;

import net.frostytrix.fletcherstrestle.component.BowAssembly;
import net.frostytrix.fletcherstrestle.recipe.ArrowRecipeInput;
import net.frostytrix.fletcherstrestle.recipe.FletchingRecipeInput;
import net.frostytrix.fletcherstrestle.recipe.ModularArrowRecipe;
import net.frostytrix.fletcherstrestle.recipe.ModularWeaponRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

/**
 * Bows, crossbows and arrows from Fletcher's Trestle parts in Mechanical Crafters. A Create mechanical crafting recipe whose
 * result is made of the very parts that went in, by Fletcher's Trestle's own rules (both limbs of one wood, a strong string
 * only on metal). The parts are read from the grid row by row, in the order that {@link Kind} says.
 */
public final class BowCraftingRecipe extends MechanicalCraftingRecipe {
    /** What the filled slots hold, row by row. */
    enum Kind implements StringRepresentable {
        /** limb, riser, string, limb */
        BOW("bow"),
        /** limb, string, riser, trigger, limb */
        CROSSBOW("crossbow"),
        /** head, shaft, fletching */
        ARROW("arrow");

        static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        int parts() {
            return this == BOW ? 4 : this == CROSSBOW ? 5 : 3;
        }
    }

    private static final ResourceLocation ASSEMBLY = ResourceLocation.fromNamespaceAndPath("fletcherstrestle", "bow_assembly");

    private final Kind kind;
    private final ShapedRecipePattern shape;
    private final ItemStack output;
    private final float tuning;

    BowCraftingRecipe(Kind kind, ShapedRecipePattern shape, ItemStack output, float tuning) {
        super("", CraftingBookCategory.EQUIPMENT, shape, output, false);
        this.kind = kind;
        this.shape = shape;
        this.output = output;
        this.tuning = tuning;
    }

    private static List<ItemStack> parts(CraftingInput grid) {
        List<ItemStack> parts = new ArrayList<>(5);
        for (ItemStack stack : grid.items()) {
            if (!stack.isEmpty()) {
                parts.add(stack);
            }
        }
        return parts;
    }

    private FletchingRecipeInput bow(List<ItemStack> parts) {
        return kind == Kind.BOW ? new FletchingRecipeInput(parts.get(1), parts.get(0), parts.get(3), parts.get(2))
                : new FletchingRecipeInput(parts.get(2), parts.get(0), parts.get(4), parts.get(1));
    }

    private static ArrowRecipeInput arrow(List<ItemStack> parts) {
        return new ArrowRecipeInput(parts.get(0), parts.get(1), parts.get(2));
    }

    @Override
    public boolean matches(CraftingInput grid, Level level) {
        if (!super.matches(grid, level)) {
            return false;
        }
        List<ItemStack> parts = parts(grid);
        if (parts.size() != kind.parts()) {
            return false;
        }
        return kind == Kind.ARROW ? arrows().matches(arrow(parts), level) : weapons().matches(bow(parts), level);
    }

    @Override
    public ItemStack assemble(CraftingInput grid, HolderLookup.Provider registries) {
        List<ItemStack> parts = parts(grid);
        if (parts.size() != kind.parts()) {
            return ItemStack.EMPTY;
        }
        return kind == Kind.ARROW ? arrows().assemble(arrow(parts), registries)
                : tuned(weapons().assemble(bow(parts), registries), tuning);
    }

    private ModularWeaponRecipe weapons() {
        return new ModularWeaponRecipe(Optional.empty(), Optional.empty(), Optional.empty(), output);
    }

    private ModularArrowRecipe arrows() {
        return new ModularArrowRecipe(Optional.empty(), Optional.empty(), Optional.empty(), output);
    }

    @SuppressWarnings("unchecked")
    private static ItemStack tuned(ItemStack weapon, float tuning) {
        DataComponentType<BowAssembly> type =
                (DataComponentType<BowAssembly>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(ASSEMBLY);
        BowAssembly assembly = type == null ? null : weapon.get(type);
        if (assembly != null) {
            weapon.set(type, assembly.withTuning(tuning));
        }
        return weapon;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TrestleBows.CRAFTING.get();
    }

    static final class Serializer implements RecipeSerializer<BowCraftingRecipe> {
        private static final MapCodec<BowCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(of -> of.group(
                Kind.CODEC.fieldOf("makes").forGetter(recipe -> recipe.kind),
                ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.shape),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.output),
                Codec.floatRange(0.2F, 1.0F).optionalFieldOf("tuning", 1.0F).forGetter(recipe -> recipe.tuning))
                .apply(of, BowCraftingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, BowCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(id -> Kind.values()[id], Kind::ordinal), recipe -> recipe.kind,
                ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.shape,
                ItemStack.STREAM_CODEC, recipe -> recipe.output,
                ByteBufCodecs.FLOAT, recipe -> recipe.tuning,
                BowCraftingRecipe::new);

        @Override
        public MapCodec<BowCraftingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BowCraftingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
