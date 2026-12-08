package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Troodon;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Troodon clutch: elongated, blue-grey speckled eggs standing on end in pairs, half buried in a dish-shaped nest of
 * mud with a raised rim (the Egg Mountain clutches of Montana). A clutch brooded by its parent (a Troodon sitting on it,
 * TroodonBroodGoal) hatches sooner; a pair of chicks hatches, taking a parent's colours, and the chicks of a tamed pair
 * belong to their owner.
 */
public class TroodonEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<TroodonEggBlock> CODEC = simpleCodec(TroodonEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 5.0D, 14.0D);

    public TroodonEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<TroodonEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Brooded: a second chance to crack on each random tick. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (!level.getBlockState(pos).is(this) || random.nextInt(2) != 0) return;
        boolean brooded = !level.getEntitiesOfClass(Troodon.class, new AABB(pos).inflate(1.5D),
                t -> t.isAlive() && t.getBehaviourState() == IndominusState.NEST).isEmpty();
        if (brooded) super.randomTick(level.getBlockState(pos), level, pos, random);
    }

    /** The clutch: a pair of chicks (the eggs were laid two at a time). */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return 2;
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.TROODON.get().create(level);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four at random (an egg a player placed). */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Troodon.VARIANT_NAMES.length ? stored : random.nextInt(Troodon.VARIANT_NAMES.length));
        if (baby instanceof SmallPetDinosaur chick) SmallPetDinosaur.adoptFromNest(chick, level, pos);
    }
}
