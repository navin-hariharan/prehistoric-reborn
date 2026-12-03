package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Herrerasaurus egg: a creamy shell freckled rust-brown; it cracks and hatches like the others. */
public class HerrerasaurusEggBlock extends IndominusEggBlock {
    public static final MapCodec<HerrerasaurusEggBlock> CODEC = simpleCodec(HerrerasaurusEggBlock::new);

    public HerrerasaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<HerrerasaurusEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.HERRERASAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < com.prehistoricreborn.entity.Herrerasaurus.VARIANT_NAMES.length ? stored
                : random.nextInt(com.prehistoricreborn.entity.Herrerasaurus.VARIANT_NAMES.length));
    }
}
