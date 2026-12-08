package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Zhenyuanopterus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Zhenyuanopterus clutch: two soft, leathery, pliable eggs (as pterosaur eggs were) in a scrape by a lake shore; they
 *  split open and hatch like the others. */
public class ZhenyuanopterusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<ZhenyuanopterusEggBlock> CODEC = simpleCodec(ZhenyuanopterusEggBlock::new);
    //#endif

    public ZhenyuanopterusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<ZhenyuanopterusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.ZHENYUANOPTERUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Zhenyuanopterus.VARIANT_NAMES.length ? stored : random.nextInt(Zhenyuanopterus.VARIANT_NAMES.length));
    }
}
