package com.ultrapalms;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The living top of a palm: grows the tree upwards, then keeps it supplied with fruit. */
public class CrownBlock extends BaseEntityBlock implements BonemealableBlock {
    public static final IntegerProperty SIZE = IntegerProperty.create("size", 0, 3);
    public static final MapCodec<CrownBlock> CODEC = simpleCodec(p -> new CrownBlock(p, Species.DATE));
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 12, 13);
    public final Species species;

    public CrownBlock(Properties properties, Species species) {
        super(properties.randomTicks());
        this.species = species;
        registerDefaultState(stateDefinition.any().setValue(SIZE, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIZE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrownBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && neighbor.isAir()) {
            level.scheduleTick(pos, this, 2);
        }
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockState(pos.below()).isAir()) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            grow(state, level, pos, random);
        }
    }

    /** Bone meal grows a young palm one step, or ripens the fruit of a full-grown one. */
    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        if (state.getValue(SIZE) < 3) {
            return true;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState fruit = level.getBlockState(pos.below().relative(side));
            if (fruit.getBlock() instanceof FruitBlock && fruit.getValue(FruitBlock.AGE) < 2) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (state.getValue(SIZE) < 3) {
            grow(state, level, pos, random);
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos at = pos.below().relative(side);
            BlockState fruit = level.getBlockState(at);
            if (fruit.getBlock() instanceof FruitBlock && fruit.getValue(FruitBlock.AGE) < 2) {
                level.setBlock(at, fruit.setValue(FruitBlock.AGE, fruit.getValue(FruitBlock.AGE) + 1), 2);
            }
        }
    }

    public void grow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int size = state.getValue(SIZE);
        if (size < 3) {
            for (int y = 1; y <= species.step; y++) {
                if (!level.getBlockState(pos.above(y)).isAir()) {
                    return;
                }
            }
            // Place the new crown first so the old one is never left unsupported.
            BlockPos top = pos.above(species.step);
            level.setBlock(top, state.setValue(SIZE, size + 1), 3);
            BlockPos base = pos;
            while (isGrownTrunk(level.getBlockState(base.below()))) {
                base = base.below();
            }
            PalmBuilder.column(level, base, species, top.getY() - base.getY());
            if (size + 1 == 3) {
                PalmBuilder.addFruit(level, top.below(), species, random, 0);
            }
        } else {
            PalmBuilder.addFruit(level, pos.below(), species, random, 0);
        }
    }

    private boolean isGrownTrunk(BlockState state) {
        boolean own = state.is(PalmBuilder.trunk(species).getBlock())
                || species == Species.COCONUT && state.getBlock() instanceof SpiralTrunkBlock;
        return own && state.getValue(TrunkBlock.NATURAL);
    }
}
