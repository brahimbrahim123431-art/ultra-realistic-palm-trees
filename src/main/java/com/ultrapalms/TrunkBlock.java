package com.ultrapalms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Palm trunk. Trunks grown by a tree (NATURAL) fall when the part below is cut.
 * The upper blocks of a tall palm use BEND 1..4 to curve towards FACING without leaving their column.
 */
public class TrunkBlock extends Block implements BonemealableBlock {
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty BEND = IntegerProperty.create("bend", 0, 4);
    /** Sideways shift in pixels at the top of each bend level; must match the trunk models. */
    private static final double[] END = {0, 1.5, 5, 10, 16};
    private final VoxelShape shape;

    public TrunkBlock(Properties properties, int width) {
        super(properties);
        double min = (16 - width) / 2.0;
        this.shape = Block.box(min, 0, min, 16 - min, 16, 16 - min);
        registerDefaultState(stateDefinition.any().setValue(NATURAL, false)
                .setValue(FACING, Direction.NORTH).setValue(BEND, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NATURAL, FACING, BEND);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Vec3 offset = middleOffset(state);
        return shape.move(offset.x, 0, offset.z);
    }

    private static Vec3 along(BlockState state, double pixels) {
        Direction facing = state.getValue(FACING);
        return new Vec3(facing.getStepX() * pixels / 16, 0, facing.getStepZ() * pixels / 16);
    }

    /** Where the top of this block ends up; the crown sits there. */
    public static Vec3 topOffset(BlockState state) {
        if (state.getBlock() instanceof SpiralTrunkBlock) {
            return SpiralTrunkBlock.offset(state, 1);
        }
        return state.getBlock() instanceof TrunkBlock ? along(state, END[state.getValue(BEND)]) : Vec3.ZERO;
    }

    public static Vec3 middleOffset(BlockState state) {
        if (state.getBlock() instanceof SpiralTrunkBlock) {
            return SpiralTrunkBlock.offset(state, 0.5);
        }
        if (!(state.getBlock() instanceof TrunkBlock)) {
            return Vec3.ZERO;
        }
        int bend = state.getValue(BEND);
        return along(state, (END[Math.max(bend - 1, 0)] + END[bend]) / 2);
    }

    /** The growing crown soon gets out of reach, so bone meal on the trunk is passed up to it. */
    private BlockPos crownAbove(LevelReader level, BlockPos pos) {
        BlockPos top = pos.above();
        while (level.getBlockState(top).is(this)) {
            top = top.above();
        }
        return top;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        BlockPos top = crownAbove(level, pos);
        BlockState crown = level.getBlockState(top);
        return state.getValue(NATURAL) && crown.getBlock() instanceof CrownBlock block
                && block.isValidBonemealTarget(level, top, crown);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockPos top = crownAbove(level, pos);
        BlockState crown = level.getBlockState(top);
        if (crown.getBlock() instanceof CrownBlock block) {
            block.performBonemeal(level, random, top, crown);
        }
    }

    /** The fruit of a tall palm is out of reach, so using its trunk shakes down every ripe bunch. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(NATURAL)) {
            return InteractionResult.PASS;
        }
        BlockPos top = pos;
        while (level.getBlockState(top.above()).is(this)) {
            top = top.above();
        }
        boolean picked = false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos at = top.relative(side);
            BlockState fruit = level.getBlockState(at);
            if (fruit.getBlock() instanceof FruitBlock block && fruit.getValue(FruitBlock.AGE) == 2) {
                picked = true;
                if (!level.isClientSide) {
                    block.harvest(fruit, level, at, pos.relative(hit.getDirection()));
                }
            }
        }
        return picked ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && state.getValue(NATURAL) && neighbor.isAir()) {
            level.scheduleTick(pos, this, 2);
        }
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(NATURAL) && level.getBlockState(pos.below()).isAir()) {
            level.destroyBlock(pos, true);
        }
    }
}
