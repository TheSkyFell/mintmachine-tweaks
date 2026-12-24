package net.p3pp3rf1y.sophisticatedstorage.block;

import java.util.function.Supplier;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public class LimitedBarrelBlock extends BarrelBlock {
    public LimitedBarrelBlock(int slots, Supplier<Integer> stackMultiplier, Supplier<Integer> upgradeSlots, float explosionResistance) {
        super(upgradeSlots, upgradeSlots, explosionResistance);
        throw new AssertionError("stub");
    }

    public int getBaseStackSizeMultiplier() {
        throw new AssertionError("stub");
    }
}
