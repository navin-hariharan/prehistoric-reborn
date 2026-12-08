package com.prehistoricreborn.client;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * Client: reads the colours around an Indominus for its chromatophore camouflage.
 * <p>
 * Probes about 48 points in a shell 1.5 to 6 blocks around its body, from the ground up to above its back. For every
 * solid block it takes the colour that block shows: tinted blocks (leaves, grass, vines...) use the game's own block
 * colour (biome foliage, birch / spruce colours...); everything else (bark, stone walls, sand, snow) its map colour.
 * Foliage counts extra: hiding in a thicket, the canopy is what it mimics. With nothing around (an open field), it
 * takes the colour of the ground under its feet blended with the local foliage.
 */
public final class CamoSampler {
    private static final int SAMPLES = 48;

    private CamoSampler() {}

    /** The block's tint colour where it stands (-1: not tinted). */
    private static int color(BlockColors colors, BlockState state, Level level, BlockPos pos) {
        //#if MC >= 260100
        //$$ net.minecraft.client.color.block.BlockTintSource tint = colors.getTintSource(state, 0);
        //$$ return tint == null || !(level instanceof net.minecraft.client.multiplayer.ClientLevel cl) ? -1 : tint.colorInWorld(state, cl, pos);
        //#else
        return colors.getColor(state, level, pos, 0);
        //#endif
    }

    public static int sample(IndominusRex rex) {
        Level level = rex.level();
        BlockColors colors = Minecraft.getInstance().getBlockColors();
        float s = rex.sizeScale() / IndominusRex.MODEL_SCALE;
        float yaw = rex.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        double sumR = 0, sumG = 0, sumB = 0, weight = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < SAMPLES; i++) {
            double a = i * 2.399963D;                                     // golden angle: even spread all round
            double r = (1.5D + (i % 4) * 1.5D) * s;
            double h = ((i * 7) % 6) * 1.1D * s;                          // ground .. above the back
            double along = ((i * 5) % 7 - 3) * 1.6D * s;                  // spread along the 16-block body
            double x = rex.getX() + Math.cos(a) * r + fx * along;
            double z = rex.getZ() + Math.sin(a) * r + fz * along;
            pos.set(x, rex.getY() + h, z);
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            int c = color(colors, state, level, pos);
            boolean tinted = c != -1;
            if (!tinted) {
                MapColor map = state.getMapColor(level, pos);
                if (map == MapColor.NONE) continue;                       // glass, torches...
                c = brighten(map.col);                                    // map colours are pre-darkened: lift them
            }
            double w = state.is(BlockTags.LEAVES) ? 2.0D : h < 0.5D ? 0.6D : 1.0D;
            sumR += ((c >> 16) & 0xFF) * w;
            sumG += ((c >> 8) & 0xFF) * w;
            sumB += (c & 0xFF) * w;
            weight += w;
        }
        if (weight < 1.0D) {
            // open ground: the ground under it, blended with the local foliage colour
            pos.set(rex.getX(), rex.getY() - 0.5D, rex.getZ());
            BlockState ground = level.getBlockState(pos);
            int g = color(colors, ground, level, pos);
            if (g == -1) g = brighten(ground.getMapColor(level, pos).col);
            //#if MC >= 260100
            //$$ int f = level instanceof net.minecraft.client.multiplayer.ClientLevel cl ? BiomeColors.getAverageFoliageColor(cl, rex.blockPosition()) : g;
            //#else
            int f = BiomeColors.getAverageFoliageColor(level, rex.blockPosition());
            //#endif
            return mix(g, f, 0.5F);
        }
        int r = (int) Math.min(255, sumR / weight);
        int g = (int) Math.min(255, sumG / weight);
        int b = (int) Math.min(255, sumB / weight);
        return r << 16 | g << 8 | b;
    }

    private static int brighten(int rgb) {
        int r = Math.min(255, (int) (((rgb >> 16) & 0xFF) * 1.25F));
        int g = Math.min(255, (int) (((rgb >> 8) & 0xFF) * 1.25F));
        int b = Math.min(255, (int) ((rgb & 0xFF) * 1.25F));
        return r << 16 | g << 8 | b;
    }

    private static int mix(int a, int b, float t) {
        int r = (int) Mth.lerp(t, (a >> 16) & 0xFF, (b >> 16) & 0xFF);
        int g = (int) Mth.lerp(t, (a >> 8) & 0xFF, (b >> 8) & 0xFF);
        int bl = (int) Mth.lerp(t, a & 0xFF, b & 0xFF);
        return r << 16 | g << 8 | bl;
    }
}
