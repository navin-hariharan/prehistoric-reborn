package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Quetzalcoatlus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Quetzalcoatlus egg: a big, pliable, leathery pterosaur egg, pale and blotched; it cracks and hatches like the others. */
public class QuetzalcoatlusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<QuetzalcoatlusEggBlock> CODEC = simpleCodec(QuetzalcoatlusEggBlock::new);
    //#endif

    public QuetzalcoatlusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<QuetzalcoatlusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.QUETZALCOATLUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Quetzalcoatlus.VARIANT_NAMES.length ? stored : random.nextInt(Quetzalcoatlus.VARIANT_NAMES.length));
    }

    /** The nest is the hatchling's home ground: its soaring flights range out from here when it is grown. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Quetzalcoatlus q)) return;
        q.setHome(pos);
        // the hatchling bonds with the nearest player within 8 blocks (FlierTaming: as the Pteranodon's)
        net.minecraft.world.entity.player.Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null) q.taming().imprintOn(player);
    }
}
