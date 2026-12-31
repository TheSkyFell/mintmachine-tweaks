package net.silentchaos512.gear.crafting.ingredient;

import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.silentchaos512.gear.api.part.PartType;

/** Stub of Silent Gear 4.2.6's IGearIngredient (only what the mods use). */
public interface IGearIngredient {
    PartType getPartType();

    default Optional<Component> getJeiHint() {
        throw new UnsupportedOperationException("stub");
    }
}
