package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Dimetrodon;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Dimetrodon egg: a leathery, rust-red shell mottled darker - an egg of the Permian red beds; it cracks and hatches like the others. */
public class DimetrodonEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<DimetrodonEggBlock> CODEC = simpleCodec(DimetrodonEggBlock::new);
    //#endif

    public DimetrodonEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<DimetrodonEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.DIMETRODON.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Dimetrodon.VARIANT_NAMES.length ? stored : random.nextInt(Dimetrodon.VARIANT_NAMES.length));
    }
}
