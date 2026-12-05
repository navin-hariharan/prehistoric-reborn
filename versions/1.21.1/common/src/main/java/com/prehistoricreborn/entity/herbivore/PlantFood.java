package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The plants a plant-eater eats, by HEIGHT: what kind of food a block is ({@link #kindOf}), where on it the mouth closes
 * ({@link #bitePoint}), how much an animal of each feeding height likes it ({@link #appeal}) and what eating it does to
 * the block ({@link #consume}). Used by {@link HerbivoreGrazeGoal} (every herbivore), the Mamenchisaurus' reach
 * feeding and the pets' grazing.
 * <ul>
 *   <li>At the ground: grass and ferns (tall grass is cropped down to short grass), flowers, ripe crops (cropped back to
 *       a seedling), berry bushes (picked), moss, hay bales, melons and pumpkins, the grass itself (sometimes leaving
 *       bare dirt; under a thin snow cover too, the snow pawed away) - and water plants (seagrass, kelp, lily pads) by
 *       an animal standing at or in the water.</li>
 *   <li>Mid height: shrubs and bushes (azaleas - a flowering one loses its flowers -, dead bushes), cocoa pods, low
 *       leaves.</li>
 *   <li>High: the leaves of the trees, and tall plants - bamboo and sugar cane (the top of the stem is bitten off),
 *       vines, glow berries (picked).</li>
 * </ul>
 * With the mobGriefing game rule off nothing is changed: the animal still bites, chews, swallows and is fed.
 */
public final class PlantFood {
    private PlantFood() {
    }

    /** What kind of food a block is (and the animation style it is eaten in). */
    public enum Kind {
        GRASS(FeedingCycle.Style.GRAZE),
        TALL_GRASS(FeedingCycle.Style.GRAZE),
        FLOWER(FeedingCycle.Style.GRAZE),
        CROP(FeedingCycle.Style.GRAZE),
        BERRY_BUSH(FeedingCycle.Style.BROWSE),
        SHRUB(FeedingCycle.Style.BROWSE),
        LEAVES(FeedingCycle.Style.STRIP),
        TALL_STEM(FeedingCycle.Style.PULL),
        HANGING(FeedingCycle.Style.PULL),
        AQUATIC(FeedingCycle.Style.DIP),
        LAWN(FeedingCycle.Style.GRAZE),
        HAY(FeedingCycle.Style.GRAZE),
        GOURD(FeedingCycle.Style.BROWSE);

        public final FeedingCycle.Style style;

        Kind(FeedingCycle.Style style) {
            this.style = style;
        }
    }

    /** The kind of plant food this block is, or null (not food, or not ready: an unripe crop, a picked bush). */
    @Nullable
    public static Kind kindOf(BlockState s, BlockGetter level, BlockPos pos) {
        Block b = s.getBlock();
        if (s.isAir()) return null;
        if (s.is(BlockTags.LEAVES)) return Kind.LEAVES;                 // (before FLOWERS: cherry and azalea leaves are both)
        if (b instanceof CropBlock crop) return crop.isMaxAge(s) ? Kind.CROP : null;
        if (b instanceof SweetBerryBushBlock) return s.getValue(SweetBerryBushBlock.AGE) >= 2 ? Kind.BERRY_BUSH : null;
        if (b instanceof CocoaBlock) return s.getValue(CocoaBlock.AGE) >= 2 ? Kind.HANGING : null;
        if (s.is(BlockTags.CAVE_VINES)) {
            return s.hasProperty(BlockStateProperties.BERRIES) && s.getValue(BlockStateProperties.BERRIES) ? Kind.HANGING : null;
        }
        if (s.is(Blocks.VINE)) return Kind.HANGING;
        if (s.is(Blocks.BAMBOO) || s.is(Blocks.SUGAR_CANE)) {
            // only the top of the stem (eating the middle would bring the rest down)
            return level.getBlockState(pos.above()).is(b) ? null : Kind.TALL_STEM;
        }
        if (s.is(Blocks.KELP) || s.is(Blocks.KELP_PLANT)) return level.getBlockState(pos.above()).is(Blocks.KELP) || level.getBlockState(pos.above()).is(Blocks.KELP_PLANT) ? null : Kind.AQUATIC;
        if (s.is(Blocks.SEAGRASS) || s.is(Blocks.TALL_SEAGRASS) || s.is(Blocks.LILY_PAD)) return Kind.AQUATIC;
        if (s.is(Blocks.TALL_GRASS) || s.is(Blocks.LARGE_FERN)) return lowerHalf(s) ? Kind.TALL_GRASS : null;
        if (s.is(Blocks.SHORT_GRASS) || s.is(Blocks.FERN)) return Kind.GRASS;
        if (s.is(Blocks.AZALEA) || s.is(Blocks.FLOWERING_AZALEA) || s.is(Blocks.DEAD_BUSH)) return Kind.SHRUB;
        if (s.is(BlockTags.FLOWERS)) {
            if (b instanceof DoublePlantBlock && !lowerHalf(s)) return null;
            return Kind.FLOWER;
        }
        if (s.is(Blocks.HAY_BLOCK)) return Kind.HAY;
        if (s.is(Blocks.MELON) || s.is(Blocks.PUMPKIN)) return Kind.GOURD;
        if (s.is(Blocks.MOSS_CARPET)) return Kind.GRASS;
        if (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.MOSS_BLOCK)) {
            // bare turf with nothing growing on it - or under a thin snow cover (pawed and swept away: the cold-climate
            // grazers' winter fare)
            BlockState above = level.getBlockState(pos.above());
            return above.isAir() || thinSnow(above) ? Kind.LAWN : null;
        }
        return null;
    }

    /** A snow layer thin enough (two layers or less) for a grazer to get at the grass under it. */
    private static boolean thinSnow(BlockState s) {
        return s.is(Blocks.SNOW) && s.getValue(SnowLayerBlock.LAYERS) <= 2;
    }

    private static boolean lowerHalf(BlockState s) {
        return !s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
    }

    /**
     * How much an animal of this feeding height likes this kind of food (0 = it won't eat it): the grazers ground
     * plants, the browsers the shrubs and the leaves, everyone ripe crops and berries. (The old shared list's values:
     * crops 9, hay 8, leaves 7, ferns 6, grass 5, flowers 4, turf 1.)
     */
    public static int appeal(Kind kind, HerbivoreDinosaur.GrazeHeight height) {
        return switch (height) {
            case GROUND -> switch (kind) {
                case CROP -> 9;
                case BERRY_BUSH, HAY -> 8;
                case GRASS, TALL_GRASS, GOURD -> 6;
                case FLOWER, SHRUB -> 4;
                case TALL_STEM, HANGING, AQUATIC -> 3;
                case LEAVES -> 2;
                case LAWN -> 1;
            };
            case LOW_BROWSE -> switch (kind) {
                case CROP -> 9;
                case BERRY_BUSH, HAY -> 8;
                case SHRUB, LEAVES -> 7;
                case TALL_GRASS, TALL_STEM, HANGING, GOURD -> 6;
                case GRASS -> 5;
                case FLOWER, AQUATIC -> 4;
                case LAWN -> 1;
            };
            case HIGH_BROWSE -> switch (kind) {
                case LEAVES, CROP -> 8;
                case BERRY_BUSH, HAY, TALL_STEM -> 7;
                case SHRUB, HANGING -> 6;
                case TALL_GRASS, GOURD -> 5;
                case GRASS, AQUATIC -> 4;
                case FLOWER -> 3;
                case LAWN -> 1;
            };
        };
    }

    /**
     * Where the mouth closes on the plant (world coordinates): the stems of low plants a little above the ground, the
     * top of a tall one, the face of a leaf block or a stem nearest the animal's head.
     */
    public static Vec3 bitePoint(Kind kind, BlockState s, BlockPos pos, Vec3 head) {
        double x = pos.getX() + 0.5D;
        double z = pos.getZ() + 0.5D;
        return switch (kind) {
            case GRASS -> new Vec3(x, pos.getY() + (s.is(Blocks.MOSS_CARPET) ? 0.1D : 0.3D), z);
            case FLOWER -> new Vec3(x, pos.getY() + (s.is(Blocks.PINK_PETALS) ? 0.15D : s.getBlock() instanceof DoublePlantBlock ? 1.1D : 0.45D), z);
            case TALL_GRASS -> new Vec3(x, pos.getY() + 1.15D, z);
            case CROP -> new Vec3(x, pos.getY() + 0.55D, z);
            case BERRY_BUSH, SHRUB -> new Vec3(x, pos.getY() + 0.7D, z);
            case LAWN, HAY, GOURD -> new Vec3(x, pos.getY() + 1.02D, z);
            case AQUATIC -> new Vec3(x, pos.getY() + (s.is(Blocks.LILY_PAD) ? 0.05D : 0.6D), z);
            case LEAVES, TALL_STEM, HANGING -> {
                // the side (or underside) of the block that faces the head, just inside it
                double cx = Mth.clamp(head.x, pos.getX() + 0.1D, pos.getX() + 0.9D);
                double cy = Mth.clamp(head.y, pos.getY() + 0.1D, pos.getY() + 0.9D);
                double cz = Mth.clamp(head.z, pos.getZ() + 0.1D, pos.getZ() + 0.9D);
                if (kind != Kind.LEAVES) {
                    cx = Mth.lerp(0.6D, cx, x);                  // (a thin stem: nearer its middle)
                    cz = Mth.lerp(0.6D, cz, z);
                }
                yield new Vec3(cx, cy, cz);
            }
        };
    }

    /** Can an animal's head get at this block from the side it comes from (not walled in by other blocks)? */
    public static boolean exposed(Level level, BlockPos pos, Kind kind, Vec3 from) {
        if (kind != Kind.LEAVES) return true;
        // a leaf block deep inside the canopy can't be reached: one face toward the animal (or the underside) must be open
        double dx = from.x - (pos.getX() + 0.5D);
        double dz = from.z - (pos.getZ() + 0.5D);
        BlockPos side = Math.abs(dx) > Math.abs(dz) ? pos.offset(dx > 0 ? 1 : -1, 0, 0) : pos.offset(0, 0, dz > 0 ? 1 : -1);
        return open(level, side) || open(level, pos.below()) || open(level, pos.above());
    }

    private static boolean open(Level level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.isAir() || s.getCollisionShape(level, p).isEmpty() && !s.is(BlockTags.LEAVES);
    }

    /** One bite at it (the jaws close): bits of the plant fly, its sound - nothing is changed yet. */
    public static void bite(ServerLevel level, BlockPos pos, BlockState s, Vec3 at, IndominusRex eater) {
        BlockState shown = s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.MOSS_BLOCK) ? Blocks.SHORT_GRASS.defaultBlockState() : s;
        float size = Math.max(0.3F, eater.sizeScale() / IndominusRex.MODEL_SCALE);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, shown), at.x, at.y, at.z, 4 + Math.round(4 * Math.min(2.0F, size)),
                0.12D * size, 0.12D * size, 0.12D * size, 0.05D);
        SoundType st = shown.getSoundType();
        level.playSound(null, at.x, at.y, at.z, st.getBreakSound(), SoundSource.NEUTRAL, 0.35F * st.getVolume(), st.getPitch() * (0.9F + eater.getRandom().nextFloat() * 0.2F));
    }

    /**
     * The meal is swallowed: what eating it does to the plant (mobGriefing permitting). Grass and ferns are eaten, tall
     * grass cropped down to short grass, flowers eaten, the turf sometimes bitten down to bare dirt, crops cropped back to
     * a seedling, berries picked (the bush, glow berries, cocoa), a flowering azalea stripped of its flowers, leaves
     * stripped from the branch (the block now and then), the top bitten off a bamboo / cane / cactus stem, water plants
     * pulled up, a hay bale or a gourd eaten bit by bit. Returns true if the block changed.
     */
    public static boolean consume(Level level, BlockPos pos, BlockState s, Kind kind, IndominusRex eater) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;
        Block b = s.getBlock();
        switch (kind) {
            case CROP -> {
                if (b instanceof CropBlock crop) return level.setBlock(pos, crop.getStateForAge(0), 2);
                return false;
            }
            case BERRY_BUSH -> {
                return level.setBlock(pos, s.setValue(SweetBerryBushBlock.AGE, 1), 2);
            }
            case HANGING -> {
                if (b instanceof CocoaBlock) return level.setBlock(pos, s.setValue(CocoaBlock.AGE, 0), 2);
                if (s.hasProperty(BlockStateProperties.BERRIES)) return level.setBlock(pos, s.setValue(BlockStateProperties.BERRIES, false), 2);
                return level.destroyBlock(pos, false, eater);                  // a vine
            }
            case TALL_GRASS -> {
                // cropped down: the tall grass / large fern becomes short grass / a fern (the top half goes)
                BlockState low = s.is(Blocks.LARGE_FERN) ? Blocks.FERN.defaultBlockState() : Blocks.SHORT_GRASS.defaultBlockState();
                level.levelEvent(2001, pos.above(), Block.getId(level.getBlockState(pos.above())));
                return level.setBlock(pos, low, 3);
            }
            case LAWN -> {
                boolean snow = thinSnow(level.getBlockState(pos.above()));
                if (snow) level.destroyBlock(pos.above(), false, eater);        // the snow pawed away first
                if (eater.getRandom().nextInt(3) != 0) return snow;            // grazed short; now and then down to the dirt
                level.levelEvent(2001, pos, Block.getId(s));
                return level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 2);
            }
            case SHRUB -> {
                if (s.is(Blocks.FLOWERING_AZALEA)) return level.setBlock(pos, Blocks.AZALEA.defaultBlockState(), 2);   // the flowers eaten
                if (s.is(Blocks.AZALEA) && eater.getRandom().nextInt(3) != 0) return false;                         // a woody bush: browsed
                return level.destroyBlock(pos, false, eater);
            }
            case LEAVES -> {
                if (s.is(Blocks.FLOWERING_AZALEA_LEAVES)) return level.setBlock(pos, Blocks.AZALEA_LEAVES.withPropertiesOf(s), 2);
                if (eater.getRandom().nextInt(2) != 0) return false;           // stripped: the branch stays (this time)
                return level.destroyBlock(pos, false, eater);
            }
            case HAY -> {
                return eater.getRandom().nextInt(4) == 0 && level.destroyBlock(pos, false, eater);
            }
            case GOURD -> {
                return eater.getRandom().nextInt(2) == 0 && level.destroyBlock(pos, false, eater);
            }
            default -> {
                // grass, ferns, flowers, the top of a stem, water plants (in water, the block left is water)
                return level.destroyBlock(pos, false, eater);
            }
        }
    }
}
