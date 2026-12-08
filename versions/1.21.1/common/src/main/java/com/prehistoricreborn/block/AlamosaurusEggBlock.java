package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Alamosaurus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Alamosaurus egg: a big round titanosaur egg, chalky pale grey and pitted, stained red by the badlands soil it was
 * buried in. A giant's egg is slow, as its cousin the Patagotitan's: it hatches in about twice the usual time, a single
 * calf.
 */
public class AlamosaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<AlamosaurusEggBlock> CODEC = simpleCodec(AlamosaurusEggBlock::new);
    //#endif

    public AlamosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<AlamosaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    /** A slow egg: only every other random tick counts toward hatching. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextBoolean()) super.randomTick(state, level, pos, random);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.ALAMOSAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the five at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Alamosaurus.VARIANT_NAMES.length ? stored : random.nextInt(Alamosaurus.VARIANT_NAMES.length));
    }

    /** The hatchling imprints on a player close by when it hatches (it follows them about). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Alamosaurus calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
