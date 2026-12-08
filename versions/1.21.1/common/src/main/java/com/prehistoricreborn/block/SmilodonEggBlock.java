package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Smilodon EMBRYO POD. A mammal lays no eggs: the lab grows the cub as an embryo in an artificial womb - a sealed,
 * egg-shaped pod of warm amber fluid, the curled cub visible through its frosted shell - which goes through the same
 * incubation as an egg (it develops, the shell crazes as the cub stirs) and "hatches": the pod splits and the cub
 * climbs out. A breeding pair leaves one at its den the same way (the mod's breeding system), standing in for a
 * birth. A pod a parent left holds that parent's coat; a lab-made one a random coat - the pale Glacier coat likelier
 * in the cold.
 */
public class SmilodonEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<SmilodonEggBlock> CODEC = simpleCodec(SmilodonEggBlock::new);
    //#endif

    public SmilodonEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<SmilodonEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.SMILODON.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        int n = com.prehistoricreborn.entity.Smilodon.VARIANT_NAMES.length;
        if (stored < n) {
            baby.setVariantId(stored);
        } else if (level.getBiome(pos).value().getBaseTemperature() < 0.3F && random.nextBoolean()) {
            baby.setVariantId(3);                                  // the winter coat, born in the cold
        } else {
            baby.setVariantId(random.nextInt(n));
        }
    }
}
