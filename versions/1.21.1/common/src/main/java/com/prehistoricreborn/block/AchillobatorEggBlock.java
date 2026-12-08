package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Achillobator egg: an elongated rust-brown shell with dark blotches (a dromaeosaur's); it cracks and hatches like the others. */
public class AchillobatorEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<AchillobatorEggBlock> CODEC = simpleCodec(AchillobatorEggBlock::new);
    //#endif

    public AchillobatorEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<AchillobatorEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.ACHILLOBATOR.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < com.prehistoricreborn.entity.Achillobator.VARIANT_NAMES.length ? stored
                : random.nextInt(com.prehistoricreborn.entity.Achillobator.VARIANT_NAMES.length));
    }
}
