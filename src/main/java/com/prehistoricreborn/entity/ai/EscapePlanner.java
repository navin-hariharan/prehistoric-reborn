package com.prehistoricreborn.entity.ai;

import java.util.List;
import java.util.Random;

/**
 * Where a hunted animal runs to - and, read the other way round, which way a hunter should drive it. Pure Java (no
 * Minecraft classes): the world is seen through {@link Terrain} (a column per block: open ground, blocked, water), so
 * the harness (HuntSimTest) runs the same code as the game.
 * <ul>
 *   <li>{@link #escapeSpace}: how much room there is to run from a spot (free run length along a fan of rays) - small
 *       in a dead end, against a cliff or a wall, in a corner of a pen</li>
 *   <li>{@link #choose}: the point to flee to: away from the hunter(s), somewhere it gets to BEFORE them (the
 *       Apollonius rule), with room to keep running when it arrives (no dead ends), toward its herd or into the water
 *       if it swims better than they do; small prey jink sideways when the hunter is right behind (a big hunter turns
 *       slowly)</li>
 *   <li>{@link #weakestSide}: the direction a quarry has the least room in - a hunter comes from the opposite side
 *       and drives it there (cornering)</li>
 * </ul>
 */
public final class EscapePlanner {
    private EscapePlanner() {}

    public static final int OPEN = 0;
    public static final int BLOCKED = 1;
    public static final int WATER = 2;

    /** The world, one column per block at the animal's level: {@link #OPEN}, {@link #BLOCKED} or {@link #WATER}. */
    @FunctionalInterface
    public interface Terrain {
        int cell(int x, int z);
    }

    /** A hunter: where it is and how fast it runs (blocks / tick). */
    public record Threat(double x, double z, double speed) {}

    /** The chosen spot, its score and the room to run there. */
    public record Choice(double x, double z, double score, double space) {}

    private static boolean passable(Terrain t, int x, int z, boolean swims) {
        int c = t.cell(x, z);
        return c == OPEN || c == WATER && swims;
    }

    /** Free run length (blocks, up to {@code maxSteps}) from (x, z) along (dx, dz) (unit). */
    public static double freeRun(Terrain t, double x, double z, double dx, double dz, int maxSteps, boolean swims) {
        for (int i = 1; i <= maxSteps; i++) {
            int cx = (int) Math.floor(x + dx * i);
            int cz = (int) Math.floor(z + dz * i);
            if (!passable(t, cx, cz, swims)) return i - 1;
            // a diagonal step between two blocked cells is no way through
            int px = (int) Math.floor(x + dx * (i - 1));
            int pz = (int) Math.floor(z + dz * (i - 1));
            if (px != cx && pz != cz && !passable(t, px, cz, swims) && !passable(t, cx, pz, swims)) return i - 1;
        }
        return maxSteps;
    }

    /** Room to run from (x, z): mean free run over {@code rays} directions, 0..maxSteps. */
    public static double escapeSpace(Terrain t, double x, double z, int rays, int maxSteps, boolean swims) {
        double sum = 0.0D;
        for (int i = 0; i < rays; i++) {
            double a = Math.PI * 2.0D * i / rays;
            sum += freeRun(t, x, z, Math.cos(a), Math.sin(a), maxSteps, swims);
        }
        return sum / rays;
    }

    /**
     * The direction (unit x, z) with the least room to run from (x, z), or null if it is open all round. A hunter
     * coming from the opposite side drives the quarry into it.
     */
    public static double[] weakestSide(Terrain t, double x, double z, int maxSteps) {
        double best = Double.MAX_VALUE;
        double bx = 0.0D;
        double bz = 0.0D;
        double total = 0.0D;
        int rays = 12;
        for (int i = 0; i < rays; i++) {
            double a = Math.PI * 2.0D * i / rays;
            double cx = Math.cos(a);
            double cz = Math.sin(a);
            // the side's room: this ray and its two neighbours (a wall, not a single tree trunk)
            double r = freeRun(t, x, z, cx, cz, maxSteps, false) * 0.5D
                    + freeRun(t, x, z, Math.cos(a + 0.4D), Math.sin(a + 0.4D), maxSteps, false) * 0.25D
                    + freeRun(t, x, z, Math.cos(a - 0.4D), Math.sin(a - 0.4D), maxSteps, false) * 0.25D;
            total += r;
            if (r < best) {
                best = r;
                bx = cx;
                bz = cz;
            }
        }
        double mean = total / rays;
        return best < mean * 0.5D && best < maxSteps * 0.6D ? new double[] {bx, bz} : null;
    }

