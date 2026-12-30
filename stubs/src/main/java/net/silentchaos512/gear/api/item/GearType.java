package net.silentchaos512.gear.api.item;

import java.util.Set;
import java.util.function.Supplier;

import net.neoforged.neoforge.common.ItemAbility;

/** Stub of Silent Gear 4.2.6's GearType (only what the mods use). */
public final class GearType {
    private GearType() {
        throw new UnsupportedOperationException("stub");
    }

    public static final class Builder {
        private Builder() {
        }

        public static Builder of(Supplier<GearType> parent) {
            throw new UnsupportedOperationException("stub");
        }

        public Builder toolActions(Set<ItemAbility> actions) {
            throw new UnsupportedOperationException("stub");
        }

        public GearType build() {
            throw new UnsupportedOperationException("stub");
        }
    }
}
