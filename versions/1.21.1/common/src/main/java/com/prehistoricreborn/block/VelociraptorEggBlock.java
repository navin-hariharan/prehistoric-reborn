package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Velociraptor egg: a pale grey-blue shell with dark brown mottling; it cracks and hatches like the others. */
public class VelociraptorEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<VelociraptorEggBlock> CODEC = simpleCodec(VelociraptorEggBlock::new);
    //#endif

    public VelociraptorEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<VelociraptorEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.VELOCIRAPTOR.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < com.prehistoricreborn.entity.Velociraptor.VARIANT_NAMES.length ? stored
                : random.nextInt(com.prehistoricreborn.entity.Velociraptor.VARIANT_NAMES.length));
    }

    /** The hatchling imprints on the nearest player within 8 blocks: its trainer (see Velociraptor). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof com.prehistoricreborn.entity.Velociraptor raptor)) return;
        net.minecraft.world.entity.player.Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) raptor.imprintOn(player);
    }
}
