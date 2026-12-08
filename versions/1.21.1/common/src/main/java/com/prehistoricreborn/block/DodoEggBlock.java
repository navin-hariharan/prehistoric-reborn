package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Dodo;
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
 * Dodo nest: a single big white egg (Cauche's account of 1651: "one white egg, the size of a halfpenny roll") in a
 * shallow nest of grass and palm leaves on the ground. The chick takes a parent's colours, and the chick of a tamed pair
 * belongs to their owner.
 */
public class DodoEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<DodoEggBlock> CODEC = simpleCodec(DodoEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 7.0D, 14.0D);

    public DodoEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<DodoEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** One egg, one chick. */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return 1;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.DODO.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Dodo.VARIANT_NAMES.length ? stored : random.nextInt(Dodo.VARIANT_NAMES.length));
        if (baby instanceof SmallPetDinosaur chick) SmallPetDinosaur.adoptFromNest(chick, level, pos);
    }
}
