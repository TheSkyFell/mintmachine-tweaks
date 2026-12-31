package com.mintmachine.tweaks.gear;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.Set;

/**
 * Recipes that turn one item into another (smithing, Ars Nouveau's apparatus, Botania's Helmets of Revealing and so on)
 * hand on everything stored on the old item. For a piece of Silent Gear gear that includes its own name and parts, and
 * a Netherite Backtank would be called Netherite Chestplate. Enchantments, wear, trims and names from an anvil stay.
 */
public final class GearTraces {
    private static final String SILENT_GEAR = "silentgear";
    private static final ResourceLocation PARTS = ResourceLocation.fromNamespaceAndPath(SILENT_GEAR, "construction");
    private static final Set<DataComponentType<?>> WORKED_OUT =
            Set.of(DataComponents.ITEM_NAME, DataComponents.TOOL, DataComponents.DYED_COLOR, DataComponents.ATTRIBUTE_MODIFIERS);

    private GearTraces() {
    }

    /** What an item that may not be gear takes over from {@code patch}; the same patch if there is nothing to drop. */
    public static DataComponentPatch without(DataComponentPatch patch, Item onto) {
        DataComponentType<?> parts = BuiltInRegistries.DATA_COMPONENT_TYPE.get(PARTS);
        if (parts == null || patch.get(parts) == null || onto.components().has(parts)) {
            return patch;
        }
        return patch.forget(type -> WORKED_OUT.contains(type) || isSilentGears(type));
    }

    private static boolean isSilentGears(DataComponentType<?> type) {
        ResourceLocation id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
        return id != null && id.getNamespace().equals(SILENT_GEAR);
    }
}
