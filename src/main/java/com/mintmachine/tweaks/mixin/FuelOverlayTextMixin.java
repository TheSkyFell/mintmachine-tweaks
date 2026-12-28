package com.mintmachine.tweaks.mixin;

import com.jopgood.cfwinfo.common.data.TankDataManager;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mintmachine.tweaks.client.WornTanks;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Create: Fuel and Water Information: when to show the overlay, and its text form, with the accessory slots added. */
@Pseudo
@Mixin(targets = "com.jopgood.cfwinfo.client.gui.TankGuiHelper", remap = false)
abstract class FuelOverlayTextMixin {
    @Shadow
    private static void addItemTooltip(List<Component> tooltip, String label, ItemStack item, boolean hasWater,
            boolean hasFuel, Player player) {
        throw new AssertionError();
    }

    @ModifyReturnValue(method = "canDisplayTankInfo", at = @At("RETURN"))
    private static boolean mintmachine_tweaks$orInASlot(boolean shown) {
        return shown || !WornTanks.inSlots(Minecraft.getInstance().player).isEmpty();
    }

    @ModifyReturnValue(method = "generateTankTooltip", at = @At("RETURN"))
    private static List<Component> mintmachine_tweaks$addSlots(List<Component> tooltip, Player player) {
        for (ItemStack stack : WornTanks.inSlots(player)) {
            addItemTooltip(tooltip, stack.getHoverName().getString(), stack, TankDataManager.canItemStoreWater(stack),
                    TankDataManager.canItemStoreFuel(stack), player);
        }
        return tooltip;
    }
}
