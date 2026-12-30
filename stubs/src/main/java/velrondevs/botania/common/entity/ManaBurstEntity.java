package velrondevs.botania.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;

/** Stub of Botania Revived 3.0.10's ManaBurstEntity. */
public abstract class ManaBurstEntity extends ThrowableProjectile {
    protected ManaBurstEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }
}
