package dev.lopyluna.slag.content.blocks.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;

/** Slag n' Embers 1.2b (MIT). */
public final class MultiQueue {
    public static void settle(FluidMultiBlockEntity controller, List<Sweep> urgent, List<Sweep> later) {
        throw new UnsupportedOperationException();
    }

    public static void connect(Level level, Area area, boolean inside) {
        throw new UnsupportedOperationException();
    }

    public record Area(BlockPos origin, int widthX, int widthZ, int height) {
    }

    public static final class Sweep {
    }
}
