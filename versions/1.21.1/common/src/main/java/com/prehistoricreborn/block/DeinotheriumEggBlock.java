package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Deinotherium;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The Deinotherium EMBRYO POD. A mammal lays no eggs: the lab grows the calf as an embryo in an artificial womb - a sealed,
 * egg-shaped pod of murky grey fluid, the curled calf (and the stubs of its tusks) dark through its frosted shell - which
 * goes through the same incubation as an egg and "hatches": the pod splits and the calf climbs out. A breeding pair
 * leaves one the same way (the mod's breeding system), standing in for a birth. A pod a parent left holds that parent's
 * hide; a lab-made one a random hide - the red dust likelier in the heat, the pale hide in the cold.
 */
public class DeinotheriumEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<DeinotheriumEggBlock> CODEC = simpleCodec(DeinotheriumEggBlock::new);
    //#endif

    public DeinotheriumEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<DeinotheriumEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.DEINOTHERIUM.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        int n = Deinotherium.VARIANT_NAMES.length;
        float t = level.getBiome(pos).value().getBaseTemperature();
        if (stored < n) {
            baby.setVariantId(stored);
        } else if (t >= 1.5F && random.nextBoolean()) {
            baby.setVariantId(1);                                  // red dust, born in the heat
        } else if (t < 0.4F && random.nextBoolean()) {
            baby.setVariantId(3);                                  // the pale hide, in the cold
        } else {
            baby.setVariantId(random.nextInt(n));
        }
    }

    /** The calf imprints on a player close by when it leaves its pod (it follows them about). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Deinotherium calf)) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }
}
