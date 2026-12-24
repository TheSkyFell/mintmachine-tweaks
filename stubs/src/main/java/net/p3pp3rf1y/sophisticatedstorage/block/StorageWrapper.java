package net.p3pp3rf1y.sophisticatedstorage.block;

import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeHandler;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public abstract class StorageWrapper implements IStorageWrapper {
    public UpgradeHandler getUpgradeHandler() {
        throw new AssertionError("stub");
    }

    public InventoryHandler getInventoryHandler() {
        throw new AssertionError("stub");
    }
}
