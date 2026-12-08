package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Dunkleosteus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Dunkleosteus eggs: a clutch of big, jelly-coated fish eggs (amber yolks in a clear jelly) laid on the bottom - an
 * AquaticEggBlock, so it can lie under water. A pair lays them on the bottom, the lab's can be placed in the water;
 * the fry hatch straight into it (hatched on a beach, they flop down to the water - they are fish).
 */
public class DunkleosteusEggBlock extends AquaticEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<DunkleosteusEggBlock> CODEC = simpleCodec(DunkleosteusEggBlock::new);
    //#endif

    public DunkleosteusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<DunkleosteusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.DUNKLEOSTEUS.get().create(level);
    }

    /** A parent's colours (stored on the egg), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Dunkleosteus.VARIANT_NAMES.length ? stored : random.nextInt(Dunkleosteus.VARIANT_NAMES.length));
    }
}
