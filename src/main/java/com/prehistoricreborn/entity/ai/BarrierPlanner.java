package com.prehistoricreborn.entity.ai;

import java.util.ArrayList;
import java.util.List;

/**
 * The geometry behind {@link PachycephalosaurusBarrierGoal}: which door, gate or fence it goes through to get at
 * someone, from which side, where it can stand and back off for the run-up, and how it drives through the gap once the
 * barrier is down. Pure logic over a {@link Cells} view of the world (block collision boxes, fluids, what a block is to
 * the animal), so the anim harness tests it on hand-built houses without Minecraft (BarrierTest).
 * <p>
 * Ground is followed as the animal would walk it: a step up or down of up to {@link #STEP} blocks (its step height) from
 * one cell to the next - the stair or block step outside a raised doorway, a slab threshold, a carpet, a path block -
 * with the body's full height of headroom over it.
 */
public final class BarrierPlanner {
    private BarrierPlanner() {}

    /** What a block is to the Pachycephalosaurus. */
    public static final int NONE = 0, DOOR = 1, GATE = 2, BARRIER = 3, WEAK_WALL = 4;
    /** Its body: the hitbox height, and the step it can take up or down without jumping (STEP_HEIGHT 1.1). */
    public static final double BODY_H = 1.95D, STEP = 1.1D;
    /** How many cells of lane in front of a barrier it looks at (room to stand and to back off for the run-up). */
    public static final int LANE = 6;

    /** Minimal world view: integer block coordinates. */
    public interface Cells {
        /** The block's collision bounds, block-local {minX, minY, minZ, maxX, maxY, maxZ} (maxY up to 1.5), or null if none. */
        double[] box(int x, int y, int z);

        /** Water / lava here. */
        boolean fluid(int x, int y, int z);

        /**
         * What it is to the animal: DOOR / GATE (closed; an open one is NONE), BARRIER (a fence, wall, pane, bars, a
         * closed trapdoor), WEAK_WALL (a block of the rammable tag: planks, glass...), else NONE.
         */
        int kind(int x, int y, int z);

        /** A door / gate: the axis you walk through it along (0 = X, 2 = Z); -1 for anything else. */
        int axis(int x, int y, int z);
    }

    /** A way through: the 2-high column at (x, y, z), attacked from the side (dx, dz). */
    public static final class Option {
        public final int x, y, z, dx, dz;
        /** Signed distance of the near face from the column's centre line, toward its side (blocks). */
        public double faceOffset;
        /** Where its feet are in the doorway (the top of the block under the door). */
        public double doorFloor;
        /** The floor of the lane cells in front (index 0 = the cell next to the barrier), following the ground. */
        public double[] lane = new double[0];
        /** The floor just inside (behind the barrier); and whether there is a second cell of room behind that. */
        public double backFloor;
        public boolean deepInside;
        /** The farthest from the face its centre can stand in the lane (blocks). */
        public double maxStand;
        public double score;
        public boolean real, onLine, doorOrGate;

        Option(int x, int y, int z, int dx, int dz) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.dx = dx;
            this.dz = dz;
        }

        /** The near face's centre line (x, z). */
        public double faceX() {
            return this.x + 0.5D + this.dx * this.faceOffset;
        }

        public double faceZ() {
            return this.z + 0.5D + this.dz * this.faceOffset;
        }

        /** The floor height at {@code d} blocks out from the face (negative: through / behind it). */
        public double floorAt(double d) {
            int i = (int) Math.floor(this.faceOffset + d + 0.5D);       // 0 = the barrier's own column
            if (i <= -1) return this.backFloor;
            if (i == 0 || this.lane.length == 0) return this.doorFloor;
            return this.lane[Math.min(i, this.lane.length) - 1];
        }

