package com.mintmachine.tweaks.bosses;

import com.mintmachine.tweaks.PackTweaks;
import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/**
 * A limit on what one hit does to a boss, as L_Ender's Cataclysm's bosses have, so a cannon or a big spell can't skip a
 * fight. The limits are the data map {@code data/mintmachine_tweaks/data_maps/entity_type/boss_hit_cap.json}: entity
 * type to the most damage one hit does before the boss's armor. Damage that goes through invulnerability (/kill, the
 * void) and hits by an entity in the tag {@code mintmachine_tweaks:ignores_boss_hit_cap} (the Kraken ship's own cannon)
 * are not limited.
 * <p>
 * The game shows at most 1,024 health. When Ash Of Sin's nearby players would take a boss past that, the rest counts as
 * less damage taken, so a big group doesn't get a cheaper fight.
 */
public final class BossFights {
    static final DataMapType<EntityType<?>, Float> HIT_CAP = DataMapType.builder(id("boss_hit_cap"),
            Registries.ENTITY_TYPE, Codec.floatRange(1.0F, 1000000.0F)).build();
    static final TagKey<EntityType<?>> IGNORES_CAP = TagKey.create(Registries.ENTITY_TYPE, id("ignores_boss_hit_cap"));

    /** What the Grudge mod sets when a fight starts, by the strength of the players in it. */
    private static final ResourceLocation GRUDGE_HEALTH = ResourceLocation.fromNamespaceAndPath("grudge",
            "player_strength");

    private BossFights() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterDataMapTypesEvent event) -> event.register(HIT_CAP));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BossFights::onIncomingDamage);
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity boss = event.getEntity();
        if (boss.level().isClientSide() || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        Float cap = boss.getType().builtInRegistryHolder().getData(HIT_CAP);
        Entity direct = event.getSource().getDirectEntity();
        if (cap != null && direct != null && direct.getType().is(IGNORES_CAP)) {
            cap = null;
        }
        AttributeInstance health = boss.getAttribute(Attributes.MAX_HEALTH);
        double hidden =
                health != null && (health.hasModifier(AshOfSinScaling.HEALTH) || health.hasModifier(GRUDGE_HEALTH))
                        ? BossMath.hiddenHealth(unlimited(health), health.getValue())
                        : 1.0;
        if (cap != null || hidden > 1.0) {
            event.setAmount(BossMath.hit(event.getAmount(), cap == null ? 0.0F : cap, hidden));
        }
    }

    /** The attribute's value without the game's limit. */
    private static double unlimited(AttributeInstance instance) {
        double base = instance.getBaseValue();
        double share = 0.0;
        double total = 1.0;
        for (AttributeModifier modifier : instance.getModifiers()) {
            switch (modifier.operation()) {
                case ADD_VALUE -> base += modifier.amount();
                case ADD_MULTIPLIED_BASE -> share += modifier.amount();
                case ADD_MULTIPLIED_TOTAL -> total *= 1.0 + modifier.amount();
            }
        }
        return base * (1.0 + share) * total;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, path);
    }
}
