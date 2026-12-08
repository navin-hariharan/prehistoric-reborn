package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.TyrannosaurusRex;
import com.prehistoricreborn.entity.TyrannosaurusVariant;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * T. rex egg: cracks in 3 stages on random ticks (~15 min) like the Indominus egg and hatches a T. rex chick of
 * random sex, with the coat inherited from its parents (or picked for the biome if a player placed the egg).
 */
public class TyrannosaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<TyrannosaurusEggBlock> CODEC = simpleCodec(TyrannosaurusEggBlock::new);
    //#endif

    public TyrannosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<TyrannosaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.TYRANNOSAURUS_REX.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(baby instanceof TyrannosaurusRex trex)) return;
        boolean female = random.nextBoolean();
        trex.setFemale(female);
        trex.setTrexVariant(stored == VARIANT_BY_BIOME || !TyrannosaurusVariant.isValidId(stored)
                ? TyrannosaurusVariant.forBiome(level.getBiome(pos), random, female)
                : TyrannosaurusVariant.byId(stored));
    }
}
