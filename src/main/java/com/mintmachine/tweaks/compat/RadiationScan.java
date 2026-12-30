package com.mintmachine.tweaks.compat;

import com.mojang.logging.LogUtils;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Split the Atom looks for radioactive items in every block inventory near a player or mob. A block whose item handler
 * has no inventory behind it (seen in a world updated from beta 3: NeoForge's InvWrapper around null) crashed the
 * server on each load. The scan now gets a copy of the slots; a block that can't be read is skipped and named in the
 * log, once per game start.
 */
public final class RadiationScan {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** As many slots as Split the Atom reads. */
    private static final int MAX_SLOTS = 256;
    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private RadiationScan() {
    }

    /**
     * A read-only copy of the block's slots, or null (Split the Atom's "no inventory") if there is none or it fails.
     */
    @Nullable
    public static IItemHandler read(Supplier<Object> lookup, ServerLevel level, BlockPos pos, BlockState state) {
        try {
            if (!(lookup.get() instanceof IItemHandler handler)) {
                return null;
            }
            return new Copy(SafeSlots.copy(handler::getSlots, handler::getStackInSlot, ItemStack.EMPTY, MAX_SLOTS));
        } catch (RuntimeException e) {
            String where = BuiltInRegistries.BLOCK.getKey(state.getBlock()) + " at " + pos.toShortString() + " in "
                    + level.dimension().location();
            if (REPORTED.add(where)) {
                LOGGER.warn("Split the Atom's radiation scan skipped {}: its inventory can't be read. "
                        + "Breaking and placing the block again may fix it.", where, e);
            }
            return null;
        }
    }

    private record Copy(List<ItemStack> slots) implements IItemHandler {
        @Override
        public int getSlots() {
            return slots.size();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slots.get(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}
