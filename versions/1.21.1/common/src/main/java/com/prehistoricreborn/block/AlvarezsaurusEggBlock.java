package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Alvarezsaurus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Alvarezsaurus clutch: a few small, pale, faintly speckled eggs in a shallow scrape of sandy soil. The
 * hatchlings take a parent's colours.
 */
public class AlvarezsaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<AlvarezsaurusEggBlock> CODEC = simpleCodec(AlvarezsaurusEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 3.5D, 12.0D);

    public AlvarezsaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<AlvarezsaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** The clutch: one or two chicks hatch from it. */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return 1 + random.nextInt(2);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.ALVAREZSAURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Alvarezsaurus.VARIANT_NAMES.length ? stored : random.nextInt(Alvarezsaurus.VARIANT_NAMES.length));
    }
}
