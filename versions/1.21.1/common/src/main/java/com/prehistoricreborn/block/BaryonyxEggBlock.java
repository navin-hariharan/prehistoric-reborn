package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Baryonyx egg: a dull olive-grey shell with dark speckles; it cracks and hatches like the others. */
public class BaryonyxEggBlock extends IndominusEggBlock {
    public static final MapCodec<BaryonyxEggBlock> CODEC = simpleCodec(BaryonyxEggBlock::new);

    public BaryonyxEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<BaryonyxEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.BARYONYX.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < com.prehistoricreborn.entity.Baryonyx.VARIANT_NAMES.length ? stored
                : random.nextInt(com.prehistoricreborn.entity.Baryonyx.VARIANT_NAMES.length));
    }
}
