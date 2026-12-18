package com.mintmachine.tweaks.endgame;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A placed Sovereign: whose statue it is (a player profile, filled in like a player head's) and its engraving. Both
 * come from the item when it is placed and go back onto it when it is broken (the loot table copies them).
 */
public class SovereignBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Nullable
    private ResolvableProfile owner;
    @Nullable
    private Engraving engraving;

    public SovereignBlockEntity(BlockPos pos, BlockState state) {
        super(EndgameContent.SOVEREIGN_BE.get(), pos, state);
    }

    @Nullable
    public ResolvableProfile owner() {
        return owner;
    }

    @Nullable
    public Engraving engraving() {
        return engraving;
    }

    private void setOwner(@Nullable ResolvableProfile profile) {
        synchronized (this) {
            owner = profile;
        }
        if (profile != null && !profile.isResolved()) {
            profile.resolve().thenAcceptAsync(resolved -> {
                owner = resolved;
                changed();
            }, SkullBlockEntity.CHECKED_MAIN_THREAD_EXECUTOR);
        } else {
            changed();
        }
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) {
            ResolvableProfile.CODEC.encodeStart(NbtOps.INSTANCE, owner).ifSuccess(t -> tag.put("profile", t));
        }
        if (engraving != null) {
            Engraving.CODEC.encodeStart(NbtOps.INSTANCE, engraving).ifSuccess(t -> tag.put("engraving", t));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("profile")) {
            ResolvableProfile.CODEC.parse(NbtOps.INSTANCE, tag.get("profile"))
                    .resultOrPartial(e -> LOGGER.error("[Endgame] Sovereign at {}: bad profile: {}", worldPosition, e))
                    .ifPresent(this::setOwner);
        } else {
            owner = null;
        }
        engraving = tag.contains("engraving")
                ? Engraving.CODEC.parse(NbtOps.INSTANCE, tag.get("engraving")).result().orElse(null)
                : null;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        engraving = input.get(EndgameContent.ENGRAVING.get());
        setOwner(input.get(DataComponents.PROFILE));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.PROFILE, owner);
        builder.set(EndgameContent.ENGRAVING.get(), engraving);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("profile");
        tag.remove("engraving");
    }
}
