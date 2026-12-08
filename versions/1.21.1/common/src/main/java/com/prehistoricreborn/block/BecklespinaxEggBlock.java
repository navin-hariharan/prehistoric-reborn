package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Becklespinax egg: a big, ochre shell streaked with dark brown (the Wealden mud); it cracks and hatches like the others. */
public class BecklespinaxEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<BecklespinaxEggBlock> CODEC = simpleCodec(BecklespinaxEggBlock::new);
    //#endif

    public BecklespinaxEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<BecklespinaxEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.BECKLESPINAX.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of them at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < com.prehistoricreborn.entity.Becklespinax.VARIANT_NAMES.length ? stored
                : random.nextInt(com.prehistoricreborn.entity.Becklespinax.VARIANT_NAMES.length));
    }
}