        @Override
        public String toString() {
            return "(" + this.x + "," + this.y + "," + this.z + " from " + this.dx + "," + this.dz + " lane " + this.lane.length
                    + " maxStand " + String.format("%.2f", this.maxStand) + " score " + String.format("%.1f", this.score) + ")";
        }
    }

    // =========================================================================== standing room

    public static boolean solid(Cells w, int x, int y, int z) {
        return w.box(x, y, z) != null;
    }

    /** A door / gate / fence / wall / pane / bars / trapdoor (and, if {@code walls}, a weak wall block). */
    public static boolean isBarrier(Cells w, int x, int y, int z, boolean walls) {
        int k = w.kind(x, y, z);
        return k == DOOR || k == GATE || k == BARRIER || walls && k == WEAK_WALL;
    }

    /**
     * Where its feet would be standing with them in cell (x, y, z): on top of a thin thing there (a carpet, a bottom
     * slab, snow, a path block), or on the block below - with its body's height clear above. NaN: it can't stand there.
     */
    public static double floorAt(Cells w, int x, int y, int z) {
        double[] b = w.box(x, y, z);
        double f;
        if (b == null) {
            double[] u = w.box(x, y - 1, z);
            if (u == null) return Double.NaN;
            f = y - 1 + u[4];
        } else if (b[1] < 0.01D && b[4] <= 0.6D) {
            f = y + b[4];
        } else {
            return Double.NaN;
        }
        int feet = (int) Math.floor(f + 1.0E-4D);
        if (w.fluid(x, feet, z)) return Double.NaN;
        int top = (int) Math.floor(f + BODY_H - 1.0E-3D);
        for (int k = (int) Math.floor(f - 0.5D); k <= top; k++) {
            double[] c = w.box(x, k, z);
            if (c == null) continue;
            double lo = k + c[1], hi = k + c[4];
            if (hi <= f + 1.0E-3D || lo >= f + BODY_H - 1.0E-3D) continue;
            return Double.NaN;
        }
        return f;
    }

    /** The floor in column (x, z) within a step of {@code from} (the nearest such), NaN if there is none. */
    public static double floorNear(Cells w, int x, int z, double from) {
        int c = (int) Math.floor(from + 1.0E-4D);
        double best = Double.NaN;
        for (int dy : new int[]{0, 1, -1, 2}) {
            double f = floorAt(w, x, c + dy, z);
            if (Double.isNaN(f) || Math.abs(f - from) > STEP + 1.0E-3D) continue;
            if (Double.isNaN(best) || Math.abs(f - from) < Math.abs(best - from)) best = f;
        }
        return best;
    }

    /** The floor in the doorway: the top of the block under the barrier. */
    public static double doorFloor(Cells w, int x, int y, int z) {
        double[] u = w.box(x, y - 1, z);
        return u == null ? y : y - 1 + Math.min(1.0D, u[4]);
    }

    /** The ground of the lane in front of a barrier, cell by cell, as long as it can walk it (up to {@code max} cells). */
    public static double[] lane(Cells w, int x, int z, int dx, int dz, double doorFloor, int max) {
        List<Double> out = new ArrayList<>();
        double prev = doorFloor;
        for (int i = 1; i <= max; i++) {
            double f = floorNear(w, x + dx * i, z + dz * i, prev);
            if (Double.isNaN(f)) break;
            out.add(f);
            prev = f;
        }
        double[] a = new double[out.size()];
        for (int i = 0; i < a.length; i++) a[i] = out.get(i);
        return a;
    }

    /** Signed distance of the near face of the column from its centre line, toward side (dx, dz). */
    public static double faceOffset(Cells w, int x, int y, int z, int dx, int dz) {
        double face = -0.5D;
        for (int k = 0; k < 2; k++) {
            double[] b = w.box(x, y + k, z);
            if (b == null) continue;
            double f = dx > 0 ? b[3] - 0.5D : dx < 0 ? 0.5D - b[0] : dz > 0 ? b[5] - 0.5D : 0.5D - b[2];
            face = Math.max(face, f);
        }
        return face;
    }

    // =========================================================================== finding the way through

    /**
     * Walks the ground from (fx, fy, fz) toward the goal: the first barrier column in the way (its bottom block), or null
     * (open all the way, or a real wall).
     */
    public static int[] probe(Cells w, double fx, double fy, double fz, double gx, double gz, boolean walls) {
        double ddx = gx - fx, ddz = gz - fz;
        double dist = Math.sqrt(ddx * ddx + ddz * ddz);
        double len = Math.min(24.0D, dist);
        if (len < 0.5D) return null;
        ddx /= dist;
        ddz /= dist;
        int y = (int) Math.floor(fy + 0.01D);
        int lx = Integer.MIN_VALUE, lz = Integer.MIN_VALUE;
        for (double s = 0.6D; s <= len; s += 0.25D) {
            int px = (int) Math.floor(fx + ddx * s), pz = (int) Math.floor(fz + ddz * s);
            if (px == lx && pz == lz) continue;
            lx = px;
            lz = pz;
            boolean barLo = isBarrier(w, px, y, pz, walls), barHi = isBarrier(w, px, y + 1, pz, walls);
            if (barLo || barHi) return new int[]{px, barLo || !isBarrier(w, px, y - 1, pz, walls) ? y : y - 1, pz};
            double f = floorNear(w, px, pz, y);
            if (Double.isNaN(f)) {
                if (isBarrier(w, px, y - 1, pz, walls)) return new int[]{px, y - 1, pz};
                return null;                                            // a wall: not through here
            }
            y = (int) Math.floor(f + 1.0E-4D);
        }
        return null;
    }

    /** Barrier columns (their bottom blocks) within {@code r} of (cx, cy, cz). */
    public static void collect(Cells w, int cx, int cy, int cz, int r, List<int[]> out) {
        for (int y = cy - 2; y <= cy + 2; y++) {
            for (int x = cx - r; x <= cx + r; x++) {
                for (int z = cz - r; z <= cz + r; z++) {
                    if (!isBarrier(w, x, y, z, false)) continue;
                    int by = y;
                    if (isBarrier(w, x, y - 1, z, false) && solid(w, x, y - 2, z)) by = y - 1;   // the lower half of a door, a stack of panes
                    boolean dup = false;
                    for (int[] o : out) {
                        if (o[0] == x && o[1] == by && o[2] == z) {
                            dup = true;
                            break;
                        }
                    }
                    if (!dup) out.add(new int[]{x, by, z});
                    if (out.size() > 60) return;
                }
            }
        }
    }

    /**
     * A 2-high column it could go through at (x, y, z), from the side facing it and away from the goal; null if none
     * (half a wall, nothing to stand on in front, no way on behind, nothing on the goal's side).
     */
    public static Option evaluate(Cells w, int x, int y, int z, double mx, double my, double mz, double gx, double gy, double gz,
                                  boolean onLine, boolean walls) {
        boolean loBar = isBarrier(w, x, y, z, walls), hiBar = isBarrier(w, x, y + 1, z, walls);
        if (!loBar && !hiBar) return null;
        if (!loBar && solid(w, x, y, z) || !hiBar && solid(w, x, y + 1, z)) return null;   // half a wall: no way through
        if (!solid(w, x, y - 1, z)) return null;
        boolean real = isBarrier(w, x, y, z, false) || isBarrier(w, x, y + 1, z, false);
        int axis = w.axis(x, y, z);
        if (axis < 0) axis = w.axis(x, y + 1, z);
        int kind = w.kind(x, y, z);
        if (kind == NONE) kind = w.kind(x, y + 1, z);
        double door = doorFloor(w, x, y, z);
        // the room it needs in the doorway itself once the barrier is gone: the body's height above the floor
        for (int k = 2; k <= 3; k++) {
            double[] c = w.box(x, y + k, z);
            if (c != null && y + k + c[1] < door + BODY_H - 1.0E-3D) return null;
        }
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        Option best = null;
        double bestD = Double.MAX_VALUE;
        for (int[] d : dirs) {
            if (axis == 0 && d[0] == 0 || axis == 2 && d[1] == 0) continue;   // doors and gates only across their opening
            int fx = x + d[0], fz = z + d[1], bx = x - d[0], bz = z - d[1];
            double front = floorNear(w, fx, fz, door);
            if (Double.isNaN(front)) continue;
            double back = floorNear(w, bx, bz, door);
            if (Double.isNaN(back)) continue;
            double toGoalFront = sq(fx + 0.5D - gx) + sq(front - gy) + sq(fz + 0.5D - gz);
            double toGoalBack = sq(bx + 0.5D - gx) + sq(back - gy) + sq(bz + 0.5D - gz);
            if (toGoalBack >= toGoalFront) continue;                    // the far side must be theirs
            double dm = sq(fx + 0.5D - mx) + sq(front - my) + sq(fz + 0.5D - mz);
            if (dm < bestD) {
                bestD = dm;
                Option o = new Option(x, y, z, d[0], d[1]);
                o.doorFloor = door;
                o.backFloor = back;
                o.deepInside = !Double.isNaN(floorNear(w, bx - d[0], bz - d[1], back));
                best = o;
            }
        }
        if (best == null) return null;
        Option o = best;
        o.faceOffset = faceOffset(w, x, y, z, o.dx, o.dz);
        o.lane = lane(w, x, z, o.dx, o.dz, door, LANE);
        o.maxStand = o.lane.length + 0.1D - o.faceOffset;
        o.real = real;
        o.onLine = onLine;
        o.doorOrGate = kind == DOOR || kind == GATE;
        double climb = Math.max(0.0D, door - (o.lane.length > 0 ? o.lane[o.lane.length - 1] : door) - 0.6D);
        o.score = Math.sqrt(bestD) + 1.5D * Math.sqrt(sq(x + 0.5D - gx) + sq(y - gy) + sq(z + 0.5D - gz))
                - (o.doorOrGate ? 3.0D : 0.0D) - (onLine ? 2.0D : 0.0D)
                + (kind == BARRIER && !o.doorOrGate && axis < 0 ? 1.0D : 0.0D)     // a fence or a pane: after a door or a gate
                + climb * 2.0D                                                   // a window up a wall: after a doorway
                + (real ? 0.0D : 20.0D);                                         // a plank wall only if there is nothing else
        return o;
    }

    /**
     * Every way through toward the goal it could take (geometry only - the goal still weighs how hard each is and
     * whether it can walk to it): the barrier straight along the line to the goal, and every barrier near the goal or
     * near {@code endX..} (where its path gave out), best score first.
     */
    public static List<Option> options(Cells w, double mx, double my, double mz, double gx, double gy, double gz,
                                       int[] pathEnd, int scan, boolean walls) {
        List<Option> out = new ArrayList<>();
        int[] onLine = probe(w, mx, my, mz, gx, gz, walls);
        if (onLine != null) {
            Option o = evaluate(w, onLine[0], onLine[1], onLine[2], mx, my, mz, gx, gy, gz, true, walls);
            if (o != null) out.add(o);
        }
        List<int[]> cand = new ArrayList<>();
        collect(w, (int) Math.floor(gx), (int) Math.floor(gy), (int) Math.floor(gz), scan, cand);
        if (pathEnd != null) collect(w, pathEnd[0], pathEnd[1], pathEnd[2], 4, cand);
        for (int[] c : cand) {
            if (onLine != null && c[0] == onLine[0] && c[1] == onLine[1] && c[2] == onLine[2]) continue;
            Option o = evaluate(w, c[0], c[1], c[2], mx, my, mz, gx, gy, gz, false, false);
            if (o != null) out.add(o);
        }
        out.sort((a, b) -> Double.compare(a.score, b.score));
        return out;
    }

    // =========================================================================== going through

    /**
     * Velocity (blocks per tick, x and z) that drives it straight through the gap of {@code o}, from wherever it is in
     * the lane: along the lane inward at {@code speed}, pulled firmly onto the lane's centre line (an open door's panel
     * leaves a gap only 13/16 wide for a 0.6-wide body: it must go through the middle).
     */
    public static double[] bargeVelocity(Option o, double px, double pz, double speed) {
        double cx = o.x + 0.5D, cz = o.z + 0.5D;
        double rx = px - cx, rz = pz - cz;
        double along = rx * o.dx + rz * o.dz;                           // + : still out in the lane
        double lx = rx - o.dx * along, lz = rz - o.dz * along;          // sideways off the centre line
        double lat = Math.sqrt(lx * lx + lz * lz);
        double pull = Math.min(0.16D, lat * 0.5D);
        double vx = -o.dx * speed, vz = -o.dz * speed;
        if (lat > 1.0E-4D) {
            vx -= lx / lat * pull;
            vz -= lz / lat * pull;
        }
        // well off the line close to the gap: square up first instead of pushing into the frame
        if (along > 0.0D && along < 1.6D && lat > 0.18D) {
            vx += o.dx * speed * 0.7D;
            vz += o.dz * speed * 0.7D;
        }
        return new double[]{vx, vz};
    }

    /** How far past the column's centre (inward, blocks) it has to get to be through: its whole body inside. */
    public static double bargeDepth(Option o) {
        return o.deepInside ? 1.3D : 0.85D;
    }

    private static double sq(double v) {
        return v * v;
    }
}
