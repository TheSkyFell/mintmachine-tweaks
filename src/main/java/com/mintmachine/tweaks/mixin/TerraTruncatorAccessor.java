package com.mintmachine.tweaks.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Botania's own tree felling, for axes built from Terrasteel and Gaia Spirit. */
@Pseudo
@Mixin(targets = "velrondevs.botania.common.item.equipment.tool.terrasteel.TerraTruncatorItem", remap = false)
public interface TerraTruncatorAccessor {
    @Accessor(value = "tickingSwappers", remap = false)
    static boolean mintmachine$isTicking() {
        throw new AssertionError();
    }

    @Invoker(value = "addBlockSwapper", remap = false)
    static void mintmachine$fell(Level level, Player player, ItemStack axe, BlockPos pos, int range, int speed) {
        throw new AssertionError();
    }
}
