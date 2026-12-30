package com.mintmachine.tweaks.compat;

import com.mojang.logging.LogUtils;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * A chest whose stored data can't be found hands out an item handler with nothing behind it (NeoForge's InvWrapper
 * around null; Vanilla Backport's copper chests throw instead). Whatever reads it crashes: a hopper, a funnel, another
 * mod's scan. For every reader such a chest now has no inventory, and it is named in the log once per game start.
 */
public final class BrokenInventories {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Enough to find the blocks; keeps a badly damaged world from filling the log. */
    private static final int MAX_REPORTS = 100;
    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private BrokenInventories() {
    }

    /**
     * What the block's provider answers, or null (no such capability here) if that is a chest with nothing behind it.
     */
    @Nullable
    public static Object check(Supplier<Object> provider, Level level, BlockPos pos, BlockState state) {
        Object handler;
        try {
            handler = provider.get();
        } catch (NullPointerException e) {
            if (!(state.getBlock() instanceof ChestBlock)) {
                throw e;
            }
            report(level, pos, state, e);
            return null;
        }
        if (handler instanceof InvWrapper wrapper && wrapper.getInv() == null) {
            report(level, pos, state, null);
            return null;
        }
        return handler;
    }

    private static void report(Level level, BlockPos pos, BlockState state, @Nullable Exception cause) {
        String where = BuiltInRegistries.BLOCK.getKey(state.getBlock()) + " at " + pos.toShortString() + " in "
                + level.dimension().location();
        if (REPORTED.size() < MAX_REPORTS && REPORTED.add(where)) {
            LOGGER.warn("{} has a broken inventory (nothing behind its item handler) and is treated as having none. "
                    + "Breaking and placing the block again may fix it.", where, cause);
        }
    }
}
