package com.ultrapalms;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CrownBlockEntity extends BlockEntity {
    public CrownBlockEntity(BlockPos pos, BlockState state) {
        super(UltraPalms.CROWN_ENTITY.get(), pos, state);
    }
}
