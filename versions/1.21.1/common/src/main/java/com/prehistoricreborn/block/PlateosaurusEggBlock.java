package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Plateosaurus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Plateosaurus egg: small and oval, like its cousin the Mussaurus' (no Plateosaurus egg is known: the sauropodomorphs'
 * were small), a buff shell blotched grey-green; it cracks and hatches like the others. The hatchling takes the spot as its creche (the
 * nesting ground it keeps to while it walks on all fours).
 */
public class PlateosaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<PlateosaurusEggBlock> CODEC = simpleCodec(PlateosaurusEggBlock::new);
    //#endif

    public PlateosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<PlateosaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.PLATEOSAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Plateosaurus.VARIANT_NAMES.length ? stored : random.nextInt(Plateosaurus.VARIANT_NAMES.length));
    }

    /** The hatchling keeps to the nesting ground (its creche); it imprints on a player close by. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Plateosaurus chick)) return;
        chick.setNestingGround(pos);
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) chick.imprintOn(player);
    }
}
