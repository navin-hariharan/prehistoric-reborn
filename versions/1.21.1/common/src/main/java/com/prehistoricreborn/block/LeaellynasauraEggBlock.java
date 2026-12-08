package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Leaellynasaura;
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
 * Leaellynasaura clutch: small, elongated, pale eggs set upright in a tight ring, the narrow end down (as the small
 * ornithopods laid them) - kept warm through the polar spring. The hatchlings take a parent's colours, and the chicks of
 * a tamed pair belong to their owner.
 */
public class LeaellynasauraEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<LeaellynasauraEggBlock> CODEC = simpleCodec(LeaellynasauraEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 5.0D, 12.0D);

    public LeaellynasauraEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<LeaellynasauraEggBlock> codec() {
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
        return ModEntities.LEAELLYNASAURA.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Leaellynasaura.VARIANT_NAMES.length ? stored : random.nextInt(Leaellynasaura.VARIANT_NAMES.length));
        if (baby instanceof SmallPetDinosaur chick) SmallPetDinosaur.adoptFromNest(chick, level, pos);
    }
}
