package harness;

import com.prehistoricreborn.entity.ai.EscapePlanner;
import com.prehistoricreborn.entity.ai.PackTactics;
import com.prehistoricreborn.entity.ai.PursuitPlanner;
import com.prehistoricreborn.entity.ai.SearchPlanner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * The tactical simulator: hunters and prey on a block grid (trees, rocks, walls, pens, ponds) with Minecraft-like
 * kinematics - a hunter turns at most 8.5 degrees a tick at a run (14 at a walk) and eases off its drive while turning
 * hard (IndominusMoveControl), momentum decays like vanilla's ground friction (x0.546 a tick), paths are A* on the
 * grid re-planned like the navigation; a player turns on the spot. It runs the mod's real planners (PursuitPlanner,
 * PackTactics, EscapePlanner, SearchPlanner) against the OLD hunt logic reproduced as it was (path to where the quarry
 * is now, every 4-6 ticks; the old raptor flank; the old search round the last known spot; the old random flight)
 * and prints time-to-catch and the other numbers, old vs new. Fixed seeds: the run is deterministic. Exits 1 if the
 * new tactics are not better where they must be.
 */
public class HuntSimTest {
    static int fails = 0;
    static final boolean DEBUG = Boolean.getBoolean("huntsim.debug");
    static boolean TRACE = false;
    static final boolean NO_CIRCLE = Boolean.getBoolean("no.circle"), NO_BRAKE = Boolean.getBoolean("no.brake"),
            NO_DIRECT = Boolean.getBoolean("no.direct"), NO_LEAD = Boolean.getBoolean("no.lead"), NO_LUNGE = Boolean.getBoolean("no.lunge"),
            NO_ORBIT = Boolean.getBoolean("no.orbit");

