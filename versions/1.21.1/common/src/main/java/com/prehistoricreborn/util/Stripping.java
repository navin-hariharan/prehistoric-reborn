package com.prehistoricreborn.util;

//#if MC < 260300
import net.minecraft.world.item.AxeItem;
//#endif
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** What an axe strips a log to (vanilla's table, which Fabric's StrippableBlockRegistry and the loaders' own lists extend). */
//#if MC >= 260300
//$$ public final class Stripping {
//$$     private Stripping() {}
//$$
//$$     /** 26.3 made stripping a data-driven block transformer: the stripped block by vanilla's naming (stripped_<log>). */
//$$     @Nullable
//$$     private static Block strippedBlock(Block log) {
//$$         net.minecraft.resources.Identifier id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(log);
//$$         if (id.getPath().startsWith("stripped_")) return null;
//$$         return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(id.withPrefix("stripped_")).orElse(null);
//$$     }
//#else
public final class Stripping extends AxeItem {
    private static Block strippedBlock(Block log) {
        return STRIPPABLES.get(log);
    }

    private Stripping() {
        //#if MC >= 12005
        super(null, null);                  // never made: only here to read AxeItem's protected table
        //#else
        //$$ super(null, 0.0F, 0.0F, null);
        //#endif
    }
//#endif

    /** The stripped log / wood, or null if an axe doesn't strip this block. */
    @Nullable
    public static BlockState stripped(BlockState state) {
        Block block = strippedBlock(state.getBlock());
        if (block == null) return null;
        BlockState out = block.defaultBlockState();
        return state.hasProperty(RotatedPillarBlock.AXIS) && out.hasProperty(RotatedPillarBlock.AXIS)
                ? out.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)) : out;
    }
}
