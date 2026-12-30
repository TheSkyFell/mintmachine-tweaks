package com.mintmachine.tweaks.mixin;

import com.jopgood.cfwinfo.common.config.CommonConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mintmachine.tweaks.client.WornTanks;
import com.mojang.blaze3d.systems.RenderSystem;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Create: Fuel and Water Information's tank picture: one more tank for each tank or jetpack in an accessory slot. */
@Pseudo
@Mixin(targets = "com.jopgood.cfwinfo.client.gui.TankSpriteOverlay", remap = false)
abstract class FuelOverlaySpriteMixin {
    /** The width of one tank in the overlay's sprite sheet. */
    private static final int MINTMACHINE_TWEAKS$TANK_WIDTH = 15;

    @Shadow
    private void renderSingleTankDisplay(
            GuiGraphics graphics, int scaledX, int scaledY, ItemStack tankItem, int itemZ) {
        throw new AssertionError();
    }

    @Inject(
            method =
                    "renderCompositeAt(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/entity/player/Player;I)V",
            at = @At("HEAD"),
            cancellable = true)
    private void mintmachine_tweaks$drawAll(
            GuiGraphics graphics, int gx, int gy, Player player, int itemZ, CallbackInfo ci) {
        if (WornTanks.inSlots(player).isEmpty()) {
            return;
        }
        ci.cancel();
        List<ItemStack> items = WornTanks.all(player);
        float scale = (float) CommonConfig.getSpriteScaleFactor();
        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1);
        // Drawing an item's icon changes the blending: put it back, so that every tank looks like the first
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        for (int i = 0; i < items.size(); i++) {
            if (blend) {
                RenderSystem.enableBlend();
            } else {
                RenderSystem.disableBlend();
            }
            RenderSystem.setShaderColor(1, 1, 1, CommonConfig.getOverlayOpacity() / 100F);
            renderSingleTankDisplay(
                    graphics,
                    (int) (gx / scale) + i * MINTMACHINE_TWEAKS$TANK_WIDTH,
                    (int) (gy / scale),
                    items.get(i),
                    itemZ);
        }
        RenderSystem.setShaderColor(1, 1, 1, 1);
        graphics.pose().popPose();
    }

    @ModifyReturnValue(method = "compositeWidthPx", at = @At("RETURN"))
    private static int mintmachine_tweaks$widthOfAll(int width, Player player) {
        if (WornTanks.inSlots(player).isEmpty()) {
            return width;
        }
        return (int) (WornTanks.all(player).size()
                * MINTMACHINE_TWEAKS$TANK_WIDTH
                * (float) CommonConfig.getSpriteScaleFactor());
    }
}
