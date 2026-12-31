package com.ultrapalms;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FruitBlockEntity extends BlockEntity {
    public FruitBlockEntity(BlockPos pos, BlockState state) {
        super(UltraPalms.FRUIT_ENTITY.get(), pos, state);
    }
}
