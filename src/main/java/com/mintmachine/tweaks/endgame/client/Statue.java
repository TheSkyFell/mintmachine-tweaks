package com.mintmachine.tweaks.endgame.client;

import com.mintmachine.tweaks.PackTweaks;

import javax.annotation.Nullable;

import com.mintmachine.tweaks.endgame.Engraving;
import com.mintmachine.tweaks.endgame.SovereignBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.ResolvableProfile;

/**
 * Draws a Sovereign's statue: the player model at half size, in the striker's own skin (slim or wide arms as their
 * skin says), standing on the plinth with one fist raised. An unstruck Sovereign's statue is plain gold. Also writes
 * the engraving on the plinth's front.
 */
final class Statue {
    /** The statue's size against a real player. */
    private static final float SCALE = 0.5f;
    private static final float PLINTH_TOP = SovereignBlock.PLINTH_TOP / 16f;
    private static final ResourceLocation GOLD =
            ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "textures/entity/sovereign_gold.png");
    /** Engraved letters: dark bronze on the gold. */
    private static final int ENGRAVED = 0x3B2A08;

    private final PlayerModel<LivingEntity> wide;
    private final PlayerModel<LivingEntity> slim;

    Statue(EntityModelSet models) {
        wide = new PlayerModel<>(models.bakeLayer(ModelLayers.PLAYER), false);
        slim = new PlayerModel<>(models.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    /** The statue, in block space (0 to 1), turned to face {@code yRot} (the way an entity's yaw counts). */
    void drawFigure(PoseStack ps, MultiBufferSource buffers, int light, int overlay, float yRot,
            @Nullable ResolvableProfile owner) {
        ResourceLocation texture = GOLD;
        boolean slimArms = false;
        if (owner != null) {
            PlayerSkin skin = Minecraft.getInstance().getSkinManager().getInsecureSkin(owner.gameProfile());
            texture = skin.texture();
            slimArms = skin.model() == PlayerSkin.Model.SLIM;
        }
        PlayerModel<LivingEntity> model = slimArms ? slim : wide;
        pose(model);
        ps.pushPose();
        ps.translate(0.5f, PLINTH_TOP, 0.5f);
        ps.mulPose(Axis.YP.rotationDegrees(180.0f - yRot));
        ps.scale(-SCALE, -SCALE, SCALE);
        ps.translate(0.0f, -1.501f, 0.0f);
        model.renderToBuffer(ps, buffers.getBuffer(model.renderType(texture)), light, overlay);
        ps.popPose();
    }

    /** The name and day on the plinth's front face. */
    void drawEngraving(PoseStack ps, MultiBufferSource buffers, int light, float yRot, Engraving engraving, Font font) {
        String[] lines = {engraving.name(), I18n.get("mintmachine_tweaks.engraving.day", engraving.day())};
        ps.pushPose();
        ps.translate(0.5f, 4.0f / 16f, 0.5f);
        ps.mulPose(Axis.YP.rotationDegrees(-yRot));
        ps.translate(0.0f, 0.0f, 6.0f / 16f + 0.002f);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            int width = Math.max(1, font.width(line));
            float scale = Math.min(0.0105f, (10.5f / 16f) / width);
            ps.pushPose();
            ps.translate(0.0f, i == 0 ? 0.055f : -0.055f, 0.0f);
            ps.scale(scale, -scale, scale);
            font.drawInBatch(line, -width / 2.0f, -4.0f, ENGRAVED, false, ps.last().pose(), buffers,
                    Font.DisplayMode.POLYGON_OFFSET, 0, light);
            ps.popPose();
        }
        ps.popPose();
    }

    /** Standing straight, right fist raised. */
    private static void pose(PlayerModel<LivingEntity> m) {
        m.young = false;
        m.crouching = false;
        m.riding = false;
        m.head.setRotation(-0.08f, 0.0f, 0.0f);
        m.body.setRotation(0.0f, 0.0f, 0.0f);
        m.rightArm.setRotation(-2.7f, 0.0f, 0.12f);
        m.leftArm.setRotation(0.0f, 0.0f, -0.10f);
        m.rightLeg.setRotation(0.0f, 0.0f, 0.03f);
        m.leftLeg.setRotation(0.0f, 0.0f, -0.03f);
        m.hat.copyFrom(m.head);
        m.jacket.copyFrom(m.body);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
    }
}
