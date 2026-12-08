package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Tarbosaurus;
import com.prehistoricreborn.entity.TyrannosaurusVariant;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Tarbosaurus egg: a long, rough, sand-coloured shell blotched with rust (the Nemegt sands). Cracks in 3 stages like the
 * others and hatches a chick of random sex, with a coat inherited from its parents (or a random one if a player
 * placed the egg).
 */
public class TarbosaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<TarbosaurusEggBlock> CODEC = simpleCodec(TarbosaurusEggBlock::new);
    //#endif

    public TarbosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<TarbosaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.TARBOSAURUS.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(baby instanceof Tarbosaurus tarbo)) return;
        boolean female = random.nextBoolean();
        tarbo.setFemale(female);
        tarbo.setTrexVariant(stored == VARIANT_BY_BIOME || !TyrannosaurusVariant.isValidId(stored)
                ? TyrannosaurusVariant.random(random, female)
                : TyrannosaurusVariant.byId(stored));
    }
}
