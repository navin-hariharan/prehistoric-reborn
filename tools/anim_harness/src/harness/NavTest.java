package harness;

import com.prehistoricreborn.entity.locomotion.Gait;
import com.prehistoricreborn.entity.locomotion.GroundPlanner;
import com.prehistoricreborn.entity.locomotion.GroundPlanner.Step;
import com.prehistoricreborn.entity.locomotion.LeapMath;
import com.prehistoricreborn.entity.locomotion.Terrain;

import java.util.HashMap;
import java.util.List;

/**
 * The dinosaurs' movement planner (entity/locomotion/GroundPlanner) on hand-built voxel worlds: open ground, forests
 * (squeezing between trunks where the body fits, never where it doesn't), ravines and holes (agile animals leap them;
 * a wide body walks over a 1-block trench; mid-size theropods stride it; heavy animals walk round), ledges (a hop up
 * 2 blocks; big theropods step 1.5), drops, hedges (crashed through by big ones only when allowed), lava and fire
 * (never landed in), water channels (leapt by the agile, swum / waded by others), string-pulling lines, and every leap
 * re-flown tick by tick in Minecraft's own air physics to land on its cell. Exits non-zero on any failure.
 */
public final class NavTest {
    private static int failures;

    // ------------------------------------------------------------------------------------------- the voxel world
    public static final class World implements Terrain {
        final HashMap<Long, Integer> cells = new HashMap<>();
        final int ground;

        public World(int ground) {
            this.ground = ground;
        }

        static long key(int x, int y, int z) {
            return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
        }

        @Override
        public int kind(int x, int y, int z) {
            Integer k = this.cells.get(key(x, y, z));
            if (k != null) return k;
            return y < this.ground ? Terrain.pack(Terrain.COLLIDE, 1.0F) : 0;
        }

        void set(int x, int y, int z, int kind) {
            this.cells.put(key(x, y, z), kind);
        }

        void solid(int x, int y, int z) {
            this.set(x, y, z, Terrain.pack(Terrain.COLLIDE, 1.0F));
        }

        void air(int x, int y, int z) {
            this.set(x, y, z, 0);
        }

