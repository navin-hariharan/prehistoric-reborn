package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Shunosaurus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Shunosaurus egg: a round sauropod egg, pale grey-green and pitted, speckled dark olive (the Dashanpu riverbanks); it cracks and hatches like the others. */
public class ShunosaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<ShunosaurusEggBlock> CODEC = simpleCodec(ShunosaurusEggBlock::new);
    //#endif

    public ShunosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<ShunosaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.SHUNOSAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Shunosaurus.VARIANT_NAMES.length ? stored : random.nextInt(Shunosaurus.VARIANT_NAMES.length));
    }

    /** The calf imprints on a player close by when it hatches (it follows them about and comes to be stroked). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Shunosaurus calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
