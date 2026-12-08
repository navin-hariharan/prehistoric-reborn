package com.prehistoricreborn.block;

import com.prehistoricreborn.util.ModLog;
import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusVariant;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.VanillaSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Indominus egg: cracks in 3 stages on random ticks (~15 min) and hatches a baby of the stored colour variant. */
public class IndominusEggBlock extends Block {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<IndominusEggBlock> CODEC = simpleCodec(IndominusEggBlock::new);
    //#endif
    public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
    /** 0-7 = colour inherited from the parents; 8 = not decided yet (placed by a player): chosen by biome at hatching. */
    public static final IntegerProperty VARIANT = IntegerProperty.create("variant", 0, 8);
    public static final int VARIANT_BY_BIOME = 8;
    private static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 11.0D, 12.0D);

    public IndominusEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0).setValue(VARIANT, VARIANT_BY_BIOME));
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<? extends IndominusEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HATCH, VARIANT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    /** Broken, trampled or replaced before it hatched: the parents' genes kept for it are let go. */
    @Override
    //#if MC >= 12105
    //$$ protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
    //$$     com.prehistoricreborn.genetics.NestGenes.get(level).take(pos);      // (1.21.5: only called when the block is gone)
    //$$     super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    //$$ }
    //#else
    public void onRemove(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel sl) com.prehistoricreborn.genetics.NestGenes.get(sl).take(pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //#endif

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) != 0) return;
        int hatch = state.getValue(HATCH);
        if (hatch < 2) {
            SoundEvent crack = VanillaSounds.get(VanillaSounds.TURTLE_EGG_CRACK);
            if (crack != null) level.playSound(null, pos, crack, SoundSource.BLOCKS, 0.7F, 0.8F + random.nextFloat() * 0.2F);
            level.setBlock(pos, state.setValue(HATCH, hatch + 1), 2);
            ModLog.debug("Egg ({}) at {} cracks (stage {})", state.getBlock().getDescriptionId(), pos.toShortString(), hatch + 1);
            return;
        }
        SoundEvent hatchSound = VanillaSounds.get(VanillaSounds.TURTLE_EGG_HATCH);
        if (hatchSound != null) level.playSound(null, pos, hatchSound, SoundSource.BLOCKS, 0.8F, 0.8F + random.nextFloat() * 0.2F);
        com.prehistoricreborn.genetics.DinosaurGenes[] parents = com.prehistoricreborn.genetics.NestGenes.get(level).take(pos);
        level.removeBlock(pos, false);
        level.levelEvent(2001, pos, Block.getId(state));
        int count = this.hatchlingCount(random);
        for (int i = 0; i < count; i++) {
            IndominusRex baby = this.createHatchling(level);
            if (baby == null) continue;
            baby.setAge(-24000);
            // adopt the clan of the parent guarding this nest, so it is family (never fought), not a stranger
            for (IndominusRex parent : level.getEntitiesOfClass(IndominusRex.class, new net.minecraft.world.phys.AABB(pos).inflate(48.0D))) {
                if (pos.equals(parent.getNestPos()) && parent.isSameSpecies(baby)) {
                    baby.setClan(parent.getClan());
                    break;
                }
            }
            this.setHatchlingVariant(baby, state.getValue(VARIANT), level, pos, random);
            if (!baby.ownSexSystem() && baby.reproduction().hasSexes()) baby.setSexFromGenes(random.nextBoolean());
            // inherited from the parents that laid it (fresh genes for an egg a player placed)
            baby.setGenes(parents != null ? com.prehistoricreborn.genetics.DinosaurGenes.combine(random, parents[0], parents[1])
                    : com.prehistoricreborn.genetics.DinosaurGenes.create(random));
            double spread = count > 1 ? 0.3D : 0.0D;                 // (a clutch: the chicks tumble out side by side)
            baby.moveTo(pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 2.0D * spread, pos.getY(),
                    pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 2.0D * spread, random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(baby);
            ModLog.info("{} egg at {} HATCHED: {}", baby.speciesLabel(), pos.toShortString(), ModLog.who(baby));
            baby.playAction(IndominusAction.CHIRP);
            this.onHatched(level, pos, baby);
        }
    }

    /** Just hatched and in the world (the Velociraptor imprints on a player close by). */
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
    }

    /** How many young hatch from this egg block (a clutch can hold several). */
    protected int hatchlingCount(RandomSource random) {
        return 1;
    }

    /** The baby that hatches from this kind of egg. */
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.INDOMINUS_REX.get().create(level);
    }

    /** Colour of the hatchling: inherited from the parents, or picked for the biome (egg placed by a player). */
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariant(stored == VARIANT_BY_BIOME ? IndominusVariant.forBiome(level.getBiome(pos), random) : IndominusVariant.byId(stored));
    }
}