        /** A hole from the surface down {@code depth} blocks over x0..x1, z0..z1, its bottom filled with {@code fill}. */
        void dig(int x0, int x1, int z0, int z1, int depth, int fill) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    for (int d = 1; d <= depth; d++) this.air(x, this.ground - d, z);
                    if (fill != 0) {
                        for (int d = 1; d <= depth; d++) {
                            if (fill == Terrain.WATER && d <= 1) continue;          // water one below the rim
                            this.set(x, this.ground - d, z, fill);
                        }
                    }
                }
            }
        }

        void trunk(int x, int z, int h) {
            for (int y = 0; y < h; y++) this.solid(x, this.ground + y, z);
        }

        public void wall(int x0, int x1, int z0, int z1, int h) {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = 0; y < h; y++) this.solid(x, this.ground + y, z);
        }

        void hedge(int x0, int x1, int z0, int z1, int h) {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = 0; y < h; y++)
                this.set(x, this.ground + y, z, Terrain.pack(Terrain.COLLIDE | Terrain.PLANT, 1.0F));
        }

        public void raise(int x0, int x1, int z0, int z1, int h) {
            this.wall(x0, x1, z0, z1, h);
        }
    }

    // ------------------------------------------------------------------------------------------- the animals
    static Gait trex() {
        return Gait.builder(Gait.Build.STRIDER, 2.6D, 4.5D).stepUp(1.5D).safeDrop(4).build();
    }

    static Gait allo() {
        return Gait.builder(Gait.Build.STRIDER, 1.8D, 3.4D).stepUp(1.5D).safeDrop(4).build();
    }

    static Gait raptor() {
        return Gait.builder(Gait.Build.AGILE, 0.7D, 1.4D).stepUp(1.0D).safeDrop(6).leap(4, 2.0D).build();
    }

    static Gait trike() {
        return Gait.builder(Gait.Build.HEAVY, 2.6D, 3.4D).stepUp(1.25D).safeDrop(3).build();
    }

    static Gait smilodon() {
        return Gait.builder(Gait.Build.AGILE, 1.1D, 1.5D).stepUp(1.1D).safeDrop(6).leap(4, 2.0D).build();
    }

    static GroundPlanner.Options opts(boolean crash) {
        GroundPlanner.Options o = new GroundPlanner.Options();
        o.crash = crash;
        o.purposeful = true;
        o.maxNodes = 6000;
        return o;
    }

    static GroundPlanner.Result plan(World w, Gait g, boolean crash, double sx, double sz, int tx, int tz) {
        return GroundPlanner.plan(w, g, opts(crash), sx, w.ground, sz, tx, w.ground, tz);
    }

    static int count(List<Step> steps, byte how) {
        int n = 0;
        for (Step s : steps) if (s.how == how) n++;
        return n;
    }

    static int plants(List<Step> steps) {
        int n = 0;
        for (Step s : steps) n += s.plants;
        return n;
    }

    static void check(boolean ok, String what) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what);
        if (!ok) failures++;
    }

    static String describe(GroundPlanner.Result r) {
        if (r == null) return "no start";
        return (r.reached ? "reached" : "NOT reached") + " in " + r.steps.size() + " steps (" + r.expanded + " nodes) walk="
                + count(r.steps, GroundPlanner.WALK) + " leap=" + count(r.steps, GroundPlanner.LEAP) + " stride="
                + count(r.steps, GroundPlanner.STRIDE) + " drop=" + count(r.steps, GroundPlanner.DROP) + " swim="
                + count(r.steps, GroundPlanner.SWIM) + " plants=" + plants(r.steps);
    }

    /** Every leap of the path, flown in the game's physics, lands within 0.15 blocks of its cell. */
    static void flyLeaps(World w, Gait g, GroundPlanner.Result r, String who) {
        List<Step> s = r.steps;
        for (int i = 1; i < s.size(); i++) {
            Step a = s.get(i - 1), b = s.get(i);
            if (b.how != GroundPlanner.LEAP && b.how != GroundPlanner.STRIDE) continue;
            double ax = a.cx(g.window), az = a.cz(g.window), bx = b.cx(g.window), bz = b.cz(g.window);
            LeapMath.Launch l = GroundPlanner.leapArc(w, g, false, ax, a.floor, az, bx, b.floor, bz);
            if (l == null) {
                check(false, who + ": leap " + a + " -> " + b + " has no clear arc when re-checked");
                continue;
            }
            double dist = Math.hypot(bx - ax, bz - az);
            double ux = (bx - ax) / dist, uz = (bz - az) / dist;
            // integrate exactly as LivingEntity#travel does (move, then gravity and drag)
            double x = ax, y = a.floor, z = az, vx = 0.0D, vy = l.vy(), vz = 0.0D;
            int t = 0;
            for (; t < l.ticks(); t++) {
                if (t == l.delay()) {
                    vx = ux * l.vh();                        // (a climbing hop drives forward once it is up)
                    vz = uz * l.vh();
                }
                x += vx;
                y += vy;
                z += vz;
                vy = (vy - LeapMath.GRAVITY) * LeapMath.DRAG_Y;
                vx *= LeapMath.DRAG_H;
                vz *= LeapMath.DRAG_H;
            }
            double err = Math.hypot(x - bx, z - bz) + Math.abs(y - b.floor);
            check(err < 0.15D, who + ": leap " + a + " -> " + b + " lands " + String.format("%.3f", err) + " blocks off (vh "
                    + String.format("%.2f", l.vh()) + " vy " + String.format("%.2f", l.vy()) + " " + l.ticks() + " ticks, apex "
                    + String.format("%.2f", l.apex()) + (l.delay() > 0 ? ", forward drive after " + l.delay() + " ticks" : "") + ")");
        }
    }

    public static void main(String[] args) {
        System.out.println("--- open ground ---");
        {
            World w = new World(64);
            GroundPlanner.Result r = plan(w, trex(), false, 0.5D, 0.5D, 30, 0);
            check(r != null && r.reached && r.steps.size() <= 32, "T. rex across open ground: " + describe(r));
            check(GroundPlanner.lineClear(w, trex(), false, 0.5D, 0.5D, 30.5D, 0.5D, 64.0D), "the straight line across open ground is clear");
            w.trunk(15, 0, 6);
            check(!GroundPlanner.lineClear(w, trex(), false, 0.5D, 0.5D, 30.5D, 0.5D, 64.0D), "a trunk on the line blocks it");
            check(!GroundPlanner.lineClear(w, trex(), false, 0.5D, 2.0D, 30.5D, 2.0D, 64.0D), "a trunk 1.5 blocks off the line blocks a 2.6-wide body");
            check(GroundPlanner.lineClear(w, raptor(), false, 0.5D, 2.0D, 30.5D, 2.0D, 64.0D), "...but not a 0.7-wide raptor");
            r = plan(w, trex(), false, 0.5D, 0.5D, 30, 0);
            check(r != null && r.reached, "T. rex goes round the trunk: " + describe(r));
        }

        System.out.println("--- forest: squeezing between trunks where the body fits ---");
        {
            // a band of trunks across the way, x 10..30 every 4 blocks in x and z (3-block gaps)
            World w = new World(64);
            for (int x = 10; x <= 30; x += 4) for (int z = -40; z <= 40; z += 4) w.trunk(x, z, 7);
            GroundPlanner.Result r = plan(w, trex(), false, 0.5D, 2.5D, 40, 2);
            check(r != null && r.reached, "T. rex (2.6 wide) threads a forest with 3-block gaps: " + describe(r));
            int maxDev = 0;
            for (Step s : r.steps) maxDev = Math.max(maxDev, Math.abs(s.z - 2));
            check(maxDev <= 6, "...without a big detour (max " + maxDev + " off the line)");
            World dense = new World(64);
            for (int x = 10; x <= 30; x += 3) for (int z = -12; z <= 12; z += 3) dense.trunk(x, z, 7);
            // fence the dense grove's sides so there's no way round
            dense.wall(19, 20, -300, -13, 3);
            dense.wall(19, 20, 13, 300, 3);
            GroundPlanner.Result r2 = plan(dense, trex(), false, 0.5D, 0.5D, 40, 0);
            check(r2 != null && !r2.reached, "...but never through 2-block gaps it can't fit: " + describe(r2));
            GroundPlanner.Result r3 = plan(dense, raptor(), false, 0.5D, 0.5D, 40, 0);
            check(r3 != null && r3.reached, "a raptor slips through the same grove: " + describe(r3));
            GroundPlanner.Result r4 = plan(dense, allo(), false, 0.5D, 0.5D, 40, 0);
            check(r4 != null && r4.reached, "an Allosaurus (1.8 wide) squeezes through 2-block gaps: " + describe(r4));
        }

        System.out.println("--- a ravine: agile animals leap it ---");
        {
            World w = new World(64);
            w.dig(10, 12, -300, 300, 12, 0);                      // 3 wide, 12 deep, no way round
            GroundPlanner.Result r = plan(w, raptor(), false, 0.5D, 0.5D, 25, 0);
            check(r != null && r.reached && count(r.steps, GroundPlanner.LEAP) == 1, "Velociraptor leaps a 3-block ravine: " + describe(r));
            flyLeaps(w, raptor(), r, "Velociraptor");
            GroundPlanner.Result s = plan(w, smilodon(), false, 0.5D, 0.5D, 25, 0);
            check(s != null && s.reached && count(s.steps, GroundPlanner.LEAP) == 1, "Smilodon leaps it too: " + describe(s));
            flyLeaps(w, smilodon(), s, "Smilodon");
            GroundPlanner.Result t = plan(w, trex(), false, 0.5D, 0.5D, 25, 0);
            check(t != null && !t.reached && count(t.steps, GroundPlanner.LEAP) == 0, "the T. rex can't (no fox leaps): " + describe(t));
            World wide = new World(64);
            wide.dig(10, 15, -300, 300, 12, 0);                   // 6 wide: too far for anyone
            GroundPlanner.Result u = plan(wide, raptor(), false, 0.5D, 0.5D, 25, 0);
            check(u != null && !u.reached, "a 6-block ravine is too wide even for a raptor: " + describe(u));
        }

        System.out.println("--- a 1-block trench ---");
        {
            World w = new World(64);
            w.dig(10, 10, -300, 300, 3, 0);
            GroundPlanner.Result r = plan(w, trex(), false, 0.5D, 0.5D, 20, 0);
            check(r != null && r.reached && count(r.steps, GroundPlanner.LEAP) == 0 && count(r.steps, GroundPlanner.DROP) == 0,
                    "the T. rex simply walks over it (its body spans it): " + describe(r));
            GroundPlanner.Result a = plan(w, allo(), false, 0.5D, 0.5D, 20, 0);
            check(a != null && a.reached && count(a.steps, GroundPlanner.STRIDE) == 1, "the Allosaurus strides over it: " + describe(a));
            flyLeaps(w, allo(), a, "Allosaurus");
            GroundPlanner.Result v = plan(w, raptor(), false, 0.5D, 0.5D, 20, 0);
            check(v != null && v.reached && count(v.steps, GroundPlanner.DROP) == 0, "the raptor hops it rather than climbing down and up: " + describe(v));
        }

        System.out.println("--- ledges and drops ---");
        {
            World w = new World(64);
            w.raise(10, 40, -300, 300, 2);                        // a 2-block step up across the whole map
            GroundPlanner.Result r = GroundPlanner.plan(w, raptor(), opts(false), 0.5D, 64, 0.5D, 20, 66, 0);
            check(r != null && r.reached && count(r.steps, GroundPlanner.LEAP) == 1, "a raptor hops up a 2-block ledge: " + describe(r));
            flyLeaps(w, raptor(), r, "Velociraptor");
            GroundPlanner.Result t = GroundPlanner.plan(w, trex(), opts(false), 0.5D, 64, 0.5D, 20, 66, 0);
            check(t != null && !t.reached, "the T. rex can't climb 2 blocks: " + describe(t));
            World ramp = new World(64);
            ramp.raise(10, 40, -300, 300, 1);
            GroundPlanner.Result u = GroundPlanner.plan(ramp, trex(), opts(false), 0.5D, 64, 0.5D, 20, 65, 0);
            check(u != null && u.reached && count(u.steps, GroundPlanner.LEAP) == 0, "...but steps up 1 block at a walk: " + describe(u));
            // a hillside rising one block per cell: a big body climbs it at its stride
            World hill = new World(64);
            for (int i = 0; i < 6; i++) hill.raise(10 + i, 60, -300, 300, i + 1);
            GroundPlanner.Result h = GroundPlanner.plan(hill, trex(), opts(false), 0.5D, 64, 0.5D, 30, 70, 0);
            check(h != null && h.reached, "the T. rex climbs a 1:1 hillside: " + describe(h));
            // drops: down from a 5-block cliff
            World cliff = new World(70);
            cliff.dig(10, 60, -300, 300, 5, 0);
            GroundPlanner.Result d = GroundPlanner.plan(cliff, raptor(), opts(false), 0.5D, 70, 0.5D, 20, 65, 0);
            check(d != null && d.reached && count(d.steps, GroundPlanner.DROP) + count(d.steps, GroundPlanner.LEAP) >= 1,
                    "a raptor drops down a 5-block cliff: " + describe(d));
            GroundPlanner.Result e = GroundPlanner.plan(cliff, trex(), opts(false), 0.5D, 70, 0.5D, 20, 65, 0);
            check(e != null && !e.reached, "the T. rex won't jump off it (safe drop 4): " + describe(e));
        }

        System.out.println("--- hedges and plants ---");
        {
            World w = new World(64);
            w.hedge(10, 11, -12, 12, 3);
            w.wall(10, 11, -40, -13, 3);
            w.wall(10, 11, 13, 40, 3);
            w.wall(10, 11, 41, 60, 3);
            w.wall(10, 11, -60, -41, 3);
            GroundPlanner.Result r = plan(w, trex(), true, 0.5D, 0.5D, 20, 0);
            check(r != null && r.reached && plants(r.steps) > 0, "a hunting T. rex crashes through a hedge (mobGriefing on): " + describe(r));
            GroundPlanner.Result s = plan(w, trex(), false, 0.5D, 0.5D, 20, 0);
            check(s != null && !s.reached, "with mobGriefing off the hedge is solid: " + describe(s));
            World gap = new World(64);
            gap.hedge(10, 11, -6, 6, 3);
            GroundPlanner.Result t = plan(gap, trex(), true, 0.5D, 0.5D, 20, 0);
            check(t != null && t.reached, "a short hedge: " + describe(t));
            GroundPlanner.Options amble = opts(true);
            amble.purposeful = false;
            GroundPlanner.Result u = GroundPlanner.plan(gap, trex(), amble, 0.5D, 64, 0.5D, 20, 64, 0);
            check(u != null && u.reached && plants(u.steps) == 0, "...an ambling one walks round it instead: " + describe(u));
        }

        System.out.println("--- lava, fire and water ---");
        {
            World w = new World(64);
            w.dig(10, 11, -300, 300, 3, Terrain.pack(Terrain.LAVA, 0.0F));
            GroundPlanner.Result r = plan(w, raptor(), false, 0.5D, 0.5D, 20, 0);
            check(r != null && r.reached && count(r.steps, GroundPlanner.LEAP) == 1, "a raptor leaps a 2-block lava channel: " + describe(r));
            boolean inLava = false;
            for (Step s : r.steps) inLava |= Terrain.has(w.kind(s.x, s.y, s.z), Terrain.LAVA) || Terrain.has(w.kind(s.x, s.y - 1, s.z), Terrain.LAVA);
            check(!inLava, "...and never sets foot in it");
            GroundPlanner.Result t = plan(w, trex(), false, 0.5D, 0.5D, 20, 0);
            check(t != null && !t.reached, "the T. rex never walks into lava: " + describe(t));
            World m = new World(64);
            for (int x = 8; x <= 14; x++) for (int z = -3; z <= 3; z++) m.set(x, 63, z, Terrain.pack(Terrain.COLLIDE | Terrain.HURT_FLOOR, 1.0F));
            GroundPlanner.Result u = plan(m, raptor(), false, 0.5D, 0.5D, 20, 0);
            boolean onMagma = false;
            for (Step s : u.steps) onMagma |= Terrain.has(m.kind(s.x, s.y - 1, s.z), Terrain.HURT_FLOOR);
            check(u.reached && !onMagma, "a raptor goes round a patch of magma: " + describe(u));
            World water = new World(64);
            water.dig(10, 12, -300, 300, 4, Terrain.WATER);
            GroundPlanner.Result v = plan(water, raptor(), false, 0.5D, 0.5D, 20, 0);
            check(v != null && v.reached && count(v.steps, GroundPlanner.LEAP) == 1 && count(v.steps, GroundPlanner.SWIM) == 0,
                    "a raptor leaps a water channel rather than swim: " + describe(v));
            GroundPlanner.Result x = plan(water, trex(), false, 0.5D, 0.5D, 20, 0);
            check(x != null && x.reached, "the T. rex wades / swims across: " + describe(x));
        }

        System.out.println("--- modded fluids (oil, acid, molten metal...: never entered unless a tag says so) ---");
        {
            int unknown = Terrain.fluidFlags(false, false, false, false, false);
            check(unknown == Terrain.LAVA, "an untagged modded fluid is never entered (like lava)");
            check(Terrain.fluidFlags(true, false, false, false, false) == Terrain.WATER, "water is water");
            check(Terrain.fluidFlags(false, true, false, false, false) == Terrain.LAVA, "lava is lava");
            check(Terrain.fluidFlags(true, false, true, false, false) == Terrain.LAVA, "dinosaur_dangerous wins over the water tag");
            check(Terrain.fluidFlags(false, false, false, true, false) == Terrain.WATER, "dinosaur_swimmable: swum like water");
            check(Terrain.fluidFlags(false, false, false, false, true) == 0, "dinosaur_passable: walked through like air");
            World pool = new World(64);
            pool.dig(8, 14, -3, 3, 2, Terrain.pack(unknown, 0.0F));
            GroundPlanner.Result r = plan(pool, trex(), false, 0.5D, 0.5D, 22, 0);
            boolean inIt = false;
            if (r != null) for (Step st : r.steps) inIt |= Terrain.has(pool.kind(st.x, st.y, st.z) | pool.kind(st.x, st.y - 1, st.z), Terrain.LAVA);
            check(r != null && r.reached && !inIt, "the T. rex walks round a pool of an unknown modded fluid: " + describe(r));
            World channel = new World(64);
            channel.dig(10, 12, -300, 300, 4, Terrain.pack(unknown, 0.0F));
            GroundPlanner.Result t = plan(channel, trex(), false, 0.5D, 0.5D, 20, 0);
            check(t != null && !t.reached, "...and never crosses a channel of it: " + describe(t));
            World tagged = new World(64);
            tagged.dig(10, 12, -300, 300, 4, Terrain.fluidFlags(false, false, false, true, false));
            GroundPlanner.Result u = plan(tagged, trex(), false, 0.5D, 0.5D, 20, 0);
            check(u != null && u.reached, "the same channel tagged dinosaur_swimmable is waded / swum: " + describe(u));
        }

        System.out.println("--- out of deep water onto a bank above it (a chase across a river) ---");
        {
            // a deep river (10 wide, water 8 deep) whose banks stand a block above the water - the usual river in the game
            World w = new World(64);
            w.dig(10, 19, -300, 300, 9, Terrain.WATER);          // water from 62 down; the banks' top at 64
            for (Gait g : new Gait[] {trex(), allo(), trike(), raptor(), smilodon()}) {
                // from the middle of the river (swimming at the surface) to the far bank
                GroundPlanner.Result r = GroundPlanner.plan(w, g, opts(false), 15.5D, 62.9D, 0.5D, 26, w.ground, 0);
                check(r != null && r.reached, "a swimmer climbs out onto a bank a block above the water ("
                        + g.build + " " + g.width + "): " + describe(r));
                // and right across, bank to bank
                GroundPlanner.Result x = plan(w, g, false, 0.5D, 0.5D, 26, 0);
                check(x != null && x.reached, "...and crosses the river bank to bank: " + describe(x));
            }
        }

        System.out.println("--- out of the shallows onto a bank (wading: the bank two blocks above its feet) ---");
        {
            // a shallow river (water 1 deep) whose banks stand a block above the water: an animal standing in it has the bank
            // two blocks above its feet - more than its step; it stood in the water against the bank for good
            World w = new World(64);
            w.dig(10, 19, -300, 300, 2, Terrain.WATER);          // water at 62 only, its bottom at 62; the banks' top at 64
            for (Gait g : new Gait[] {trex(), allo(), trike(), raptor(), smilodon()}) {
                GroundPlanner.Result r = GroundPlanner.plan(w, g, opts(false), 15.5D, 62.0D, 0.5D, 26, w.ground, 0);
                check(r != null && r.reached && count(r.steps, GroundPlanner.LEAP) == 0, "a wading animal climbs out onto the bank, no leap from the water ("
                        + g.build + " " + g.width + "): " + describe(r));
            }
        }

        System.out.println("--- out of a pond, wading on the bottom (3 deep, the shallows along its banks, the banks a block above) ---");
        {
            World w = new World(64);
            w.dig(10, 21, -6, 5, 2, Terrain.WATER);              // the pond: 1 deep along the banks (bottom 62)...
            w.dig(12, 19, -4, 3, 4, Terrain.WATER);              // ...3 deep in the middle (bottom 60); the banks' top at 64
            Gait tall = Gait.builder(Gait.Build.STRIDER, 2.6D, 6.0D).stepUp(1.5D).safeDrop(4).build();   // wades in it
            for (Gait g : new Gait[] {tall, trex(), trike(), allo()}) {
                double y = g.wadeDepth >= 3.0D ? 60.0D : 62.9D;
                GroundPlanner.Result r = GroundPlanner.plan(w, g, opts(false), 16.0D, y, 0.0D, 27, w.ground, 0);
                check(r != null && r.reached, "out of the pond onto the bank (" + g.build + " " + g.width + ", wades "
                        + String.format("%.1f", g.wadeDepth) + "): " + describe(r));
            }
        }

        System.out.println("--- a doorway-wide gap in a wall ---");
        {
            World w = new World(64);
            w.wall(10, 10, -300, -2, 4);
            w.wall(10, 10, 2, 300, 4);                           // a 3-wide opening at z -1..1
            GroundPlanner.Result r = plan(w, trex(), false, 0.5D, 8.5D, 20, 8);
            check(r != null && r.reached, "the T. rex finds the 3-wide opening: " + describe(r));
            World n = new World(64);
            n.wall(10, 10, -300, -1, 4);
            n.wall(10, 10, 2, 300, 4);                           // only 2 wide: z 0..1
            GroundPlanner.Result s = plan(n, trex(), false, 0.5D, 8.5D, 20, 8);
            check(s != null && !s.reached, "...and doesn't try a 2-wide one: " + describe(s));
            GroundPlanner.Result t = plan(n, allo(), false, 0.5D, 8.5D, 20, 8);
            check(t != null && t.reached, "the Allosaurus (1.8) takes the 2-wide one: " + describe(t));
        }

        System.out.println("--- leap ballistics ---");
        {
            double[][] cases = {{3, 0}, {4, 0}, {5, 0}, {1.5, 2}, {2.5, 2}, {4, -3}, {5, 1}};
            for (double[] c : cases) {
                LeapMath.Launch l = LeapMath.solve(c[0], c[1], Math.max(0, c[1]) + 0.45D, 0.95D, 0.78D);
                if (l == null) {
                    check(false, "no launch for " + c[0] + " / " + c[1]);
                    continue;
                }
                double h = LeapMath.horizontal(l.vh(), l.ticks()), y = LeapMath.height(l.vy(), l.ticks());
                check(Math.abs(h - c[0]) < 1.0E-6D && Math.abs(y - c[1]) < 1.0E-6D && LeapMath.vyAfter(l.vy(), l.ticks() - 1) < 0,
                        "leap " + c[0] + " out, " + c[1] + " up: vh " + String.format("%.3f", l.vh()) + " vy " + String.format("%.3f", l.vy())
                                + " in " + l.ticks() + " ticks, apex " + String.format("%.2f", l.apex()));
            }
        }

        System.out.println(failures == 0 ? "NavTest: all passed" : "NavTest: " + failures + " FAILED");
        if (failures > 0) System.exit(1);
    }
}
