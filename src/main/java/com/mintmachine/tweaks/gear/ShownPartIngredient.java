package com.mintmachine.tweaks.gear;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.crafting.ingredient.IGearIngredient;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Ingredient type mintmachine_tweaks:shown_part: takes what {@code part}, a Silent Gear part ingredient, takes, but JEI
 * shows {@code shown}. Silent Gear shows its own blank part item, and its cord can't be made here: bows take string.
 * <pre>
 * {"type": "mintmachine_tweaks:shown_part", "part": {"type": "silentgear:part_type", "part_type": "silentgear:cord"},
 *  "shown": {"item": "minecraft:string"}}
 * </pre>
 */
public record ShownPartIngredient(Ingredient part, Ingredient shown) implements ICustomIngredient, IGearIngredient {
    public static final MapCodec<ShownPartIngredient> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                    Ingredient.CODEC_NONEMPTY.fieldOf("part").forGetter(ShownPartIngredient::part),
                    Ingredient.CODEC_NONEMPTY.fieldOf("shown").forGetter(ShownPartIngredient::shown))
            .apply(inst, ShownPartIngredient::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShownPartIngredient> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, ShownPartIngredient::part,
            Ingredient.CONTENTS_STREAM_CODEC, ShownPartIngredient::shown, ShownPartIngredient::new);

    public ShownPartIngredient {
        if (!(part.getCustomIngredient() instanceof IGearIngredient)) {
            throw new IllegalArgumentException("'part' needs an ingredient of Silent Gear's");
        }
    }

    private IGearIngredient gearPart() {
        return (IGearIngredient) part.getCustomIngredient();
    }

    @Override
    public boolean test(ItemStack stack) {
        return part.test(stack);
    }

    @Override
    public Stream<ItemStack> getItems() {
        return Stream.of(shown.getItems());
    }

    @Override
    public PartType getPartType() {
        return gearPart().getPartType();
    }

    @Override
    public Optional<Component> getJeiHint() {
        return gearPart().getJeiHint();
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return GearContent.SHOWN_PART.get();
    }
}
