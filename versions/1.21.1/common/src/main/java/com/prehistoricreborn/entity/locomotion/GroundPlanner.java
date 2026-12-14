package com.prehistoricreborn.entity.locomotion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The dinosaurs' path planner: A* over block cells for a body of any size, with the moves a real animal has.
 * <ul>
 *   <li><b>Size</b>: a node is the cell under the animal; its body is a {@code window x window} square of cells
 *       ({@link Gait#window}, as vanilla rounds a hitbox) placed anywhere that contains the node cell - so a big animal
 *       squeezes between two trees exactly where its body fits, and never where it doesn't. A body off its usual
 *       centre (a squeeze), and trunks / walls right next to the body, cost extra: big animals prefer open ground.
 *       A body three or more cells wide is carried over a 1-block trench by its own width.</li>
 *   <li><b>Steps and drops</b>: up to {@link Gait#stepUp}, down to {@link Gait#safeDrop} (the deeper, the costlier).</li>
 *   <li><b>Leaps</b> (agile animals): across gaps of up to {@link Gait#leapGap} blocks (holes, ravines, water
 *       channels, lava - never INTO lava or the void) and up onto ledges up to {@link Gait#leapUp} high; every leap is
 *       checked with the real ballistics ({@link LeapMath}) against the blocks along its arc.</li>
 *   <li><b>Strides</b>: a long step over a 1-block gap (big theropods, duck-bills).</li>
 *   <li><b>Plants</b>: leaves, bushes and the like are passable for an animal that crashes through them when allowed
 *       (cheap when it moves with a purpose, expensive - a last resort - when it ambles); solid otherwise.</li>
 *   <li><b>Danger</b>: fire, magma, cactus, powder snow, cobwebs, berry bushes (small animals) are avoided; deep
 *       water costs what the animal's swimming costs it.</li>
 * </ul>
 * Pure Java over a {@link Terrain} (tested on hand-built voxel worlds by the anim harness: NavTest). Results come back
 * as {@link Step}s; {@code DinoNavigation} turns them into a vanilla Path.
 */
public final class GroundPlanner {
    private GroundPlanner() {}

    /** How a step is reached from the one before it. */
    public static final byte WALK = 0, STRIDE = 1, LEAP = 2, DROP = 3, SWIM = 4;
    /** How high above a swim node (the water's surface cell + 0.5) a bank may be to climb out onto it. */
    static final double SWIM_EXIT_UP = 2.0D;

    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    private static final double SQRT2 = Math.sqrt(2.0D);
    private static final double EPS = 1.0E-3D;

    /** Planning options for one search. */
    public static final class Options {
        /** May break through plants (mobGriefing on, the config allows it, the animal is a crasher). */
        public boolean crash;
        /** Moving with a purpose (chasing, fleeing, charging): plants are cheap, not a last resort. */
        public boolean purposeful;
        public int maxNodes = 1500;
        /** Max horizontal distance from the start (cells). */
        public int range = 72;
        /** Reach: how close (cells) the node must get to the target. */
        public double reach = 1.0D;
        /** A* heuristic weight (> 1: faster, slightly less optimal). */
        public double greed = 1.2D;
        /** Small animals avoid sweet berry bushes. */
        public boolean avoidBerries;
    }

    /** One step of a path. */
    public static final class Step {
        /** The cell under the animal (its feet cell). */
        public final int x, y, z;
        /** Min corner of the body's footprint (window) at this step. */
        public final int ox, oz;
        /** The floor height it stands on. */
        public final double floor;
        /** How this step is reached ({@link #WALK}, {@link #LEAP}...). */
        public final byte how;
        /** Plants its body pushes through here. */
        public final int plants;

        Step(N n) {
            this.x = n.x;
            this.y = n.y;
            this.z = n.z;
            this.ox = n.ox;
            this.oz = n.oz;
            this.floor = n.floor;
            this.how = n.how;
            this.plants = n.plants;
        }

        /** Where the body's centre goes. */
        public double cx(int window) {
            return this.ox + window * 0.5D;
        }

        public double cz(int window) {
            return this.oz + window * 0.5D;
        }

        @Override
        public String toString() {
            String[] h = {"walk", "stride", "leap", "drop", "swim"};
            return "(" + this.x + "," + this.y + "," + this.z + " " + h[this.how] + (this.plants > 0 ? " plants=" + this.plants : "") + ")";
        }
    }

    public static final class Result {
        public final List<Step> steps;
        /** Reached the target (else: the closest it could get). */
        public final boolean reached;
        public final int expanded;

        Result(List<Step> steps, boolean reached, int expanded) {
            this.steps = steps;
            this.reached = reached;
            this.expanded = expanded;
        }
    }

    // ================================================================================================= search

    static final class N {
        final int x, y, z;
        int ox, oz;
        /** Feet height of the body (the highest ground under its footprint); the node column's own floor. */
        double floor, standFloor;
        byte how;
        boolean swim;
        /** Wading on the bottom: the water's top (NaN: not in water). */
        double waterTop = Double.NaN;
        int plants;
        /** Cost of standing here (squeeze, clearance, plants, water, danger). */
        double cost;
        double g = Double.MAX_VALUE, f;
        N parent;
        boolean closed;
        /** Its place in the open heap (-1: not in it). */
        int heap = -1;

        N(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    /** State for one search. */
    private static final class Ctx {
        final Terrain t;
        final Gait g;
        final Options o;
        final NodeMap nodes = new NodeMap();
        final Edges edges = new Edges();
        final Stand stand = new Stand(), stand2 = new Stand();
        final boolean[] level = new boolean[4];
        final int w, h;
        /** Plants counted by the last columnCost / windowCost calls. */
        int plants;
        Ctx(Terrain t, Gait g, Options o) {
            this.t = t;
            this.g = g;
            this.o = o;
            this.w = g.window;
            this.h = g.cellsHigh();
        }
    }

    /**
     * The search's nodes by cell key: open addressing on a mixed hash. (A HashMap&lt;Long, N&gt; boxed every key, and the
     * packed keys hash so badly as Longs - x and y share bits - that its buckets turned into trees: a third of the
     * planner's time went into that map.)
     */
    static final class NodeMap {
        private long[] keys = new long[512];
        private N[] vals = new N[512];
        private int size;

        N get(long k) {
            int m = this.keys.length - 1;
            for (int i = mix(k) & m; this.vals[i] != null; i = (i + 1) & m) {
                if (this.keys[i] == k) return this.vals[i];
            }
            return null;
        }

        void put(long k, N v) {
            if ((this.size + 1) * 2 > this.keys.length) this.grow();
            int m = this.keys.length - 1;
            int i = mix(k) & m;
            for (; this.vals[i] != null; i = (i + 1) & m) {
                if (this.keys[i] == k) {
                    this.vals[i] = v;
                    return;
                }
            }
            this.keys[i] = k;
            this.vals[i] = v;
            this.size++;
        }

        private void grow() {
            long[] ok = this.keys;
            N[] ov = this.vals;
            this.keys = new long[ok.length * 2];
            this.vals = new N[ok.length * 2];
            this.size = 0;
            for (int i = 0; i < ok.length; i++) if (ov[i] != null) this.put(ok[i], ov[i]);
        }

        private static int mix(long k) {
            // (BlockPos-style keys keep x in the top bits: fold them down, or cells along x all land in a few slots)
            long h = k * 0x9E3779B97F4A7C15L;
            h ^= h >>> 32;
            return (int) (h ^ (h >>> 16));
        }
    }

    private static long key(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }

    /**
     * Plans a path for a body standing at ({@code sx, sy, sz}) (its feet) to the cell ({@code tx, ty, tz}).
     * Returns null if it can't even stand where it is.
     */
    public static Result plan(Terrain t, Gait g, Options o, double sx, double sy, double sz, int tx, int ty, int tz) {
        Ctx c = new Ctx(t, g, o);
        N start = startNode(c, sx, sy, sz);
        if (start == null) return null;
        start.g = 0.0D;
        start.f = heuristic(start, tx, ty, tz) * o.greed;
        OpenHeap open = new OpenHeap();
        open.push(start);
        N best = start;
        double bestH = heuristic(start, tx, ty, tz);
        int expanded = 0;
        Edges out = c.edges;
        while (!open.isEmpty()) {
            N n = open.poll();
            n.closed = true;
            double hh = heuristic(n, tx, ty, tz);
            if (hh < bestH) {
                bestH = hh;
                best = n;
            }
            if (atGoal(c, n, tx, ty, tz)) return new Result(trace(n), true, expanded);
            if (++expanded >= o.maxNodes) break;
            out.size = 0;
            neighbours(c, n, out);
            for (int i = 0; i < out.size; i++) {
                N m = out.to[i];
                if (m.closed) continue;
                if (Math.abs(m.x - start.x) > o.range || Math.abs(m.z - start.z) > o.range) continue;
                double ng = n.g + out.cost[i];
                if (ng < m.g) {
                    m.g = ng;
                    m.parent = n;
                    m.how = out.how[i];
                    m.f = ng + heuristic(m, tx, ty, tz) * o.greed;
                    if (m.heap >= 0) open.decreased(m);              // already queued: moved up in place (no copy)
                    else open.push(m);
                }
            }
        }
        return new Result(trace(best), false, expanded);
    }

    private static boolean atGoal(Ctx c, N n, int tx, int ty, int tz) {
        double slack = c.o.reach + (c.w - 1) * 0.5D;
        return Math.abs(n.x - tx) <= slack + EPS && Math.abs(n.z - tz) <= slack + EPS && Math.abs(n.y - ty) <= Math.max(1.5D, c.o.reach);
    }

    private static double heuristic(N n, int tx, int ty, int tz) {
        int dx = Math.abs(n.x - tx), dz = Math.abs(n.z - tz);
        int lo = Math.min(dx, dz), hi = Math.max(dx, dz);
        return hi + (SQRT2 - 1.0D) * lo + Math.abs(n.y - ty) * 0.25D;
    }

    private static List<Step> trace(N n) {
        List<Step> steps = new ArrayList<>();
        for (N p = n; p != null; p = p.parent) steps.add(new Step(p));
        Collections.reverse(steps);
        return steps;
    }

    /** The node it stands on now (its feet may be a little off the cell grid; look one cell around). */
    private static N startNode(Ctx c, double sx, double sy, double sz) {
        int x = floor(sx), z = floor(sz);
        double ref = sy;
        Stand s = findStand(c, x, z, ref, Math.max(1.0D, c.g.stepUp), 2.0D);
        N n = s == null ? null : node(c, x, z, s);
        if (n != null) return n;
        // a body standing across a gap (bridging) / half over an edge: any cell under its footprint will do
        int hw = (int) Math.ceil(c.g.width * 0.5D);
        for (int r = 1; r <= Math.max(1, hw); r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    s = findStand(c, x + dx, z + dz, ref, Math.max(1.0D, c.g.stepUp), 2.0D);
                    if (s != null) {
                        n = node(c, x + dx, z + dz, s);
                        if (n != null) return n;
                    }
                }
            }
        }
        // in deep water / somewhere odd: start where it is, as a swim node, so it can still find a way out
        N any = new N(x, floor(sy), z);
        any.floor = sy;
        any.swim = true;
        any.ox = x - (c.w - 1) / 2;
        any.oz = z - (c.w - 1) / 2;
        c.nodes.put(key(any.x, any.y, any.z), any);
        return any;
    }

    // ================================================================================================= standing

    /**
     * Where a body can stand in a column. findStand fills one of its search's two (Ctx#stand / Ctx#stand2) instead of
     * making a new one for every column looked at - most of the planner's garbage - so a Stand is only good until the
     * next findStand into the same one (node() copies what it needs).
     */
    static final class Stand {
        int y;
        double floor;
        boolean swim, wade;
        /** Wading: the top of the water column it stands in (NaN otherwise). */
        double waterTop = Double.NaN;

        Stand() {
        }

        Stand(int y, double floor, boolean swim, boolean wade) {
            this.set(y, floor, swim, wade);
        }

        Stand set(int y, double floor, boolean swim, boolean wade) {
            this.y = y;
            this.floor = floor;
            this.swim = swim;
            this.wade = wade;
            this.waterTop = Double.NaN;
            return this;
        }
    }

    static int floor(double v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    /**
     * The floor height if the feet can be in cell (x, y, z): on a slab / carpet / snow layer inside it, or on the full
     * block below. NaN if not (solid, a fence top, a trap, nothing under it).
     */
    static double floorAt(Terrain t, int x, int y, int z) {
        int k = t.kind(x, y, z);
        if (Terrain.has(k, Terrain.TRAP | Terrain.UNKNOWN | Terrain.LAVA)) return Double.NaN;
        // (a plant or a closed door in the feet cell: the body may push through it - columnCost decides)
        if (Terrain.has(k, Terrain.COLLIDE) && !Terrain.has(k, Terrain.PLANT | Terrain.DOOR)) {
            float top = Terrain.top(k);
            if (top <= 0.5F + EPS && !Terrain.has(k, Terrain.FENCE | Terrain.LOCKED | Terrain.AVOID)) return y + top;
            return Double.NaN;
        }
        int b = t.kind(x, y - 1, z);
        if (Terrain.has(b, Terrain.COLLIDE) && !Terrain.has(b, Terrain.FENCE | Terrain.UNKNOWN | Terrain.PLANT | Terrain.DOOR)) {
            float top = Terrain.top(b);
            if (top > 0.5F + EPS && top <= 1.0F + EPS) return y - 1 + top;
        }
        return Double.NaN;
    }

    /**
     * The highest place to stand in column (x, z) between {@code ref - down} and {@code ref + up} (water: wading on the
     * bottom if shallow enough for the animal, else swimming at the surface).
     */
    static Stand findStand(Ctx c, int x, int z, double ref, double up, double down) {
        return findStand(c, c.stand, x, z, ref, up, down);
    }

    /** findStand into a given Stand (two are needed at once: a leap's take-off and its landing). */
    static Stand findStand(Ctx c, Stand into, int x, int z, double ref, double up, double down) {
        Terrain t = c.t;
        int top = floor(ref + up + EPS);
        int bottom = floor(ref - down - EPS);
        for (int y = top; y >= bottom; y--) {
            int k = t.kind(x, y, z);
            if (Terrain.has(k, Terrain.WATER) && !Terrain.has(t.kind(x, y + 1, z), Terrain.WATER)) {
                // the water's surface: how deep is it?
                int d = 1;
                while (d < 16 && Terrain.has(t.kind(x, y - d, z), Terrain.WATER)) d++;
                int bed = y - d + 1;
                double f = floorAt(t, x, bed, z);
                if (!Double.isNaN(f) && (y + 1 - f) <= c.g.wadeDepth + EPS && f >= ref - down - EPS) {
                    Stand w = into.set(bed, f, false, true);
                    w.waterTop = y + 1.0D;
                    return w;
                }
                if (c.g.swimCost < 0.0D) return null;
                return into.set(y, y + 0.5D, true, false);
            }
            double f = floorAt(t, x, y, z);
            if (!Double.isNaN(f)) {
                if (f <= ref + up + EPS && f >= ref - down - EPS) {
                    if (!Terrain.has(k, Terrain.WATER)) return into.set(y, f, false, false);
                    // the bottom of water whose surface is above the cells looked at (a tall animal wading in deep water):
                    // still wading - or, too deep for it, swimming at the surface. (Taken for dry ground, the bottom of a
                    // pond gave a big wading animal no way up the bank: it only had its step height.)
                    int s = y;
                    while (s - y < 16 && Terrain.has(t.kind(x, s + 1, z), Terrain.WATER)) s++;
                    if (s + 1 - f <= c.g.wadeDepth + EPS) {
                        Stand w = into.set(y, f, false, true);
                        w.waterTop = s + 1.0D;
                        return w;
                    }
                    if (c.g.swimCost < 0.0D) return null;
                    return into.set(s, s + 0.5D, true, false);
                }
            }
            if (Terrain.has(k, Terrain.COLLIDE) && !Terrain.has(k, Terrain.PLANT) && y < top) {
                // a solid block: nothing below it is reachable from here (unless it was the slab we stand in: handled)
                return null;
            }
        }
        return null;
    }

    /**
     * Cost of the body occupying column (x, z) from {@code floor} up {@code cells} high (plants counted in c.plants);
     * -1 if it can't.
     */
    private static double columnCost(Ctx c, int x, int z, double floor, int cells) {
        Terrain t = c.t;
        int y0 = floor(floor + EPS);
        double cost = 0.0D;
        for (int i = 0; i < cells; i++) {
            int y = y0 + i;
            int k = t.kind(x, y, z);
            if (k == 0) continue;
            if (Terrain.has(k, Terrain.UNKNOWN | Terrain.LAVA | Terrain.AVOID | Terrain.TRAP | Terrain.HURT_TOUCH | Terrain.LOCKED)) return -1.0D;
            if (Terrain.has(k, Terrain.FIRE)) {
                if (c.g.fireCost < 0.0D) return -1.0D;
                cost += c.g.fireCost;
            }
            if (Terrain.has(k, Terrain.BERRY) && c.o.avoidBerries) cost += 6.0D;
            if (Terrain.has(k, Terrain.COLLIDE)) {
                if (i == 0 && Terrain.top(k) <= floor - y + EPS) continue;      // the slab / carpet it stands on
                if (Terrain.has(k, Terrain.PLANT)) {
                    if (!c.o.crash) return -1.0D;
                    c.plants++;
                    continue;
                }
                if (Terrain.has(k, Terrain.DOOR)) {
                    if (!c.g.opensDoors) return -1.0D;
                    cost += 2.0D;
                    continue;
                }
                return -1.0D;
            }
            if (Terrain.has(k, Terrain.OPEN_DOOR)) {
                if (!c.g.passesDoors || c.w > 1) return -1.0D;
                cost += 0.5D;
            }
        }
        return cost;
    }

    /** The footprint at min corner (ox, oz): its cost, or -1 if the body doesn't fit. Plants in plantsOut. */
    private static double windowCost(Ctx c, int ox, int oz, double floor, int cells) {
        double cost = 0.0D;
        for (int i = 0; i < c.w; i++) {
            for (int j = 0; j < c.w; j++) {
                double col = columnCost(c, ox + i, oz + j, floor, cells);
                if (col < 0.0D) return -1.0D;
                cost += col;
            }
        }
        return cost;
    }

    /** Window min-corner offsets to try for a node, most centred first. */
    private static int[] offsets(int w) {
        // centre offset: for odd w, (w-1)/2; for even w, w/2 - 1 and w/2 both equally central
        int[] o = new int[w];
        int centre = (w - 1) / 2;
        int k = 0;
        o[k++] = centre;
        for (int d = 1; k < w; d++) {
            if (centre + d < w) o[k++] = centre + d;
            if (k < w && centre - d >= 0) o[k++] = centre - d;
        }
        return o;
    }

    /** The node for standing in column (x, z) at stand s, with its body placed - or null if the body doesn't fit. */
    private static N node(Ctx c, int x, int z, Stand s) {
        long key = key(x, s.y, z);
        N n = c.nodes.get(key);
        if (n != null) return n.cost < 0.0D ? null : n;
        n = new N(x, s.y, z);
        n.floor = s.floor;
        n.standFloor = s.floor;
        n.swim = s.swim;
        n.waterTop = s.waterTop;
        c.nodes.put(key, n);
        if (!place(c, n, s.wade)) {
            n.cost = -1.0D;
            return null;
        }
        return n;
    }

    /** Places the body's window round the node (most central fit) and works out the cost of standing there. */
    private static boolean place(Ctx c, N n, boolean wade) {
        int[] off = offsets(c.w);
        int cells = c.h;
        for (int a = 0; a < off.length; a++) {
            for (int b = 0; b < off.length; b++) {
                int ox = n.x - off[a], oz = n.z - off[b];
                // the body rests on the highest ground under it (a big animal on a hillside)
                double body = n.standFloor;
                for (int i = 0; i < c.w && !Double.isNaN(body); i++) {
                    for (int j = 0; j < c.w; j++) {
                        double top = groundTop(c, ox + i, oz + j, n.standFloor);
                        if (top > body) body = top;
                    }
                }
                if (Double.isNaN(body) || body - n.standFloor > c.g.stepUp + EPS) continue;
                c.plants = 0;
                double wc = windowCost(c, ox, oz, body, cells);
                if (wc < 0.0D) continue;
                n.ox = ox;
                n.oz = oz;
                n.floor = body;
                n.plants = c.plants;
                double cost = wc;
                if (a > 0 || b > 0) cost += 0.6D * c.w;                  // a squeeze, off its line
                cost += clearance(c, ox, oz, n.floor);
                if (n.plants > 0) cost += Math.min(12.0D, n.plants * (c.o.purposeful ? 0.12D : 1.5D));
                // what it stands on
                int below = c.t.kind(n.x, n.y - 1, n.z);
                if (Terrain.has(below, Terrain.HURT_FLOOR)) {
                    if (c.g.fireCost < 0.0D) return false;
                    cost += c.g.fireCost;
                }
                if (n.swim) cost += c.g.swimCost;
                else if (wade) cost += c.g.wadeCost;
                n.cost = cost;
                return true;
            }
        }
        return false;
    }

    /** The highest ground in a column of the footprint within a step above {@code floor} (-inf if none). */
    private static double groundTop(Ctx c, int x, int z, double floor) {
        if (c.w == 1) return floor;
        int y0 = floor(floor + EPS);
        for (int y = y0 + (int) Math.ceil(c.g.stepUp); y >= y0; y--) {
            double f = floorAt(c.t, x, y, z);
            if (!Double.isNaN(f)) return f > floor + EPS ? f : Double.NEGATIVE_INFINITY;
        }
        return Double.NEGATIVE_INFINITY;
    }

    /** Trunks and walls hard against the body (a big animal prefers room around it), lava next to it. */
    private static double clearance(Ctx c, int ox, int oz, double floor) {
        int y = floor(floor + EPS) + 1;
        int yl = floor(floor + EPS) - 1;
        int blocked = 0;
        double danger = 0.0D;
        for (int i = -1; i <= c.w; i++) {
            for (int j = -1; j <= c.w; j++) {
                if (i >= 0 && i < c.w && j >= 0 && j < c.w) continue;
                int k = c.t.kind(ox + i, y, oz + j);
                if (Terrain.has(k, Terrain.COLLIDE) && !Terrain.has(k, Terrain.PLANT)) blocked++;
                if (Terrain.has(c.t.kind(ox + i, yl, oz + j) | c.t.kind(ox + i, yl + 1, oz + j), Terrain.LAVA | Terrain.FIRE)) danger += 1.5D;
            }
        }
        double per = c.w >= 3 ? 0.18D : c.w == 2 ? 0.1D : 0.04D;
        return blocked * per + danger;
    }

    // ================================================================================================= moves

    /** The moves out of one node, in parallel arrays reused by the whole search (no object per move). */
    static final class Edges {
        N[] to = new N[32];
        double[] cost = new double[32];
        byte[] how = new byte[32];
        int size;

        void add(N m, double c, byte h) {
            if (this.size == this.to.length) {
                this.to = java.util.Arrays.copyOf(this.to, this.size * 2);
                this.cost = java.util.Arrays.copyOf(this.cost, this.size * 2);
                this.how = java.util.Arrays.copyOf(this.how, this.size * 2);
            }
            this.to[this.size] = m;
            this.cost[this.size] = c;
            this.how[this.size] = h;
            this.size++;
        }
    }

    /**
     * The open set: a binary min-heap on f that knows each node's place, so a node reached more cheaply is moved up
     * where it is (decrease-key). (A PriorityQueue took a second copy of the node instead - and changing f of the copy
     * still in the queue left its heap out of order.)
     */
    static final class OpenHeap {
        private N[] a = new N[256];
        private int size;

        boolean isEmpty() {
            return this.size == 0;
        }

        void push(N n) {
            if (this.size == this.a.length) this.a = java.util.Arrays.copyOf(this.a, this.size * 2);
            this.a[this.size] = n;
            n.heap = this.size++;
            this.up(n.heap);
        }

        /** n's f went down. */
        void decreased(N n) {
            this.up(n.heap);
        }

        N poll() {
            N top = this.a[0];
            N last = this.a[--this.size];
            this.a[this.size] = null;
            if (this.size > 0) {
                this.a[0] = last;
                last.heap = 0;
                this.down(0);
            }
            top.heap = -1;
            return top;
        }

        private void up(int i) {
            N n = this.a[i];
            while (i > 0) {
                int p = (i - 1) >>> 1;
                N q = this.a[p];
                if (q.f <= n.f) break;
                this.a[i] = q;
                q.heap = i;
                i = p;
            }
            this.a[i] = n;
            n.heap = i;
        }

        private void down(int i) {
            N n = this.a[i];
            int half = this.size >>> 1;
            while (i < half) {
                int l = 2 * i + 1, r = l + 1;
                int m = r < this.size && this.a[r].f < this.a[l].f ? r : l;
                N q = this.a[m];
                if (n.f <= q.f) break;
                this.a[i] = q;
                q.heap = i;
                i = m;
            }
            this.a[i] = n;
            n.heap = i;
        }
    }

    private static void link(N m, double cost, byte how, Edges out) {
        out.add(m, cost + m.cost, how);
    }

    private static void neighbours(Ctx c, N n, Edges out) {
        Gait g = c.g;
        boolean[] level = c.level;                              // a plain step that way (for corner cutting)
        java.util.Arrays.fill(level, false);
        for (int d = 0; d < 8; d++) {
            int dx = DIRS[d][0], dz = DIRS[d][1];
            boolean diag = d >= 4;
            if (diag && (!level[dx > 0 ? 0 : 1] || !level[dz > 0 ? 2 : 3])) {
                // no cutting a corner past a trunk / a wall / a hole; a diagonal leap may still clear it
                if (!n.swim && Double.isNaN(n.waterTop)) tryJumps(c, n, dx, dz, true, out);
                continue;
            }
            int nx = n.x + dx, nz = n.z + dz;
            double base = diag ? SQRT2 : 1.0D;
            // from the water: out onto a bank up to SWIM_EXIT_UP above the swimming line (SwimController hauls a swimmer up a
            // ledge ~1.6 blocks above the water, vanilla's swim-jump a 1-block lip) - with only its step height, most animals
            // had no way out of a river whose banks stand a block above the water and swam about in it after their prey
            // wading on the bottom of shallow water, the same: a bank up to SWIM_EXIT_UP - 0.5 above the water's top (a river's
            // shallows against a bank a block above the water: two above its feet - it was stuck there, standing in the water)
            double up = n.swim ? SWIM_EXIT_UP : Double.isNaN(n.waterTop) ? g.stepUp : Math.max(g.stepUp, n.waterTop + SWIM_EXIT_UP - 0.5D - n.floor);
            Stand s = n.swim ? findStand(c, nx, nz, n.floor, SWIM_EXIT_UP, 1.2D) : findStand(c, nx, nz, n.floor, up, g.safeDrop);
            N m = null;
            byte how = WALK;
            if (s != null) {
                double dy = s.floor - n.floor;
                boolean drop = dy < -g.stepUp - EPS;
                // stepping up: room over the old footprint at the new height; dropping: the body falls down the new one
                boolean ok = !(dy > EPS && !n.swim && windowCost(c, n.ox, n.oz, s.floor, c.h) < 0.0D)
                        && !(drop && !s.swim && windowCost(c, n.ox + dx, n.oz + dz, s.floor, c.h + (int) Math.ceil(-dy)) < 0.0D);
                // (sliding off a bank into deep water: the body settles where node() places it, not straight under the old
                // footprint - checked there; a wide animal's old footprint still overlaps the bank it slides off)
                m = ok ? node(c, nx, nz, s) : null;
                if (m != null) {
                    dy = m.floor - n.floor;
                    double cost = base;
                    if (dy > EPS) cost += dy * 0.5D;
                    if (drop) {
                        cost += 0.5D - dy * 0.35D;
                        how = DROP;
                    }
                    if (m.swim) how = SWIM;
                    if (!m.closed) link(m, cost, how, out);
                }
            }
            if ((m == null || how == DROP) && g.window >= 3 && !n.swim) {
                // a body three cells wide steps right over a 1-block trench / hole: carried by the ground either side
                N b = bridge(c, nx, nz, n.floor, dx, dz);
                if (b != null) {
                    m = b;
                    how = WALK;
                    if (!b.closed) link(b, base + 0.2D, WALK, out);
                }
            }
            boolean plain = m != null && how == WALK;
            if (!diag) level[dx > 0 ? 0 : dx < 0 ? 1 : dz > 0 ? 2 : 3] = plain;
            // no plain step that way (a hole, a ravine, a drop, water, a ledge too high): a stride or a leap?
            // (not from the water: wading, it can't spring - an animal in the shallows tried the same leap over and over)
            if (!plain && !n.swim && Double.isNaN(n.waterTop)) tryJumps(c, n, dx, dz, diag, out);
        }
    }

    private static N bridge(Ctx c, int x, int z, double floor, int dx, int dz) {
        // the cells either side across the direction of travel, or ahead and behind, carry it
        int px = dz != 0 ? 1 : 0, pz = dx != 0 ? 1 : 0;
        double a = floorAt(c.t, x + px, floor(floor + EPS), z + pz), b = floorAt(c.t, x - px, floor(floor + EPS), z - pz);
        double e = floorAt(c.t, x + dx, floor(floor + EPS), z + dz), f = floorAt(c.t, x - dx, floor(floor + EPS), z - dz);
        boolean side = near(a, floor) && near(b, floor);
        boolean along = near(e, floor) && near(f, floor);
        if (!side && !along) return null;
        return node(c, x, z, new Stand(floor(floor + EPS), floor, false, false));
    }

    private static boolean near(double f, double floor) {
        return !Double.isNaN(f) && Math.abs(f - floor) < 0.3D;
    }

    /** Strides over a 1-block gap; leaps gaps and hops onto ledges. */
    private static void tryJumps(Ctx c, N n, int dx, int dz, boolean diag, Edges out) {
        Gait g = c.g;
        if (g.strideGap <= 0 && !g.leaps()) return;
        double unit = diag ? SQRT2 : 1.0D;
        int maxD = g.leaps() ? (int) Math.floor((g.leapGap + 1) / unit + 0.3D) : 0;
        int strideD = g.strideGap > 0 ? g.strideGap + 1 : 0;
        int dMax = Math.max(Math.max(maxD, strideD), g.leaps() ? 1 : 0);
        for (int d = 1; d <= dMax; d++) {
            int lx = n.x + dx * d, lz = n.z + dz * d;
            if (d == 1) {
                if (!g.leaps()) {
                    if (isGap(c, lx, lz, n.floor)) continue;
                    return;
                }
                // a hop up onto a ledge too high to step onto
                Stand s = findStand(c, lx, lz, n.floor, g.leapUp, 0.0D);
                if (s == null || s.swim || s.floor - n.floor <= g.stepUp + EPS) {
                    // not a ledge: is it a gap? (no ground near this level)
                    if (isGap(c, lx, lz, n.floor)) continue;
                    return;                                          // a wall or a plain step: nothing to leap
                }
                // (a hop straight at the face would hit it on the way up: land a cell or two further in if need be)
                for (int e = 1; e <= Math.max(1, maxD); e++) {
                    int ex = n.x + dx * e, ez = n.z + dz * e;
                    Stand top = e == 1 ? s : findStand(c, c.stand2, ex, ez, s.floor, 0.3D, 0.3D);
                    if (top == null || top.swim) return;
                    N m = node(c, ex, ez, top);
                    if (m == null || m.closed) return;
                    if (arcOk(c, n, m)) {
                        link(m, unit * e + 1.6D + (top.floor - n.floor) * 0.6D, LEAP, out);
                        return;
                    }
                }
                return;
            }
            // d >= 2: the cells between must all be a gap
            Stand s = findStand(c, lx, lz, n.floor, g.leaps() ? g.leapUp : g.stepUp, Math.max(g.stepUp, g.safeDrop * 0.5D));
            if (s != null && !s.swim) {
                double dy = s.floor - n.floor;
                boolean stride = d <= strideD && Math.abs(dy) <= g.stepUp + EPS;
                boolean leap = d <= maxD;
                if (!stride && !leap) return;
                N m = node(c, lx, lz, s);
                if (m == null) {
                    if (isGap(c, lx, lz, n.floor)) continue;
                    return;
                }
                if (m.closed) return;
                double dist = d * unit;
                if (stride && (!leap || d <= strideD) && arcOk(c, n, m)) {
                    link(m, dist + 0.8D, g.leaps() ? LEAP : STRIDE, out);
                } else if (leap && arcOk(c, n, m)) {
                    link(m, dist + 2.0D + Math.max(0.0D, dy) * 0.6D, LEAP, out);
                }
                return;
            }
            if (!isGap(c, lx, lz, n.floor)) return;                 // blocked: no leaping through walls
        }
    }

    /** No ground near this level in the column (a hole, a ravine, water, lava) and room for the body over it. */
    private static boolean isGap(Ctx c, int x, int z, double floor) {
        int y0 = floor(floor + EPS);
        for (int y = y0 + 1; y >= y0 - 1; y--) {
            double f = floorAt(c.t, x, y, z);
            if (!Double.isNaN(f) && Math.abs(f - floor) <= c.g.stepUp + EPS) return false;
        }
        for (int i = 0; i < c.h + 1; i++) {
            int k = c.t.kind(x, y0 + i, z);
            if (Terrain.has(k, Terrain.COLLIDE | Terrain.UNKNOWN) && !Terrain.has(k, Terrain.PLANT)) return false;
        }
        return true;
    }

    /** The leap from n to m clears everything along its arc (the real ballistics, the whole body). */
    private static boolean arcOk(Ctx c, N n, N m) {
        return leapArc(c.t, c.g, c.o.crash, n.ox + c.w * 0.5D, n.floor, n.oz + c.w * 0.5D, m.ox + c.w * 0.5D, m.floor, m.oz + c.w * 0.5D) != null;
    }

    /**
     * The launch for a leap between two body centres (feet heights), clear of blocks all along its arc - trying a
     * flatter arc first, then higher ones; null if there is none.
     */
    public static LeapMath.Launch leapArc(Terrain t, Gait g, boolean crash, double ax, double ay, double az, double bx, double by, double bz) {
        double dx = bx - ax, dz = bz - az;
        double dist = Math.sqrt(dx * dx + dz * dz);
        double dy = by - ay;
        Ctx c = new Ctx(t, g, new Options());
        c.o.crash = crash;
        double[] extra = {0.45D, 0.9D, 1.5D};
        for (int climb = 0; climb < (dy > 0.6D ? 2 : 1); climb++) {
            for (double e : extra) {
                LeapMath.Launch l = LeapMath.solve(Math.max(0.05D, dist), dy, Math.max(0.0D, dy) + e, g.maxVh, g.maxVy, climb == 1);
                if (l == null) break;
                if (dist < 1.0E-3D || arcClear(c, l, ax, ay, az, dx / dist, dz / dist)) return l;
            }
        }
        return null;
    }

    private static boolean arcClear(Ctx c, LeapMath.Launch l, double ax, double ay, double az, double ux, double uz) {
        double hw = c.g.width * 0.5D - 0.05D;
        int cells = c.h;
        for (double t = 0.5D; t <= l.ticks(); t += 0.5D) {
            double[] p = LeapMath.at(l, t);
            double px = ax + ux * p[0], pz = az + uz * p[0], py = ay + p[1];
            int x0 = floor(px - hw), x1 = floor(px + hw), z0 = floor(pz - hw), z1 = floor(pz + hw);
            int y0 = floor(py + 0.05D), y1 = floor(py + cells - 0.05D);
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    for (int y = y0; y <= y1; y++) {
                        int k = c.t.kind(x, y, z);
                        if (k == 0) continue;
                        if (Terrain.has(k, Terrain.UNKNOWN | Terrain.LAVA | Terrain.FIRE | Terrain.HURT_TOUCH | Terrain.AVOID)) return false;
                        if (!Terrain.has(k, Terrain.COLLIDE)) continue;
                        if (Terrain.has(k, Terrain.PLANT) && c.o.crash) continue;
                        // the edge of a block whose top is under the feet: fine (it lands on / skims over it)
                        if (y + Terrain.top(k) <= py + 0.05D) continue;
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // ================================================================================================= straight lines

    /**
     * Can the body walk straight from (ax, az) to (bx, bz) - centres - on the ground, starting at floor height
     * {@code floor}, without a gap, a wall, a step it can't take or a hazard (string-pulling: running in a straight
     * line instead of following the cells' zig-zag)? Leaves are only passable when {@code crash}.
     */
    public static boolean lineClear(Terrain t, Gait g, boolean crash, double ax, double az, double bx, double bz, double floor) {
        Options o = new Options();
        o.crash = crash;
        Ctx c = new Ctx(t, g, o);
        double dx = bx - ax, dz = bz - az;
        double dist = Math.sqrt(dx * dx + dz * dz);
        int n = Math.max(1, (int) Math.ceil(dist / 0.45D));
        double hw = g.width * 0.5D - 0.08D;
        double f = floor;
        for (int i = 1; i <= n; i++) {
            double px = ax + dx * i / n, pz = az + dz * i / n;
            int cx = floor(px), cz = floor(pz);
            Stand s = findStand(c, cx, cz, f, g.stepUp, Math.min(g.stepUp, 1.0D));
            if (s == null || s.swim) {
                // a wide body may be carried over a narrow hole by the ground either side
                if (g.window < 3 || !bridged(t, cx, cz, f)) return false;
            } else {
                f = s.floor;
                if (Terrain.has(t.kind(cx, s.y - 1, cz), Terrain.HURT_FLOOR)) return false;
            }
            int x0 = floor(px - hw), x1 = floor(px + hw), z0 = floor(pz - hw), z1 = floor(pz + hw);
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    if (columnCost(c, x, z, f, c.h) < 0.0D) return false;
                }
            }
        }
        return true;
    }

    private static boolean bridged(Terrain t, int x, int z, double floor) {
        int y = floor(floor + EPS);
        return near(floorAt(t, x + 1, y, z), floor) && near(floorAt(t, x - 1, y, z), floor)
                || near(floorAt(t, x, y, z + 1), floor) && near(floorAt(t, x, y, z - 1), floor);
    }

    // ================================================================================================= probes

    /** The floor a body can stand on in column (x, z) within [ref - down, ref + up] (NaN: none, or only deep water). */
    public static double standFloor(Terrain t, Gait g, int x, int z, double ref, double up, double down) {
        Ctx c = new Ctx(t, g, new Options());
        Stand s = findStand(c, x, z, ref, up, down);
        return s == null || s.swim ? Double.NaN : s.floor;
    }

    /** Does the body (its real width) fit with its centre at (cx, cz) and its feet at {@code floor}? */
    public static boolean bodyFits(Terrain t, Gait g, boolean crash, double cx, double cz, double floor) {
        Options o = new Options();
        o.crash = crash;
        Ctx c = new Ctx(t, g, o);
        double hw = g.width * 0.5D - 0.05D;
        for (int x = floor(cx - hw); x <= floor(cx + hw); x++) {
            for (int z = floor(cz - hw); z <= floor(cz + hw); z++) {
                if (columnCost(c, x, z, floor, c.h) < 0.0D) return false;
            }
        }
        return true;
    }
}
