package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Mussaurus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Mussaurus egg: small (hen's-egg sized, ~2.5 cm across the embryo's skull - the Laguna Colorada clutches), oval, a
 * chalky off-white shell; it cracks and hatches like the others. The hatchling takes the spot as its creche (the
 * nesting ground it keeps to while it walks on all fours).
 */
public class MussaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<MussaurusEggBlock> CODEC = simpleCodec(MussaurusEggBlock::new);
    //#endif

    public MussaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<MussaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.MUSSAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Mussaurus.VARIANT_NAMES.length ? stored : random.nextInt(Mussaurus.VARIANT_NAMES.length));
    }

    /** The hatchling keeps to the nesting ground (its creche); it imprints on a player close by. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Mussaurus chick)) return;
        chick.setNestingGround(pos);
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) chick.imprintOn(player);
    }
}
