package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Leptictidium;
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
 * The Leptictidium EMBRYO PODS. A mammal lays no eggs: as for the Smilodon, the lab grows the pups in artificial wombs -
 * three small, egg-shaped pods of frosted glass and warm amber fluid, each with a curled-up pup and its long tail wrapped
 * round it showing through, nestled in Messel leaf litter - which go through the same incubation as an egg (the shells
 * craze as the pups stir) and "hatch". A tamed pair leaves a clutch of pods the same way (the mod's breeding system,
 * standing in for a birth); the pups take a parent's coat, and a tamed pair's pups belong to their owner.
 */
public class LeptictidiumEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<LeptictidiumEggBlock> CODEC = simpleCodec(LeptictidiumEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(3.5D, 0.0D, 3.5D, 12.5D, 4.0D, 12.5D);

    public LeptictidiumEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<LeptictidiumEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** A litter: one to three pups. */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return 1 + random.nextInt(3);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.LEPTICTIDIUM.get().create(level);
    }

    /** A parent's coat (stored on the pods when they were left), or one of the four at random (lab-made pods). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Leptictidium.VARIANT_NAMES.length ? stored : random.nextInt(Leptictidium.VARIANT_NAMES.length));
        if (baby instanceof SmallPetDinosaur pup) SmallPetDinosaur.adoptFromNest(pup, level, pos);
    }
}
