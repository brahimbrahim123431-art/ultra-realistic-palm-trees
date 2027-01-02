package com.ultrapalms;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;

/**
 * The corkscrew trunk that a few coconut palms grow. The trunk winds around its own column, one turn
 * every five blocks; the first two blocks open the spiral up from the root.
 */
public class SpiralTrunkBlock extends TrunkBlock {
    public static final IntegerProperty STEP = IntegerProperty.create("step", 0, 6);
    /** Must match the block models. */
    private static final double RADIUS = 13;
    private static final int TURN = 5;

    public SpiralTrunkBlock(Properties properties) {
        super(properties, 8);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STEP);
    }

    /** Which model belongs to the block {@code y} blocks above the root. */
    public static int step(int y) {
        return y < 2 ? y : 2 + (y - 2) % TURN;
    }

    /** Where the middle of the trunk is, {@code t} of the way up this block. */
    static Vec3 offset(BlockState state, double t) {
        double h = state.getValue(STEP) + t;
        double open = Math.min(1, h / 2);
        double radius = RADIUS * open * open * (3 - 2 * open) / 16;
        double angle = 2 * Math.PI * h / TURN;
        double x = Math.sin(angle) * radius;
        double z = -Math.cos(angle) * radius;
        return switch (state.getValue(FACING)) {
            case EAST -> new Vec3(-z, 0, x);
            case SOUTH -> new Vec3(-x, 0, -z);
            case WEST -> new Vec3(z, 0, -x);
            default -> new Vec3(x, 0, z);
        };
    }
}
