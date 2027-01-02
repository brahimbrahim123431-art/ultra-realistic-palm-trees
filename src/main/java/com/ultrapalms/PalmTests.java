package com.ultrapalms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Run by the game test server during the GitHub build. */
@GameTestHolder(UltraPalms.MODID)
@PrefixGameTestTemplate(false)
public class PalmTests {
    private static final BlockPos BASE = new BlockPos(8, 2, 8);

    private static void plantAndGrow(GameTestHelper helper, PalmSaplingBlock sapling, Species species, CrownBlock crown) {
        helper.setBlock(BASE.below(), Blocks.DIRT);
        helper.setBlock(BASE, sapling);
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(BASE);
        for (int i = 0; i < 3; i++) {
            BlockState state = level.getBlockState(base);
            sapling.advance(state, level, base, level.random);
        }
        int height = species.youngHeight;
        for (int size = 0; size < 3; size++) {
            BlockPos top = base.above(height);
            BlockState state = level.getBlockState(top);
            if (!state.is(crown)) {
                helper.fail("missing crown at size " + size);
            }
            crown.grow(state, level, top, level.random);
            height += species.step;
        }
        if (!level.getBlockState(base.above(height)).is(crown)) {
            helper.fail("palm did not reach full height");
        }
        // Cutting the base must bring the whole palm down.
        level.destroyBlock(base, true);
        int finalHeight = height;
        helper.succeedWhen(() -> {
            if (!level.getBlockState(base.above(finalHeight)).isAir()) {
                helper.fail("crown still standing");
            }
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void datePalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.DATE_SAPLING.get(), Species.DATE, UltraPalms.DATE_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void coconutPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.COCONUT_SAPLING.get(), Species.COCONUT, UltraPalms.COCONUT_CROWN.get());
    }

    @GameTest(template = "empty")
    public static void ripeFruitCanBeHarvested(GameTestHelper helper) {
        helper.setBlock(BASE, UltraPalms.DATE_TRUNK.get());
        BlockPos fruit = BASE.north();
        helper.setBlock(fruit, UltraPalms.DATE_CLUSTER.get().defaultBlockState()
                .setValue(FruitBlock.FACING, Direction.NORTH).setValue(FruitBlock.AGE, 2));
        helper.useBlock(fruit);
        helper.assertBlockProperty(fruit, FruitBlock.AGE, 0);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void usingTrunkPicksFruitFromTallPalm(GameTestHelper helper) {
        helper.setBlock(BASE.below(), Blocks.DIRT);
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(BASE);
        PalmBuilder.build(level, base, Species.DATE, 11, 3, level.random);
        BlockPos top = BASE.above(10);
        if (helper.getBlockState(top).getValue(TrunkBlock.BEND) != 4) {
            helper.fail("top of a tall palm is not curved");
        }
        BlockPos fruit = top.north();
        helper.setBlock(fruit, UltraPalms.DATE_CLUSTER.get().defaultBlockState()
                .setValue(FruitBlock.FACING, Direction.NORTH).setValue(FruitBlock.AGE, 2));
        helper.useBlock(BASE);
        helper.assertBlockProperty(fruit, FruitBlock.AGE, 0);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void boneMealOnSaplingThenTrunkGivesTallPalm(GameTestHelper helper) {
        helper.setBlock(BASE.below(), Blocks.DIRT);
        helper.setBlock(BASE, UltraPalms.DATE_SAPLING.get());
        // The same item a player clicks with.
        for (int i = 0; i < 6; i++) {
            BlockPos at = helper.absolutePos(BASE);
            if (!BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), helper.getLevel(), at)) {
                helper.fail("bone meal refused on click " + (i + 1));
            }
        }
        if (!helper.getBlockState(BASE.above(11)).is(UltraPalms.DATE_CROWN.get())) {
            helper.fail("six uses of bone meal did not give a full-grown palm");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void doumPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.DOUM_SAPLING.get(), Species.DOUM, UltraPalms.DOUM_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void bismarckPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.BISMARCK_SAPLING.get(), Species.BISMARCK, UltraPalms.BISMARCK_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void foxtailPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.FOXTAIL_SAPLING.get(), Species.FOXTAIL, UltraPalms.FOXTAIL_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void spindlePalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.SPINDLE_SAPLING.get(), Species.SPINDLE, UltraPalms.SPINDLE_CROWN.get());
    }

    @GameTest(template = "empty")
    public static void spindleTrunkIsSwollenInTheMiddle(GameTestHelper helper) {
        helper.setBlock(BASE.below(), Blocks.DIRT);
        ServerLevel level = helper.getLevel();
        PalmBuilder.build(level, helper.absolutePos(BASE), Species.SPINDLE, 8, 3, level.random);
        int low = helper.getBlockState(BASE).getValue(ShapedTrunkBlock.BOTTOM);
        int middle = helper.getBlockState(BASE.above(4)).getValue(ShapedTrunkBlock.BOTTOM);
        int high = helper.getBlockState(BASE.above(7)).getValue(ShapedTrunkBlock.TOP);
        if (middle <= low || middle <= high) {
            helper.fail("spindle trunk is not swollen: " + low + " " + middle + " " + high);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void windmillPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.WINDMILL_SAPLING.get(), Species.WINDMILL, UltraPalms.WINDMILL_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void licualaPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.LICUALA_SAPLING.get(), Species.LICUALA, UltraPalms.LICUALA_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void paurotisPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.PAUROTIS_SAPLING.get(), Species.PAUROTIS, UltraPalms.PAUROTIS_CROWN.get());
    }

    @GameTest(template = "empty")
    public static void paurotisSaplingGrowsIntoAClump(GameTestHelper helper) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                helper.setBlock(BASE.offset(x, -1, z), Blocks.DIRT);
            }
        }
        helper.setBlock(BASE, UltraPalms.PAUROTIS_SAPLING.get());
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(BASE);
        for (int i = 0; i < 3; i++) {
            UltraPalms.PAUROTIS_SAPLING.get().advance(level.getBlockState(base), level, base, level.random);
        }
        int stems = 0;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (helper.getBlockState(BASE.offset(x, 0, z)).is(UltraPalms.PAUROTIS_TRUNK.get())) {
                    stems++;
                }
            }
        }
        if (stems != 4) {
            helper.fail("expected a clump of four stems, found " + stems);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void spiralCoconutPalmStaysSpiralAndFalls(GameTestHelper helper) {
        helper.setBlock(BASE.below(), Blocks.DIRT);
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(BASE);
        PalmBuilder.build(level, base, Species.COCONUT, 3, 0, level.random, true);
        int height = 3;
        for (int size = 0; size < 3; size++) {
            BlockPos top = base.above(height);
            UltraPalms.COCONUT_CROWN.get().grow(level.getBlockState(top), level, top, level.random);
            height += Species.COCONUT.step;
        }
        for (int y = 0; y < height; y++) {
            if (!level.getBlockState(base.above(y)).is(UltraPalms.SPIRAL_TRUNK.get())) {
                helper.fail("trunk is not spiral at height " + y);
            }
        }
        if (!level.getBlockState(base.above(height)).is(UltraPalms.COCONUT_CROWN.get())) {
            helper.fail("no crown on the spiral palm");
        }
        level.destroyBlock(base, true);
        int finalHeight = height;
        helper.succeedWhen(() -> {
            if (!level.getBlockState(base.above(finalHeight)).isAir()) {
                helper.fail("crown still standing");
            }
        });
    }

    @GameTest(template = "empty")
    public static void threeInAHundredCoconutPalmsAreSpiral(GameTestHelper helper) {
        RandomSource random = RandomSource.create(1L);
        int spiral = 0;
        for (int i = 0; i < 100000; i++) {
            if (PalmBuilder.isSpiral(Species.COCONUT, random)) {
                spiral++;
            }
            if (PalmBuilder.isSpiral(Species.DATE, random)) {
                helper.fail("a date palm came out spiral");
            }
        }
        if (spiral < 2700 || spiral > 3300) {
            helper.fail("expected about 3000 spiral palms, got " + spiral);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void petticoatPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.COPERNICIA_SAPLING.get(), Species.COPERNICIA, UltraPalms.COPERNICIA_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void fallaensisPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.FALLAENSIS_SAPLING.get(), Species.FALLAENSIS, UltraPalms.FALLAENSIS_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void tahinaPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.TAHINA_SAPLING.get(), Species.TAHINA, UltraPalms.TAHINA_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void ravenalaPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.RAVENALA_SAPLING.get(), Species.RAVENALA, UltraPalms.RAVENALA_CROWN.get());
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void pseudophoenixPalmGrowsAndFalls(GameTestHelper helper) {
        plantAndGrow(helper, UltraPalms.PSEUDOPHOENIX_SAPLING.get(), Species.PSEUDOPHOENIX, UltraPalms.PSEUDOPHOENIX_CROWN.get());
    }

    /** Every palm has a biome of its own, and new terrain in that biome really gets it. */
    @GameTest(template = "empty")
    public static void everyPalmHasItsOwnBiome(GameTestHelper helper) {
        String[][] homes = {
                {"date", "desert"},
                {"coconut", "beach"},
                {"doum", "savanna"},
                {"bismarck", "savanna_plateau"},
                {"foxtail", "windswept_savanna"},
                {"spindle", "flower_forest"},
                {"windmill", "forest"},
                {"licuala", "jungle"},
                {"paurotis", "swamp"},
                {"copernicia", "sunflower_plains"},
                {"fallaensis", "plains"},
                {"tahina", "mangrove_swamp"},
                {"ravenala", "sparse_jungle"},
                {"pseudophoenix", "wooded_badlands"},
        };
        if (homes.length != Species.values().length) {
            helper.fail("a palm has no biome");
        }
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        for (String[] home : homes) {
            ResourceKey<PlacedFeature> palm = ResourceKey.create(Registries.PLACED_FEATURE,
                    ResourceLocation.fromNamespaceAndPath("ultra_palms", home[0] + "_palm"));
            int found = 0;
            for (var biome : biomes.holders().toList()) {
                if (biome.value().getGenerationSettings().features().stream()
                        .anyMatch(step -> step.stream().anyMatch(feature -> feature.is(palm)))) {
                    found++;
                    if (!biome.key().location().getPath().equals(home[1])) {
                        helper.fail(home[0] + " palm also grows in " + biome.key().location());
                    }
                }
            }
            if (found != 1) {
                helper.fail(home[0] + " palm does not grow in " + home[1]);
            }
        }
        helper.succeed();
    }
}
