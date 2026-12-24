package net.p3pp3rf1y.sophisticatedcore.api;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.p3pp3rf1y.sophisticatedcore.inventory.ITrackedContentsItemHandler;

/** Stub of Sophisticated Core 1.5.52 (only the public signatures the mod uses). */
public interface IStorageWrapper {
    ITrackedContentsItemHandler getInventoryForInputOutput();

    Optional<UUID> getContentsUuid();

    default Optional<IEnergyStorage> getEnergyStorage() {
        throw new AssertionError("stub");
    }

    default ItemStack getWrappedStorageStack() {
        throw new AssertionError("stub");
    }
}
