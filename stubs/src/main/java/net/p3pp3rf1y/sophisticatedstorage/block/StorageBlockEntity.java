package net.p3pp3rf1y.sophisticatedstorage.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Stub of Sophisticated Storage 1.6.31 (only the public signatures the mod uses). */
public abstract class StorageBlockEntity extends BlockEntity {
    protected StorageBlockEntity(BlockPos pos, BlockState state, BlockEntityType<? extends StorageBlockEntity> type) {
        super(type, pos, state);
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        throw new AssertionError("stub");
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        throw new AssertionError("stub");
    }

    @Override
    public void setChanged() {
        throw new AssertionError("stub");
    }

    public StorageWrapper getStorageWrapper() {
        throw new AssertionError("stub");
    }

    public void changeStorageSize(int inventorySlots, int upgradeSlots) {
        throw new AssertionError("stub");
    }

    public boolean canUpgradeStorageTier(ServerLevel level) {
        throw new AssertionError("stub");
    }

    public boolean completePrimaryLinkedStorageTierUpgrade(ServerLevel level, int inventorySlots, int upgradeSlots) {
        throw new AssertionError("stub");
    }

    public boolean isLinkedStorage() {
        throw new AssertionError("stub");
    }

    public boolean isOpen() {
        throw new AssertionError("stub");
    }

    public void closeMenusForThisBlock() {
        throw new AssertionError("stub");
    }

    public void setBeingUpgraded(boolean beingUpgraded) {
        throw new AssertionError("stub");
    }
}
