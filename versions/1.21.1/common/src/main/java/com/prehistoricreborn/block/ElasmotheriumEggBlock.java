package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Elasmotherium;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Elasmotherium EMBRYO POD (as the Smilodon's: a mammal lays no eggs, so the lab grows the calf as an embryo in an
 * artificial womb - a sealed, egg-shaped pod of warm amber fluid, the curled woolly calf showing through its frosted
 * shell). It goes through the same incubation as an egg and "hatches": the pod splits and the calf climbs out. A
 * breeding pair leaves one the same way (the mod's breeding system), standing in for a birth. A pod a parent left holds
 * that parent's coat; a lab-made one a random coat - the Frosted coat likelier in the cold.
 */
public class ElasmotheriumEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<ElasmotheriumEggBlock> CODEC = simpleCodec(ElasmotheriumEggBlock::new);
    //#endif

    public ElasmotheriumEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<ElasmotheriumEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.ELASMOTHERIUM.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        int n = Elasmotherium.VARIANT_NAMES.length;
        if (stored < n) {
            baby.setVariantId(stored);
        } else if (level.getBiome(pos).value().getBaseTemperature() < 0.3F && random.nextBoolean()) {
            baby.setVariantId(3);                                  // the Frosted coat, born in the cold
        } else {
            baby.setVariantId(random.nextInt(n));
        }
    }

    /** The calf imprints on a player close by when it hatches: it follows them about, and that player can tame it. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Elasmotherium calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
