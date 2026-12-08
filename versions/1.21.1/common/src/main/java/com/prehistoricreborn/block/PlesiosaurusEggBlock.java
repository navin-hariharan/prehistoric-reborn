package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Plesiosaurus;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Plesiosaurus egg (the lab's: plesiosaurs bore live young, and a pair in the wild gives birth in the water): a soft,
 * leathery, olive-grey shell, that can lie under water (an AquaticEggBlock). It cracks and hatches like the
 * others - the hatchling comes out in the water, or, on a beach, flops down to it - and bonds with the player close by (SeaTaming:
 * imprinted, tamed).
 */
public class PlesiosaurusEggBlock extends AquaticEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<PlesiosaurusEggBlock> CODEC = simpleCodec(PlesiosaurusEggBlock::new);
    //#endif

    public PlesiosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<PlesiosaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.PLESIOSAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Plesiosaurus.VARIANT_NAMES.length ? stored : random.nextInt(Plesiosaurus.VARIANT_NAMES.length));
    }

    /** The hatchling bonds with the nearest player within 8 blocks (SeaTaming: as the flying mounts' do). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Plesiosaurus m)) return;
        net.minecraft.world.entity.player.Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null) m.seaTaming().imprintOn(player);
    }
}
