package noobanidus.mods.lootr.common.api;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

import noobanidus.mods.lootr.common.api.adapter.ILootrDataAdapter;
import noobanidus.mods.lootr.common.api.data.blockentity.ILootrBlockEntity;

/** Compile-only stand-in: Lootr 1.21.1-1.11.38.128. */
public class LootrAPI {
    public static boolean isDisabled() {
        throw new AssertionError("stub");
    }

    public static boolean isLootTableBlacklisted(ResourceKey<LootTable> table) {
        throw new AssertionError("stub");
    }

    public static boolean isDimensionBlocked(ResourceKey<Level> dimension) {
        throw new AssertionError("stub");
    }

    public static boolean isWorldBorderSafe(Level level, BlockPos pos) {
        throw new AssertionError("stub");
    }

    public static BlockState replacementBlockState(BlockState state) {
        throw new AssertionError("stub");
    }

    public static <T extends BlockEntity> ILootrBlockEntity resolveBlockEntity(T blockEntity) {
        throw new AssertionError("stub");
    }

    public static <T> ILootrDataAdapter<T> getAdapter(T object) {
        throw new AssertionError("stub");
    }
}
