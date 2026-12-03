package com.prehistoricreborn.entity.ai;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Stealth and awareness: does a hunter's quarry know the hunter is there? Pure Java (no Minecraft classes), so the
 * harness {@code tools/stealth_check} tests it as it is; IndominusRex supplies the eyes, the look direction, the points
 * of its body and the block ray test ({@link Occlusion}).
 * <ul>
 *   <li><b>Seeing</b> ({@link #seesAny}): the hunter is within the viewer's range, at least one point of its body (head,
 *       body, top) lies inside the viewer's view cone around its look direction, and the line from the viewer's eyes to
 *       that point is clear. The cheap tests (range, cone) come first; rays are cast only for the points that pass, and
 *       the first clear one ends the test.</li>
 *   <li><b>Memory</b> ({@link Memory}): the hunter remembers, per quarry, the last moment the quarry saw it (or
 *       otherwise knew of it: it was attacked, heard a roar, was charged at). The quarry is AWARE until
 *       {@code forgetTicks} after that moment; then the hunter may stalk it again.</li>
 * </ul>
 */
public final class StealthRules {
    private StealthRules() {}

    /** A player's field of view around where they look (degrees, half-angle). */
    public static final double PLAYER_VIEW_HALF_ANGLE = 60.0D;
    /** Prey animals: eyes on the sides of the head - a wide field of view (only straight behind is blind). */
    public static final double ANIMAL_VIEW_HALF_ANGLE = 120.0D;
    /** A fully camouflaged hunter is made out only when looked at straight on ... */
    public static final double CAMO_VIEW_HALF_ANGLE = 20.0D;
    /** ... and not from far away. */
    public static final double CAMO_MAX_RANGE = 40.0D;
    /** Closer than this (plus half the hunter's width) the quarry hears / feels it, seen or not. */
    public static final double CLOSE_SENSE = 2.5D;

    /** Is the straight line between two points clear of blocks? (the game's ray cast; a lambda in the harness) */
    @FunctionalInterface
    public interface Occlusion {
        boolean clear(double fx, double fy, double fz, double tx, double ty, double tz);
    }

    /**
     * Is direction {@code d} within {@code halfAngleDeg} of the look direction {@code l}? (neither needs to be normalised;
     * a zero-length {@code d} - the point is at the eye - counts as inside; 180 degrees or more sees everything)
     */
    public static boolean inCone(double lx, double ly, double lz, double dx, double dy, double dz, double halfAngleDeg) {
        if (halfAngleDeg >= 180.0D) return true;
        double dd = dx * dx + dy * dy + dz * dz;
        if (dd < 1.0E-8D) return true;
        double ll = lx * lx + ly * ly + lz * lz;
        if (ll < 1.0E-8D) return false;                                        // no look direction: sees nothing
        double dot = lx * dx + ly * dy + lz * dz;
        double cos = Math.cos(Math.toRadians(Math.max(0.0D, halfAngleDeg)));
        // dot / (|l||d|) >= cos, without the square roots where the signs allow it
        if (cos >= 0.0D) {
            return dot >= 0.0D && dot * dot >= cos * cos * ll * dd;
        }
        return dot >= 0.0D || dot * dot <= cos * cos * ll * dd;
    }

    /**
     * Does a viewer at the eye position {@code e}, looking along {@code l}, see any of the {@code points} (x, y, z
     * triples, in the order to try them)? Within {@code range}, inside the cone, with a clear line. Points beyond the
     * range or outside the cone cost no ray.
     */
    public static boolean seesAny(double ex, double ey, double ez, double lx, double ly, double lz, double[] points,
                                  double range, double halfAngleDeg, Occlusion occlusion) {
        if (range <= 0.0D || points == null) return false;
        double r2 = range * range;
        int n = points.length / 3;
        boolean[] candidate = new boolean[n];
        boolean any = false;
        for (int i = 0; i < n; i++) {
            double dx = points[i * 3] - ex, dy = points[i * 3 + 1] - ey, dz = points[i * 3 + 2] - ez;
            if (dx * dx + dy * dy + dz * dz > r2) continue;
            if (!inCone(lx, ly, lz, dx, dy, dz, halfAngleDeg)) continue;
            candidate[i] = true;
            any = true;
        }
        if (!any) return false;
        for (int i = 0; i < n; i++) {
            if (candidate[i] && occlusion.clear(ex, ey, ez, points[i * 3], points[i * 3 + 1], points[i * 3 + 2])) return true;
        }
        return false;
    }

    /**
     * How far a viewer makes out a hunter of this height: big animals from far off, small ones only close. In the dark
     * (light 0..15 at the hunter) the range shrinks, unless the viewer sees in the dark.
     *
     * @param base       range for a 1-block-tall hunter in full light
     * @param perBlock   extra range per block of the hunter's height
     * @param max        the most (render distance, as it were)
     */
    public static double sightRange(double base, double perBlock, double max, double hunterHeight, int light, boolean seesInDark) {
        double r = Math.min(max, base + perBlock * Math.max(0.0D, hunterHeight));
        if (!seesInDark) r *= 0.4D + 0.6D * Math.max(0, Math.min(15, light)) / 15.0D;
        return r;
    }

    /** Ticks from seconds (the config's stealthForgetSeconds). */
    public static long forgetTicks(double seconds) {
        return Math.max(0L, Math.round(seconds * 20.0D));
    }

    /**
     * Per quarry (by entity id): the last game tick it saw the hunter (or otherwise knew of it). Bounded: the oldest
     * entries are dropped when it would grow past {@link #MAX_ENTRIES}.
     */
    public static final class Memory {
        public static final int MAX_ENTRIES = 32;
        private final Map<Integer, Long> lastSeen = new HashMap<>();

        /** The quarry sees (or knows of) the hunter at tick {@code now}. */
        public void saw(int id, long now) {
            Long old = this.lastSeen.get(id);
            if (old == null && this.lastSeen.size() >= MAX_ENTRIES) this.dropOldest();
            if (old == null || now > old) this.lastSeen.put(id, now);
        }

        /** Does the quarry know the hunter is there: it saw it at most {@code forgetTicks} ago? */
        public boolean aware(int id, long now, long forgetTicks) {
            Long t = this.lastSeen.get(id);
            return t != null && now - t <= forgetTicks;
        }

        /** Ticks since the quarry last saw it (Long.MAX_VALUE: never). */
        public long sinceSeen(int id, long now) {
            Long t = this.lastSeen.get(id);
            return t == null ? Long.MAX_VALUE : Math.max(0L, now - t);
        }

        public void forget(int id) {
            this.lastSeen.remove(id);
        }

        /** Drop what has been forgotten anyway. */
        public void prune(long now, long forgetTicks) {
            Iterator<Map.Entry<Integer, Long>> it = this.lastSeen.entrySet().iterator();
            while (it.hasNext()) {
                if (now - it.next().getValue() > forgetTicks) it.remove();
            }
        }

        public int size() {
            return this.lastSeen.size();
        }

        private void dropOldest() {
            Integer oldest = null;
            long t = Long.MAX_VALUE;
            for (Map.Entry<Integer, Long> e : this.lastSeen.entrySet()) {
                if (e.getValue() < t) {
                    t = e.getValue();
                    oldest = e.getKey();
                }
            }
            if (oldest != null) this.lastSeen.remove(oldest);
        }
    }

    /**
     * The small hunters' rule (Compsognathus, Microraptor, Dimorphodon): a player is attacked only by a group, or when
     * weak - hurt to {@code hurtFraction} of their health or less, or asleep. Otherwise they skulk and follow.
     */
    public static boolean smallHunterAttacks(int groupSize, int packSize, float health, float maxHealth, float hurtFraction,
                                             boolean asleep) {
        if (asleep) return true;
        if (groupSize >= Math.max(1, packSize)) return true;
        return maxHealth > 0.0F && health <= maxHealth * hurtFraction;
    }
}
