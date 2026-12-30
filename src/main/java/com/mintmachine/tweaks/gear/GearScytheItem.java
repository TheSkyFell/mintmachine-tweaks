package com.mintmachine.tweaks.gear;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.item.gear.GearSwordItem;
import net.silentchaos512.gear.util.GearHelper;

/**
 * A scythe built from parts. Using it on crops harvests and replants every ripe one around, further with a better
 * metal. As a weapon it is slow and wide; Better Combat gives it the sweep.
 */
public class GearScytheItem extends GearSwordItem {
    public GearScytheItem(Supplier<GearType> gearType) {
        super(gearType);
    }

    /**
     * Ahead of Quark's Simple Harvest, which would take the one crop clicked on, and after the claims have had their
     * say.
     */
    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, PlayerInteractEvent.RightClickBlock.class, event -> {
            if (event.getItemStack().getItem() instanceof GearScytheItem scythe
                    && !event.getEntity().isSecondaryUseActive()
                    && isCrop(event.getLevel().getBlockState(event.getPos()))) {
                InteractionResult result =
                        scythe.useOn(new UseOnContext(event.getEntity(), event.getHand(), event.getHitVec()));
                if (result.consumesAction()) {
                    event.setCancellationResult(result);
                    event.setCanceled(true);
                }
            }
        });
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack scythe = context.getItemInHand();
        BlockPos center = context.getClickedPos();
        if (player == null || GearHelper.isBroken(scythe)) {
            return super.useOn(context);
        }
        BlockState clicked = context.getLevel().getBlockState(center);
        if (!isCrop(clicked)) {
            center = center.above(); // the farmland under them will do
            if (!isCrop(context.getLevel().getBlockState(center))) {
                return super.useOn(context);
            }
        }
        int reach = GearRules.scytheReach(GearTiers.of(scythe));
        if (!(context.getLevel() instanceof ServerLevel level)) {
            for (BlockPos pos :
                    BlockPos.betweenClosed(center.offset(-reach, 0, -reach), center.offset(reach, 0, reach))) {
                if (young(context.getLevel().getBlockState(pos)) != null) {
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        }
        int crops = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-reach, 0, -reach), center.offset(reach, 0, reach))) {
            if (level.hasChunkAt(pos)
                    && level.mayInteract(player, pos)
                    && harvest(level, pos.immutable(), player, scythe)) {
                crops++;
            }
        }
        if (crops == 0) {
            return InteractionResult.PASS;
        }
        scythe.hurtAndBreak(GearRules.scytheWear(crops), player, LivingEntity.getSlotForHand(context.getHand()));
        player.causeFoodExhaustion(0.02F * GearRules.scytheWear(crops));
        level.playSound(null, center, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    private static boolean isCrop(BlockState state) {
        return state.getBlock() instanceof CropBlock || state.getBlock() instanceof NetherWartBlock;
    }

    /** What a ripe crop turns into when it is cut; null when there is nothing to cut. */
    private static BlockState young(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
            return crop.getStateForAge(0);
        }
        if (state.getBlock() instanceof NetherWartBlock
                && state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE) {
            return state.setValue(NetherWartBlock.AGE, 0);
        }
        return null;
    }

    private static boolean harvest(ServerLevel level, BlockPos pos, Player player, ItemStack scythe) {
        BlockState state = level.getBlockState(pos);
        BlockState young = young(state);
        if (young == null
                || NeoForge.EVENT_BUS
                        .post(new BlockEvent.BreakEvent(level, pos, state, player))
                        .isCanceled()) {
            return false; // somebody else's claim, for one
        }
        Item seed = state.getBlock().getCloneItemStack(level, pos, state).getItem();
        List<ItemStack> drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos), player, scythe);
        for (ItemStack drop : drops) { // one seed goes back into the ground
            if (drop.is(seed)) {
                drop.shrink(1);
                break;
            }
        }
        level.setBlock(pos, young, Block.UPDATE_ALL);
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                Block.popResource(level, pos, drop);
            }
        }
        return true;
    }
}
