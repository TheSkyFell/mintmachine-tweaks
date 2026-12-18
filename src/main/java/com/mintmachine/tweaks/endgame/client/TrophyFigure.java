package com.mintmachine.tweaks.endgame.client;

import java.util.HashSet;
import java.util.Set;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.mintmachine.tweaks.endgame.BossTrophyBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Draws a boss as a little model standing on its trophy, the way a mob spawner shows its mob: a display copy of the
 * entity that never joins the world, scaled so its larger side fits the trophy. A boss whose renderer fails is left
 * off from then on (logged once) rather than breaking the frame.
 */
final class TrophyFigure {
    private TrophyFigure() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final float FIT = 0.62f;
    private static final float STAND_TOP = BossTrophyBlock.STAND_TOP / 16f;
    private static final Set<EntityType<?>> BROKEN = new HashSet<>();

    /** A display entity for this boss in this level (null if it can't be made). */
    @Nullable
    static Entity make(EntityType<?> type, Level level) {
        if (BROKEN.contains(type)) {
            return null;
        }
        try {
            return type.create(level);
        } catch (Throwable t) {
            BROKEN.add(type);
            LOGGER.warn("[Endgame] Can't make a {} to show on its trophy", EntityType.getKey(type), t);
            return null;
        }
    }

    /** The boss on its stand, in block space, facing {@code yRot} (an entity's yaw). */
    static void draw(Entity entity, float yRot, float partialTick, PoseStack ps, MultiBufferSource buffers, int light) {
        if (BROKEN.contains(entity.getType())) {
            return;
        }
        entity.setYRot(yRot);
        entity.yRotO = yRot;
        entity.setXRot(0.0f);
        entity.xRotO = 0.0f;
        if (entity instanceof LivingEntity living) {
            living.yBodyRot = yRot;
            living.yBodyRotO = yRot;
            living.yHeadRot = yRot;
            living.yHeadRotO = yRot;
        }
        float size = Math.max(entity.getBbWidth(), entity.getBbHeight());
        float scale = size > 0.0f ? FIT / size : FIT;
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        ps.pushPose();
        ps.translate(0.5f, STAND_TOP, 0.5f);
        ps.scale(scale, scale, scale);
        try {
            dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0f, partialTick, ps, buffers, light);
        } catch (Throwable t) {
            BROKEN.add(entity.getType());
            LOGGER.warn("[Endgame] Can't draw a {} on its trophy; it is left off", EntityType.getKey(entity.getType()), t);
        }
        ps.popPose();
    }
}
