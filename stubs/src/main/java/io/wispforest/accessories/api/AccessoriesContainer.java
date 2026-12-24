package io.wispforest.accessories.api;

import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.accessories.impl.ExpandedSimpleContainer;

/** Stub of Accessories 1.1.0-beta.54+1.21.1 (only what the mods use). */
public interface AccessoriesContainer {
    ExpandedSimpleContainer getAccessories();

    default SlotReference createReference(int index) {
        throw new UnsupportedOperationException("stub");
    }
}
