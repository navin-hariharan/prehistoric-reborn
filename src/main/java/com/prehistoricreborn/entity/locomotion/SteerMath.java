package com.prehistoricreborn.entity.locomotion;

/**
 * Speed control for a body with a limited turn rate: it slows BEFORE a sharp corner so it can make it (instead of
 * overshooting and orbiting the waypoint), speeds up and slows down smoothly (a 10-ton animal doesn't reach a sprint
 * in one tick), and eases in to stop where it was going. Pure maths (SteerTest drives a simulated animal round
 * corners with it).
 */
public final class SteerMath {
    private SteerMath() {}

    /**
     * Fraction of its speed it can keep, {@code dist} blocks before a corner of {@code turnDeg} degrees, turning at
     * {@code turnRate} degrees per tick at {@code speed} blocks per tick, when the waypoint counts as reached within
     * {@code reach} blocks (0.3 .. 1).
     */
    public static float cornerFactor(double speed, float turnRate, float turnDeg, double dist, double reach) {
        if (turnDeg < 25.0F || speed <= 1.0E-4D) return 1.0F;
        double ticks = (turnDeg - 5.0F) / Math.max(1.0F, turnRate);    // (it starts the turn a touch early)
        double vmax = (dist + reach) / Math.max(1.0D, ticks);
        return (float) Math.max(0.3D, Math.min(1.0D, vmax / speed));
    }

    /** The speed one tick on: up by {@code accel} or down by {@code decel} (fractions of {@code ref}) toward the wanted one. */
    public static double ramp(double current, double wanted, double ref, float accel, float decel) {
        if (wanted > current) return Math.min(wanted, current + accel * ref);
        return Math.max(wanted, current - decel * ref);
    }

    /** Easing in to the last waypoint: the fraction of speed to keep {@code dist} blocks from it. */
    public static float arriveFactor(double dist, double speed, float decel) {
        // distance to shed the speed at this deceleration (blocks), plus a little
        double brake = 0.6D + speed * speed / Math.max(0.01D, 2.0D * decel * Math.max(speed, 0.05D)) ;
        if (dist >= brake) return 1.0F;
        return (float) Math.max(0.25D, dist / brake);
    }

    /** Signed smallest difference between two angles (degrees). */
    public static float wrap(float deg) {
        float d = deg % 360.0F;
        if (d >= 180.0F) d -= 360.0F;
        if (d < -180.0F) d += 360.0F;
        return d;
    }

    /** Heading (Minecraft yaw, degrees) of a move by (dx, dz). */
    public static float yaw(double dx, double dz) {
        return (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
    }
}
