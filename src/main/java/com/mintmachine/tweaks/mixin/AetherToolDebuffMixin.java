package com.mintmachine.tweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mintmachine.tweaks.compat.AetherToolDebuff;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Makes the Aether's debuffed tools mine at bare-hand pace. See {@link AetherToolDebuff}. The whole method is wrapped
 * because it reassigns its {@code speed} parameter, so a return hook can't see the speed it was given. Runs on both
 * sides, like the Aether's own hook. Does nothing if the Aether isn't installed or the method changes.
 */
@Pseudo
@Mixin(targets = "com.aetherteam.aether.event.hooks.AbilityHooks$ToolHooks", remap = false)
abstract class AetherToolDebuffMixin {
    @WrapMethod(
            method =
                    "reduceToolEffectiveness(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/item/ItemStack;F)F",
            require = 0)
    private static float mintmachine_tweaks$bareHandPace(
            Player player, BlockState state, ItemStack stack, float speed, Operation<Float> original) {
        return AetherToolDebuff.adjust(speed, original.call(player, state, stack, speed));
    }
}
