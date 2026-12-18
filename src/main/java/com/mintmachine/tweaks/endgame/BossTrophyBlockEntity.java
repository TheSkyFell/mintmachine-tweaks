package com.mintmachine.tweaks.endgame;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Which boss a placed trophy shows; it comes from the item and goes back onto it (the loot table copies it). */
public class BossTrophyBlockEntity extends BlockEntity {
    @Nullable
    private ResourceLocation boss;
    /** Client only: the little model's entity, made when first drawn. */
    @Nullable
    public Object display;

    public BossTrophyBlockEntity(BlockPos pos, BlockState state) {
        super(EndgameContent.BOSS_TROPHY_BE.get(), pos, state);
    }

    @Nullable
    public ResourceLocation boss() {
        return boss;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (boss != null) {
            tag.putString("boss", boss.toString());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ResourceLocation was = boss;
        boss = tag.contains("boss") ? ResourceLocation.tryParse(tag.getString("boss")) : null;
        if (was == null ? boss != null : !was.equals(boss)) {
            display = null;
        }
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
        boss = input.get(EndgameContent.TROPHY_OF.get());
        display = null;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(EndgameContent.TROPHY_OF.get(), boss);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("boss");
    }
}
