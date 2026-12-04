package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Moganopterus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Moganopterus egg: a pliable, leathery pterosaur egg, buff speckled with grey, laid in the colony by the water; it cracks and hatches like the others. */
public class MoganopterusEggBlock extends IndominusEggBlock {
    public static final MapCodec<MoganopterusEggBlock> CODEC = simpleCodec(MoganopterusEggBlock::new);

    public MoganopterusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<MoganopterusEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.MOGANOPTERUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Moganopterus.VARIANT_NAMES.length ? stored : random.nextInt(Moganopterus.VARIANT_NAMES.length));
    }

    /** The nest is the hatchling's colony: it comes back to it from its fishing flights when it is grown. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (baby instanceof Moganopterus q) q.setHome(pos);
    }
}
