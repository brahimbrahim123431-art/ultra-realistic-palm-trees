package com.ultrapalms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public final class PalmBuilder {
    private PalmBuilder() {
    }

    public static BlockState trunk(Species species) {
        TrunkBlock block = switch (species) {
            case DATE -> UltraPalms.DATE_TRUNK.get();
            case COCONUT -> UltraPalms.COCONUT_TRUNK.get();
            case DOUM -> UltraPalms.DOUM_TRUNK.get();
            case BISMARCK -> UltraPalms.BISMARCK_TRUNK.get();
            case FOXTAIL -> UltraPalms.FOXTAIL_TRUNK.get();
            case SPINDLE -> UltraPalms.SPINDLE_TRUNK.get();
            case WINDMILL -> UltraPalms.WINDMILL_TRUNK.get();
        };
        return block.defaultBlockState().setValue(TrunkBlock.NATURAL, true);
    }

    public static CrownBlock crown(Species species) {
        return switch (species) {
            case DATE -> UltraPalms.DATE_CROWN.get();
            case COCONUT -> UltraPalms.COCONUT_CROWN.get();
            case DOUM -> UltraPalms.DOUM_CROWN.get();
            case BISMARCK -> UltraPalms.BISMARCK_CROWN.get();
            case FOXTAIL -> UltraPalms.FOXTAIL_CROWN.get();
            case SPINDLE -> UltraPalms.SPINDLE_CROWN.get();
            case WINDMILL -> UltraPalms.WINDMILL_CROWN.get();
        };
    }

    /** True if the blocks above the base are free. */
    public static boolean hasRoom(LevelAccessor level, BlockPos base, int height) {
        for (int y = 1; y <= height; y++) {
            if (!level.getBlockState(base.above(y)).canBeReplaced()) {
                return false;
            }
        }
        return true;
    }

    public static void build(LevelAccessor level, BlockPos base, Species species, int height, int size, RandomSource random) {
        column(level, base, species, height);
        CrownBlock crown = crown(species);
        level.setBlock(base.above(height), crown.defaultBlockState().setValue(CrownBlock.SIZE, size), 3);
        if (size == 3) {
            addFruit(level, base.above(height - 1), species, random, random.nextInt(3));
        }
    }

    /** Places the trunk; the top four blocks of a tall palm curve to one side. */
    public static void column(LevelAccessor level, BlockPos base, Species species, int height) {
        // Derived from the position, so a palm keeps leaning the same way as it grows.
        Direction lean = Direction.from2DDataValue(Math.floorMod(base.getX() * 31 + base.getZ() * 17, 4));
        for (int y = 0; y < height; y++) {
            int bend = height >= 6 ? Math.max(0, y - (height - 5)) : 0;
            BlockState state = trunk(species).setValue(TrunkBlock.FACING, lean);
            if (state.getBlock() instanceof ShapedTrunkBlock) {
                // straight trunk; thickness follows the height within the whole tree
                state = state.setValue(ShapedTrunkBlock.BOTTOM, thickness(species, y / (double) height))
                        .setValue(ShapedTrunkBlock.TOP, thickness(species, (y + 1) / (double) height));
            } else {
                // windmill palms grow straight
                state = state.setValue(TrunkBlock.BEND, species == Species.WINDMILL ? 0 : bend);
            }
            level.setBlock(base.above(y), state, 3);
        }
    }

    private static int thickness(Species species, double t) {
        double level = species == Species.SPINDLE
                ? 1 + 4 * Math.pow(Math.max(0, Math.sin(Math.PI * t)), 1.3)
                : 1 + 2.4 * Math.max(0, Math.sin(Math.PI * (0.15 + 0.85 * t)));
        return (int) Math.round(level);
    }

    /** Hangs bunches on the free sides of the top trunk block. */
    public static void addFruit(LevelAccessor level, BlockPos top, Species species, RandomSource random, int age) {
        // The Bismarck and spindle palms bear nothing worth picking.
        if (species == Species.BISMARCK || species == Species.SPINDLE) {
            return;
        }
        FruitBlock fruit = switch (species) {
            case DATE -> UltraPalms.DATE_CLUSTER.get();
            case COCONUT -> UltraPalms.COCONUT_CLUSTER.get();
            case FOXTAIL -> UltraPalms.FOXTAIL_CLUSTER.get();
            case WINDMILL -> UltraPalms.WINDMILL_CLUSTER.get();
            default -> UltraPalms.DOUM_CLUSTER.get();
        };
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos pos = top.relative(side);
            if (level.getBlockState(pos).isAir() && random.nextInt(4) != 0) {
                level.setBlock(pos, fruit.defaultBlockState().setValue(FruitBlock.FACING, side).setValue(FruitBlock.AGE, age), 3);
            }
        }
    }
}
