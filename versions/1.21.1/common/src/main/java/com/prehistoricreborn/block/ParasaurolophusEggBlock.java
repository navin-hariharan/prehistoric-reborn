package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Parasaurolophus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Parasaurolophus egg: an oval sage-cream shell finely speckled olive; it cracks and hatches like the others. */
public class ParasaurolophusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<ParasaurolophusEggBlock> CODEC = simpleCodec(ParasaurolophusEggBlock::new);
    //#endif

    public ParasaurolophusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<ParasaurolophusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.PARASAUROLOPHUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four colour schemes at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Parasaurolophus.VARIANT_NAMES.length ? stored : random.nextInt(Parasaurolophus.VARIANT_NAMES.length));
    }

    /** The calf imprints on a player close by when it hatches (it follows them about). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Parasaurolophus calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
