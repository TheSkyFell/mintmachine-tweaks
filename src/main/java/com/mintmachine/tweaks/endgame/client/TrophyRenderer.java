package com.mintmachine.tweaks.endgame.client;

import com.mintmachine.tweaks.endgame.BossTrophyBlock;
import com.mintmachine.tweaks.endgame.BossTrophyBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;

/** A placed boss trophy's little model (the stand is its block model). */
final class TrophyRenderer implements BlockEntityRenderer<BossTrophyBlockEntity> {
    TrophyRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(BossTrophyBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffers, int light,
            int overlay) {
        ResourceLocation id = be.boss();
        if (id == null || be.getLevel() == null) {
            return;
        }
        Entity entity = be.display instanceof Entity e && e.level() == be.getLevel() ? e : null;
        if (entity == null) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (type == null) {
                return;
            }
            entity = TrophyFigure.make(type, be.getLevel());
            be.display = entity;
            if (entity == null) {
                return;
            }
        }
        float yRot = be.getBlockState().getValue(BossTrophyBlock.FACING).toYRot();
        TrophyFigure.draw(entity, yRot, partialTick, ps, buffers, light);
    }

    @Override
    public AABB getRenderBoundingBox(BossTrophyBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.25);
    }
}
