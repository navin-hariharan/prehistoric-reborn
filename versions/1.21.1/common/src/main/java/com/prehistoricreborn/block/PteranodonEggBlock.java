package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Pteranodon;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Pteranodon egg: a pale chalky shell speckled with grey-brown; it cracks and hatches like the others. */
public class PteranodonEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<PteranodonEggBlock> CODEC = simpleCodec(PteranodonEggBlock::new);
    //#endif

    public PteranodonEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<PteranodonEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.PTERANODON.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Pteranodon.VARIANT_NAMES.length ? stored : random.nextInt(Pteranodon.VARIANT_NAMES.length));
    }

    /** The nest becomes the roost; the hatchling bonds with the nearest player within 8 blocks. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Pteranodon ptero)) return;
        // the nest becomes the colony's roost: the parents bring food back here for the chick
        ptero.setRoost(pos);
        for (Pteranodon parent : level.getEntitiesOfClass(Pteranodon.class, new net.minecraft.world.phys.AABB(pos).inflate(48.0D),
                p -> !p.isBaby() && pos.equals(p.getNestPos()))) {
            parent.setRoost(pos);
        }
        if (ptero.isTame()) return;
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) ptero.imprintOn(player);
    }
}
