package com.mintmachine.tweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;

/** Who a crafting result slot belongs to (for FastWorkbench's slot, which checks its recipe when read). */
@Mixin(ResultSlot.class)
public interface ResultSlotAccessor {
    @Accessor("player")
    Player mintmachine_tweaks$player();
}
