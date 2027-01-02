package com.ultrapalms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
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
            case LICUALA -> UltraPalms.LICUALA_TRUNK.get();
            case PAUROTIS -> UltraPalms.PAUROTIS_TRUNK.get();
            case COPERNICIA -> UltraPalms.COPERNICIA_TRUNK.get();
            case FALLAENSIS -> UltraPalms.FALLAENSIS_TRUNK.get();
            case TAHINA -> UltraPalms.TAHINA_TRUNK.get();
            case RAVENALA -> UltraPalms.RAVENALA_TRUNK.get();
            case PSEUDOPHOENIX -> UltraPalms.PSEUDOPHOENIX_TRUNK.get();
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
            case LICUALA -> UltraPalms.LICUALA_CROWN.get();
            case PAUROTIS -> UltraPalms.PAUROTIS_CROWN.get();
            case COPERNICIA -> UltraPalms.COPERNICIA_CROWN.get();
            case FALLAENSIS -> UltraPalms.FALLAENSIS_CROWN.get();
            case TAHINA -> UltraPalms.TAHINA_CROWN.get();
            case RAVENALA -> UltraPalms.RAVENALA_CROWN.get();
            case PSEUDOPHOENIX -> UltraPalms.PSEUDOPHOENIX_CROWN.get();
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
        build(level, base, species, height, size, random, isSpiral(species, random));
    }

    /** Three coconut palms in a hundred grow a corkscrew trunk. */
    public static boolean isSpiral(Species species, RandomSource random) {
        return species == Species.COCONUT && random.nextInt(100) < 3;
    }

    public static void build(LevelAccessor level, BlockPos base, Species species, int height, int size, RandomSource random,
                             boolean spiral) {
        column(level, base, species, height, spiral);
        CrownBlock crown = crown(species);
        level.setBlock(base.above(height), crown.defaultBlockState().setValue(CrownBlock.SIZE, size), 3);
        if (size == 3) {
            addFruit(level, base.above(height - 1), species, random, random.nextInt(3));
        }
    }

    /**
     * The paurotis palm grows as a clump: three more stems of different heights around the first one.
     * They stand on the diagonals, so no stem is in the way of another stem's fruit.
     */
    public static void clump(LevelAccessor level, BlockPos base, Species species, boolean grown, RandomSource random) {
        if (species != Species.PAUROTIS) {
            return;
        }
        int[][] corners = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
        int skipped = random.nextInt(corners.length);
        for (int i = 0; i < corners.length; i++) {
            if (i == skipped) {
                continue;
            }
            BlockPos at = base.offset(corners[i][0], 0, corners[i][1]);
            int size = grown ? 1 + random.nextInt(3) : 0;
            int height = species.youngHeight + size * species.step - random.nextInt(2);
            BlockState soil = level.getBlockState(at.below());
            if ((soil.is(BlockTags.SAND) || soil.is(BlockTags.DIRT)) && level.getBlockState(at).canBeReplaced()
                    && level.getFluidState(at).isEmpty() && hasRoom(level, at, height)) {
                build(level, at, species, height, size, random);
            }
        }
    }

    /** Places the trunk; the top four blocks of a tall palm curve to one side. */
    public static void column(LevelAccessor level, BlockPos base, Species species, int height) {
        // A growing palm keeps the kind of trunk it started with.
        column(level, base, species, height, level.getBlockState(base).getBlock() instanceof SpiralTrunkBlock);
    }

    private static void column(LevelAccessor level, BlockPos base, Species species, int height, boolean spiral) {
        // Derived from the position, so a palm keeps leaning the same way as it grows.
        Direction lean = Direction.from2DDataValue(Math.floorMod(base.getX() * 31 + base.getZ() * 17, 4));
        for (int y = 0; y < height; y++) {
            int bend = height >= 6 ? Math.max(0, y - (height - 5)) : 0;
            BlockState state = trunk(species).setValue(TrunkBlock.FACING, lean);
            if (spiral) {
                state = UltraPalms.SPIRAL_TRUNK.get().defaultBlockState().setValue(TrunkBlock.NATURAL, true)
                        .setValue(TrunkBlock.FACING, lean).setValue(SpiralTrunkBlock.STEP, SpiralTrunkBlock.step(y));
            } else if (state.getBlock() instanceof ShapedTrunkBlock) {
                // straight trunk; thickness follows the height within the whole tree
                state = state.setValue(ShapedTrunkBlock.BOTTOM, thickness(species, y / (double) height))
                        .setValue(ShapedTrunkBlock.TOP, thickness(species, (y + 1) / (double) height));
            } else {
                // windmill, paurotis and the two giant palms grow straight
                state = state.setValue(TrunkBlock.BEND, straight(species) ? 0 : bend);
            }
            level.setBlock(base.above(y), state, 3);
        }
    }

    private static boolean straight(Species species) {
        return species == Species.WINDMILL || species == Species.PAUROTIS
                || species == Species.FALLAENSIS || species == Species.TAHINA || species == Species.RAVENALA;
    }

    private static int thickness(Species species, double t) {
        if (species == Species.PSEUDOPHOENIX) {
            // slim at the root, swelling to a belly high up, then pinched under the crown
            double belly = t < 0.72 ? Math.pow(t / 0.72, 1.6) : Math.max(0, 1 - (t - 0.72) / 0.28);
            return (int) Math.round(1 + 4 * belly);
        }
        double level = species == Species.SPINDLE
                ? 1 + 4 * Math.pow(Math.max(0, Math.sin(Math.PI * t)), 1.3)
                : 1 + 2.4 * Math.max(0, Math.sin(Math.PI * (0.15 + 0.85 * t)));
        return (int) Math.round(level);
    }

    /** Hangs bunches on the free sides of the top trunk block. */
    public static void addFruit(LevelAccessor level, BlockPos top, Species species, RandomSource random, int age) {
        // The Bismarck, spindle, petticoat and giant palms bear nothing worth picking.
        if (species == Species.BISMARCK || species == Species.SPINDLE || species == Species.COPERNICIA
                || species == Species.FALLAENSIS || species == Species.TAHINA || species == Species.RAVENALA) {
            return;
        }
        FruitBlock fruit = switch (species) {
            case DATE -> UltraPalms.DATE_CLUSTER.get();
            case COCONUT -> UltraPalms.COCONUT_CLUSTER.get();
            case FOXTAIL -> UltraPalms.FOXTAIL_CLUSTER.get();
            case WINDMILL -> UltraPalms.WINDMILL_CLUSTER.get();
            case LICUALA -> UltraPalms.LICUALA_CLUSTER.get();
            case PAUROTIS -> UltraPalms.PAUROTIS_CLUSTER.get();
            case PSEUDOPHOENIX -> UltraPalms.PSEUDOPHOENIX_CLUSTER.get();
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
