package alabaster.hearthandharvest.common.entity.cleaver;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Stub of Hearth and Harvest 1.5.1's ThrownCleaver (only what the mods use). */
public class ThrownCleaver extends AbstractArrow {
    public ThrownCleaver(Level level, LivingEntity shooter, ItemStack stack) {
        super(null, level);
        throw new UnsupportedOperationException("stub");
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        throw new UnsupportedOperationException("stub");
    }
}
