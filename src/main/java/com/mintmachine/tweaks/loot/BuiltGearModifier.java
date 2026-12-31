package com.mintmachine.tweaks.loot;

import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.gear.FinishedGear;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Global loot modifier type mintmachine_tweaks:build_gear: swaps listed items in rolled loot for what a crafting recipe
 * makes of the given parts, and carries over enchantments, wear and a custom name. The pack uses it so that chests give
 * gear built from parts in place of the plain metal gear it no longer has:
 * <pre>
 * {"type": "mintmachine_tweaks:build_gear", "conditions": [], "items": {
 *    "minecraft:iron_sword": [ {"id": "silentgear:sword_blade", "count": 1, "components": {...}}, {"id":
 * "minecraft:stick", "count": 1} ] }}
 * </pre>
 * The optional map "swap" gives a plain item in place of another: {"swap": {"mod:old": "mod:new"}}.
 * A single item that no recipe takes is given as it is: finished gear, such as cast armor.
 * If several parts make nothing, the loot stays as it was (logged once for each item).
 */
public final class BuiltGearModifier extends LootModifier implements PackLootModifier {
    public static final MapCodec<BuiltGearModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst)
            .and(Codec.unboundedMap(Codec.STRING, ItemStack.CODEC.listOf())
                    .fieldOf("items")
                    .forGetter(m -> m.parts))
            .and(Codec.unboundedMap(Codec.STRING, Codec.STRING)
                    .optionalFieldOf("swap", Map.of())
                    .forGetter(m -> m.swap))
            .apply(inst, BuiltGearModifier::new));

    private final Map<String, List<ItemStack>> parts;
    private final Map<String, String> swap;
    private final Map<String, ItemStack> built = new ConcurrentHashMap<>();

    public BuiltGearModifier(
            LootItemCondition[] conditions, Map<String, List<ItemStack>> parts, Map<String, String> swap) {
        super(conditions);
        this.parts = Map.copyOf(parts);
        this.swap = Map.copyOf(swap);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        for (int i = 0; i < loot.size(); i++) {
            ItemStack old = loot.get(i);
            String id = BuiltInRegistries.ITEM.getKey(old.getItem()).toString();
            ItemStack made;
            if (parts.containsKey(id)) {
                made = built.computeIfAbsent(id, k -> craft(k, parts.get(k), context.getLevel()));
            } else if (swap.containsKey(id)) {
                made = built.computeIfAbsent(
                        id, k -> new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(swap.get(k)))));
            } else {
                continue;
            }
            if (!made.isEmpty()) {
                loot.set(i, carryOver(old, made.copy()));
            }
        }
        return loot;
    }

    private static ItemStack craft(String id, List<ItemStack> parts, ServerLevel level) {
        CraftingInput input = CraftingInput.of(parts.size(), 1, parts.stream().map(ItemStack::copy).toList());
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
        if (made.isEmpty() && parts.size() == 1) {
            ItemStack whole = parts.getFirst().copy();
            return ModList.get().isLoaded("silentgear") ? FinishedGear.finish(whole) : whole;
        }
        if (made.isEmpty()) {
            PackTweaks.LOG.warn("[Pack Tweaks] build_gear: the parts listed for {} make nothing; it stays in loot", id);
        }
        return made;
    }

    private static ItemStack carryOver(ItemStack old, ItemStack made) {
        if (old.has(DataComponents.ENCHANTMENTS)) {
            made.set(DataComponents.ENCHANTMENTS, old.get(DataComponents.ENCHANTMENTS));
        }
        if (old.has(DataComponents.CUSTOM_NAME)) {
            made.set(DataComponents.CUSTOM_NAME, old.get(DataComponents.CUSTOM_NAME));
        }
        if (old.isDamaged() && made.isDamageableItem()) {
            made.setDamageValue(LootFilter.wear(old.getDamageValue(), old.getMaxDamage(), made.getMaxDamage()));
        }
        return made;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
