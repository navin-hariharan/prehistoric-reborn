package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Achillobator;
import com.prehistoricreborn.entity.Allosaurus;
import com.prehistoricreborn.entity.Baryonyx;
import com.prehistoricreborn.entity.Carnotaurus;
import com.prehistoricreborn.entity.Ceratosaurus;
import com.prehistoricreborn.entity.Compsognathus;
import com.prehistoricreborn.entity.Dilophosaurus;
import com.prehistoricreborn.entity.Herrerasaurus;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Indoraptor;
import com.prehistoricreborn.entity.Smilodon;
import com.prehistoricreborn.entity.Spinosaurus;
import com.prehistoricreborn.entity.Spinoraptor;
import com.prehistoricreborn.entity.Suchomimus;
import com.prehistoricreborn.entity.Velociraptor;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The game side of the hunting planners (PursuitPlanner, PackTactics, EscapePlanner, SearchPlanner - pure Java,
 * tested in the harness): the block world seen as their grid ({@link TerrainView}), where a body can stand, the run
 * speeds, each species' chase style, prey flight ({@link #escape}) and the tactical trace ([hunting] debugLog).
 */
public final class HuntSupport {
    private HuntSupport() {}

    // ------------------------------------------------------------------ the world as the planners see it

    /**
     * One column per block, at about the height of an animal's feet ({@code y}, stepping up 1 or down 2): open ground
     * it can stand on, water, or blocked. Results are cached for the life of the view (one plan).
     */
    public static final class TerrainView implements EscapePlanner.Terrain {
        private final Level level;
        private final int y;
        private final Map<Long, Integer> cache = new HashMap<>();
        private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        public TerrainView(Level level, int y) {
            this.level = level;
            this.y = y;
        }

        /** Cell type in the low bits; the y it stands at (offset from the reference) above. */
        private int lookup(int x, int z) {
            long key = BlockPos.asLong(x, 0, z);
            Integer v = this.cache.get(key);
            if (v != null) return v;
            int r = this.classify(x, z);
            this.cache.put(key, r);
            return r;
        }

        private int classify(int x, int z) {
            if (!this.level.isLoaded(this.pos.set(x, this.y, z))) return EscapePlanner.BLOCKED;
            int[] steps = {0, 1, -1, -2};
            for (int dy : steps) {
                int fy = this.y + dy;
                BlockState feet = this.level.getBlockState(this.pos.set(x, fy, z));
                if (!feet.getFluidState().isEmpty()) {
                    if (feet.getFluidState().is(FluidTags.WATER)) return EscapePlanner.WATER | ((dy + 8) << 4);
                    return EscapePlanner.BLOCKED;                         // lava
                }
                if (!feet.getCollisionShape(this.level, this.pos).isEmpty()) continue;
                BlockState head = this.level.getBlockState(this.pos.set(x, fy + 1, z));
                if (!head.getCollisionShape(this.level, this.pos).isEmpty()) continue;
                BlockState floor = this.level.getBlockState(this.pos.set(x, fy - 1, z));
                if (floor.getCollisionShape(this.level, this.pos).isEmpty()) {
                    if (floor.getFluidState().is(FluidTags.WATER)) return EscapePlanner.WATER | ((dy + 8) << 4);
                    continue;
                }
                return EscapePlanner.OPEN | ((dy + 8) << 4);
            }
            return EscapePlanner.BLOCKED;
        }

        @Override
        public int cell(int x, int z) {
            return this.lookup(x, z) & 15;
        }

        /** Where to stand at (x, z) (feet), or null if it is blocked there. */
        @Nullable
        public Vec3 stand(double x, double z) {
            int bx = Mth.floor(x);
            int bz = Mth.floor(z);
            int v = this.lookup(bx, bz);
            if ((v & 15) == EscapePlanner.BLOCKED) return null;
            return new Vec3(x, this.y + ((v >> 4) - 8), z);
        }
    }

    /** Ground a body can stand on at (x, z), near height y (up 1, down 2): its feet position, or null. */
    @Nullable
    public static Vec3 standable(Level level, double x, double y, double z) {
        TerrainView v = new TerrainView(level, Mth.floor(y));
        Vec3 s = v.stand(x, z);
        return s != null && v.cell(Mth.floor(x), Mth.floor(z)) == EscapePlanner.OPEN ? s : null;
    }

    /** Dry ground right beside water at (x, z): where something swimming will haul out. */
    public static boolean isBank(TerrainView v, int x, int z) {
        if (v.cell(x, z) != EscapePlanner.OPEN) return false;
        return v.cell(x + 1, z) == EscapePlanner.WATER || v.cell(x - 1, z) == EscapePlanner.WATER
                || v.cell(x, z + 1) == EscapePlanner.WATER || v.cell(x, z - 1) == EscapePlanner.WATER;
    }

