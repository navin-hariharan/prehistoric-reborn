package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Stenonychosaurus;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Stenonychosaurus clutch: the Troodon's nest (paired eggs standing on end in a dish of mud), cream-olive shells speckled
 * dark brown. Brooded like the Troodon's (a parent sitting on it hatches it sooner); a pair of chicks hatches, taking a
 * parent's colours (never the dinosauroid's: that one is a name), and the chicks of a tamed pair belong to their owner.
 */
public class StenonychosaurusEggBlock extends TroodonEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<StenonychosaurusEggBlock> CODEC = simpleCodec(StenonychosaurusEggBlock::new);
    //#endif

    public StenonychosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    @SuppressWarnings("unchecked")
    public MapCodec<TroodonEggBlock> codec() {
        return (MapCodec<TroodonEggBlock>) (MapCodec<?>) CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.STENONYCHOSAURUS.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Stenonychosaurus.NATURAL_VARIANTS ? stored : random.nextInt(Stenonychosaurus.NATURAL_VARIANTS));
        if (baby instanceof SmallPetDinosaur chick) SmallPetDinosaur.adoptFromNest(chick, level, pos);
    }
}
