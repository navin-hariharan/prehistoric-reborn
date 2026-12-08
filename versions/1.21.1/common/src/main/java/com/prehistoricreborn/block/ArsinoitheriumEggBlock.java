package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Arsinoitherium;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Arsinoitherium EMBRYO POD. A mammal lays no eggs: as with the Smilodon, the lab grows the calf in an artificial
 * womb - a sealed, egg-shaped pod of frosted glass, the fluid inside a murky mangrove green with the grey calf curled
 * in it - which goes through the same incubation as an egg (the shell crazes as the calf stirs) and "hatches": the pod
 * splits and the calf climbs out. A breeding pair leaves one the same way (the mod's breeding system), standing in for
 * a birth. A pod a parent left holds that parent's colouring; a lab-made one one of the four at random.
 */
public class ArsinoitheriumEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<ArsinoitheriumEggBlock> CODEC = simpleCodec(ArsinoitheriumEggBlock::new);
    //#endif

    public ArsinoitheriumEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<ArsinoitheriumEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.ARSINOITHERIUM.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        int n = Arsinoitherium.VARIANT_NAMES.length;
        baby.setVariantId(stored < n ? stored : random.nextInt(n));
    }

    /** The calf imprints on a player close by when it is born (it follows them about). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Arsinoitherium calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
