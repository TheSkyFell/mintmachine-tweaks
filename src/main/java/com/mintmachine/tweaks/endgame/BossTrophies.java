package com.mintmachine.tweaks.endgame;

import com.mintmachine.tweaks.PackTweaks;

import java.util.Comparator;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * Bosses in {@code #mintmachine_tweaks:drops_trophy} drop their trophy when a player helped kill them (hit them in
 * the last five seconds, the rule the game uses for player-only loot). The Ender Dragon has no death drops: it fades
 * out, so its trophy goes to the nearest player in the End when it is gone (into their inventory, or at their feet).
 */
public final class BossTrophies {
    private BossTrophies() {}

    public static final TagKey<EntityType<?>> DROPS_TROPHY = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "drops_trophy"));

    static void register(IEventBus game) {
        game.addListener(BossTrophies::onDrops);
        game.addListener(BossTrophies::onLeave);
    }

    private static void onDrops(LivingDropsEvent event) {
        LivingEntity boss = event.getEntity();
        if (boss.level().isClientSide() || !event.isRecentlyHit() || !boss.getType().is(DROPS_TROPHY)) {
            return;
        }
        ItemEntity drop = new ItemEntity(boss.level(), boss.getX(), boss.getY() + 0.5, boss.getZ(),
                BossTrophyItem.of(boss.getType()));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }

    private static void onLeave(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof EnderDragon dragon) || !(event.getLevel() instanceof ServerLevel level)
                || dragon.getRemovalReason() != Entity.RemovalReason.KILLED || !dragon.getType().is(DROPS_TROPHY)) {
            return;
        }
        level.players().stream()
                .filter(p -> !p.isSpectator() && p.distanceToSqr(dragon) < 256.0 * 256.0)
                .min(Comparator.comparingDouble(p -> p.distanceToSqr(dragon)))
                .ifPresent(p -> give(p, BossTrophyItem.of(dragon.getType())));
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
