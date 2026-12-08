package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Moros;
import com.prehistoricreborn.entity.TyrannosaurusVariant;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Moros egg: a small, slim, pale grey-tan shell with dark streaks (the Mussentuchit floodplain). Cracks in 3 stages like the
 * others and hatches a chick of random sex, with a coat inherited from its parents (or a random one if a player
 * placed the egg).
 */
public class MorosEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<MorosEggBlock> CODEC = simpleCodec(MorosEggBlock::new);
    //#endif

    public MorosEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<MorosEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.MOROS.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(baby instanceof Moros moros)) return;
        boolean female = random.nextBoolean();
        moros.setFemale(female);
        moros.setTrexVariant(stored == VARIANT_BY_BIOME || !TyrannosaurusVariant.isValidId(stored)
                ? TyrannosaurusVariant.random(random, female)
                : TyrannosaurusVariant.byId(stored));
    }
}
