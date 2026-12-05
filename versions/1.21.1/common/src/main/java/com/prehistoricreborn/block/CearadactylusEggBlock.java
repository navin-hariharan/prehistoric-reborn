package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Cearadactylus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Cearadactylus clutch: two pale, leathery eggs in a scrape on a cliff ledge or a treetop platform; they split open and hatch like the others. */
public class CearadactylusEggBlock extends IndominusEggBlock {
    public static final MapCodec<CearadactylusEggBlock> CODEC = simpleCodec(CearadactylusEggBlock::new);

    public CearadactylusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<CearadactylusEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.CEARADACTYLUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Cearadactylus.VARIANT_NAMES.length ? stored : random.nextInt(Cearadactylus.VARIANT_NAMES.length));
    }
}
