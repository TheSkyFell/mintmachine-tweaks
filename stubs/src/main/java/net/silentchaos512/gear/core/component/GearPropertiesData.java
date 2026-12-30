package net.silentchaos512.gear.core.component;

import java.util.function.Supplier;

import net.silentchaos512.gear.api.property.GearProperty;
import net.silentchaos512.gear.api.property.GearPropertyValue;

/** Stub of Silent Gear 4.2.6's GearPropertiesData (only what the mods use). */
public final class GearPropertiesData {
    private GearPropertiesData() {
    }

    public <T, V extends GearPropertyValue<T>, P extends GearProperty<T, V>> V get(Supplier<P> property) {
        throw new UnsupportedOperationException("stub");
    }
}
