package net.p3pp3rf1y.sophisticatedcore.common.gui;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;

/** Stub of Sophisticated Core 1.5.52 (only the public signatures the mod uses). */
public abstract class StorageContainerMenuBase<S extends IStorageWrapper> extends AbstractContainerMenu {
    protected StorageContainerMenuBase(MenuType<?> type, int id) {
        super(type, id);
    }

    public abstract Optional<BlockPos> getBlockPosition();

    public S getStorageWrapper() {
        throw new AssertionError("stub");
    }
}
