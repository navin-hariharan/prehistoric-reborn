package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Deinosuchus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Deinosuchus egg: a big, oblong, hard white shell (a crocodilian's: no leathery reptile egg), stained brown and green
 * by the rotting plants of the nest mound; it cracks and hatches like the others.
 */
public class DeinosuchusEggBlock extends IndominusEggBlock {
    public static final MapCodec<DeinosuchusEggBlock> CODEC = simpleCodec(DeinosuchusEggBlock::new);

    public DeinosuchusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<DeinosuchusEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.DEINOSUCHUS.get().create(level);
    }

    /** A parent's hide (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Deinosuchus.VARIANT_NAMES.length ? stored : random.nextInt(Deinosuchus.VARIANT_NAMES.length));
    }
}
