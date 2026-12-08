package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Livyatan;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Livyatan EMBRYO POD (a whale is a mammal: the lab grows its calf in an artificial womb, egg-shaped like the Smilodon's,
 * and a pair in the wild gives birth in the water): a sea-green glass pod that can lie under water (an AquaticEggBlock).
 * It cracks and "hatches" like the others - the calf comes out in the water, or, on a beach, flops down to it.
 */
public class LivyatanEggBlock extends AquaticEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<LivyatanEggBlock> CODEC = simpleCodec(LivyatanEggBlock::new);
    //#endif

    public LivyatanEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<LivyatanEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.LIVYATAN.get().create(level);
    }

    /** A parent's colours (stored on the pod), or one of the four at random (a pod a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Livyatan.VARIANT_NAMES.length ? stored : random.nextInt(Livyatan.VARIANT_NAMES.length));
    }
}
