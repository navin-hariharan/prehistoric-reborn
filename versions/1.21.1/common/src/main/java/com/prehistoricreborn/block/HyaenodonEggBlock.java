package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Hyaenodon EMBRYO POD. A mammal lays no eggs: as for the Smilodon, the lab grows the pup as an embryo in an
 * artificial womb - a sealed, egg-shaped pod of fluid, the curled pup showing dark through its frosted shell - which
 * incubates and "hatches" like an egg (the pod splits and the pup climbs out). A breeding pair leaves one at its den the
 * same way. A pod a parent left holds that parent's coat; a lab-made one a random coat - the pale Tundra coat likelier
 * in the cold.
 */
public class HyaenodonEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<HyaenodonEggBlock> CODEC = simpleCodec(HyaenodonEggBlock::new);
    //#endif

    public HyaenodonEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<HyaenodonEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.HYAENODON.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        int n = com.prehistoricreborn.entity.Hyaenodon.VARIANT_NAMES.length;
        if (stored < n) {
            baby.setVariantId(stored);
        } else if (level.getBiome(pos).value().getBaseTemperature() < 0.3F && random.nextBoolean()) {
            baby.setVariantId(3);                                  // the pale Tundra coat, born in the cold
        } else {
            baby.setVariantId(random.nextInt(n));
        }
    }
}
