package com.mintmachine.tweaks.loot;

import com.mintmachine.tweaks.PackTweaks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Global loot modifier type mintmachine_tweaks:strip_items: takes the listed items out of whatever loot was rolled
 * (chests, mob drops, fishing, archaeology, and items other loot modifiers added before it). The pack uses it to take
 * an item out of the game without touching the mod that adds it:
 * <pre>
 * data/&lt;ns&gt;/loot_modifiers/disabled_items.json:
 *   {"type": "mintmachine_tweaks:strip_items", "conditions": [], "items": ["relics:astral_satchel"]}
 * data/neoforge/loot_modifiers/global_loot_modifiers.json:
 *   {"replace": false, "entries": ["&lt;ns&gt;:disabled_items"]}
 * </pre>
 * Runs after the mods' own modifiers: see LootModifierOrderMixin. Ids of items that aren't registered are ignored.
 */
public final class StripItemsModifier extends LootModifier implements PackLootModifier {
    public static final MapCodec<StripItemsModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst)
            .and(Codec.STRING.listOf().fieldOf("items").forGetter(m -> m.ids))
            .apply(inst, StripItemsModifier::new));

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, PackTweaks.MOD_ID);

    static {
        SERIALIZERS.register("strip_items", () -> CODEC);
        SERIALIZERS.register("build_gear", () -> BuiltGearModifier.CODEC);
    }

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    private final List<String> ids;
    private volatile Set<Item> items;

    public StripItemsModifier(LootItemCondition[] conditions, List<String> ids) {
        super(conditions);
        this.ids = List.copyOf(ids);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        Set<Item> strip = items();
        if (!strip.isEmpty()) {
            LootFilter.strip(loot, stack -> strip.contains(stack.getItem()));
        }
        return loot;
    }

    private Set<Item> items() {
        Set<Item> s = items;
        if (s == null) {
            s = new HashSet<>();
            for (String id : ids) {
                ResourceLocation rl = ResourceLocation.tryParse(id);
                if (rl != null) {
                    BuiltInRegistries.ITEM.getOptional(rl).ifPresent(s::add);
                }
            }
            PackTweaks.LOG.info("[Pack Tweaks] strip_items: {} of {} item(s) are taken out of loot: {}", s.size(),
                    ids.size(), ids);
            items = s;
        }
        return s;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
