package harness;

import com.prehistoricreborn.entity.ai.BarrierPlanner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Pachycephalosaurus getting into a house (BarrierPlanner, the geometry of PachycephalosaurusBarrierGoal) on
 * hand-built worlds: which barrier it picks, from which side, how much lane it has to stand and back off in - for a
 * plain plank house, one on a raised floor with a step, carpets, double doors, a fence gate, a cobblestone house,
 * a door on a cliff edge - and then a small physics run of it barging through the gap (its 0.6 x 1.95 box against the
 * blocks' collision boxes, stepping up as the game does) from where the last ram left it: through a smashed door, past
 * the panel of a door it pushed open, up a step and through.
 */
public class BarrierTest {
    // ------------------------------------------------------------------ a little voxel world

    static final double[] FULL = {0, 0, 0, 1, 1, 1};
    static final double[] SLAB = {0, 0, 0, 1, 0.5, 1};
    static final double[] CARPET = {0, 0, 0, 1, 0.0625, 1};

    static class World implements BarrierPlanner.Cells {
        final Map<Long, double[]> boxes = new HashMap<>();
        final Map<Long, Integer> kinds = new HashMap<>();
        final Map<Long, Integer> axes = new HashMap<>();
        int groundY = 0;   // y <= groundY - 1 is solid ground

        static long k(int x, int y, int z) {
            return ((long) (x + 5000) << 40) | ((long) (y + 500) << 20) | (z + 5000);
        }

        void set(int x, int y, int z, double[] box, int kind) {
            if (box == null) boxes.put(k(x, y, z), null); else boxes.put(k(x, y, z), box);
            kinds.put(k(x, y, z), kind);
        }

        void air(int x, int y, int z) {
            set(x, y, z, null, BarrierPlanner.NONE);
            axes.remove(k(x, y, z));
        }

        public double[] box(int x, int y, int z) {
            long key = k(x, y, z);
            if (boxes.containsKey(key)) return boxes.get(key);
            return y < groundY ? FULL : null;
        }

        public boolean fluid(int x, int y, int z) {
            return false;
        }

        public int kind(int x, int y, int z) {
            return kinds.getOrDefault(k(x, y, z), BarrierPlanner.NONE);
        }

        public int axis(int x, int y, int z) {
            return axes.getOrDefault(k(x, y, z), -1);
        }

        /** A door (both halves), walked through along {@code axis}; closed: the panel on the {@code panelSide} (+1/-1). */
        void door(int x, int y, int z, int axis, int panelSide, boolean open) {
            double t = 3.0 / 16.0;
            double[] b;
            if (!open) {
                b = axis == 0 ? (panelSide > 0 ? new double[]{1 - t, 0, 0, 1, 1, 1} : new double[]{0, 0, 0, t, 1, 1})
                              : (panelSide > 0 ? new double[]{0, 0, 1 - t, 1, 1, 1} : new double[]{0, 0, 0, 1, 1, t});
            } else {   // swung against the side of the doorway
                b = axis == 0 ? new double[]{0, 0, 0, 1, 1, t} : new double[]{0, 0, 0, t, 1, 1};
            }
            for (int k = 0; k < 2; k++) {
                set(x, y + k, z, b, open ? BarrierPlanner.NONE : BarrierPlanner.DOOR);
                axes.put(k(x, y + k, z), axis);
            }
        }

        void gate(int x, int y, int z, int axis, boolean open) {
            double[] b = axis == 0 ? new double[]{0.375, 0, 0, 0.625, 1.5, 1} : new double[]{0, 0, 0.375, 1, 1.5, 0.625};
            set(x, y, z, open ? null : b, open ? BarrierPlanner.NONE : BarrierPlanner.GATE);
            axes.put(k(x, y, z), axis);
        }

        void fence(int x, int y, int z) {
            set(x, y, z, new double[]{0, 0, 0, 1, 1.5, 1}, BarrierPlanner.BARRIER);
        }
    }

    /**
     * A box house x0..x1, z0..z1 (walls of planks - weak, rammable - or cobblestone), floor at y = fl (the walls stand
     * on it), 3 high, roofed; the door in the south wall (z = z0) at x = dx.
     */
    static void house(World w, int x0, int z0, int x1, int z1, int fl, boolean planks) {
        int kind = planks ? BarrierPlanner.WEAK_WALL : BarrierPlanner.NONE;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = w.groundY; y < fl; y++) w.set(x, y, z, FULL, BarrierPlanner.NONE);   // a raised floor
                w.set(x, fl + 3, z, FULL, kind);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int y = fl; y < fl + 3; y++) w.set(x, y, z, FULL, kind);
            }
        }
    }

    static int fails;

    static void check(String name, boolean ok, String detail) {
        if (!ok) fails++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + (detail.isEmpty() ? "" : ": " + detail));
    }

    /** The planner's pick for a Pachycephalosaurus at (mx, my, mz) after a player at (gx, gy, gz). */
    static BarrierPlanner.Option pick(World w, double mx, double my, double mz, double gx, double gy, double gz, double need) {
        List<BarrierPlanner.Option> os = BarrierPlanner.options(w, mx, my, mz, gx, gy, gz, null, 8, true);
        for (BarrierPlanner.Option o : os) if (o.maxStand >= need) return o;
        return null;
    }

    /** The lane the first version of the goal measured: cells at exactly the door's level, a full block clear above the floor. */
    static int oldLane(World w, BarrierPlanner.Option o) {
        int n = 0;
        while (n < 5) {
            int x = o.x + o.dx * (n + 1), z = o.z + o.dz * (n + 1);
            boolean standable = w.box(x, o.y, z) == null && w.box(x, o.y + 1, z) == null && w.box(x, o.y - 1, z) != null;
            if (!standable) break;
            n++;
        }
        return n;
    }

    static final double REACH = 1.75, NEED_RAM = REACH + 0.05;

    public static void main(String[] a) {
        // ---------------------------------------------------------------- the old head box against a doorway
        double s = 0.5 / 1.2;                                   // sizeScale / MODEL_SCALE for the adult Pachycephalosaurus
        double headLo = 3.5 * s, headHi = headLo + 1.8 * s, headFwd = 3.8 * s;
        check("head box vs. a 2-high doorway (why it stopped short of open doors outdoors)", headHi > 2.0,
                String.format("head box %.2f..%.2f blocks up, %.2f ahead: higher than the doorway's 2.0 -> with head collision on it stops ~%.1f blocks out",
                        headLo, headHi, headFwd, headFwd + s));

        // ---------------------------------------------------------------- 1. a plank house, the door at ground level
        {
            World w = new World();
            house(w, 0, 0, 6, 5, 0, true);
            w.door(3, 0, 0, 2, -1, false);
            BarrierPlanner.Option o = pick(w, 3.5, 0, -6.5, 3.5, 0, 3.5, NEED_RAM);
            check("plank house: the door", o != null && o.x == 3 && o.y == 0 && o.z == 0 && o.dz == -1, String.valueOf(o));
            check("plank house: room to back off (>= reach + run-up)", o != null && o.maxStand >= REACH + 2.0, String.valueOf(o));
            // from the side: the line to the player crosses the plank wall, not the door - it still picks the door
            BarrierPlanner.Option o2 = pick(w, -4.5, 0, 2.5, 4.5, 0, 2.5, NEED_RAM);
            check("plank house, seen through the side wall: still the door (not the wall)", o2 != null && o2.x == 3 && o2.z == 0, String.valueOf(o2));
            // player hugging the wall right behind the door
            BarrierPlanner.Option o3 = pick(w, 3.5, 0, -4.5, 3.5, 0, 1.5, NEED_RAM);
            check("plank house, player right behind the door", o3 != null && o3.x == 3 && o3.z == 0, String.valueOf(o3));
        }
        // ---------------------------------------------------------------- 2. a raised floor: a step up to the door
        {
            World w = new World();
            house(w, 0, 0, 6, 5, 1, true);                       // the floor one block up, the door on it
            w.set(3, 0, 0, FULL, BarrierPlanner.NONE);           // (the foundation under the door)
            w.door(3, 1, 0, 2, -1, false);
            w.set(3, 0, -1, FULL, BarrierPlanner.NONE);          // the step outside (a stair: a full block's top)
            BarrierPlanner.Option o = pick(w, 3.5, 0, -7.5, 3.5, 1, 3.5, NEED_RAM);
            check("raised house with a step: the door", o != null && o.x == 3 && o.y == 1 && o.z == 0, String.valueOf(o));
            check("raised house: the lane follows the step down", o != null && o.lane.length >= 4 && o.lane[0] == 1.0 && o.lane[1] == 0.0,
                    o == null ? "" : java.util.Arrays.toString(o.lane));
            check("raised house: the old goal saw no room in front (the root cause: no barrier, it just roared outside)",
                    o != null && oldLane(w, o) + 0.1 - o.faceOffset < REACH + 0.05, o == null ? "" : "old lane " + oldLane(w, o));
            if (o != null) {
                double stand = REACH + 0.55;
                check("raised house: it stands on the ground in front", o.floorAt(stand) == 0.0, "floor " + o.floorAt(stand));
            }
            // a slab step instead of a full one
            w.set(3, 0, -1, SLAB, BarrierPlanner.NONE);
            BarrierPlanner.Option o2 = pick(w, 3.5, 0, -7.5, 3.5, 1, 3.5, NEED_RAM);
            check("raised house, a slab step", o2 != null && o2.x == 3 && o2.z == 0 && o2.lane.length >= 3, String.valueOf(o2));
        }
        // ---------------------------------------------------------------- 3. carpets: a doormat outside, rugs inside
        {
            World w = new World();
            house(w, 0, 0, 6, 5, 0, true);
            w.door(3, 0, 0, 2, 1, false);
            for (int x = 1; x <= 5; x++) for (int z = 1; z <= 4; z++) w.set(x, 0, z, CARPET, BarrierPlanner.NONE);
            w.set(3, 0, -1, CARPET, BarrierPlanner.NONE);
            BarrierPlanner.Option o = pick(w, 3.5, 0, -6.5, 3.5, 0.0625, 3.5, NEED_RAM);
            check("carpets in and out: the door", o != null && o.x == 3 && o.z == 0 && o.maxStand >= REACH + 1.0, String.valueOf(o));
            check("carpets: the old goal refused it (a carpet in front / behind is 'solid')", o != null && oldLane(w, o) == 0, "");
        }
        // ---------------------------------------------------------------- 4. double doors
        {
            World w = new World();
            house(w, 0, 0, 6, 5, 0, true);
            w.door(3, 0, 0, 2, -1, false);
            w.door(4, 0, 0, 2, -1, false);
            BarrierPlanner.Option o = pick(w, 4.0, 0, -6.5, 4.0, 0, 3.5, NEED_RAM);
            check("double doors: one of the two", o != null && (o.x == 3 || o.x == 4) && o.z == 0 && o.dz == -1, String.valueOf(o));
        }
        // ---------------------------------------------------------------- 5. a fence gate into a paddock
        {
            World w = new World();
            for (int x = 0; x <= 8; x++) { w.fence(x, 0, 0); w.fence(x, 0, 8); }
            for (int z = 0; z <= 8; z++) { w.fence(0, 0, z); w.fence(8, 0, z); }
            w.gate(4, 0, 0, 2, false);
            BarrierPlanner.Option o = pick(w, 4.5, 0, -6.5, 4.5, 0, 4.5, REACH + 0.05);
            check("paddock: the gate (not the fence)", o != null && o.x == 4 && o.z == 0 && o.doorOrGate, String.valueOf(o));
        }
        // ---------------------------------------------------------------- 6. cobblestone house (walls it can't ram)
        {
            World w = new World();
            house(w, 0, 0, 6, 5, 0, false);
            w.door(3, 0, 0, 2, -1, false);
            BarrierPlanner.Option o = pick(w, -4.5, 0, 2.5, 4.5, 0, 2.5, NEED_RAM);
            check("cobblestone house: the door", o != null && o.x == 3 && o.z == 0, String.valueOf(o));
        }
        // ---------------------------------------------------------------- 7. a door straight onto a drop: no room
        {
            World w = new World();
            house(w, 0, 0, 6, 5, 0, true);
            w.door(3, 0, 0, 2, -1, false);
            for (int x = -2; x <= 8; x++) for (int z = -6; z <= -1; z++) for (int y = -4; y < 0; y++) w.air(x, y, z);   // a ravine
            BarrierPlanner.Option o = pick(w, 3.5, -4, -6.5, 3.5, 0, 3.5, NEED_RAM);
            check("door over a drop: no way to ram it from there", o == null || !(o.x == 3 && o.z == 0), String.valueOf(o));
        }
        // ---------------------------------------------------------------- 8. an inner door (it is inside, they shut a door)
        {
            World w = new World();
            house(w, 0, 0, 10, 6, 0, true);
            w.door(3, 0, 0, 2, -1, false);
            for (int z = 1; z <= 5; z++) for (int y = 0; y < 3; y++) w.set(6, y, z, FULL, BarrierPlanner.WEAK_WALL);   // a partition
            w.door(6, 0, 3, 0, 1, false);
            BarrierPlanner.Option o = pick(w, 3.5, 0, 3.5, 8.5, 0, 3.5, NEED_RAM);
            check("inside: the inner door to the next room", o != null && o.x == 6 && o.z == 3 && o.dx == -1, String.valueOf(o));
        }

        // ---------------------------------------------------------------- barging through
        barge("smashed door, square on", false, 0.0, 0);
        barge("smashed door, 0.35 off the line", false, 0.35, 0);
        barge("smashed door, 0.45 off the other way", false, -0.45, 0);
        barge("door pushed open (mobGriefing off): past the panel", true, 0.0, 0);
        barge("door pushed open, 0.4 off the line toward the panel", true, -0.4, 0);
        barge("door pushed open, 0.4 off the line away from it", true, 0.4, 0);
        barge("raised house: up the step and in", false, 0.2, 1);
        barge("raised house, door pushed open", true, -0.3, 1);
        barge("control - the door left shut: the box physics stops it", false, 0.0, 0, true);

        System.out.println(fails == 0 ? "barrier planner: all passed" : "barrier planner: " + fails + " FAILED");
        if (fails > 0) System.exit(1);
    }

    /**
     * From where the last ram leaves it (the dome against the door: its centre ~1.75 blocks out from the face), the
     * barge drive (BarrierPlanner.bargeVelocity) in a box-vs-blocks physics like the game's: each axis moved and
     * clipped in turn, a step of up to 1.1 blocks climbed when it is on the ground and blocked.
     */
    static void barge(String name, boolean doorOpen, double lateral, int floorY) {
        barge(name, doorOpen, lateral, floorY, false);
    }

    static void barge(String name, boolean doorOpen, double lateral, int floorY, boolean leaveShut) {
        World w = new World();
        house(w, 0, 0, 6, 5, floorY, true);
        if (floorY > 0) {
            w.set(3, 0, 0, FULL, BarrierPlanner.NONE);
            w.set(3, 0, -1, FULL, BarrierPlanner.NONE);
        }
        w.door(3, floorY, 0, 2, -1, false);
        BarrierPlanner.Option o = BarrierPlanner.evaluate(w, 3, floorY, 0, 3.5, 0, -6.5, 3.5, floorY, 3.5, false, true);
        if (o == null) {
            check("barge: " + name, false, "no option");
            return;
        }
        // the door is broken (air) or pushed open (its panel against the side of the doorway)
        if (leaveShut) { /* control: the door still shut - the physics must stop it */ }
        else if (doorOpen) w.door(3, floorY, 0, 2, -1, true);
        else { w.air(3, floorY, 0); w.air(3, floorY + 1, 0); }
        double faceZ = o.faceZ();
        double x = 3.5 + lateral, z = faceZ + o.dz * REACH;          // its centre REACH out from the face
        double y = o.floorAt(REACH);
        boolean onGround = true;
        double best = -9;
        int t;
        for (t = 0; t < 70; t++) {
            double in = -((z - (o.z + 0.5)) * o.dz);
            if (in >= BarrierPlanner.bargeDepth(o)) break;
            double speed = t < 5 ? 0.11 + 0.02 * t : 0.19;
            double[] v = BarrierPlanner.bargeVelocity(o, x, z, speed);
            double[] r = move(w, x, y, z, v[0], v[1], onGround);
            x = r[0];
            y = r[1];
            z = r[2];
            // gravity: settle onto whatever is below
            double fall = floorBelow(w, x, y, z);
            onGround = Math.abs(fall - y) < 1e-6;
            if (!onGround) y = Math.max(fall, y - 0.4);
            onGround = Math.abs(floorBelow(w, x, y, z) - y) < 1e-6;
            best = Math.max(best, in);
        }
        double in = -((z - (o.z + 0.5)) * o.dz);
        boolean through = in >= BarrierPlanner.bargeDepth(o) && t < 40;
        check("barge: " + name, through != leaveShut,
                String.format("%d ticks, %.2f blocks in past the doorway's centre (needs %.2f), x off the line %.2f", t, in,
                        BarrierPlanner.bargeDepth(o), x - 3.5));
    }

    static final double HW = 0.3, H = 1.95;

    /** One tick of movement: x then z (the game's order for a larger z: either is fine here), with the step-up. */
    static double[] move(World w, double x, double y, double z, double vx, double vz, boolean onGround) {
        double nx = x + vx;
        if (!collides(w, nx, y, z)) x = nx;
        else if (onGround && !collides(w, nx, y + 1.0, z) && !collides(w, x, y + 1.0, z)) { y = floorBelow(w, x, y + 1.0, z); x = nx; y = floorBelow(w, x, y, z); }
        double nz = z + vz;
        if (!collides(w, x, y, nz)) z = nz;
        else if (onGround && !collides(w, x, y + 1.0, nz) && !collides(w, x, y + 1.0, z)) { y += 1.0; z = nz; y = floorBelow(w, x, y, z); }
        return new double[]{x, y, z};
    }

    static boolean collides(World w, double x, double y, double z) {
        double x0 = x - HW, x1 = x + HW, z0 = z - HW, z1 = z + HW, y0 = y + 1e-4, y1 = y + H;
        for (int bx = (int) Math.floor(x0); bx <= (int) Math.floor(x1); bx++)
            for (int by = (int) Math.floor(y0) - 1; by <= (int) Math.floor(y1); by++)
                for (int bz = (int) Math.floor(z0); bz <= (int) Math.floor(z1); bz++) {
                    double[] b = w.box(bx, by, bz);
                    if (b == null) continue;
                    if (bx + b[3] > x0 + 1e-7 && bx + b[0] < x1 - 1e-7 && by + b[4] > y0 && by + b[1] < y1
                            && bz + b[5] > z0 + 1e-7 && bz + b[2] < z1 - 1e-7) return true;
                }
        return false;
    }

    /** The highest collision top under the box at or below y + 0.01. */
    static double floorBelow(World w, double x, double y, double z) {
        double best = -100;
        for (int bx = (int) Math.floor(x - HW); bx <= (int) Math.floor(x + HW); bx++)
            for (int bz = (int) Math.floor(z - HW); bz <= (int) Math.floor(z + HW); bz++)
                for (int by = (int) Math.floor(y) - 2; by <= (int) Math.floor(y); by++) {
                    double[] b = w.box(bx, by, bz);
                    if (b == null) continue;
                    if (!(bx + b[3] > x - HW && bx + b[0] < x + HW && bz + b[5] > z - HW && bz + b[2] < z + HW)) continue;
                    double top = by + b[4];
                    if (top <= y + 0.01 && top > best) best = top;
                }
        return best;
    }
}
