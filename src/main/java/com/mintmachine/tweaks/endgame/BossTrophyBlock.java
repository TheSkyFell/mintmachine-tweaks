package com.mintmachine.tweaks.endgame;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A boss trophy: a small stand with a little model of the boss on it ({@code TrophyRenderer}), facing its placer. */
public class BossTrophyBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<BossTrophyBlock> CODEC = simpleCodec(BossTrophyBlock::new);

    /** Top of the stand, in sixteenths: the model stands here. */
    public static final int STAND_TOP = 4;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, STAND_TOP, 14),
            Block.box(4, STAND_TOP, 4, 12, 14, 12));

    public BossTrophyBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BossTrophyBlockEntity(pos, state);
    }
}
