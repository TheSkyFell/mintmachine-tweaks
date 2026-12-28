package com.mintmachine.tweaks.compat;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;

import net.neoforged.fml.ModList;

import noobanidus.mods.lootr.common.api.LootrAPI;
import noobanidus.mods.lootr.common.api.LootrTags;
import noobanidus.mods.lootr.common.api.adapter.ILootrDataAdapter;
import noobanidus.mods.lootr.common.api.data.blockentity.ILootrBlockEntity;
import noobanidus.mods.lootr.common.block.entity.BlockEntityTicker;

/**
 * Keeps loot per player when the world ticks on several threads (Tessellate). When something looks inside an unopened
 * loot container, Lootr swaps the container for its own and stops the game from rolling the loot, but only on the server
 * thread. On a Tessellate thread it logs an error and lets the roll go ahead, and the container is an ordinary one from
 * then on: the first player to open it takes everything.
 */
public final class LootrOffThread {
    private static final boolean LOOTR = ModList.get() != null && ModList.get().isLoaded("lootr");

    private LootrOffThread() {
    }

    /**
     * Whether the roll has to stop: the container is one Lootr replaces, and it's in Lootr's queue now. The queue takes
     * containers from any thread, and Lootr empties it on the server thread.
     */
    public static boolean leaveToLootr(Object container) {
        return LOOTR && container instanceof BlockEntity blockEntity
                && blockEntity.getLevel() instanceof ServerLevel level
                && !level.getServer().isSameThread()
                && Queue.add(blockEntity, level);
    }

    /** Lootr's classes, loaded only when Lootr is there. */
    private static final class Queue {
        /** The rules of Lootr's own check, apart from the thread and the chunks around, which its queue waits for. */
        static boolean add(BlockEntity blockEntity, ServerLevel level) {
            if (LootrAPI.isDisabled()
                    || LootrTags.BlockEntity.isTagged(blockEntity, LootrTags.BlockEntity.CONVERT_BLACKLIST)
                    || blockEntity instanceof ILootrBlockEntity
                    || LootrAPI.resolveBlockEntity(blockEntity) != null
                    || LootrAPI.isDimensionBlocked(level.dimension())
                    || !LootrAPI.isWorldBorderSafe(level, blockEntity.getBlockPos())
                    || LootrAPI.replacementBlockState(blockEntity.getBlockState()) == null) {
                return false;
            }
            ILootrDataAdapter<BlockEntity> adapter = LootrAPI.getAdapter(blockEntity);
            ResourceKey<LootTable> table = adapter == null ? null : adapter.getLootTable(blockEntity);
            if (table == null || LootrAPI.isLootTableBlacklisted(table)) {
                return false;
            }
            BlockEntityTicker.addEntity(blockEntity, level, new ChunkPos(blockEntity.getBlockPos()));
            return true;
        }
    }
}
