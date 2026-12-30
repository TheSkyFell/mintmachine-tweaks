package com.mintmachine.tweaks.storage;

import com.mintmachine.tweaks.PackTweaks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.p3pp3rf1y.sophisticatedstorage.block.BarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.LimitedBarrelBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageBlockBase;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlock;
import net.p3pp3rf1y.sophisticatedstorage.block.TankBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.WoodStorageBlockEntity;

/**
 * Turns placed storage of one step into the next, with everything in it. A double chest takes two items.
 *
 * @param from the first one is the step before; any others can skip to this one too
 */
record StorageUpgrade(List<StorageFamily> from, StorageFamily to) {
    private boolean worksOn(Block block, String kind) {
        return from.stream().anyMatch(family -> block == family.block(kind));
    }

    /** Uses an upgrade item on a block. */
    InteractionResult use(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Block block = level.getBlockState(pos).getBlock();
        String kind = StorageFamily.kindOf(block);
        if (kind == null) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) {
            return worksOn(block, kind) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
        }
        Player player = context.getPlayer();
        if (!worksOn(block, kind)) {
            return refuse(
                    player,
                    Component.translatable(
                            "message.mintmachine_tweaks.storage.wrong_step",
                            from.getFirst().title()));
        }
        boolean free = player != null && player.getAbilities().instabuild;
        int used = block instanceof TankBlock
                ? upgradeTank(server, pos, player)
                : upgradeStorage(server, pos, player, free ? Integer.MAX_VALUE : stack.getCount());
        if (used == 0) {
            return InteractionResult.FAIL;
        }
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
        if (!free) {
            stack.shrink(used);
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult refuse(Player player, Component why) {
        if (player != null) {
            player.displayClientMessage(why, true);
        }
        return InteractionResult.FAIL;
    }

    /**
     * Tanks on top of each other are one tank, kept by its lowest block; one item upgrades them all, as with Botania's.
     */
    private int upgradeTank(ServerLevel level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof TankBlockEntity clicked)
                || !(to.block("tank") instanceof TankBlock target)) {
            return 0;
        }
        TankBlockEntity tank = clicked.getPrimary().orElse(clicked);
        if (tank.canChangeTier(target.getTier()) && tank.changeTier(target)) {
            return 1;
        }
        refuse(player, Component.translatable("message.mintmachine_tweaks.storage.busy"));
        return 0;
    }

    /** How many items it took: 0 if nothing was changed. */
    private int upgradeStorage(ServerLevel level, BlockPos clicked, Player player, int available) {
        List<Half> halves = halves(level, clicked);
        if (halves == null) {
            return 0;
        }
        for (Half half : halves) {
            if (half.old.isOpen() || half.old instanceof WoodStorageBlockEntity wood && wood.isPacked()) {
                refuse(player, Component.translatable("message.mintmachine_tweaks.storage.busy"));
                return 0;
            }
        }
        if (halves.size() > available) {
            refuse(player, Component.translatable("message.mintmachine_tweaks.storage.needs_two"));
            return 0;
        }
        if (!halves.getFirst().old.canUpgradeStorageTier(level)) {
            refuse(player, Component.translatable("message.mintmachine_tweaks.storage.linked"));
            return 0;
        }

        // Neither half may drop its contents or let go of the other while the blocks change
        for (Half half : halves) {
            half.old.closeMenusForThisBlock();
            half.old.setBeingUpgraded(true);
        }
        List<StorageBlockEntity> changed = new ArrayList<>();
        for (Half half : halves) {
            changed.add(replace(level, half, halves.size()));
        }
        changed.forEach(storage -> storage.setBeingUpgraded(false));
        for (int i = 0; i < halves.size(); i++) {
            Half half = halves.get(i);
            BlockState now = level.getBlockState(half.pos);
            now.updateNeighbourShapes(level, half.pos, Block.UPDATE_ALL);
            if (halves.size() == 2 && half.main && changed.get(i) instanceof ChestBlockEntity chest) {
                chest.changeSlots(chest.getStorageWrapper().getInventoryHandler().getSlots());
            }
            changed.get(i).setChanged();
            level.sendBlockUpdated(half.pos, now, now, Block.UPDATE_ALL);
        }
        return halves.size();
    }

    /** One block of the storage: a barrel or single chest is one half, a double chest two, its main half first. */
    private record Half(
            BlockPos pos, BlockState state, StorageBlockEntity old, StorageBlockBase target, boolean main) {}

    private List<Half> halves(ServerLevel level, BlockPos clicked) {
        Half first = half(level, clicked);
        if (first == null) {
            return null;
        }
        if (!(first.state.getBlock() instanceof ChestBlock)
                || first.state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
            return List.of(first);
        }
        Half second = half(level, clicked.relative(ChestBlock.getConnectedDirection(first.state)));
        if (second == null) {
            return null;
        }
        return first.main ? List.of(first, second) : List.of(second, first);
    }

    private Half half(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        String kind = StorageFamily.kindOf(state.getBlock());
        return kind != null
                        && worksOn(state.getBlock(), kind)
                        && to.block(kind) instanceof StorageBlockBase target
                        && level.getBlockEntity(pos) instanceof StorageBlockEntity old
                ? new Half(
                        pos.immutable(),
                        state,
                        old,
                        target,
                        !(old instanceof ChestBlockEntity chest) || chest.isMainChest())
                : null;
    }

    private static StorageBlockEntity replace(ServerLevel level, Half half, int halves) {
        CompoundTag contents = new CompoundTag();
        half.old.saveAdditional(contents, level.registryAccess());
        BlockState state = half.target.withPropertiesOf(half.state);
        if (state.hasProperty(BarrelBlock.OPEN)) {
            state = state.setValue(BarrelBlock.OPEN, false);
        }
        StorageBlockEntity storage = half.target.newBlockEntity(half.pos, state);
        storage.setBeingUpgraded(true);
        storage.loadAdditional(contents, level.registryAccess());

        level.removeBlockEntity(half.pos);
        level.setBlock(half.pos, state, Block.UPDATE_ALL);
        level.setBlockEntity(storage);

        // The main half of a double chest holds the slots of both
        int slots = half.target.getNumberOfInventorySlots() * (half.main ? halves : 1);
        int upgrades = half.target.getNumberOfUpgradeSlots();
        if (!storage.isLinkedStorage()) {
            storage.changeStorageSize(
                    slots - storage.getStorageWrapper().getInventoryHandler().getSlots(),
                    upgrades - storage.getStorageWrapper().getUpgradeHandler().getSlots());
        } else if (!storage.completePrimaryLinkedStorageTierUpgrade(level, slots, upgrades)) {
            PackTweaks.LOG.warn("Linked storage at {} kept its old size after its upgrade", half.pos);
        } else if (half.target instanceof LimitedBarrelBlock barrel) {
            // Linked limited barrels would hold no more than before until the world is loaded again
            storage.getStorageWrapper()
                    .getInventoryHandler()
                    .setBaseSlotLimit(Item.DEFAULT_MAX_STACK_SIZE * barrel.getBaseStackSizeMultiplier());
        }
        return storage;
    }
}
