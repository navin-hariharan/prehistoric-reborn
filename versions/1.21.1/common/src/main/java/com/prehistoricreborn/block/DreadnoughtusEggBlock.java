package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Dreadnoughtus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dreadnoughtus egg: a round titanosaur egg, the size of a grapefruit - dull grey-white, rough-shelled and stained with
 * the soil it is buried in (the parents bury it in a pit, warm ground preferred: see Dreadnoughtus#findNestSpot). Heat
 * in the ground (lava, magma or a fire close by) hatches it sooner (Prehistoric Planet's titanosaurs nesting in
 * geothermally heated soil); a clutch sometimes holds two.
 */
public class DreadnoughtusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<DreadnoughtusEggBlock> CODEC = simpleCodec(DreadnoughtusEggBlock::new);
    //#endif

    public DreadnoughtusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<DreadnoughtusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    /** Warm ground: it cracks and hatches about twice as fast. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (!random.nextBoolean() || !Dreadnoughtus.warmGround(level, pos, 3)) return;
        BlockState now = level.getBlockState(pos);
        if (now.is(this)) super.randomTick(now, level, pos, random);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.DREADNOUGHTUS.get().create(level);
    }

    /** Now and then two hatch from one clutch. */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return random.nextInt(4) == 0 ? 2 : 1;
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Dreadnoughtus.VARIANT_NAMES.length ? stored : random.nextInt(Dreadnoughtus.VARIANT_NAMES.length));
    }

    /** The hatchling imprints on a player close by when it hatches (it follows them about). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Dreadnoughtus calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
