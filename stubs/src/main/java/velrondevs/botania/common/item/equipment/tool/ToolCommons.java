package velrondevs.botania.common.item.equipment.tool;

import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Stub of Botania Revived 3.0.10's ToolCommons (only what the mods use). */
public final class ToolCommons {
    private ToolCommons() {
    }

    public static int damageItemIfPossible(ItemStack stack, int amount, LivingEntity entity, int manaPerDamage) {
        throw new UnsupportedOperationException("stub");
    }

    public static void removeBlocksInIteration(Player player, ItemStack stack, Level world, BlockPos centerPos,
            Vec3i startDelta, Vec3i endDelta, Predicate<BlockState> filter) {
        throw new UnsupportedOperationException("stub");
    }
}
