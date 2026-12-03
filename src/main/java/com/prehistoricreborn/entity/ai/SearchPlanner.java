package com.prehistoricreborn.entity.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lost its quarry: where to look, in order. Pure Java (the world is seen through {@link Cover}), shared with the
 * harness simulator (HuntSimTest).
 * <ol>
 *   <li>where it was last seen;</li>
 *   <li>further along the way it was running (a fleeing animal keeps going - for a while);</li>
 *   <li>the likely hiding places round there: behind trunks and rocks, in thickets, under overhangs, in doorways -
 *       the best cover first, preferring the direction it was heading;</li>
 *   <li>then a widening circle round the last sighting.</li>
 * </ol>
 * Between points the alert goal sniffs and sweeps its head round (its view cone scans the area) and listens.
 */
public final class SearchPlanner {
    private SearchPlanner() {}

    /** How good a place to hide (x, z) is (0: open ground, ~1: thick cover); NaN or below 0: not a place to stand. */
    @FunctionalInterface
    public interface Cover {
        double score(int x, int z);
    }

    /**
     * Up to {@code maxPoints} search points (x, z pairs), first to last. {@code vx, vz}: the quarry's velocity when last
     * seen (blocks / tick); {@code lostTicks}: how long ago that was.
     */
    public static List<double[]> plan(double lx, double lz, double vx, double vz, int lostTicks, Cover cover, int maxPoints, Random rnd) {
        List<double[]> out = new ArrayList<>();
        out.add(new double[] {lx, lz});
        double sp = Math.hypot(vx, vz);
        boolean moving = sp > 0.02D;
        double dx = moving ? vx / sp : 0.0D;
        double dz = moving ? vz / sp : 0.0D;
        // where it was heading: as far as it could have got, but it slows (it went to ground somewhere)
        double cx = lx;
        double cz = lz;
        if (moving) {
            double run = Math.min(14.0D, Math.max(4.0D, sp * Math.max(20, lostTicks) * 0.7D));
            cx = lx + dx * run;
            cz = lz + dz * run;
            out.add(new double[] {cx, cz});
        }
        // the hiding places: cover near the line it took, best (and most on its way) first
        List<double[]> cand = new ArrayList<>();
        for (int i = 0; i < 48; i++) {
            boolean nearHead = i % 2 == 0;
            double bx = nearHead ? cx : lx;
            double bz = nearHead ? cz : lz;
            double a = rnd.nextDouble() * Math.PI * 2.0D;
            double r = 2.0D + rnd.nextDouble() * 9.0D;
            double px = bx + Math.cos(a) * r;
            double pz = bz + Math.sin(a) * r;
            double c = cover.score((int) Math.floor(px), (int) Math.floor(pz));
            if (Double.isNaN(c) || c < 0.0D) continue;
            double ox = px - lx;
            double oz = pz - lz;
            double ol = Math.hypot(ox, oz);
            double along = moving && ol > 1.0E-3D ? (ox * dx + oz * dz) / ol : 0.0D;
            double score = c * 3.0D + along * 1.2D - ol * 0.06D + rnd.nextDouble() * 0.2D;
            cand.add(new double[] {px, pz, score});
        }
        cand.sort((a, b) -> Double.compare(b[2], a[2]));
        for (double[] c : cand) {
            if (out.size() >= maxPoints) break;
            if (c[2] < 0.6D) break;                                // nothing worth checking any more
            if (farFromAll(out, c[0], c[1], 4.0D)) out.add(new double[] {c[0], c[1]});
        }
        // a widening circle round the last sighting, starting on the side it ran to
        double start = moving ? Math.atan2(dz, dx) : rnd.nextDouble() * Math.PI * 2.0D;
        int k = 0;
        while (out.size() < maxPoints && k < 24) {
            double a = start + k * 2.4D;                           // golden-angle steps: spread round
            double r = 6.0D + k * 1.5D;
            double px = lx + Math.cos(a) * r;
            double pz = lz + Math.sin(a) * r;
            double c = cover.score((int) Math.floor(px), (int) Math.floor(pz));
            if (!Double.isNaN(c) && c >= 0.0D && farFromAll(out, px, pz, 4.0D)) out.add(new double[] {px, pz});
            k++;
        }
        while (out.size() > maxPoints) out.remove(out.size() - 1);
        return out;
    }

    /**
     * The old search, kept for comparison (the simulator): the last known spot, then random spots 6-14 blocks
     * round it.
     */
    public static List<double[]> naive(double lx, double lz, int points, Random rnd) {
        List<double[]> out = new ArrayList<>();
        out.add(new double[] {lx, lz});
        for (int i = 0; i < points; i++) {
            double a = rnd.nextDouble() * Math.PI * 2.0D;
            double r = 6.0D + rnd.nextDouble() * 8.0D;
            out.add(new double[] {lx + Math.cos(a) * r, lz + Math.sin(a) * r});
        }
        return out;
    }

    private static boolean farFromAll(List<double[]> pts, double x, double z, double min) {
        for (double[] p : pts) if (Math.hypot(p[0] - x, p[1] - z) < min) return false;
        return true;
    }
}
