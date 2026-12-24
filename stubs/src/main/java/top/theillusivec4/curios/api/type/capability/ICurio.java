package top.theillusivec4.curios.api.type.capability;

import top.theillusivec4.curios.api.SlotContext;

/** Stub of Curios 9.6.1+1.21.1 (only what the mods use). */
public interface ICurio {
    default boolean canEquipFromUse(SlotContext slotContext) {
        throw new UnsupportedOperationException("stub");
    }
}
