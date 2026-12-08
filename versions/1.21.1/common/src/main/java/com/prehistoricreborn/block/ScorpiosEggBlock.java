package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.ScorpiosRex;
import com.prehistoricreborn.entity.ScorpiosVariant;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Scorpios egg (laid alone - parthenogenesis): cracks and hatches like the other eggs. The chick grows up twice as
 * fast (about 10 minutes) - "its accelerated growth" - and, once grown, its mother will treat it as a rival.
 */
public class ScorpiosEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<ScorpiosEggBlock> CODEC = simpleCodec(ScorpiosEggBlock::new);
    //#endif

    public ScorpiosEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<ScorpiosEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.SCORPIOS_REX.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(baby instanceof ScorpiosRex scorpios)) return;
        scorpios.setScorpiosVariant(ScorpiosVariant.isValidId(stored) ? ScorpiosVariant.byId(stored) : ScorpiosVariant.OFFSPRING);
        scorpios.setAge(-12000);                     // accelerated growth: grown in half the time
    }
}
