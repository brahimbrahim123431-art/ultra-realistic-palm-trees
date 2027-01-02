package com.ultrapalms;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class PalmFeature extends Feature<NoneFeatureConfiguration> {
    private final Species species;

    public PalmFeature(Species species) {
        super(NoneFeatureConfiguration.CODEC);
        this.species = species;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos base = context.origin();
        RandomSource random = context.random();
        if (!level.getBlockState(base.below()).is(BlockTags.SAND) && !level.getBlockState(base.below()).is(BlockTags.DIRT)) {
            return false;
        }
        int height = species.youngHeight + 3 * species.step + random.nextInt(2);
        if (!level.getFluidState(base).isEmpty() || !level.getBlockState(base).canBeReplaced() || !PalmBuilder.hasRoom(level, base, height + 1)) {
            return false;
        }
        PalmBuilder.build(level, base, species, height, 3, random);
        PalmBuilder.clump(level, base, species, true, random);
        return true;
    }
}
