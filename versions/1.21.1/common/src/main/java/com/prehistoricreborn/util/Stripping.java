package com.prehistoricreborn.util;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** What an axe strips a log to (vanilla's table, which Fabric's StrippableBlockRegistry and the loaders' own lists extend). */
public final class Stripping extends AxeItem {
    private Stripping() {
        super(null, null);                  // never made: only here to read AxeItem's protected table
    }

    /** The stripped log / wood, or null if an axe doesn't strip this block. */
    @Nullable
    public static BlockState stripped(BlockState state) {
        Block block = STRIPPABLES.get(state.getBlock());
        if (block == null) return null;
        BlockState out = block.defaultBlockState();
        return state.hasProperty(RotatedPillarBlock.AXIS) && out.hasProperty(RotatedPillarBlock.AXIS)
                ? out.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)) : out;
    }
}
