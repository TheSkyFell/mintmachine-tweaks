package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.gear.BotaniaSets;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Armor built from Manasteel, Elementium and Terrasteel counts for Botania's armor sets, so the Helmets of Revealing,
 * the Ancient Wills on them and the pixies' effects work with it.
 */
@Pseudo
@Mixin(targets = {
        "velrondevs.botania.common.item.equipment.armor.manasteel.ManasteelArmorItem",
        "velrondevs.botania.common.item.equipment.armor.elementium.ElementiumArmorItem",
        "velrondevs.botania.common.item.equipment.armor.terrasteel.TerrasteelArmorItem"
}, remap = false)
abstract class BotaniaArmorSetMixin {
    @Inject(method = "hasArmorSetItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void mintmachine$builtArmorCounts(Player player, EquipmentSlot slot, CallbackInfoReturnable<Boolean> cir) {
        if (player != null && BotaniaSets.counts(this, player, slot)) {
            cir.setReturnValue(true);
        }
    }
}
