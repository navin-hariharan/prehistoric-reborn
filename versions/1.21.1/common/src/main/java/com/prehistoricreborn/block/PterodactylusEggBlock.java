package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Pterodactylus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Pterodactylus clutch: two soft, leathery, pale eggs on a scrape of limestone grit; they split open and hatch like the others. */
public class PterodactylusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<PterodactylusEggBlock> CODEC = simpleCodec(PterodactylusEggBlock::new);
    //#endif

    public PterodactylusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<PterodactylusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.PTERODACTYLUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the natural four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Pterodactylus.FLAPLING ? stored : random.nextInt(Pterodactylus.FLAPLING));
    }

    /** The hatchling bonds with the nearest player within 8 blocks: its owner (the shoulder pet). */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Pterodactylus chick)) return;
        net.minecraft.world.entity.player.Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) chick.imprintOn(player);
    }
}
