package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Oviraptor;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Oviraptor clutch: long blue-green eggs in a ring in a low twig nest. It has no collision, so a parent can stand in
 * the nest and brood it. It cracks like the other eggs and hatches two or three chicks, each a random sex; if one of
 * the parents brooding this nest is somebody's pet, the chicks belong to that owner too.
 */
public class OviraptorEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<OviraptorEggBlock> CODEC = simpleCodec(OviraptorEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 6.0D, 15.0D);

    public OviraptorEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<OviraptorEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    /** The clutch: two or three chicks. */
    @Override
    protected int hatchlingCount(RandomSource random) {
        return 2 + random.nextInt(2);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.OVIRAPTOR.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(random.nextBoolean() ? Oviraptor.MALE : Oviraptor.FEMALE);
        if (baby instanceof Oviraptor chick) {
            for (Oviraptor parent : level.getEntitiesOfClass(Oviraptor.class, new AABB(pos).inflate(48.0D))) {
                if (pos.equals(parent.getNestPos()) && parent.isTame()) {
                    chick.setOwnerUUID(parent.getOwnerUUID());
                    chick.setPersistenceRequired();
                    break;
                }
            }
        }
    }
}
