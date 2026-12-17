package io.wispforest.accessories.api;

import java.util.Map;

import net.minecraft.world.entity.LivingEntity;

/** Stub of Accessories 1.1.0-beta.54+1.21.1 (only what the mods use). */
public interface AccessoriesCapability {
    static AccessoriesCapability get(LivingEntity entity) {
        throw new UnsupportedOperationException("stub");
    }

    Map<String, AccessoriesContainer> getContainers();
}
