package com.mintmachine.tweaks.gear;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * What a pickaxe with {@link GearTraits#ELVEN_SIFTING} leaves out of a block's drops: Botania's tags; sneaking keeps
 * the second one.
 */
public final class ElvenSifting {
    private static final TagKey<Item> DISPOSABLE = tag("disposable");
    private static final TagKey<Item> SEMI_DISPOSABLE = tag("semi_disposable");

    private ElvenSifting() {
    }

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("botania", name));
    }

    public static boolean clears(Entity miner, ItemStack tool, ItemStack drop) {
        return !drop.isEmpty()
                && (drop.is(DISPOSABLE) || drop.is(SEMI_DISPOSABLE) && !(miner != null && miner.isShiftKeyDown()))
                && GearTraits.has(tool, GearTraits.ELVEN_SIFTING);
    }
}
