package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Quetzalcoatlus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Quetzalcoatlus egg: a big, pliable, leathery pterosaur egg, pale and blotched; it cracks and hatches like the others. */
public class QuetzalcoatlusEggBlock extends IndominusEggBlock {
    public static final MapCodec<QuetzalcoatlusEggBlock> CODEC = simpleCodec(QuetzalcoatlusEggBlock::new);

    public QuetzalcoatlusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<QuetzalcoatlusEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.QUETZALCOATLUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Quetzalcoatlus.VARIANT_NAMES.length ? stored : random.nextInt(Quetzalcoatlus.VARIANT_NAMES.length));
    }

    /** The nest is the hatchling's home ground: its soaring flights range out from here when it is grown. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (baby instanceof Quetzalcoatlus q) q.setHome(pos);
    }
}
