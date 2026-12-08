package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Paraceratherium;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Paraceratherium EMBRYO POD. A mammal lays no eggs: the lab grows the calf as an embryo in an artificial womb (as
 * the Smilodon's) - a sealed, egg-shaped pod of warm amber fluid, the grey calf curled inside with its long neck folded
 * back - which goes through the same incubation as an egg and "hatches": the pod splits and the calf climbs out. A
 * breeding pair leaves one the same way (the mod's breeding system), standing in for a birth. A pod a parent left holds
 * that parent's coat; a lab-made one a random coat - the sandy Gobi or the red Bugti coat likelier in a hot, dry place.
 * The calf imprints on a player close by when it climbs out: the first step to taming it (Paraceratherium#bond).
 */
public class ParaceratheriumEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<ParaceratheriumEggBlock> CODEC = simpleCodec(ParaceratheriumEggBlock::new);
    //#endif

    public ParaceratheriumEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<ParaceratheriumEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.PARACERATHERIUM.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        int n = Paraceratherium.VARIANT_NAMES.length;
        if (stored < n) {
            baby.setVariantId(stored);
        } else if (level.getBiome(pos).value().getBaseTemperature() >= 1.5F && random.nextBoolean()) {
            baby.setVariantId(random.nextBoolean() ? 1 : 2);        // born in the desert: the Gobi's or the Bugti's dusty coat
        } else {
            baby.setVariantId(random.nextInt(n));
        }
    }

    /** The calf imprints on a player close by when it climbs out (it follows them about; hand-feeding it tames it). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Paraceratherium calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
