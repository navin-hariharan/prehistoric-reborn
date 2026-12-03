package com.prehistoricreborn.entity.locomotion;

/**
 * Ballistics of a leap in Minecraft's own physics, so a launch velocity lands the animal exactly on the cell it aimed
 * at. A living entity in the air, with no input, each tick: moves by its velocity, then {@code vy = (vy - 0.08) * 0.98},
 * {@code vx, vz *= 0.91} (LivingEntity#travel). The launch is set during the server AI step, before travel, so the
 * first move already uses it.
 * <p>
 * Pure maths (the harness checks the landings: LeapTest).
 */
public final class LeapMath {
    private LeapMath() {}

    public static final double GRAVITY = 0.08D, DRAG_Y = 0.98D, DRAG_H = 0.91D;

    /**
     * A launch: horizontal speed along the leap direction and vertical speed (blocks per tick), the ticks until it
     * comes down on the landing height, and the apex above the take-off.
     */
    public record Launch(double vh, double vy, int ticks, double apex, int delay) {
        public Launch(double vh, double vy, int ticks, double apex) {
            this(vh, vy, ticks, apex, 0);
        }
    }

    /** Horizontal distance covered in {@code t} ticks from speed {@code vh}. */
    public static double horizontal(double vh, int t) {
        return vh * (1.0D - Math.pow(DRAG_H, t)) / (1.0D - DRAG_H);
    }

    /** Height (relative to take-off) after {@code t} ticks from vertical speed {@code vy}. */
    public static double height(double vy, int t) {
        double y = 0.0D;
        double v = vy;
        for (int i = 0; i < t; i++) {
            y += v;
            v = (v - GRAVITY) * DRAG_Y;
        }
        return y;
    }

    /** Vertical speed after {@code t} ticks. */
    public static double vyAfter(double vy, int t) {
        double v = vy;
        for (int i = 0; i < t; i++) v = (v - GRAVITY) * DRAG_Y;
        return v;
    }

    /** Highest point of the arc above the take-off. */
    public static double apex(double vy) {
        double y = 0.0D, best = 0.0D, v = vy;
        for (int i = 0; i < 200 && v > -1.0E-9D; i++) {
            y += v;
            best = Math.max(best, y);
            v = (v - GRAVITY) * DRAG_Y;
        }
        return best;
    }

    /**
     * The launch that covers {@code dist} horizontally and comes down (descending) at {@code dy} relative to the
     * take-off, rising at least {@code minApex} above the take-off, within the speed limits; null if none can.
     * Prefers the flattest (fastest) arc that clears {@code minApex}.
     */
    public static Launch solve(double dist, double dy, double minApex, double maxVh, double maxVy) {
        return solve(dist, dy, minApex, maxVh, maxVy, false);
    }

    /**
     * As {@link #solve(double, double, double, double, double)}; with {@code climb} the animal springs UP first and
     * only drives forward once its feet are above the ledge ({@link Launch#delay} ticks after take-off) - the way a fox
     * or a cat gets onto a wall top without hitting its face.
     */
    public static Launch solve(double dist, double dy, double minApex, double maxVh, double maxVy, boolean climb) {
        for (int t = 3; t <= 48; t++) {
            double sumH0 = (1.0D - Math.pow(DRAG_H, t)) / (1.0D - DRAG_H);
            if (!climb && dist / sumH0 > maxVh + 1.0E-9D) continue;
            // y(t) = vy * A - B, both linear in vy: A = sum 0.98^k, B = the gravity part
            double a = 0.0D, b = 0.0D, pow = 1.0D, gsum = 0.0D;
            for (int k = 0; k < t; k++) {
                a += pow;
                b += gsum;
                pow *= DRAG_Y;
                gsum = (gsum + GRAVITY) * DRAG_Y;
            }
            double vy = (dy + b) / a;
            if (vy > maxVy + 1.0E-9D) return null;               // longer flights only need more lift
            if (vy < 0.0D) continue;                             // (a drop: still leave the ground a little)
            if (vyAfter(vy, t - 1) >= 0.0D) continue;            // must be coming down when it lands
            double apex = apex(vy);
            if (apex + 1.0E-6D < minApex) continue;
            int delay = 0;
            if (climb) {
                while (delay < t - 2 && height(vy, delay) < dy + 0.12D) delay++;
                if (height(vy, delay) < dy + 0.12D) continue;
            }
            double vh = dist / ((1.0D - Math.pow(DRAG_H, t - delay)) / (1.0D - DRAG_H));
            if (vh > maxVh + 1.0E-9D) continue;
            return new Launch(vh, vy, t, apex, delay);
        }
        return null;
    }

    /** Position along the leap (distance, height) at tick {@code t} (t = 0: take-off). */
    public static double[] at(Launch l, double t) {
        int i = (int) Math.floor(t);
        double f = t - i;
        double h0 = horizontal(l.vh, Math.max(0, i - l.delay)), h1 = horizontal(l.vh, Math.max(0, i + 1 - l.delay));
        double y0 = height(l.vy, i), y1 = height(l.vy, i + 1);
        return new double[] {h0 + (h1 - h0) * f, y0 + (y1 - y0) * f};
    }
}
