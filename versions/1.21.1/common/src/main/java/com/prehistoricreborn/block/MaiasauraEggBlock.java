package com.prehistoricreborn.block;

import com.mojang.serialization.MapCodec;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Maiasaura;
import com.prehistoricreborn.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Maiasaura clutch: oval eggs the size of an ostrich's, one end a little pointed, pale grey-buff and finely pitted (Egg
 * Mountain). The nest's rotting plants keep it warm - with moss or leaves heaped beside it, it hatches faster; 2-3
 * hatchlings come out (a clutch held 30-40 eggs), each a NESTLING that stays in the nest. A player breaking it sets the
 * colony on them.
 */
public class MaiasauraEggBlock extends IndominusEggBlock {
    //#if MC >= 12003 && MC < 260300
    public static final MapCodec<MaiasauraEggBlock> CODEC = simpleCodec(MaiasauraEggBlock::new);
    //#endif

    public MaiasauraEggBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    //#if MC >= 12003 && MC < 260300
    @Override
    public MapCodec<MaiasauraEggBlock> codec() {
        return CODEC;
    }
    //#endif

    @Override
    protected IndominusRex createHatchling(ServerLevel level) {
        return ModEntities.MAIASAURA.get().create(level);
    }

    @Override
    protected int hatchlingCount(RandomSource random) {
        return 2 + random.nextInt(2);
    }

    /** A parent's colours (stored on the egg when it was laid), or one of the four colour schemes at random. */
    @Override
    protected void setHatchlingVariant(IndominusRex baby, int stored, ServerLevel level, BlockPos pos, RandomSource random) {
        baby.setVariantId(stored < Maiasaura.VARIANT_NAMES.length ? stored : random.nextInt(Maiasaura.VARIANT_NAMES.length));
    }

    /** A nestling of this nest; it imprints on a player close by when it hatches. */
    @Override
    protected void onHatched(ServerLevel level, BlockPos pos, IndominusRex baby) {
        if (!(baby instanceof Maiasaura calf)) return;
        calf.setHomeNest(pos.immutable());
        Player player = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 8.0D, false);
        if (player != null && !player.isSpectator()) calf.imprintOn(player);
    }

    /** The warmth of the nest's rotting plants: heaped round the eggs, they hatch faster. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (level.getBlockState(pos).getBlock() == this && warm(level, pos) && random.nextInt(3) == 0) {
            super.randomTick(level.getBlockState(pos), level, pos, random);
        }
    }

    static boolean warm(Level level, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState s = level.getBlockState(pos.relative(d));
            if (s.is(Blocks.MOSS_CARPET) || s.is(Blocks.MOSS_BLOCK) || s.is(BlockTags.LEAVES)) return true;
        }
        return false;
    }

    /** Breaking an egg of the colony: the grown Maiasaura near go for whoever did it. */
    @Override
    //#if MC >= 12003
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel sl) Maiasaura.colonyAlarm(sl, pos, player);
        return super.playerWillDestroy(level, pos, state, player);
    }
    //#else
    //$$ public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    //$$     if (level instanceof ServerLevel sl) Maiasaura.colonyAlarm(sl, pos, player);
    //$$     super.playerWillDestroy(level, pos, state, player);
    //$$ }
    //#endif
}
