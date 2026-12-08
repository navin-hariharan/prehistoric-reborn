package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.Beelzebufo;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Beelzebufo SPAWN: a low clutch of big, jelly-coated frog eggs (dark yolks in clear jelly) - an AquaticEggBlock, so it
 * lies in the water (waterlogged) where a pair lays it, as frogs do; the lab's can be placed in a pond. It "cracks" like
 * every egg of the mod (the jelly swells and clears) and 2-4 TADPOLES hatch into the water. Spawn left on dry land hatches
 * straight into froglets (they skip the tadpole, as some frogs do). The skin comes from the parents, or (the lab's) is
 * picked by the place: the muddy skin in swamps, the horned frog's green in the jungle.
 */
public class BeelzebufoEggBlock extends AquaticEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<BeelzebufoEggBlock> CODEC = simpleCodec(BeelzebufoEggBlock::new);
    //#endif
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 4.0D, 15.0D);

    public BeelzebufoEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<BeelzebufoEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected int hatchlingCount(RandomSource random) {
        return 2 + random.nextInt(3);
    }

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.BEELZEBUFO.get().create(level);
    }

    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        int n = Beelzebufo.VARIANT_NAMES.length;
        if (stored < n) {
            baby.setVariantId(stored);
            return;
        }
        var biome = level.getBiome(pos);
        if (biome.is(net.minecraft.tags.BiomeTags.HAS_SWAMP_HUT) || biome.is(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP)) {
            baby.setVariantId(random.nextBoolean() ? 3 : 1);
        } else if (biome.is(net.minecraft.tags.BiomeTags.IS_JUNGLE) && random.nextBoolean()) {
            baby.setVariantId(0);
        } else {
            baby.setVariantId(random.nextInt(n));
        }
    }

    /** In the water: tadpoles. On dry land: froglets straight away. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (baby instanceof Beelzebufo frog && !level.getFluidState(pos).is(FluidTags.WATER)) frog.setDirectDeveloper(true);
    }
}