    /** Is the straight run from {@code from} to {@code to} clear for a body {@code width} wide (knee height, ground under it)? */
    public static boolean runClear(Level level, Vec3 from, Vec3 to, double width, @Nullable net.minecraft.world.entity.Entity self) {
        Vec3 d = new Vec3(to.x - from.x, 0.0D, to.z - from.z);
        double len = d.length();
        if (len < 0.5D) return true;
        Vec3 side = new Vec3(-d.z / len, 0.0D, d.x / len).scale(Math.min(1.5D, width * 0.4D));
        double knee = 0.6D;
        for (int i = -1; i <= 1; i++) {
            if (i != 0 && width < 0.8D) continue;
            Vec3 a = from.add(side.scale(i)).add(0.0D, knee, 0.0D);
            Vec3 b = to.add(side.scale(i)).add(0.0D, knee, 0.0D);
            if (self != null && level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self)).getType()
                    != HitResult.Type.MISS) {
                return false;
            }
        }
        // ground all the way (no drop it would fall down)
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int n = Math.max(1, (int) (len / 2.0D));
        for (int i = 1; i <= n; i++) {
            double t = (double) i / n;
            int x = Mth.floor(from.x + (to.x - from.x) * t);
            int z = Mth.floor(from.z + (to.z - from.z) * t);
            int y = Mth.floor(from.y + (to.y - from.y) * t);
            boolean floor = false;
            for (int dy = 0; dy <= 3 && !floor; dy++) {
                BlockState st = level.getBlockState(p.set(x, y - 1 - dy, z));
                floor = !st.getCollisionShape(level, p).isEmpty();
            }
            if (!floor) return false;
        }
        return true;
    }

    /** The centre of a solid column (trunk, rock, pillar) within 2.5 blocks of {@code at} at body height, or null. */
    @Nullable
    public static Vec3 obstacleNear(Level level, Vec3 at) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int y = Mth.floor(at.y) + 1;
        double best = 2.5D;
        Vec3 out = null;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int x = Mth.floor(at.x) + dx;
                int z = Mth.floor(at.z) + dz;
                BlockState st = level.getBlockState(p.set(x, y, z));
                if (st.getCollisionShape(level, p).isEmpty()) continue;
                double d = Math.hypot(x + 0.5D - at.x, z + 0.5D - at.z);
                if (d < best) {
                    best = d;
                    out = new Vec3(x + 0.5D, at.y, z + 0.5D);
                }
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ speeds and styles

    /** Top speed on flat ground (blocks / tick) at a speed modifier: vanilla's (attribute x modifier)^2 x ~2.16. */
    public static double runSpeed(LivingEntity e, double modifier) {
        if (e instanceof Player) return e.isSprinting() ? 0.28D : 0.22D;
        double a = e.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ? e.getAttributeValue(Attributes.MOVEMENT_SPEED) : 0.25D;
        double s = a * modifier;
        return Mth.clamp(s * s * 2.16D, 0.05D, 1.2D);
    }

    /** How this species runs its prey down. */
    public static PursuitPlanner.Style styleOf(IndominusRex rex) {
        if (rex instanceof Spinoraptor) return PursuitPlanner.Style.PURSUIT;     // the raptor's speed and stamina
        if (rex instanceof com.prehistoricreborn.entity.Carcharodontosaurus) return PursuitPlanner.Style.AMBUSHER;   // crocodile-like eyes: waits, then rushes
        if (rex instanceof Achillobator) return PursuitPlanner.Style.AMBUSHER;   // built for power, not sustained speed: stalk and pounce
        if (rex instanceof com.prehistoricreborn.entity.Utahraptor) return PursuitPlanner.Style.AMBUSHER;   // a grappler: stalk, pounce and pin
        if (rex instanceof com.prehistoricreborn.entity.Titanis) return PursuitPlanner.Style.PURSUIT;   // a terror bird: one of the fastest runners, it runs prey down
        if (rex instanceof com.prehistoricreborn.entity.Majungasaurus) return PursuitPlanner.Style.AMBUSHER;   // stocky: a short rush from cover
        if (rex instanceof com.prehistoricreborn.entity.Deinosuchus) return PursuitPlanner.Style.AMBUSHER;   // lies in wait, then the short lunge
        if (rex instanceof Carnotaurus) return PursuitPlanner.Style.SPRINTER;
        if (rex instanceof com.prehistoricreborn.entity.Metriacanthosaurus) return PursuitPlanner.Style.AMBUSHER;   // the forest ambush
        if (rex instanceof Smilodon || rex instanceof Herrerasaurus || rex instanceof Spinosaurus || rex instanceof Baryonyx
                || rex instanceof Suchomimus || rex instanceof Ceratosaurus) {
            return PursuitPlanner.Style.AMBUSHER;
        }
        if (rex instanceof Velociraptor || rex instanceof Dilophosaurus || rex instanceof Compsognathus || rex instanceof Allosaurus
                || rex instanceof Indoraptor || rex.isSmallDinosaur()) {
            return PursuitPlanner.Style.PURSUIT;
        }
        return PursuitPlanner.Style.BRUTE;
    }

    /** Raptors feint at a player who is watching them (the others just come). */
    public static boolean feints(IndominusRex rex) {
        if (rex instanceof Spinoraptor) return true;                           // the Velociraptor's cunning
        if (rex instanceof com.prehistoricreborn.entity.Proceratosaurus) return true;   // a small group hunter: it dances in and out
        if (rex instanceof Achillobator) return true;                          // a raptor: it feints too
        if (rex instanceof com.prehistoricreborn.entity.Utahraptor) return true;   // a raptor: it feints too
        return rex instanceof Velociraptor || rex instanceof Dilophosaurus || rex instanceof Compsognathus;
    }

    /** Does it really swim (and so follow its quarry into deep water)? */
    public static boolean swims(LivingEntity e) {
        if (e instanceof WaterAnimal) return true;
        return e instanceof IndominusRex r && com.prehistoricreborn.entity.swim.SwimController.active(r) != null;
    }

    // ------------------------------------------------------------------ prey flight

    /**
     * Where a hunted (or frightened) animal runs from {@code from}: away from it (and from any other hunter of the same
     * pack close by), somewhere it gets to first, with room to keep running (no pens, corners, cliffs), toward its herd,
     * into the water if it swims and the hunter doesn't; small prey jink sideways with the hunter on their heels.
     * {@code hunter}: the creature it runs from, if known (null: a sound, a blast - the danger is just a place).
     * Null: nowhere better (the caller falls back to its old flight). Used by IndominusRex#fleePoint (every flight:
     * the chase, sound fright, stampedes) and for vanilla prey animals (IndominusRex#tickPreyFlight).
     */
    @Nullable
    public static Vec3 escape(PathfinderMob prey, Vec3 from, @Nullable LivingEntity hunter, int radius, double preyModifier) {
        Level level = prey.level();
        TerrainView view = new TerrainView(level, Mth.floor(prey.getY()));
        List<EscapePlanner.Threat> threats = new ArrayList<>();
        double threatSpeed = hunter != null ? runSpeed(hunter, IndominusRex.SPEED_RUN) : runSpeed(prey, preyModifier);
        threats.add(new EscapePlanner.Threat(from.x, from.z, threatSpeed));
        if (hunter instanceof IndominusRex rex) {
            // its pack-mates on the same quarry count too
            for (IndominusRex mate : level.getEntitiesOfClass(IndominusRex.class, prey.getBoundingBox().inflate(24.0D),
                    m -> m != rex && m.isAlive() && m.getTarget() == prey)) {
                threats.add(new EscapePlanner.Threat(mate.getX(), mate.getZ(), runSpeed(mate, IndominusRex.SPEED_RUN)));
                if (threats.size() >= 6) break;
            }
        }
        double[] herd = null;
        List<? extends LivingEntity> kin = level.getEntitiesOfClass(prey.getClass(), prey.getBoundingBox().inflate(16.0D),
                k -> k != prey && k.isAlive() && (hunter == null || !(((Object) k) instanceof Mob m && m.getTarget() == hunter)));
        if (!kin.isEmpty()) {
            int n = Math.min(8, kin.size());
            herd = new double[n * 2];
            for (int i = 0; i < n; i++) {
                herd[i * 2] = kin.get(i).getX();
                herd[i * 2 + 1] = kin.get(i).getZ();
            }
        }
        int jink = 0;
        if (hunter != null && prey.getBbWidth() < 1.0F && prey.distanceTo(hunter) < 5.0F) {
            jink = ((prey.tickCount + prey.getId()) / 15) % 2 == 0 ? 1 : -1;
        }
        boolean swims = swims(prey);
        EscapePlanner.Choice c = EscapePlanner.choose(view, prey.getX(), prey.getZ(), runSpeed(prey, preyModifier), threats, radius, swims,
                hunter != null && swims(hunter), herd, jink, new Random(prey.getRandom().nextLong()));
        if (c == null) return null;
        Vec3 stand = view.stand(c.x(), c.z());
        if (stand == null) return null;
        log(prey, "escape", "{} flees from {} to {} (room to run there {}{})", ModLog.who(prey),
                hunter != null ? ModLog.who(hunter) : ModLog.pos(from), ModLog.pos(stand), ModLog.num(c.space(), 1),
                jink != 0 ? ", JINKS sideways" : "");
        return stand;
    }

    // ------------------------------------------------------------------ the trace

    private static boolean verbose() {
        return IndominusConfig.huntDebugLog();
    }

    private static final Map<LivingEntity, Map<String, Long>> THROTTLE = new java.util.WeakHashMap<>();

    /**
     * [hunting] debugLog: a tactical decision, to logs/latest.log - at most once a second per animal and key (a
     * decision that holds is not repeated every tick).
     */
    public static void log(LivingEntity who, String key, String message, Object... args) {
        if (!verbose() || who.level().isClientSide()) return;
        long now = who.level().getGameTime();
        Map<String, Long> last = THROTTLE.computeIfAbsent(who, e -> new HashMap<>());
        Long prev = last.get(key);
        if (prev != null && now - prev < 20 && now >= prev) return;
        last.put(key, now);
        ModLog.info("[hunting] " + message, args);
    }
}
