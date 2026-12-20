package com.mintmachine.tweaks.compat;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

/**
 * The items that can do an {@link ItemAbility} (for example "any axe"), worked out once per ability.
 * <p>
 * Farmer's Delight's cutting-board recipes name their tool as an item ability. Its ingredient finds the matching items
 * by checking every item in the game, and each recipe has its own ingredient, so JEI's cutting board page made it check
 * the whole item list once per recipe: about 380 recipes times 42,000 items in this pack, 6.5 s of every world join.
 * {@code FarmersDelightAbilityIngredientMixin} answers from this list instead. The lists are dropped whenever tags are
 * reloaded, since a mod may decide an item's abilities from its tags.
 */
public final class AbilityItems {
    private static final Map<ItemAbility, List<ItemStack>> CACHE = new ConcurrentHashMap<>();

    private AbilityItems() {
    }

    /** Called from the mod constructor when Farmer's Delight is installed. */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (TagsUpdatedEvent event) -> CACHE.clear());
    }

    /** Fresh copies of every item that can do the ability, in registry order (as Farmer's Delight lists them). */
    public static Stream<ItemStack> of(ItemAbility ability) {
        return CACHE.computeIfAbsent(ability, AbilityItems::find).stream().map(ItemStack::copy);
    }

    private static List<ItemStack> find(ItemAbility ability) {
        return BuiltInRegistries.ITEM.stream()
                .map(ItemStack::new)
                .filter(stack -> stack.canPerformAction(ability))
                .toList();
    }

    /** For tests and logging: how many abilities are cached. */
    static int cachedAbilities() {
        return CACHE.size();
    }
}
