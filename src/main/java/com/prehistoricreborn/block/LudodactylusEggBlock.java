package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Ludodactylus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Ludodactylus clutch: two soft, leathery eggs in a sandy scrape on a coastal crag; they split open and hatch like the others. */
public class LudodactylusEggBlock extends IndominusEggBlock {
    public static final MapCodec<LudodactylusEggBlock> CODEC = simpleCodec(LudodactylusEggBlock::new);

    public LudodactylusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<LudodactylusEggBlock> codec() {
        return CODEC;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.LUDODACTYLUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Ludodactylus.VARIANT_NAMES.length ? stored : random.nextInt(Ludodactylus.VARIANT_NAMES.length));
    }
}
