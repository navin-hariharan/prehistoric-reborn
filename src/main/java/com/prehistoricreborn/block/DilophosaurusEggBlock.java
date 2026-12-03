package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Dilophosaurus egg: speckled sandy shell; it cracks and hatches like the others. */
public class DilophosaurusEggBlock extends IndominusEggBlock {
    public static final MapCodec<DilophosaurusEggBlock> CODEC = simpleCodec(DilophosaurusEggBlock::new);

    public DilophosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<DilophosaurusEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.DILOPHOSAURUS.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(0);
    }
}
