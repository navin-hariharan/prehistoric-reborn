package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Giganotosaurus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Giganotosaurus egg: a big, rough off-white shell blotched with grey-green and rust; it cracks and hatches like the others. */
public class GiganotosaurusEggBlock extends IndominusEggBlock {
    public static final MapCodec<GiganotosaurusEggBlock> CODEC = simpleCodec(GiganotosaurusEggBlock::new);

    public GiganotosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<GiganotosaurusEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.GIGANOTOSAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Giganotosaurus.VARIANT_NAMES.length ? stored : random.nextInt(Giganotosaurus.VARIANT_NAMES.length));
    }
}
