package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.VastatosaurusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Vastatosaurus rex egg: cracks and hatches like the other eggs; the stored value is the hatchling's sex. */
public class VastatosaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<VastatosaurusEggBlock> CODEC = simpleCodec(VastatosaurusEggBlock::new);
    //#endif

    public VastatosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<VastatosaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.VASTATOSAURUS_REX.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        if (baby instanceof VastatosaurusRex vrex) {
            int sex = stored == VastatosaurusRex.FEMALE || stored == VastatosaurusRex.MALE ? stored
                    : random.nextBoolean() ? VastatosaurusRex.MALE : VastatosaurusRex.FEMALE;      // (a placed egg: either)
            vrex.setVrexVariant(sex);
        }
    }
}
