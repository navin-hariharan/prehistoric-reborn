package com.prehistoricreborn.entity.locomotion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.WitherRoseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The game world as the planner sees it ({@link Terrain}), read straight from the loaded chunks (an unloaded chunk is
 * solid - planning never loads one) and cached per animal: cells are kept for a few seconds and dropped at once when
 * the block's collision changes (DinoNavigation#shouldRecomputePath). Cells marked by stuck recovery ({@link #avoid})
 * read as {@link Terrain#AVOID} until they expire.
 */
public final class McTerrain implements Terrain {
    /** Plants a big animal crashes through / tramples (data-driven). */
    public static final TagKey<Block> CRASHABLE = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("prehistoricreborn", "dinosaur_crashable"));

    private final Level level;
    private final LongIntCache cache = new LongIntCache();
    /** Cell (BlockPos#asLong) -> game time it stops being avoided. */
    private final java.util.HashMap<Long, Long> avoid = new java.util.HashMap<>();
    private long cacheTime = Long.MIN_VALUE;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private LevelChunk chunk;
    private int chunkX = Integer.MIN_VALUE, chunkZ = Integer.MIN_VALUE;

    public McTerrain(Level level) {
        this.level = level;
    }

    /** Called at the start of each planning / following pass: old cells are dropped every 3 s. */
    public void refresh() {
        long now = this.level.getGameTime();
        if (now - this.cacheTime > 60L || this.cache.size() > 40000) {
            this.cache.clear();
            this.cacheTime = now;
            this.chunk = null;
            this.chunkX = Integer.MIN_VALUE;
            if (!this.avoid.isEmpty()) this.avoid.values().removeIf(t -> t <= now);
        }
    }

    public void invalidate(BlockPos p) {
        this.cache.remove(p.asLong());
    }

    /** Treat this cell as solid for a while (an obstacle it got stuck on). */
    public void avoid(BlockPos p, int ticks) {
        this.avoid.put(p.asLong(), this.level.getGameTime() + ticks);
        this.cache.remove(p.asLong());
    }

    @Override
    public int kind(int x, int y, int z) {
        long key = BlockPos.asLong(x, y, z);
        int k = this.cache.get(key);
        if (k == -1) {
            k = this.classify(x, y, z);
            this.cache.put(key, k);
        }
        if (!this.avoid.isEmpty()) {
            Long until = this.avoid.get(key);
            if (until != null && until > this.level.getGameTime()) k |= AVOID;
        }
        return k;
    }

    private int classify(int x, int y, int z) {
        if (y < this.level.getMinBuildHeight()) return Terrain.pack(COLLIDE | UNKNOWN, 1.0F);
        if (y >= this.level.getMaxBuildHeight()) return 0;
        int cx = x >> 4, cz = z >> 4;
        if (cx != this.chunkX || cz != this.chunkZ || this.chunk == null) {
            this.chunk = this.level.getChunkSource().getChunkNow(cx, cz);
            this.chunkX = cx;
            this.chunkZ = cz;
        }
        if (this.chunk == null) return Terrain.pack(COLLIDE | UNKNOWN, 1.0F);
        this.pos.set(x, y, z);
        BlockState st = this.chunk.getBlockState(this.pos);
        return classify(this.level, this.pos, st);
    }

    /** What a block state is to the planner. */
    public static int classify(Level level, BlockPos pos, BlockState st) {
        if (st.isAir()) return 0;
        int flags = 0;
        FluidState fluid = st.getFluidState();
        if (!fluid.isEmpty()) {
            if (fluid.is(FluidTags.WATER)) flags |= WATER;
            if (fluid.is(FluidTags.LAVA)) flags |= LAVA;
        }
        Block b = st.getBlock();
        if (b instanceof BaseFireBlock || st.is(BlockTags.FIRE)) flags |= FIRE;
        if (b instanceof CampfireBlock && CampfireBlock.isLitCampfire(st)) flags |= FIRE | HURT_FLOOR;
        if (b instanceof MagmaBlock) flags |= HURT_FLOOR;
        if (b instanceof PowderSnowBlock || b instanceof WebBlock || b == Blocks.HONEY_BLOCK) flags |= TRAP;
        if (b instanceof SweetBerryBushBlock) flags |= BERRY;
        if (b instanceof CactusBlock || b instanceof WitherRoseBlock) flags |= HURT_TOUCH;
        if (st.is(CRASHABLE)) flags |= PLANT;
        float top = 0.0F;
        if (b instanceof DoorBlock door) {
            if (st.getValue(DoorBlock.OPEN)) return flags | OPEN_DOOR;
            return Terrain.pack(flags | COLLIDE | (DoorBlock.isWoodenDoor(st) ? DOOR : LOCKED), 1.0F);
        }
        if (b instanceof FenceGateBlock && st.getValue(FenceGateBlock.OPEN)) return flags | OPEN_DOOR;
        VoxelShape shape = st.getCollisionShape(level, pos);
        if (!shape.isEmpty()) {
            flags |= COLLIDE;
            top = (float) shape.max(Direction.Axis.Y);
            if (top > 1.01F) flags |= FENCE;
            // a powder-snow-like trap with a collision shape reads as solid anyway
        }
        return Terrain.pack(flags, Math.min(top, 1.5F));
    }

    /** A small open-addressing long -> int map (-1 = absent) for the cell cache: no boxing on the hot path. */
    static final class LongIntCache {
        private long[] keys = new long[1024];
        private int[] vals = new int[1024];
        private boolean[] used = new boolean[1024];
        private int size;

        int get(long k) {
            int m = this.keys.length - 1;
            for (int i = mix(k) & m; this.used[i]; i = (i + 1) & m) if (this.keys[i] == k) return this.vals[i];
            return -1;
        }

        void put(long k, int v) {
            if (this.size * 2 >= this.keys.length) this.grow();
            int m = this.keys.length - 1;
            int i = mix(k) & m;
            for (; this.used[i]; i = (i + 1) & m) {
                if (this.keys[i] == k) {
                    this.vals[i] = v;
                    return;
                }
            }
            this.used[i] = true;
            this.keys[i] = k;
            this.vals[i] = v;
            this.size++;
        }

        /** Forgets one cell (re-read next time). */
        void remove(long k) {
            if (this.get(k) != -1) this.put(k, -1);
        }

        int size() {
            return this.size;
        }

        void clear() {
            java.util.Arrays.fill(this.used, false);
            this.size = 0;
        }

        private void grow() {
            long[] ok = this.keys;
            int[] ov = this.vals;
            boolean[] ou = this.used;
            this.keys = new long[ok.length * 2];
            this.vals = new int[ok.length * 2];
            this.used = new boolean[ok.length * 2];
            this.size = 0;
            for (int i = 0; i < ok.length; i++) if (ou[i]) this.put(ok[i], ov[i]);
        }

        private static int mix(long k) {
            long h = k * 0x9E3779B97F4A7C15L;
            return (int) (h ^ (h >>> 29));
        }
    }
}
