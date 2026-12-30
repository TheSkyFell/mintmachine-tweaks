package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mintmachine.tweaks.client.WornTanks;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Create: Fuel and Water Information's item list and fill levels: the Back Jetpack is added, and Create Stuff and
 * Netherite Additions' gear is measured against the 6400 it holds, so it no longer looks full until it's three quarters
 * empty.
 */
@Pseudo
@Mixin(targets = "com.jopgood.cfwinfo.common.data.TankDataManager", remap = false)
abstract class FuelOverlayDataMixin {
    @Shadow
    public static double getFuelLevel(ItemStack itemStack) {
        throw new AssertionError();
    }

    @Shadow
    public static double getWaterLevel(ItemStack itemStack) {
        throw new AssertionError();
    }

    @ModifyReturnValue(method = {"canItemStoreFuel", "canItemStoreWater"}, at = @At("RETURN"))
    private static boolean mintmachine_tweaks$backJetpack(boolean stores, ItemStack itemStack) {
        return stores || WornTanks.isBackJetpack(itemStack);
    }

    @ModifyReturnValue(method = "getFuelFraction", at = @At("RETURN"))
    private static double mintmachine_tweaks$fuelOfNetheriteGear(double fraction, ItemStack itemStack) {
        return WornTanks.fraction(itemStack, getFuelLevel(itemStack), fraction);
    }

    @ModifyReturnValue(method = "getWaterFraction", at = @At("RETURN"))
    private static double mintmachine_tweaks$waterOfNetheriteGear(double fraction, ItemStack itemStack) {
        return WornTanks.fraction(itemStack, getWaterLevel(itemStack), fraction);
    }
}
