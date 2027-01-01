package com.ultrapalms;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A straight, ringed trunk that gets thicker and thinner: used by the spindle and foxtail palms. */
public class ShapedTrunkBlock extends TrunkBlock {
    /** Thickness levels (0 thin, 5 swollen) at the bottom and top of the block. */
    public static final IntegerProperty BOTTOM = IntegerProperty.create("bottom", 0, 5);
    public static final IntegerProperty TOP = IntegerProperty.create("top", 0, 5);

    public ShapedTrunkBlock(Properties properties) {
        super(properties, 10);
        registerDefaultState(defaultBlockState().setValue(BOTTOM, 3).setValue(TOP, 3));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BOTTOM, TOP);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        double radius = 3.0 + 0.45 * (state.getValue(BOTTOM) + state.getValue(TOP));
        return Block.box(8 - radius, 0, 8 - radius, 8 + radius, 16, 8 + radius);
    }
}