    /**
     * Where to run. {@code threats}: the hunters after it (at least one). {@code herd}: x, z pairs of its herd-mates
     * close by (may be null / empty). {@code swims}: water is a way out for it; {@code huntersSwim}: and none for them.
     * {@code jink}: small prey with the hunter on its heels - +1 / -1 picks the side of a sharp sidestep (0: none).
     * Returns null if nowhere is better than standing still (boxed in).
     */
    public static Choice choose(Terrain t, double px, double pz, double preySpeed, List<Threat> threats, int radius,
                                boolean swims, boolean huntersSwim, double[] herd, int jink, Random rnd) {
        if (threats.isEmpty()) return null;
        // away: from all of them, the nearest weighing most
        double ax = 0.0D;
        double az = 0.0D;
        double nearest = Double.MAX_VALUE;
        for (Threat th : threats) {
            double dx = px - th.x();
            double dz = pz - th.z();
            double d2 = Math.max(0.25D, dx * dx + dz * dz);
            nearest = Math.min(nearest, Math.sqrt(d2));
            ax += dx / d2;
            az += dz / d2;
        }
        double al = Math.sqrt(ax * ax + az * az);
        if (al < 1.0E-6D) {
            ax = 1.0D;
            az = 0.0D;
        } else {
            ax /= al;
            az /= al;
        }
        double hx = 0.0D;
        double hz = 0.0D;
        boolean hasHerd = herd != null && herd.length >= 2;
        if (hasHerd) {
            for (int i = 0; i + 1 < herd.length; i += 2) {
                hx += herd[i];
                hz += herd[i + 1];
            }
            hx /= herd.length / 2;
            hz /= herd.length / 2;
        }
        double ps = Math.max(0.05D, preySpeed);
        Choice best = null;
        int dirs = 16;
        double off = rnd.nextDouble() * Math.PI * 2.0D / dirs;
        for (int i = 0; i < dirs; i++) {
            double a = off + Math.PI * 2.0D * i / dirs;
            double dx = Math.cos(a);
            double dz = Math.sin(a);
            double run = freeRun(t, px, pz, dx, dz, radius, swims);
            if (run < 2.0D) continue;
            double len = Math.min(run, radius);
            double qx = px + dx * len;
            double qz = pz + dz * len;
            double away = dx * ax + dz * az;                      // -1..1
            // the Apollonius rule: does it get there before every hunter?
            double margin = Double.MAX_VALUE;
            for (Threat th : threats) {
                double tq = Math.hypot(qx - th.x(), qz - th.z()) / Math.max(0.05D, th.speed());
                margin = Math.min(margin, tq - len / ps);
            }
            double space = escapeSpace(t, qx, qz, 8, 10, swims);  // room to keep going from there (dead end: ~0)
            double score = 3.0D * away
                    + 3.0D * clamp(margin / 20.0D, -1.0D, 1.0D)
                    + 1.5D * (len / radius)
                    + 3.0D * (space / 10.0D);
            if (swims && !huntersSwim && t.cell((int) Math.floor(qx), (int) Math.floor(qz)) == WATER) score += 2.5D;
            if (hasHerd) {
                double hd = Math.hypot(qx - hx, qz - hz);
                score += 1.5D * Math.max(0.0D, 1.0D - hd / (radius * 1.5D));
            }
            if (jink != 0) {
                // the sidestep: ~70-100 degrees off straight away, to the chosen side - the hunter overshoots
                double side = PursuitPlanner.angleBetween(ax, az, dx, dz) * jink;
                if (side > 55.0D && side < 110.0D) score += 3.5D;
            }
            score += rnd.nextDouble() * 0.2D;
            if (best == null || score > best.score()) best = new Choice(qx, qz, score, space);
        }
        if (best != null && jink != 0) {
            // a jink is a short dash, not a long run sideways
            double dx = best.x() - px;
            double dz = best.z() - pz;
            double l = Math.hypot(dx, dz);
            double want = Math.min(l, 5.0D);
            if (l > 1.0E-3D && PursuitPlanner.angleBetween(ax, az, dx, dz) * jink > 50.0D) {
                best = new Choice(px + dx / l * want, pz + dz / l * want, best.score(), best.space());
            }
        }
        return best;
    }

    /**
     * The old flight, kept for comparison (the simulator): a random reachable spot in the half-plane away from the
     * hunter (vanilla's DefaultRandomPos.getPosAway), with no thought for what lies beyond it.
     */
    public static double[] naive(Terrain t, double px, double pz, double fromX, double fromZ, int radius, Random rnd) {
        double ax = px - fromX;
        double az = pz - fromZ;
        double l = Math.hypot(ax, az);
        if (l < 1.0E-6D) {
            ax = 1.0D;
            az = 0.0D;
        } else {
            ax /= l;
            az /= l;
        }
        for (int i = 0; i < 10; i++) {
            double a = rnd.nextDouble() * Math.PI * 2.0D;
            double dx = Math.cos(a);
            double dz = Math.sin(a);
            if (dx * ax + dz * az < 0.0D) continue;
            double r = 2.0D + rnd.nextDouble() * (radius - 2.0D);
            int cx = (int) Math.floor(px + dx * r);
            int cz = (int) Math.floor(pz + dz * r);
            if (passable(t, cx, cz, false)) return new double[] {cx + 0.5D, cz + 0.5D};
        }
        return null;
    }

    static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : v > hi ? hi : v;
    }
}
