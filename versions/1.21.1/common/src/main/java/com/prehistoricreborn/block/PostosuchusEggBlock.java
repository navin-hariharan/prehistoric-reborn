package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Postosuchus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Postosuchus egg: a leathery, oblong shell, dull ochre blotched with brown - a croc-line archosaur's; it cracks and hatches like the others. */
public class PostosuchusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<PostosuchusEggBlock> CODEC = simpleCodec(PostosuchusEggBlock::new);
    //#endif

    public PostosuchusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<PostosuchusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.POSTOSUCHUS.get().create(level);
    }

    /** A parent's skin (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Postosuchus.VARIANT_NAMES.length ? stored : random.nextInt(Postosuchus.VARIANT_NAMES.length));
    }
}
