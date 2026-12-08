package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Compsognathus;
import com.prehistoricreborn.entity.IndominusRex;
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
 * Compsognathus clutch: a few small, pale, faintly speckled eggs in a shallow scrape. The hatchlings take a parent's
 * colours, and the chicks of a tamed pair belong to their owner.
 */
public class CompsognathusEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<CompsognathusEggBlock> CODEC = simpleCodec(CompsognathusEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 5.0D, 13.0D);

    public CompsognathusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<CompsognathusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** The clutch: two to four chicks. */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return 2 + random.nextInt(3);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.COMPSOGNATHUS.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Compsognathus.VARIANT_NAMES.length ? stored : random.nextInt(Compsognathus.VARIANT_NAMES.length));
        if (baby instanceof SmallPetDinosaur chick) SmallPetDinosaur.adoptFromNest(chick, level, pos);
    }
}
