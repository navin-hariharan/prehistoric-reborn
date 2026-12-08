package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Diplodocus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Diplodocus egg: a round, rough-shelled sauropod egg, pale grey-green dappled with brown, laid in a clutch at the forest edge; it cracks and hatches like the others. */
public class DiplodocusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<DiplodocusEggBlock> CODEC = simpleCodec(DiplodocusEggBlock::new);
    //#endif

    public DiplodocusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<DiplodocusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.DIPLODOCUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Diplodocus.VARIANT_NAMES.length ? stored : random.nextInt(Diplodocus.VARIANT_NAMES.length));
    }

    /** The hatchling imprints on a player close by when it hatches (it follows them about - or, alone, hides in the forest). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Diplodocus calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
