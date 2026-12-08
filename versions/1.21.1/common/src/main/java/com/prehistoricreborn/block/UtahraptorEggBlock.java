package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Utahraptor;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Utahraptor egg: a big, elongated shell, sandy-buff with rust and umber blotches (the colours of the Cedar Mountain
 * badlands); it cracks and hatches like the others. A hatchling imprints on the player close by when it hatches: the
 * first step to taming it (see Utahraptor).
 */
public class UtahraptorEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<UtahraptorEggBlock> CODEC = simpleCodec(UtahraptorEggBlock::new);
    //#endif

    public UtahraptorEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<UtahraptorEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.UTAHRAPTOR.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the five at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Utahraptor.VARIANT_NAMES.length ? stored : random.nextInt(Utahraptor.VARIANT_NAMES.length));
    }

    /** The hatchling imprints on a player close by when it hatches (its friend: the one who can bond with it). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Utahraptor chick)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) chick.imprintOn(player);
    }
}
