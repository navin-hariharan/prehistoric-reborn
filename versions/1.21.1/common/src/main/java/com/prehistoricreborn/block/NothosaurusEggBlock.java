package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Nothosaurus;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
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
 * Nothosaurus eggs: a small clutch of leathery, sandy-brown eggs speckled dark, laid in a nest dug in the sand of the
 * shore. One or two young hatch and run for the water; a tamed pair's young belong to their owner.
 */
public class NothosaurusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<NothosaurusEggBlock> CODEC = simpleCodec(NothosaurusEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 9.0D, 12.0D);

    public NothosaurusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<NothosaurusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** A clutch: one or two young. */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return 1 + random.nextInt(2);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.NOTHOSAURUS.get().create(level);
    }

    /** A parent's colours (stored on the eggs), or one of the adult schemes at random (lab-made eggs). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Nothosaurus.VARIANT_NAMES.length ? stored : random.nextInt(Nothosaurus.ADULT_VARIANTS));
        if (baby instanceof SmallPetDinosaur young) SmallPetDinosaur.adoptFromNest(young, level, pos);
    }
}
