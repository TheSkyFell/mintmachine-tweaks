package com.mintmachine.tweaks.endgame.client;

import com.mintmachine.tweaks.endgame.Engraving;
import com.mintmachine.tweaks.endgame.SovereignBlock;
import com.mintmachine.tweaks.endgame.SovereignBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** A placed Sovereign's statue and engraving (the plinth is its block model). */
final class StatueRenderer implements BlockEntityRenderer<SovereignBlockEntity> {
    private final Statue statue;
    private final Font font;

    StatueRenderer(BlockEntityRendererProvider.Context ctx) {
        statue = new Statue(ctx.getModelSet());
        font = ctx.getFont();
    }

    @Override
    public void render(SovereignBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffers, int light,
            int overlay) {
        float yRot = be.getBlockState().getValue(SovereignBlock.FACING).toYRot();
        statue.drawFigure(ps, buffers, light, overlay, yRot, be.owner());
        Engraving engraving = be.engraving();
        if (engraving != null) {
            statue.drawEngraving(ps, buffers, light, yRot, engraving, font);
        }
    }

    @Override
    public AABB getRenderBoundingBox(SovereignBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0.0, 0.5, 0.0);
    }
}
