package com.mintmachine.tweaks.endgame.client;

import java.util.HashMap;
import java.util.Map;

import com.mintmachine.tweaks.endgame.BossTrophyItem;
import com.mintmachine.tweaks.endgame.EndgameContent;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/** A boss trophy item: its stand and the boss's little model (the stand alone outside a world). */
final class TrophyItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final Map<EntityType<?>, Entity> displays = new HashMap<>();
    private Level displaysLevel;

    TrophyItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack ps, MultiBufferSource buffers,
            int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        mc.getBlockRenderer().renderSingleBlock(EndgameContent.BOSS_TROPHY.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH), ps, buffers, light, overlay,
                net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
        EntityType<?> type = BossTrophyItem.bossOf(stack);
        Level level = mc.level;
        if (type == null || level == null) {
            return;
        }
        if (displaysLevel != level) {
            displays.clear();
            displaysLevel = level;
        }
        Entity entity = displays.computeIfAbsent(type, t -> TrophyFigure.make(t, level));
        if (entity != null) {
            TrophyFigure.draw(entity, Direction.NORTH.toYRot(), mc.getTimer().getGameTimeDeltaPartialTick(false), ps, buffers, light);
        }
    }
}