    static void expect(String what, boolean ok) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + what);
        if (!ok) fails++;
    }

    // ------------------------------------------------------------------ world

    static final class World implements EscapePlanner.Terrain {
        final int w;
        final int h;
        final byte[] c;

        World(int w, int h) {
            this.w = w;
            this.h = h;
            this.c = new byte[w * h];
            for (int x = 0; x < w; x++) {
                set(x, 0, 1);
                set(x, h - 1, 1);
            }
            for (int z = 0; z < h; z++) {
                set(0, z, 1);
                set(w - 1, z, 1);
            }
        }

        void set(int x, int z, int v) {
            if (x >= 0 && z >= 0 && x < w && z < h) c[z * w + x] = (byte) v;
        }

        @Override
        public int cell(int x, int z) {
            return x < 0 || z < 0 || x >= w || z >= h ? EscapePlanner.BLOCKED : c[z * w + x];
        }

        boolean blocked(double x, double z) {
            return cell((int) Math.floor(x), (int) Math.floor(z)) == EscapePlanner.BLOCKED;
        }

        boolean walk(int x, int z) {
            return cell(x, z) != EscapePlanner.BLOCKED;
        }

        /** Line of sight (blocks hide; water doesn't). */
        boolean los(double x0, double z0, double x1, double z1) {
            double d = Math.hypot(x1 - x0, z1 - z0);
            int n = (int) Math.ceil(d / 0.25D);
            for (int i = 1; i < n; i++) {
                double t = (double) i / n;
                if (blocked(x0 + (x1 - x0) * t, z0 + (z1 - z0) * t)) return false;
            }
            return true;
        }

        /** Can a body walk the straight line (no blocks and no water for a non-swimmer)? */
        boolean clearLine(double x0, double z0, double x1, double z1) {
            double d = Math.hypot(x1 - x0, z1 - z0);
            int n = (int) Math.ceil(d / 0.3D);
            for (int i = 1; i <= n; i++) {
                double t = (double) i / n;
                double x = x0 + (x1 - x0) * t;
                double z = z0 + (z1 - z0) * t;
                if (cell((int) Math.floor(x), (int) Math.floor(z)) != EscapePlanner.OPEN) return false;
                // the body is ~0.6 wide: a trunk brushed at the side stops it too
                if (blocked(x + 0.3D, z) || blocked(x - 0.3D, z) || blocked(x, z + 0.3D) || blocked(x, z - 0.3D)) return false;
            }
            return true;
        }

        double cover(int x, int z) {
            if (cell(x, z) != EscapePlanner.OPEN) return Double.NaN;
            int n = 0;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if ((dx != 0 || dz != 0) && cell(x + dx, z + dz) == 1) n++;
            return Math.min(1.5D, n / 3.0D);
        }

        // ---- A* (8-connected, no squeezing diagonally between two blocks), capped like the game's path range
        int[] path(int sx, int sz, int tx, int tz) {
            if (!walk(tx, tz) || !walk(sx, sz)) return null;
            int n = w * h;
            double[] g = new double[n];
            Arrays.fill(g, Double.MAX_VALUE);
            int[] from = new int[n];
            boolean[] closed = new boolean[n];
            PriorityQueue<double[]> open = new PriorityQueue<>((a, b) -> Double.compare(a[0], b[0]));
            int s = sz * w + sx;
            int t = tz * w + tx;
            g[s] = 0;
            from[s] = -1;
            open.add(new double[] {h(sx, sz, tx, tz), s});
            int expanded = 0;
            while (!open.isEmpty() && expanded < 6000) {
                int cur = (int) open.poll()[1];
                if (closed[cur]) continue;
                closed[cur] = true;
                expanded++;
                if (cur == t) break;
                int cx = cur % w;
                int cz = cur / w;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dz == 0) continue;
                        int nx = cx + dx;
                        int nz = cz + dz;
                        if (!walk(nx, nz)) continue;
                        if (dx != 0 && dz != 0 && (!walk(cx + dx, cz) || !walk(cx, cz + dz))) continue;
                        int ni = nz * w + nx;
                        double cost = (dx != 0 && dz != 0 ? 1.414D : 1.0D) * (cell(nx, nz) == EscapePlanner.WATER ? 4.0D : 1.0D);
                        double ng = g[cur] + cost;
                        if (ng < g[ni]) {
                            g[ni] = ng;
                            from[ni] = cur;
                            open.add(new double[] {ng + h(nx, nz, tx, tz), ni});
                        }
                    }
                }
            }
            if (g[t] == Double.MAX_VALUE) return null;
            List<Integer> rev = new ArrayList<>();
            for (int cur = t; cur != -1; cur = from[cur]) rev.add(cur);
            int[] out = new int[rev.size()];
            for (int i = 0; i < out.length; i++) out[i] = rev.get(out.length - 1 - i);
            return out;
        }

        static double h(int x, int z, int tx, int tz) {
            int dx = Math.abs(x - tx);
            int dz = Math.abs(z - tz);
            return Math.max(dx, dz) + 0.414D * Math.min(dx, dz);
        }
    }

    static World open(int size) {
        return new World(size, size);
    }

    static World forest(long seed, int size, double density) {
        World w = new World(size, size);
        Random r = new Random(seed);
        for (int x = 2; x < size - 2; x++) for (int z = 2; z < size - 2; z++) if (r.nextDouble() < density) w.set(x, z, 1);
        return w;
    }

    static World rocks(long seed, int size) {
        World w = new World(size, size);
        Random r = new Random(seed);
        for (int i = 0; i < size * size / 90; i++) {
            int x = 3 + r.nextInt(size - 6);
            int z = 3 + r.nextInt(size - 6);
            int s = 1 + r.nextInt(3);
            for (int dx = 0; dx < s; dx++) for (int dz = 0; dz < s; dz++) w.set(x + dx, z + dz, 1);
        }
        for (int i = 0; i < size * size / 60; i++) w.set(2 + r.nextInt(size - 4), 2 + r.nextInt(size - 4), 1);
        return w;
    }

    /** Open country with pens (U-shaped walls open on one side), long walls and a pond: dead ends to run into. */
    static World deadEnds(long seed, int size) {
        World w = new World(size, size);
        Random r = new Random(seed);
        for (int i = 0; i < 7; i++) {
            int x = 6 + r.nextInt(size - 20);
            int z = 6 + r.nextInt(size - 20);
            int s = 6 + r.nextInt(5);
            int open = r.nextInt(4);
            for (int k = 0; k < s; k++) {
                if (open != 0) w.set(x + k, z, 1);
                if (open != 1) w.set(x + k, z + s - 1, 1);
                if (open != 2) w.set(x, z + k, 1);
                if (open != 3) w.set(x + s - 1, z + k, 1);
            }
        }
        int px = size / 2 + 8;
        int pz = size / 2 - 12;
        for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) if (dx * dx / 25.0 + dz * dz / 16.0 <= 1.0) w.set(px + dx, pz + dz, 2);
        return w;
    }

    static void clearAround(World w, double x, double z, int r) {
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            int cx = (int) Math.floor(x) + dx;
            int cz = (int) Math.floor(z) + dz;
            if (cx > 0 && cz > 0 && cx < w.w - 1 && cz < w.h - 1) w.set(cx, cz, 0);
        }
    }

    // ------------------------------------------------------------------ bodies

    static class Body {
        double x, z, vx, vz, yaw;
        final double[] hx = new double[16];
        final double[] hz = new double[16];
        int hn;

        /** Remember where it is this tick (others react to where it was a moment ago). */
        void record() {
            hx[hn % 16] = x;
            hz[hn % 16] = z;
            hn++;
        }

        /** Where it was {@code ago} ticks ago (a player's reaction time). */
        double[] past(int ago) {
            if (hn == 0) return new double[] {x, z};
            int i = Math.max(0, hn - 1 - Math.min(ago, Math.min(15, hn - 1)));
            return new double[] {hx[i % 16], hz[i % 16]};
        }

        void moveBy(World w, double dx, double dz) {
            if (!w.blocked(x + dx, z + dz)) {
                x += dx;
                z += dz;
            } else if (!w.blocked(x + dx, z)) {
                x += dx;
                vz *= 0.3D;
            } else if (!w.blocked(x, z + dz)) {
                z += dz;
                vx *= 0.3D;
            } else {
                vx *= 0.2D;
                vz *= 0.2D;
            }
        }

        double dist(Body o) {
            return Math.hypot(o.x - x, o.z - z);
        }
    }

    static final double FRICTION = 0.546D;

    /** A dinosaur: run / trot / walk speeds (blocks / tick), turn rates as IndominusMoveControl, reach. */
    static final class Hunter extends Body {
        final int id;
        final double run;
        final double reach;
        final boolean agile;
        final double maxLead;
        // pursuit state (new)
        final PursuitPlanner.Track track = new PursuitPlanner.Track();
        final PursuitPlanner.OrbitWatch orbit = new PursuitPlanner.OrbitWatch();
        final PursuitPlanner.CircleWatch circle = new PursuitPlanner.CircleWatch();
        int pivot;
        int lungeCd;
        // path following
        int[] path;
        int pathIdx;
        int pathAge = 99;
        double pathAimX = Double.NaN;
        double pathAimZ;
        // old flank
        int flankTicks;
        int specialCd;
        // knowledge
        double lastX = Double.NaN;
        double lastZ;
        int unseen;

        Hunter(int id, double x, double z, double run, double reach, boolean agile, double maxLead) {
            this.id = id;
            this.x = x;
            this.z = z;
            this.run = run;
            this.reach = reach;
            this.agile = agile;
            this.maxLead = maxLead;
        }

        /** Mode 2 run, 1 trot, 0 walk; {@code brake}: extra drive factor 0..1. */
        void steer(World w, double tx, double tz, int mode, double brake) {
            double vmax = mode == 2 ? run : mode == 1 ? run * 0.67D : run * 0.4D;
            double turn = mode == 2 ? 8.5D : mode == 1 ? 11.0D : 14.0D;
            double want = Math.toDegrees(Math.atan2(tz - z, tx - x));
            double err = wrap(want - yaw);
            yaw += Math.max(-turn, Math.min(turn, err));
            double factor = Math.abs(err) > 35.0D ? Math.max(0.3D, Math.min(1.0D, 1.0D - (Math.abs(err) - 35.0D) / 80.0D)) : 1.0D;
            factor *= brake;
            double acc = vmax * (1.0D - FRICTION) * factor;
            double ry = Math.toRadians(yaw);
            vx = vx * FRICTION + Math.cos(ry) * acc;
            vz = vz * FRICTION + Math.sin(ry) * acc;
            moveBy(w, vx, vz);
        }

        /** Follow a path to (tx, tz), re-planning when told to; straight at it if there is no path. */
        void follow(World w, double tx, double tz, boolean replan, int mode, double brake) {
            if (replan || path == null) {
                path = w.path((int) Math.floor(x), (int) Math.floor(z), (int) Math.floor(tx), (int) Math.floor(tz));
                pathIdx = 1;
                pathAge = 0;
                pathAimX = tx;
                pathAimZ = tz;
            } else {
                pathAge++;
            }
            if (path == null || pathIdx >= path.length) {
                steer(w, tx, tz, mode, brake);
                return;
            }
            int node = path[pathIdx];
            double nx = node % w.w + 0.5D;
            double nz = node / w.w + 0.5D;
            // the navigation moves on to the next node once it is close (and skips nodes it can see past)
            while (pathIdx < path.length - 1 && Math.hypot(nx - x, nz - z) < 1.0D) {
                pathIdx++;
                node = path[pathIdx];
                nx = node % w.w + 0.5D;
                nz = node / w.w + 0.5D;
            }
            if (pathIdx == path.length - 1) {
                nx = tx;
                nz = tz;
            }
            steer(w, nx, nz, mode, brake);
        }

        boolean pathDone() {
            return path == null || pathIdx >= path.length - 1 && Math.hypot(pathAimX - x, pathAimZ - z) < 1.0D;
        }
    }

    static double wrap(double a) {
        while (a > 180.0D) a -= 360.0D;
        while (a < -180.0D) a += 360.0D;
        return a;
    }

    /** The prey: a player turns on the spot; an animal turns 30 degrees a tick. */
    static final class Prey extends Body {
        final double speed;
        final boolean player;
        double goalX = Double.NaN;
        double goalZ;
        int replan;
        int jinkCd;
        int jinkTicks;
        int jinkSide = 1;
        double dirX, dirZ;
        boolean hiding;
        int unseenBy;

        Prey(double x, double z, double speed, boolean player) {
            this.x = x;
            this.z = z;
            this.speed = speed;
            this.player = player;
        }

        void run(World w, double tx, double tz, double factor) {
            double dx = tx - x;
            double dz = tz - z;
            double l = Math.hypot(dx, dz);
            if (l < 0.2D) {
                vx *= FRICTION;
                vz *= FRICTION;
                moveBy(w, vx, vz);
                return;
            }
            double want = Math.toDegrees(Math.atan2(dz, dx));
            if (player) {
                yaw = want;
            } else {
                double err = wrap(want - yaw);
                yaw += Math.max(-30.0D, Math.min(30.0D, err));
            }
            double acc = speed * (1.0D - FRICTION) * factor;
            double ry = Math.toRadians(yaw);
            vx = vx * FRICTION + Math.cos(ry) * acc;
            vz = vz * FRICTION + Math.sin(ry) * acc;
            moveBy(w, vx, vz);
        }
    }

    // ------------------------------------------------------------------ hunter policies

    /** The old hunt goal: path to where the quarry IS (or was last seen), every 4 ticks close / 6 ticks otherwise. */
    static void oldChase(World w, Hunter h, Prey p, boolean sees) {
        if (sees) {
            h.lastX = p.x;
            h.lastZ = p.z;
        }
        double ax = sees ? p.x : h.lastX;
        double az = sees ? p.z : h.lastZ;
        double d = h.dist(p);
        int interval = d < 10.0D ? 4 : 6;
        boolean replan = h.pathAge >= interval - 1;
        h.follow(w, ax, az, replan, 2, 1.0D);
    }

    /** The obstacle (centre of the nearest blocked cell) within 2.5 blocks of (x, z), or null. */
    static double[] obstacleNear(World w, double x, double z) {
        double best = 2.5D;
        double[] out = null;
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            int cx = (int) Math.floor(x) + dx;
            int cz = (int) Math.floor(z) + dz;
            if (w.cell(cx, cz) != EscapePlanner.BLOCKED) continue;
            double d = Math.hypot(cx + 0.5D - x, cz + 0.5D - z);
            if (d < best) {
                best = d;
                out = new double[] {cx + 0.5D, cz + 0.5D};
            }
        }
        return out;
    }

    /**
     * The new pursuit (IndominusHuntGoal#pursue): intercept, dead reckoning, the counter-circle round a trunk, the pack
     * slot, spacing, direct steering close in, braking for turns, anti-orbit, the lunge.
     */
    static void newChase(World w, Hunter h, Prey p, boolean sees, PackTactics.Slot slot, List<PackTactics.Hunter> pack) {
        if (sees) {
            h.track.update(p.x, p.z, 0.3D);
            h.lastX = p.x;
            h.lastZ = p.z;
            h.unseen = 0;
        } else {
            h.track.coast();
            h.unseen++;
        }
        double ax;
        double az;
        double dPrey0 = h.dist(p);
        if (sees) {
            PursuitPlanner.Intercept ic = PursuitPlanner.intercept(h.x, h.z, h.run, h.track.x(), h.track.z(), h.track.vx(), h.track.vz(), NO_LEAD ? 0 : PursuitPlanner.leadFor(dPrey0, h.maxLead));
            ax = ic.x();
            az = ic.z();
            // clamp to reachable ground: pull the lead back until it is on open ground with a way there
            double t = ic.t();
            for (int i = 0; i < 4 && (w.cell((int) Math.floor(ax), (int) Math.floor(az)) != EscapePlanner.OPEN); i++) {
                t *= 0.5D;
                ax = h.track.x() + h.track.vx() * t;
                az = h.track.z() + h.track.vz() * t;
            }
        } else if (h.track.has() && h.unseen < 60) {
            double[] pr = h.track.predict(h.unseen, 40);
            ax = pr[0];
            az = pr[1];
            if (w.cell((int) Math.floor(ax), (int) Math.floor(az)) != EscapePlanner.OPEN) {
                ax = h.lastX;
                az = h.lastZ;
            }
        } else {
            ax = h.lastX;
            az = h.lastZ;
        }
        double dPrey = h.dist(p);
        // the dodge round a trunk: go round the other way and meet it head-on
        h.circle.tick();
        if (sees && dPrey < 9.0D) {
            double[] ob = obstacleNear(w, p.x, p.z);
            if (ob == null) h.circle.update(Double.NaN, Double.NaN, p.x, p.z);
            else h.circle.update(ob[0], ob[1], p.x, p.z);
        }
        if (!NO_CIRCLE && h.circle.circling() && dPrey > h.reach + 0.6D && dPrey < 10.0D) {
            double r = Math.max(1.6D, Math.min(3.0D, Math.hypot(h.x - h.circle.centreX(), h.z - h.circle.centreZ())));
            double[] ca = h.circle.counterAim(h.x, h.z, r);
            if (w.cell((int) Math.floor(ca[0]), (int) Math.floor(ca[1])) == EscapePlanner.OPEN) {
                ax = ca[0];
                az = ca[1];
            }
        }
        if (slot != null && slot.role() != PackTactics.Role.CHASER) {
            if (slot.role() == PackTactics.Role.STRIKE) {
                // closing in: its own intercept, pushed out to its own side of the quarry - each comes in along its
                // own spoke, and the spokes only meet at the quarry
                double off = PackTactics.strikeOffset(dPrey, h.reach);
                ax += slot.sideX() * off;
                az += slot.sideZ() * off;
            } else {
                ax = slot.x();
                az = slot.z();
            }
        }
        if (pack != null && dPrey < 12.0D) {
            double[] s = PackTactics.spaceOut(ax, az, h.x, h.z, h.id, pack, 2.5D);
            ax = s[0];
            az = s[1];
        }
        if (h.orbit.update(h.x, h.z, p.x, p.z, h.reach * 3.0D + 3.0D, 300.0D) && !NO_ORBIT) h.pivot = 15;
        double brake;
        if (h.pivot > 0 && sees) {
            h.pivot--;
            ax = p.x;
            az = p.z;
            brake = 0.45D;
        } else {
            double bearing = wrap(Math.toDegrees(Math.atan2(az - h.z, ax - h.x)) - h.yaw);
            double turnRadius = h.run / Math.toRadians(8.5D);
            brake = NO_BRAKE ? 1.0D : PursuitPlanner.brakeFactor(bearing, Math.hypot(ax - h.x, az - h.z), turnRadius);
        }
        double dAim = Math.hypot(ax - h.x, az - h.z);
        boolean direct = !NO_DIRECT && sees && dPrey < 12.0D && w.clearLine(h.x, h.z, ax, az);
        if (direct) {
            h.path = null;
            h.pathAge = 99;
            h.steer(w, ax, az, 2, brake);
        } else {
            double moved = Double.isNaN(h.pathAimX) ? 99.0D : Math.hypot(ax - h.pathAimX, az - h.pathAimZ);
            boolean replan = PursuitPlanner.shouldRepath(moved, dAim, h.pathAge, PursuitPlanner.repathInterval(dAim), h.pathDone());
            h.follow(w, ax, az, replan, 2, brake);
        }
        // the lunge: the last gap closed with a burst (the game: IndominusRex#tryPounce)
        if (h.lungeCd > 0) h.lungeCd--;
        if (!NO_LUNGE && h.agile && sees && h.lungeCd <= 0) {
            double rx = p.x - h.x;
            double rz = p.z - h.z;
            double rl = Math.max(1.0E-3D, Math.hypot(rx, rz));
            double receding = (p.vx * rx + p.vz * rz) / rl;
            if (PursuitPlanner.lungeWindow(dPrey, h.reach + 0.3D, h.reach + 2.5D, receding, w.clearLine(h.x, h.z, p.x, p.z))) {
                double lx = (p.x + p.vx * 6.0D) - h.x;
                double lz = (p.z + p.vz * 6.0D) - h.z;
                double ll = Math.max(1.0E-3D, Math.hypot(lx, lz));
                h.vx += lx / ll * 0.32D;
                h.vz += lz / ll * 0.32D;
                h.lungeCd = 50;
            }
        }
    }

    /** The old raptor flank (Velociraptor#flank): the first comes straight in, the others run wide, then close in. */
    static void oldPack(World w, List<Hunter> hs, Prey p, boolean[] sees) {
        List<Hunter> sorted = new ArrayList<>(hs);
        sorted.sort((a, b) -> Integer.compare(a.id, b.id));
        Hunter lead = sorted.get(0);
        for (int i = 0; i < hs.size(); i++) {
            Hunter h = hs.get(i);
            int index = sorted.indexOf(h);
            double dist = h.dist(p);
            if (h.specialCd > 0) {
                h.specialCd--;
                h.follow(w, h.pathAimX, h.pathAimZ, false, 2, 1.0D);
                continue;
            }
            if (index > 0 && sees[i] && h.flankTicks <= 100 && dist > 4.0D && dist < 18.0D) {
                double fx = lead.x - p.x;
                double fz = lead.z - p.z;
                double fl = Math.hypot(fx, fz);
                if (fl < 1.0E-4D) {
                    fx = 1.0D;
                    fz = 0.0D;
                } else {
                    fx /= fl;
                    fz /= fl;
                }
                int side = index % 2 == 1 ? 1 : -1;
                double ang = side * Math.toRadians(70.0D + 25.0D * ((index - 1) / 2));
                double dx = fx * Math.cos(ang) - fz * Math.sin(ang);
                double dz = fx * Math.sin(ang) + fz * Math.cos(ang);
                double sx = p.x + dx * 4.5D;
                double sz = p.z + dz * 4.5D;
                if (Math.hypot(h.x - sx, h.z - sz) < 2.0D) {
                    h.flankTicks = 999;
                } else {
                    h.flankTicks += 24;
                    h.specialCd = 23;
                    h.follow(w, sx, sz, true, 2, 1.0D);
                    continue;
                }
            }
            oldChase(w, h, p, sees[i]);
        }
    }

    // ------------------------------------------------------------------ prey policies

    enum PreyPolicy { STRAIGHT, FLEE, JINK, CIRCLE_TREES, HIDE, ESCAPE_NAIVE, ESCAPE_SMART }

    static void preyTick(World w, Prey p, List<Hunter> hs, PreyPolicy pol, Random rnd, long tick) {
        Hunter near = hs.get(0);
        for (Hunter h : hs) if (h.dist(p) < near.dist(p)) near = h;
        double dn = near.dist(p);
        // a player reacts to where the hunter was a moment ago (~0.3 s), not where it is this very tick
        double[] seenAt = p.player ? near.past(6) : new double[] {near.x, near.z};
        double nx = seenAt[0];
        double nz = seenAt[1];
        double dnp = Math.hypot(p.x - nx, p.z - nz);
        switch (pol) {
            case STRAIGHT -> p.run(w, p.x + p.dirX * 10.0D, p.z + p.dirZ * 10.0D, 1.0D);
            case FLEE -> {
                double ax = p.x - near.x;
                double az = p.z - near.z;
                double l = Math.max(1.0E-3D, Math.hypot(ax, az));
                p.run(w, p.x + ax / l * 10.0D, p.z + az / l * 10.0D, 1.0D);
            }
            case JINK -> {
                double ax = p.x - nx;
                double az = p.z - nz;
                double l = Math.max(1.0E-3D, Math.hypot(ax, az));
                ax /= l;
                az /= l;
                if (p.jinkCd > 0) p.jinkCd--;
                if (p.jinkTicks > 0) {
                    p.jinkTicks--;
                    p.run(w, p.x + p.dirX * 10.0D, p.z + p.dirZ * 10.0D, 1.0D);
                } else if (dnp < 4.5D && p.jinkCd <= 0) {
                    p.jinkSide = -p.jinkSide;
                    // a sharp sidestep, ~80 degrees off its line
                    double a = Math.toRadians(80.0D * p.jinkSide);
                    p.dirX = ax * Math.cos(a) - az * Math.sin(a);
                    p.dirZ = ax * Math.sin(a) + az * Math.cos(a);
                    p.jinkTicks = 10;
                    p.jinkCd = 24;
                    p.run(w, p.x + p.dirX * 10.0D, p.z + p.dirZ * 10.0D, 1.0D);
                } else {
                    p.run(w, p.x + ax * 10.0D, p.z + az * 10.0D, 1.0D);
                }
            }
            case CIRCLE_TREES -> {
                // the dodge round a trunk: with the hunter close, keep the nearest tree between them
                double ax = p.x - nx;
                double az = p.z - nz;
                double l = Math.max(1.0E-3D, Math.hypot(ax, az));
                if (dnp < 7.0D) {
                    double bx = Double.NaN;
                    double bz = 0;
                    double bd = 5.0D;
                    for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
                        int cx = (int) Math.floor(p.x) + dx;
                        int cz = (int) Math.floor(p.z) + dz;
                        if (w.cell(cx, cz) != 1) continue;
                        double d = Math.hypot(cx + 0.5D - p.x, cz + 0.5D - p.z);
                        if (d < bd) {
                            bd = d;
                            bx = cx + 0.5D;
                            bz = cz + 0.5D;
                        }
                    }
                    if (!Double.isNaN(bx)) {
                        double tx = bx - nx;
                        double tz = bz - nz;
                        double tl = Math.max(1.0E-3D, Math.hypot(tx, tz));
                        p.run(w, bx + tx / tl * 2.2D, bz + tz / tl * 2.2D, 1.0D);
                        break;
                    }
                }
                p.run(w, p.x + ax / l * 10.0D, p.z + az / l * 10.0D, 1.0D);
            }
            case HIDE -> {
                boolean seen = false;
                for (Hunter h : hs) if (w.los(h.x, h.z, p.x, p.z) && h.dist(p) < 40.0D) seen = true;
                p.unseenBy = seen ? 0 : p.unseenBy + 1;
                if (!p.hiding && p.unseenBy > 4) {
                    // out of sight: duck into the nearest good cover the hunter can't see, and freeze
                    double bx = Double.NaN;
                    double bz = 0;
                    double bd = 99;
                    for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
                        int cx = (int) Math.floor(p.x) + dx;
                        int cz = (int) Math.floor(p.z) + dz;
                        double c = w.cover(cx, cz);
                        if (Double.isNaN(c) || c < 1.0D) continue;
                        if (w.los(near.x, near.z, cx + 0.5D, cz + 0.5D)) continue;
                        double d = Math.hypot(cx + 0.5D - p.x, cz + 0.5D - p.z) + rnd.nextDouble() * 1.5D;
                        if (d < bd) {
                            bd = d;
                            bx = cx + 0.5D;
                            bz = cz + 0.5D;
                        }
                    }
                    if (!Double.isNaN(bx)) {
                        p.hiding = true;
                        p.goalX = bx;
                        p.goalZ = bz;
                    }
                }
                if (p.hiding) {
                    p.run(w, p.goalX, p.goalZ, Math.hypot(p.goalX - p.x, p.goalZ - p.z) < 0.5D ? 0.0D : 1.0D);
                } else {
                    double ax = p.x - near.x;
                    double az = p.z - near.z;
                    double l = Math.max(1.0E-3D, Math.hypot(ax, az));
                    // runs away - and round obstacles toward the thick of them
                    double tx = p.x + ax / l * 6.0D;
                    double tz = p.z + az / l * 6.0D;
                    if (!w.clearLine(p.x, p.z, tx, tz)) {
                        double a = Math.toRadians(55.0D * (rnd.nextBoolean() ? 1 : -1));
                        tx = p.x + (ax * Math.cos(a) - az * Math.sin(a)) / l * 6.0D;
                        tz = p.z + (ax * Math.sin(a) + az * Math.cos(a)) / l * 6.0D;
                    }
                    p.run(w, tx, tz, 1.0D);
                }
            }
            case ESCAPE_NAIVE, ESCAPE_SMART -> {
                if (--p.replan <= 0 || Double.isNaN(p.goalX) || Math.hypot(p.goalX - p.x, p.goalZ - p.z) < 1.0D) {
                    p.replan = 10;
                    if (pol == PreyPolicy.ESCAPE_NAIVE) {
                        double[] g = EscapePlanner.naive(w, p.x, p.z, near.x, near.z, 16, rnd);
                        if (g != null) {
                            p.goalX = g[0];
                            p.goalZ = g[1];
                        }
                    } else {
                        List<EscapePlanner.Threat> th = new ArrayList<>();
                        for (Hunter h : hs) if (h.dist(p) < 28.0D) th.add(new EscapePlanner.Threat(h.x, h.z, h.run));
                        if (th.isEmpty()) th.add(new EscapePlanner.Threat(near.x, near.z, near.run));
                        int jink = dn < 4.0D ? (int) ((tick / 15) % 2) * 2 - 1 : 0;
                        EscapePlanner.Choice c = EscapePlanner.choose(w, p.x, p.z, p.speed, th, 16, false, false, null, jink, rnd);
                        if (c != null) {
                            p.goalX = c.x();
                            p.goalZ = c.z();
                            if (jink != 0) p.replan = 6;
                        }
                    }
                }
                if (!Double.isNaN(p.goalX)) p.run(w, p.goalX, p.goalZ, 1.0D);
            }
        }
    }

    // ------------------------------------------------------------------ runs

    record Result(boolean caught, int ticks, int orbits, double pileup) {}

    /** One chase: hunters vs one prey for up to {@code limit} ticks. */
    static Result chase(World w, List<Hunter> hs, Prey p, PreyPolicy pol, boolean smart, boolean pack, int limit, long seed) {
        Random rnd = new Random(seed);
        PackTactics.Board board = new PackTactics.Board();
        int crowded = 0;
        int close = 0;
        for (int t = 0; t < limit; t++) {
            for (Hunter h : hs) h.record();
            preyTick(w, p, hs, pol, rnd, t);
            boolean[] sees = new boolean[hs.size()];
            for (int i = 0; i < hs.size(); i++) sees[i] = hs.get(i).dist(p) < 48.0D && w.los(hs.get(i).x, hs.get(i).z, p.x, p.z);
            if (smart) {
                List<PackTactics.Hunter> ph = new ArrayList<>();
                for (Hunter h : hs) ph.add(new PackTactics.Hunter(h.id, h.x, h.z, h.run));
                if (pack && board.due(t, 5)) {
                    double lx = -p.vx;
                    double lz = -p.vz;
                    board.update(t, ph, new PackTactics.Quarry(p.x, p.z, p.vx, p.vz, lx, lz, p.player), hs.get(0).reach, w, true);
                }
                for (int i = 0; i < hs.size(); i++) {
                    Hunter h = hs.get(i);
                    newChase(w, h, p, sees[i], pack ? board.slot(h.id) : null, pack ? ph : null);
                }
            } else if (pack) {
                oldPack(w, hs, p, sees);
            } else {
                for (int i = 0; i < hs.size(); i++) oldChase(w, hs.get(i), p, sees[i]);
            }
            if (DEBUG && TRACE && t % 10 == 0) {
                Hunter h0 = hs.get(0);
                System.out.println(String.format("trace t=%d d=%.1f sees=%b circ=%b hv=%.2f pv=%.2f path=%s", t, h0.dist(p), sees[0], h0.circle.circling(),
                        Math.hypot(h0.vx, h0.vz), Math.hypot(p.vx, p.vz), h0.path == null ? "direct" : (h0.pathIdx + "/" + h0.path.length)));
            }
            if (hs.size() > 1) {
                boolean near = false;
                for (Hunter h : hs) if (h.dist(p) < 5.0D) near = true;
                if (near) {
                    close++;
                    outer:
                    for (int i = 0; i < hs.size(); i++) for (int j = i + 1; j < hs.size(); j++) {
                        if (hs.get(i).dist(hs.get(j)) < 1.5D && hs.get(i).dist(p) < 5.0D && hs.get(j).dist(p) < 5.0D) {
                            crowded++;
                            if (DEBUG && smart) System.out.println("crowd t=" + t + " " + (board.slot(hs.get(i).id) == null ? "-" : board.slot(hs.get(i).id).role()) + "/" + (board.slot(hs.get(j).id) == null ? "-" : board.slot(hs.get(j).id).role()) + " dPrey " + String.format("%.1f %.1f", hs.get(i).dist(p), hs.get(j).dist(p)) + " conv " + board.converging());
                            break outer;
                        }
                    }
                }
            }
            for (Hunter h : hs) {
                if (h.dist(p) < h.reach) {
                    int orb = 0;
                    for (Hunter k : hs) orb += k.orbit.orbits();
                    if (DEBUG) System.out.println("tricks " + hs.get(0).circle.tricks() + " caught " + t);
                    return new Result(true, t, orb, close == 0 ? 0 : (double) crowded / close);
                }
            }
        }
        int orb = 0;
        for (Hunter k : hs) orb += k.orbit.orbits();
        if (DEBUG) System.out.println("tricks " + hs.get(0).circle.tricks() + " escaped");
        return new Result(false, limit, orb, close == 0 ? 0 : (double) crowded / close);
    }

    static Hunter raptor(int id, double x, double z) {
        return new Hunter(id, x, z, 0.40D, 1.6D, true, 30.0D);
    }

    static Hunter brute(int id, double x, double z) {
        return new Hunter(id, x, z, 0.36D, 3.0D, false, 45.0D);
    }

    /** Orbit watch for the OLD policy too (it is only an observer there). */
    static void observeOrbits(List<Hunter> hs, Prey p) {
        for (Hunter h : hs) h.orbit.update(h.x, h.z, p.x, p.z, h.reach * 3.0D + 3.0D, 300.0D);
    }

    interface Setup {
        Object[] make(int trial, Random r);   // {World, List<Hunter>, Prey}
    }

    static final class Stats {
        int n, caught;
        double ticks, orbits, pile;

        void add(Result r) {
            n++;
            if (r.caught()) caught++;
            ticks += r.ticks();
            orbits += r.orbits();
            pile += r.pileup();
        }

        double meanSec() {
            return ticks / n / 20.0D;
        }

        double rate() {
            return 100.0D * caught / n;
        }

        double orbitsPer() {
            return orbits / n;
        }

        double pilePct() {
            return 100.0D * pile / n;
        }
    }

    static Stats runMany(Setup setup, PreyPolicy pol, boolean smart, boolean pack, int trials, int limit, boolean watchOrbits) {
        Stats st = new Stats();
        for (int trial = 0; trial < trials; trial++) {
            Random r = new Random(1000L + trial * 7919L);
            Object[] o = setup.make(trial, r);
            World w = (World) o[0];
            @SuppressWarnings("unchecked")
            List<Hunter> hs = (List<Hunter>) o[1];
            Prey p = (Prey) o[2];
            for (Hunter h : hs) {
                // the hunt starts with the hunter spotting its quarry
                h.lastX = p.x;
                h.lastZ = p.z;
                h.track.update(p.x, p.z, 0.3D);
                h.yaw = Math.toDegrees(Math.atan2(p.z - h.z, p.x - h.x));
            }
            Result res;
            if (!smart && watchOrbits) {
                res = chaseObserved(w, hs, p, pol, pack, limit, 1000L + trial);
            } else {
                res = chase(w, hs, p, pol, smart, pack, limit, 1000L + trial);
            }
            st.add(res);
        }
        return st;
    }

    /** The old policy with the orbit watch looking on (it doesn't act on it). */
    static Result chaseObserved(World w, List<Hunter> hs, Prey p, PreyPolicy pol, boolean pack, int limit, long seed) {
        Random rnd = new Random(seed);
        for (int t = 0; t < limit; t++) {
            for (Hunter h : hs) h.record();
            preyTick(w, p, hs, pol, rnd, t);
            boolean[] sees = new boolean[hs.size()];
            for (int i = 0; i < hs.size(); i++) sees[i] = hs.get(i).dist(p) < 48.0D && w.los(hs.get(i).x, hs.get(i).z, p.x, p.z);
            if (pack) oldPack(w, hs, p, sees);
            else for (int i = 0; i < hs.size(); i++) oldChase(w, hs.get(i), p, sees[i]);
            observeOrbits(hs, p);
            for (Hunter h : hs) {
                if (h.dist(p) < h.reach) {
                    int orb = 0;
                    for (Hunter k : hs) orb += k.orbit.orbits();
                    return new Result(true, t, orb, 0);
                }
            }
        }
        int orb = 0;
        for (Hunter k : hs) orb += k.orbit.orbits();
        return new Result(false, limit, orb, 0);
    }

    static String row(String name, Stats old, Stats neu) {
        return String.format("  %-44s old: %5.1f s, caught %5.1f%%, orbits %4.2f | new: %5.1f s, caught %5.1f%%, orbits %4.2f",
                name, old.meanSec(), old.rate(), old.orbitsPer(), neu.meanSec(), neu.rate(), neu.orbitsPer());
    }

    // ------------------------------------------------------------------ the lost-target search

    record SearchResult(boolean found, int ticks) {}

    /**
     * The quarry ran out of sight behind the rocks at L heading along V, and has gone to ground in cover a few blocks
     * on (hidden from L). The hunter, 10 blocks behind, saw it last at L. Old: the hunt goal heads for L and stands
     * sniffing until it loses track (7 s), then the search round L (random spots 6-14 blocks out); new: dead reckoning
     * along V, then SearchPlanner (the line it took, the cover there, a widening circle). Found = in its eyes (walking:
     * its view cone; sniffing and looking round: its head sweeps all round) within 20 blocks, or bumped into.
     */
    static SearchResult search(World w, Hunter h, Prey p, double lx, double lz, double vx, double vz, boolean smart, long seed) {
        Random rnd = new Random(seed);
        List<double[]> points = null;
        int pi = 0;
        int inspect = 0;
        int searchStart = -1;
        h.lastX = lx;
        h.lastZ = lz;
        // the last sightings: running from L - V*3 to L
        for (int k = 3; k >= 0; k--) h.track.update(lx - vx * k, lz - vz * k, 0.6D);
        for (int t = 0; t < 1400; t++) {
            boolean los = w.los(h.x, h.z, p.x, p.z);
            double d = h.dist(p);
            double hx = Math.cos(Math.toRadians(h.yaw));
            double hz = Math.sin(Math.toRadians(h.yaw));
            double cone = (hx * (p.x - h.x) + hz * (p.z - h.z)) / Math.max(1.0E-3D, d);
            if (d < h.reach + 0.5D) return new SearchResult(true, t);
            if (searchStart < 0) {
                // still hunting: the wider hunting view cone (100 degrees each side)
                if (los && d < 48.0D && cone > Math.cos(Math.toRadians(100.0D))) return new SearchResult(true, t);
                if (smart) newChase(w, h, p, false, null, null);
                else oldChase(w, h, p, false);
                if (t >= 140) {
                    searchStart = t;
                    points = smart ? SearchPlanner.plan(lx, lz, vx, vz, t, w::cover, 7, rnd)
                            : SearchPlanner.naive(lx, lz, 3 + rnd.nextInt(2), rnd);
                    pi = 0;
                    inspect = 0;
                    h.path = null;
                }
                continue;
            }
            if (t - searchStart > 900 || pi >= points.size()) return new SearchResult(false, t);
            double[] pt = points.get(pi);
            boolean seen;
            if (inspect > 0) {
                inspect--;
                seen = los && d < 20.0D;
                if (inspect == 0) {
                    pi++;
                    h.path = null;
                }
            } else {
                seen = los && d < 20.0D && cone > Math.cos(Math.toRadians(65.0D));
                if (Math.hypot(pt[0] - h.x, pt[1] - h.z) < 2.0D || h.path != null && h.pathDone() && h.pathAge > 5 || h.pathAge > 300) {
                    inspect = 126;
                } else {
                    h.follow(w, pt[0], pt[1], h.path == null, 1, 1.0D);
                }
            }
            if (seen) return new SearchResult(true, t);
        }
        return new SearchResult(false, 1400);
    }

    // ------------------------------------------------------------------ main

    public static void main(String[] args) {
        int trials = Integer.getInteger("huntsim.trials", 40);
        System.out.println("Hunt tactics simulator (" + trials + " trials each, fixed seeds; time = mean seconds to catch, 60 s cap)");

        // 1. a crossing quarry in the open: a player running somewhere (not straight away) - intercept vs tail chase
        Setup crossing = (trial, r) -> {
            World w = open(140);
            double px = 70, pz = 70;
            double a = r.nextDouble() * Math.PI * 2.0D;
            Prey p = new Prey(px, pz, 0.28D, true);
            p.dirX = Math.cos(a);
            p.dirZ = Math.sin(a);
            double b = a + Math.toRadians(60.0D + r.nextDouble() * 60.0D) * (r.nextBoolean() ? 1 : -1);
            List<Hunter> hs = new ArrayList<>();
            hs.add(brute(1, px + Math.cos(b) * 22.0D, pz + Math.sin(b) * 22.0D));
            return new Object[] {w, hs, p};
        };
        Stats a0 = runMany(crossing, PreyPolicy.STRAIGHT, false, false, trials, 1200, true);
        Stats a1 = runMany(crossing, PreyPolicy.STRAIGHT, true, false, trials, 1200, true);
        System.out.println(row("crossing run, open field (T. rex-class)", a0, a1));
        expect("interception catches a crossing quarry sooner", a1.meanSec() < a0.meanSec() * 0.9D && a1.rate() >= a0.rate());

        // 2. a jinking player in the open, raptor
        Setup jinkSet = (trial, r) -> {
            World w = open(140);
            Prey p = new Prey(70, 70, 0.28D, true);
            double b = r.nextDouble() * Math.PI * 2.0D;
            List<Hunter> hs = new ArrayList<>();
            hs.add(raptor(1, 70 + Math.cos(b) * 16.0D, 70 + Math.sin(b) * 16.0D));
            return new Object[] {w, hs, p};
        };
        Stats b0 = runMany(jinkSet, PreyPolicy.JINK, false, false, trials, 1200, true);
        Stats b1 = runMany(jinkSet, PreyPolicy.JINK, true, false, trials, 1200, true);
        System.out.println(row("jinking player, open field (raptor)", b0, b1));
        expect("a jinking quarry: caught sooner, fewer orbits", b1.meanSec() < b0.meanSec() && b1.orbitsPer() <= b0.orbitsPer());

        // 3. dodging round tree trunks in a forest, raptor and T. rex-class
        Setup forestSet = (trial, r) -> {
            World w = forest(500L + trial, 100, 0.07D);
            Prey p = new Prey(50, 50, 0.28D, true);
            clearAround(w, 50, 50, 1);
            double b = r.nextDouble() * Math.PI * 2.0D;
            List<Hunter> hs = new ArrayList<>();
            double hx = 50 + Math.cos(b) * 14.0D, hz = 50 + Math.sin(b) * 14.0D;
            clearAround(w, hx, hz, 1);
            hs.add(trial % 2 == 0 ? raptor(1, hx, hz) : brute(1, hx, hz));
            return new Object[] {w, hs, p};
        };
        Stats c0 = runMany(forestSet, PreyPolicy.CIRCLE_TREES, false, false, trials, 1200, true);
        TRACE = Boolean.getBoolean("huntsim.trace");
        Stats c1 = runMany(forestSet, PreyPolicy.CIRCLE_TREES, true, false, trials, 1200, true);
        TRACE = false;
        System.out.println(row("circling tree trunks, forest (mixed)", c0, c1));
        expect("tree-dodging quarry: caught more often / sooner, fewer orbits",
                c1.rate() >= c0.rate() && c1.meanSec() < c0.meanSec() && c1.orbitsPer() <= c0.orbitsPer());

        // 3b. the classic: one lone trunk in a clearing, the player keeping it between them
        Setup oneTree = (trial, r) -> {
            World w = open(80);
            int s2 = 1 + trial % 2;                                  // a 1x1 or a 2x2 trunk
            for (int dx = 0; dx < s2; dx++) for (int dz = 0; dz < s2; dz++) w.set(40 + dx, 40 + dz, 1);
            double a = r.nextDouble() * Math.PI * 2.0D;
            Prey p = new Prey(40 + s2 * 0.5D + Math.cos(a) * 1.9D, 40 + s2 * 0.5D + Math.sin(a) * 1.9D, 0.28D, true);
            List<Hunter> hs = new ArrayList<>();
            double hx = 40 + s2 * 0.5D - Math.cos(a) * 7.0D, hz = 40 + s2 * 0.5D - Math.sin(a) * 7.0D;
            hs.add(trial % 4 < 2 ? raptor(1, hx, hz) : brute(1, hx, hz));
            return new Object[] {w, hs, p};
        };
        Stats g0 = runMany(oneTree, PreyPolicy.CIRCLE_TREES, false, false, trials, 1200, true);
        Stats g1 = runMany(oneTree, PreyPolicy.CIRCLE_TREES, true, false, trials, 1200, true);
        System.out.println(row("dodging round one trunk (mixed)", g0, g1));
        expect("one-trunk dodge: caught sooner", g1.meanSec() < g0.meanSec() && g1.rate() >= g0.rate());

        // 4. a pack of three raptors on a smart animal (EscapePlanner flight) among rocks
        Setup packSet = (trial, r) -> {
            World w = rocks(900L + trial, 110);
            Prey p = new Prey(55, 55, 0.31D, false);
            clearAround(w, 55, 55, 2);
            double b = r.nextDouble() * Math.PI * 2.0D;
            List<Hunter> hs = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                double hb = b + (i - 1) * 0.35D;
                double hx = 55 + Math.cos(hb) * (18.0D + i), hz = 55 + Math.sin(hb) * (18.0D + i);
                clearAround(w, hx, hz, 1);
                hs.add(new Hunter(i + 1, hx, hz, 0.34D, 1.6D, true, 30.0D));
            }
            return new Object[] {w, hs, p};
        };
        Stats d0 = runMany(packSet, PreyPolicy.ESCAPE_SMART, false, true, trials, 1200, false);
        Stats d1 = runMany(packSet, PreyPolicy.ESCAPE_SMART, true, true, trials, 1200, false);
        System.out.println(row("pack of 3 vs smart prey, rocks", d0, d1)
                + String.format(" | pile-ups (2 within 1.5 blocks of each other, at the quarry) old %4.1f%% new %4.1f%% of close ticks", d0.pilePct(), d1.pilePct()));
        expect("pack: flanking / cut-offs catch it sooner and more often", d1.meanSec() < d0.meanSec() && d1.rate() >= d0.rate());
        expect("pack: no pile-ups (fewer stacked raptors)", d1.pilePct() <= d0.pilePct());

        // 4b. the same pack on a quarry just as fast as they are, in open country: running it down from behind can't
        //     work - only the cut-off does
        Setup fastSet = (trial, r) -> {
            World w = rocks(1500L + trial, 140);
            Prey p = new Prey(70, 70, 0.34D, false);
            clearAround(w, 70, 70, 2);
            double b = r.nextDouble() * Math.PI * 2.0D;
            List<Hunter> hs = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                double hb = b + (i - 1) * 0.35D;
                double hx = 70 + Math.cos(hb) * (16.0D + i), hz = 70 + Math.sin(hb) * (16.0D + i);
                clearAround(w, hx, hz, 1);
                hs.add(new Hunter(i + 1, hx, hz, 0.34D, 1.6D, true, 30.0D));
            }
            return new Object[] {w, hs, p};
        };
        Stats f0 = runMany(fastSet, PreyPolicy.ESCAPE_SMART, false, true, trials, 1200, false);
        Stats f1 = runMany(fastSet, PreyPolicy.ESCAPE_SMART, true, true, trials, 1200, false);
        System.out.println(row("pack of 3 vs an equally fast quarry", f0, f1)
                + String.format(" | pile-ups old %4.1f%% new %4.1f%%", f0.pilePct(), f1.pilePct()));
        expect("pack vs an equally fast quarry: the cut-off catches it more often", f1.rate() > f0.rate());

        // 5. the lost-target search: the quarry broke line of sight among rocks and went to ground
        int found0 = 0, found1 = 0, sTrials = 0;
        double t0 = 0, t1 = 0;
        for (int trial = 0; sTrials < 60 && trial < 400; trial++) {
            World w = rocks(2000L + trial, 100);
            Random r = new Random(77L + trial);
            double lx = 30 + r.nextInt(40) + 0.5D, lz = 30 + r.nextInt(40) + 0.5D;
            if (w.cell((int) lx, (int) lz) != 0) continue;
            double a = r.nextDouble() * Math.PI * 2.0D;
            double vx = Math.cos(a) * 0.26D, vz = Math.sin(a) * 0.26D;
            // where it went to ground: cover a few blocks on, roughly the way it was running, hidden from L
            double[] hide = null;
            for (int k = 0; k < 200 && hide == null; k++) {
                double ha = a + (r.nextDouble() - 0.5D) * Math.toRadians(120.0D);
                double hr = 4.0D + r.nextDouble() * 9.0D;
                int cx = (int) Math.floor(lx + Math.cos(ha) * hr), cz = (int) Math.floor(lz + Math.sin(ha) * hr);
                double c = w.cover(cx, cz);
                if (Double.isNaN(c) || c < 1.0D || w.los(lx, lz, cx + 0.5D, cz + 0.5D)) continue;
                if (w.path((int) lx, (int) lz, cx, cz) == null) continue;
                hide = new double[] {cx + 0.5D, cz + 0.5D};
            }
            double hx = lx - Math.cos(a) * 10.0D, hz = lz - Math.sin(a) * 10.0D;
            if (hide == null || w.cell((int) Math.floor(hx), (int) Math.floor(hz)) != 0 || w.los(hx, hz, hide[0], hide[1])
                    || w.path((int) Math.floor(hx), (int) Math.floor(hz), (int) lx, (int) lz) == null) continue;
            sTrials++;
            for (int pass = 0; pass < 2; pass++) {
                Prey p = new Prey(hide[0], hide[1], 0.0D, true);
                Hunter h = brute(1, hx, hz);
                h.yaw = Math.toDegrees(a);
                SearchResult sr = search(w, h, p, lx, lz, vx, vz, pass == 1, 3000L + trial);
                if (sr.found()) {
                    if (pass == 0) {
                        found0++;
                        t0 += sr.ticks();
                    } else {
                        found1++;
                        t1 += sr.ticks();
                    }
                }
            }
        }
        System.out.println(String.format("  %-44s old: found %5.1f%% (mean %5.1f s) | new: found %5.1f%% (mean %5.1f s)  [%d cases]",
                "lost target hidden among rocks", 100.0D * found0 / sTrials, found0 == 0 ? 0 : t0 / found0 / 20.0D,
                100.0D * found1 / sTrials, found1 == 0 ? 0 : t1 / found1 / 20.0D, sTrials));
        expect("the search finds a hidden quarry more often", found1 > found0);

        // 6. the prey's side: naive vs smart flight from one (new-policy) raptor, country with pens, walls and a pond
        Setup escSet = (trial, r) -> {
            World w = deadEnds(4000L + trial, 100);
            double px = 30 + r.nextInt(40), pz = 30 + r.nextInt(40);
            clearAround(w, px, pz, 1);
            Prey p = new Prey(px + 0.5D, pz + 0.5D, 0.31D, false);
            double b = r.nextDouble() * Math.PI * 2.0D;
            double hx = px + Math.cos(b) * 10.0D, hz = pz + Math.sin(b) * 10.0D;
            hx = Math.max(3, Math.min(96, hx));
            hz = Math.max(3, Math.min(96, hz));
            clearAround(w, hx, hz, 1);
            List<Hunter> hs = new ArrayList<>();
            hs.add(new Hunter(1, hx, hz, 0.36D, 1.6D, true, 30.0D));
            return new Object[] {w, hs, p};
        };
        Stats e0 = runMany(escSet, PreyPolicy.ESCAPE_NAIVE, true, false, trials, 1200, false);
        Stats e1 = runMany(escSet, PreyPolicy.ESCAPE_SMART, true, false, trials, 1200, false);
        System.out.println(String.format("  %-44s old flight: survives %5.1f s, caught %5.1f%% | new flight: survives %5.1f s, caught %5.1f%%",
                "prey flight among pens / walls / a pond", e0.meanSec(), e0.rate(), e1.meanSec(), e1.rate()));
        expect("smart flight (room to run, no dead ends) survives longer", e1.meanSec() > e0.meanSec());

        // 7. unit checks on the planners
        PursuitPlanner.Intercept ic = PursuitPlanner.intercept(0, 0, 0.4D, 10, 0, 0, 0.2D, 100);
        double meet = Math.hypot(ic.x(), ic.z()) / 0.4D;
        expect("intercept: hunter and quarry arrive together", ic.exact() && Math.abs(meet - ic.t()) < 1.0E-6D);
        PursuitPlanner.Intercept slow = PursuitPlanner.intercept(0, 0, 0.2D, 10, 0, 0.4D, 0, 30);
        expect("intercept: a faster quarry is led, capped", !slow.exact() && slow.t() <= 30.0D + 1.0E-9D);
        expect("brake: a sharp turn right beside it slows down", PursuitPlanner.brakeFactor(110, 2.0D, 2.8D) < 0.8D
                && PursuitPlanner.brakeFactor(10, 2.0D, 2.8D) == 1.0D);
        World pen = open(40);
        for (int k = 10; k < 20; k++) {
            pen.set(10, k, 1);
            pen.set(20, k, 1);
            pen.set(k, 19, 1);
        }
        double inPen = EscapePlanner.escapeSpace(pen, 15.5, 17.5, 8, 10, false);
        double outside = EscapePlanner.escapeSpace(pen, 30.5, 30.5, 8, 10, false);
        expect("escape space: a pen is a dead end", inPen < outside * 0.7D);
        expect("weakest side: the wall next to it", EscapePlanner.weakestSide(pen, 15.5, 17.5, 10) != null
                && EscapePlanner.weakestSide(open(40), 20.5, 20.5, 10) == null);
        // strike slots are spread round the quarry
        PackTactics.Board bd = new PackTactics.Board();
        List<PackTactics.Hunter> three = List.of(new PackTactics.Hunter(1, 0.5, 0, 0.4), new PackTactics.Hunter(2, 0.6, 0.1, 0.4),
                new PackTactics.Hunter(3, 0.4, -0.1, 0.4));
        bd.update(0, three, new PackTactics.Quarry(0, 0, 0, 0, 1, 0, false), 1.6D, null, false);
        double minGap = 99;
        for (int i = 1; i <= 3; i++) for (int j = i + 1; j <= 3; j++) {
            PackTactics.Slot si = bd.slot(i), sj = bd.slot(j);
            minGap = Math.min(minGap, Math.hypot(si.x() - sj.x(), si.z() - sj.z()));
        }
        expect("pack: close in from different sides (strike slots >= 1 block apart)", bd.converging() && minGap >= 1.0D);
        PackTactics.Board setup = new PackTactics.Board();
        List<PackTactics.Hunter> two = List.of(new PackTactics.Hunter(1, -12, 0, 0.4), new PackTactics.Hunter(2, -12, 3, 0.4));
        setup.update(0, two, new PackTactics.Quarry(0, 0, 0.25, 0, 0, 1, true), 1.6D, null, true);
        PackTactics.Slot f = setup.slot(1).role() == PackTactics.Role.CHASER || setup.slot(1).role() == PackTactics.Role.FEINT ? setup.slot(2) : setup.slot(1);
        // the player looks to +z (its left of the +x escape line): the flank comes from -z, the blind side
        expect("pack: the flanker takes the side the player isn't watching", f.z() < 0.0D);

        System.out.println(fails == 0 ? "ALL HUNT SIMULATOR CHECKS PASSED" : fails + " HUNT SIMULATOR CHECKS FAILED");
        if (fails > 0) System.exit(1);
    }
}
