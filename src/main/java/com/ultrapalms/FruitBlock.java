package com.ultrapalms;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A fruit bunch hanging on the side of the trunk. FACING points away from the trunk. */
public class FruitBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
    public static final MapCodec<FruitBlock> CODEC = simpleCodec(p -> new FruitBlock(p, Species.DATE));
    public final Species species;

    public FruitBlock(Properties properties, Species species) {
        super(properties);
        this.species = species;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(AGE, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, AGE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FruitBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> Block.box(3, 0, 6, 13, 15, 16);
            case SOUTH -> Block.box(3, 0, 0, 13, 15, 10);
            case WEST -> Block.box(6, 0, 3, 16, 15, 13);
            default -> Block.box(0, 0, 3, 10, 15, 13);
        };
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.relative(state.getValue(FACING).getOpposite())).getBlock() instanceof TrunkBlock;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < 2 && random.nextInt(3) == 0) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(AGE) < 2) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            harvest(state, level, pos, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Drops the ripe fruit at dropAt and starts the bunch over. */
    public void harvest(BlockState state, Level level, BlockPos pos, BlockPos dropAt) {
        ItemStack fruit = switch (species) {
            case DATE -> new ItemStack(UltraPalms.DATES.get(), 4 + level.random.nextInt(4));
            case COCONUT -> new ItemStack(UltraPalms.COCONUT.get(), 2 + level.random.nextInt(2));
            case FOXTAIL -> new ItemStack(UltraPalms.FOXTAIL_FRUIT.get(), 2 + level.random.nextInt(3));
            case WINDMILL -> new ItemStack(UltraPalms.WINDMILL_FRUIT.get(), 3 + level.random.nextInt(3));
            case LICUALA -> new ItemStack(UltraPalms.LICUALA_FRUIT.get(), 2 + level.random.nextInt(3));
            case PAUROTIS -> new ItemStack(UltraPalms.PAUROTIS_FRUIT.get(), 3 + level.random.nextInt(3));
            case PSEUDOPHOENIX -> new ItemStack(UltraPalms.PSEUDOPHOENIX_FRUIT.get(), 2 + level.random.nextInt(3));
            default -> new ItemStack(UltraPalms.DOUM_FRUIT.get(), 3 + level.random.nextInt(3));
        };
        Block.popResource(level, dropAt, fruit);
        level.playSound(null, dropAt, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.setBlock(pos, state.setValue(AGE, 0), 2);
    }
}
