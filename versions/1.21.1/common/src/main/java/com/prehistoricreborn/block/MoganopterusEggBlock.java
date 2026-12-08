package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Moganopterus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Moganopterus egg: a pliable, leathery pterosaur egg, buff speckled with grey, laid in the colony by the water; it cracks and hatches like the others. */
public class MoganopterusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<MoganopterusEggBlock> CODEC = simpleCodec(MoganopterusEggBlock::new);
    //#endif

    public MoganopterusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<MoganopterusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.MOGANOPTERUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Moganopterus.VARIANT_NAMES.length ? stored : random.nextInt(Moganopterus.VARIANT_NAMES.length));
    }

    /** The nest is the hatchling's colony: it comes back to it from its fishing flights when it is grown. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Moganopterus q)) return;
        q.setHome(pos);
        // the hatchling bonds with the nearest player within 8 blocks (FlierTaming: as the Pteranodon's)
        net.minecraft.world.entity.player.Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null) q.taming().imprintOn(player);
    }
}
