package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Coelurus;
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
 * Coelurus clutch: four elongated, pale buff eggs mottled grey-brown, laid in pairs in a scrape of dry soil. The
 * hatchlings take a parent's colours.
 */
public class CoelurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<CoelurusEggBlock> CODEC = simpleCodec(CoelurusEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 5.0D, 13.0D);

    public CoelurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<CoelurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** The clutch: one or two chicks hatch from it (two pairs laid, not every egg hatches). */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return 1 + random.nextInt(2);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.COELURUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Coelurus.VARIANT_NAMES.length ? stored : random.nextInt(Coelurus.VARIANT_NAMES.length));
    }
}
