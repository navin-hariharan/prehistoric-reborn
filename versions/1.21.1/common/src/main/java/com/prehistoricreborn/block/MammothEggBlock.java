package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Mammoth;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Mammoth EMBRYO POD (a mammal lays no eggs: the lab's artificial womb, as the Smilodon's - a frosted, egg-shaped
 * pod of warm amber fluid with the curled calf showing through, its shaggy coat already dark). It incubates and
 * "hatches" like an egg; a breeding pair leaves one the same way, standing in for a birth. The calf IMPRINTS on the
 * player close by when it climbs out (its friend: the one who can bond with it - hand-fed apples - and later ride it).
 * A pod a parent left holds that parent's coat; a lab-made one a random coat, the pale Steppe coat likelier in the cold.
 */
public class MammothEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<MammothEggBlock> CODEC = simpleCodec(MammothEggBlock::new);
    //#endif

    public MammothEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<MammothEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.MAMMOTH.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        int n = Mammoth.VARIANT_NAMES.length;
        if (stored < n) {
            baby.setVariantId(stored);
        } else if (level.getBiome(pos).value().getBaseTemperature() < 0.3F && random.nextBoolean()) {
            baby.setVariantId(3);                                  // the pale steppe coat, born in the cold
        } else {
            baby.setVariantId(random.nextInt(n));
        }
    }

    /** The calf imprints on a player close by when it climbs out of its pod. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Mammoth calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
