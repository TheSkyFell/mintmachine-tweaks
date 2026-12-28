package com.mintmachine.tweaks.bosses;

import com.windrinn.ash_of_sin_soul_like_boss_battle.config.SoulLikeBossBattleConfig;
import com.windrinn.ash_of_sin_soul_like_boss_battle.events.SoulLikeBossBattleEvent;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Ash Of Sin: Soul Like Boss Battle gives bosses more health and damage for each player nearby. Three faults in it,
 * put right here ({@code AshOfSinScalingMixin} calls this in place of its own two methods):
 * <ul>
 * <li>it saw only players within 8 blocks above or below the boss; now the configured distance counts upwards too;
 * <li>a boss gained health each time a second player left and came back; now it keeps its share of health;
 * <li>a boss without players nearby took over the multiplier of the boss looked at before it.
 * </ul>
 * Its config, its boss list and its modifier ids stay as they are.
 */
public final class AshOfSinScaling {
    static final ResourceLocation HEALTH = ResourceLocation.fromNamespaceAndPath(
            "ash_of_sin_soul_like_boss_battle", "boss_health_boost");
    static final ResourceLocation DAMAGE = ResourceLocation.fromNamespaceAndPath(
            "ash_of_sin_soul_like_boss_battle", "boss_damage_boost");

    private AshOfSinScaling() {
    }

    /** How far up and down players count: as far as sideways. */
    public static double height() {
        return SoulLikeBossBattleConfig.BOSS_BATTLE_DISTANCE.get();
    }

    public static void scaleHealth(LivingEntity boss) {
        float health = boss.getHealth();
        float oldMax = boss.getMaxHealth();
        if (set(boss, Attributes.MAX_HEALTH, HEALTH,
                BossMath.multiplier(players(boss), SoulLikeBossBattleConfig.MULTIPLIER_HP_PER_PLAYER.get()))) {
            boss.setHealth(BossMath.keepShare(health, oldMax, boss.getMaxHealth()));
        }
    }

    public static void scaleDamage(LivingEntity boss) {
        set(boss, Attributes.ATTACK_DAMAGE, DAMAGE,
                BossMath.multiplier(players(boss), SoulLikeBossBattleConfig.MULTIPLIER_DMG_PER_PLAYER.get()));
    }

    private static long players(LivingEntity boss) {
        if (!(boss.level() instanceof ServerLevel level)) {
            return 0L;
        }
        if (SoulLikeBossBattleConfig.MULTIPLIER_PER_ONLINE_PLAYER_ON.get()) {
            return level.getServer().getPlayerCount();
        }
        if (!SoulLikeBossBattleConfig.MULTIPLIER_PER_PLAYER_ON.get()) {
            return 0L;
        }
        double range = SoulLikeBossBattleConfig.BOSS_BATTLE_DISTANCE.get();
        long count = 0L;
        for (ServerPlayer player : level.players()) {
            if (Math.abs(player.getX() - boss.getX()) <= range && Math.abs(player.getY() - boss.getY()) <= range
                    && Math.abs(player.getZ() - boss.getZ()) <= range
                    && SoulLikeBossBattleEvent.validPlayerGamemode(player)) {
                count++;
            }
        }
        return count;
    }

    /** Whether the boss's value changed. */
    private static boolean set(LivingEntity boss, Holder<Attribute> attribute, ResourceLocation id, double multiplier) {
        AttributeInstance instance = boss.getAttribute(attribute);
        if (instance == null) {
            return false;
        }
        AttributeModifier now = instance.getModifier(id);
        double amount = multiplier - 1.0;
        if (now == null ? amount == 0.0 : now.amount() == amount) {
            return false;
        }
        instance.removeModifier(id);
        if (amount != 0.0) {
            instance.addPermanentModifier(
                    new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        return true;
    }
}
