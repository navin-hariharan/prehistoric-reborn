package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Megatherium;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Megatherium EMBRYO POD. A mammal lays no eggs: like the Smilodon's, the lab grows the calf as an embryo in an
 * artificial womb - a sealed, egg-shaped pod of warm amber fluid, the curled, shaggy calf showing dark through its
 * frosted shell - which goes through the same incubation as an egg (it develops, the shell crazes as the calf stirs)
 * and "hatches": the pod splits and the calf climbs out. A breeding pair leaves one at its den the same way (the mod's
 * breeding system), standing in for a birth. A pod a parent left holds that parent's coat; a lab-made one a random
 * coat. The calf imprints on a player close by when it comes out (it follows them, like any of the plant-eaters' young).
 */
public class MegatheriumEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<MegatheriumEggBlock> CODEC = simpleCodec(MegatheriumEggBlock::new);
    //#endif

    public MegatheriumEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<MegatheriumEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.MEGATHERIUM.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Megatherium.VARIANT_NAMES.length ? stored : random.nextInt(Megatherium.VARIANT_NAMES.length));
    }

    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Megatherium calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
