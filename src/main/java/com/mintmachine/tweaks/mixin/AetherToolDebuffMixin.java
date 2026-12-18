package com.mintmachine.tweaks.mixin;

import com.mintmachine.tweaks.compat.AetherToolDebuff;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the Aether's debuffed tools mine at bare-hand pace. See {@link AetherToolDebuff}. Runs on both sides, like the
 * Aether's own hook. Does nothing if the Aether isn't installed or the method changes.
 */
@Pseudo
@Mixin(targets = "com.aetherteam.aether.event.hooks.AbilityHooks$ToolHooks", remap = false)
abstract class AetherToolDebuffMixin {
    @Inject(method = "reduceToolEffectiveness(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/item/ItemStack;F)F",
            at = @At("RETURN"), cancellable = true, require = 0)
    private static void mintmachine_tweaks$bareHandPace(Player player, BlockState state, ItemStack stack, float speed,
            CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(AetherToolDebuff.adjust(speed, cir.getReturnValueF()));
    }
}
