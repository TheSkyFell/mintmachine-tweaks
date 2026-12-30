package com.mintmachine.tweaks.endgame.client;

import com.mintmachine.tweaks.endgame.EndgameContent;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The Sovereign item: its plinth and statue, in the skin it was struck with (gold before it is struck). */
final class StatueItemRenderer extends BlockEntityWithoutLevelRenderer {
    private Statue statue;

    StatueItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        statue = null;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack ps, MultiBufferSource buffers,
            int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        if (statue == null) {
            statue = new Statue(mc.getEntityModels());
        }
        mc.getBlockRenderer().renderSingleBlock(EndgameContent.SOVEREIGN.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING,
                        Direction.NORTH), ps, buffers, light, overlay,
                ModelData.EMPTY, null);
        statue.drawFigure(ps, buffers, light, overlay, Direction.NORTH.toYRot(), stack.get(DataComponents.PROFILE));
    }
}
