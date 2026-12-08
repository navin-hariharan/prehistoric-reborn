package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Mosasaurus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Mosasaurus egg (the lab's: real mosasaurs bore live young, and a pair in the wild gives birth in the water): a soft,
 * leathery blue-grey shell speckled pale, that can lie under water (an AquaticEggBlock). It cracks and hatches like the
 * others - the hatchling comes out in the water, or, on a beach, flops down to it.
 */
public class MosasaurusEggBlock extends AquaticEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<MosasaurusEggBlock> CODEC = simpleCodec(MosasaurusEggBlock::new);
    //#endif

    public MosasaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<MosasaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.MOSASAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Mosasaurus.VARIANT_NAMES.length ? stored : random.nextInt(Mosasaurus.VARIANT_NAMES.length));
    }
}
