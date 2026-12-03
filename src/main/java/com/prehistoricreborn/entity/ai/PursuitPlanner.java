package com.prehistoricreborn.entity.ai;

/**
 * The geometry of a chase: where to run to catch a moving quarry, not where it is now. Pure Java (no Minecraft
 * classes) so the harness ({@code tools/anim_harness}: HuntSimTest) runs the very same code as the game.
 * <ul>
 *   <li>{@link #intercept}: the point where hunter and quarry meet if both hold their speed and the quarry its heading
 *       (leads a crossing quarry instead of following its tail; the lead fades to nothing as the gap closes, so it never
 *       overshoots a quarry it is right behind)</li>
 *   <li>{@link Track}: the quarry's velocity, smoothed from the positions the hunter SAW (no cheating: positions it
 *       didn't see are not fed in); reacts quickly to a turn, so the aim swings to cut the corner</li>
 *   <li>{@link OrbitWatch}: notices a hunter circling round a quarry that dodges at close range (a big animal's
 *       turning circle) - the hunt goal then brakes and pivots instead</li>
 *   <li>{@link #brakeFactor}: slow down for a sharp turn close to the quarry (tighter turning circle)</li>
 *   <li>{@link Style}: how a species runs its prey down (persistence, sprint, ambush burst, heavy brute)</li>
 * </ul>
 */
public final class PursuitPlanner {
    private PursuitPlanner() {}

    /** Where to aim: (x, z), after {@code t} ticks; {@code exact}: a real meeting point (false: the quarry is faster). */
    public record Intercept(double x, double z, double t, boolean exact) {}

    /**
     * Smallest {@code t >= 0} with |P + V t - H| = s t: the meeting point of a hunter at H running at {@code speed}
     * (blocks / tick) and a quarry at P moving with V. A quarry the hunter can't catch on a straight line (faster, or
     * running straight away at the same speed) is led by the time the hunter needs to cover the present gap. The lead
     * is capped at {@code maxLead} ticks (nobody predicts a quarry's line for ever).
     */
    public static Intercept intercept(double hx, double hz, double speed, double px, double pz, double vx, double vz, double maxLead) {
        double dx = px - hx;
        double dz = pz - hz;
        double s = Math.max(1.0E-3D, speed);
        double a = vx * vx + vz * vz - s * s;
        double b = 2.0D * (dx * vx + dz * vz);
        double c = dx * dx + dz * dz;
        double t = -1.0D;
        if (Math.abs(a) < 1.0E-9D) {
            if (b < 0.0D) t = -c / b;
        } else {
            double disc = b * b - 4.0D * a * c;
            if (disc >= 0.0D) {
                double sq = Math.sqrt(disc);
                double t1 = (-b - sq) / (2.0D * a);
                double t2 = (-b + sq) / (2.0D * a);
                double lo = Math.min(t1, t2);
                double hi = Math.max(t1, t2);
                t = lo >= 0.0D ? lo : hi >= 0.0D ? hi : -1.0D;
            }
        }
        boolean exact = t >= 0.0D;
        if (!exact) t = Math.sqrt(c) / s;
        t = Math.max(0.0D, Math.min(t, maxLead));
        return new Intercept(px + vx * t, pz + vz * t, t, exact);
    }

    /**
     * How far ahead (ticks) to lead a quarry {@code dist} blocks away: no lead in the last few blocks (a dodging quarry
     * up close is simply gone for; leading it there only overshoots), the full {@code maxLead} from ~16 blocks out.
     */
    public static double leadFor(double dist, double maxLead) {
        return maxLead * Math.max(0.0D, Math.min(1.0D, (dist - 4.0D) / 12.0D));
    }

    /** Signed angle (degrees, -180..180) from direction (ax, az) to (bx, bz). */
    public static double angleBetween(double ax, double az, double bx, double bz) {
        double cross = ax * bz - az * bx;
        double dot = ax * bx + az * bz;
        return Math.toDegrees(Math.atan2(cross, dot));
    }

    /**
     * Forward drive for a turn: 1 = full speed. With the aim well off to the side and close by, a running animal would
     * swing past it on its wide turning circle (the orbit); it slows to turn tighter. {@code bearingDeg}: how far the aim
     * is off its heading; {@code dist}: how far the aim is; {@code turnRadius}: its turning circle at speed.
     */
    public static double brakeFactor(double bearingDeg, double dist, double turnRadius) {
        double b = Math.abs(bearingDeg);
        // (IndominusMoveControl already eases off for turns over 35 degrees: this is only for the hairpin)
        if (b < 75.0D || dist > 4.0D * turnRadius + 4.0D) return 1.0D;
        // a point at distance d and bearing b lies inside the turning circle (unreachable without slowing) when
        // d < 2 r sin(b)
        double need = 2.0D * turnRadius * Math.sin(Math.toRadians(Math.min(90.0D, b)));
        if (b > 100.0D) need = 2.0D * turnRadius;
        if (dist >= need * 1.15D) return 1.0D;
        return Math.max(0.35D, dist / Math.max(0.5D, need * 1.15D));
    }

    /** How a species runs its prey down. */
    public enum Style {
        /** Raptors, Dilophosaurus, Compsognathus, Allosaurus, Indoraptor: keep pace for a long time, lead the quarry. */
        PURSUIT(30.0D, 0.6F, 0, true),
        /** Carnotaurus: built for speed - long straight bursts, tires quickly, commits to its line. */
        SPRINTER(40.0D, 1.4F, 0, false),
        /** Smilodon, Herrerasaurus, the spinosaurs: a short explosive rush; if it doesn't connect it breaks off. */
        AMBUSHER(24.0D, 1.6F, 220, true),
        /** The big theropods: heavy and slow to turn - they cut across to where the quarry will be. */
        BRUTE(45.0D, 1.0F, 0, false);

        /** Longest lead (ticks) it predicts the quarry's line for. */
        public final double maxLead;
        /** Stamina drawn per tick of sprinting (x the usual). */
        public final float staminaUse;
        /** Ticks of losing ground before it breaks off the chase (0: never on that account). */
        public final int giveUpLosing;
        /** Agile enough to lunge / hop the last gap. */
        public final boolean agile;

        Style(double maxLead, float staminaUse, int giveUpLosing, boolean agile) {
            this.maxLead = maxLead;
            this.staminaUse = staminaUse;
            this.giveUpLosing = giveUpLosing;
            this.agile = agile;
        }
    }

    /**
     * The quarry's position and smoothed velocity (blocks / tick), from the sightings fed in. {@link #update} once per
     * tick it is SEEN; {@link #coast} on ticks it isn't (the estimate stays, the age grows).
     */
    public static final class Track {
        private double x;
        private double z;
        private double vx;
        private double vz;
        private boolean has;
        private int age;
        /** How sharply it is turning right now (degrees between the new step and the smoothed heading). */
        private double turn;

        public void reset() {
            this.has = false;
            this.vx = this.vz = 0.0D;
            this.age = 0;
            this.turn = 0.0D;
        }

        /** A new sighting. {@code alpha}: 0..1, how fast the estimate follows (0.3: a turn shows within ~3 ticks). */
        public void update(double nx, double nz, double alpha) {
            if (!this.has || this.age > 40) {
                boolean had = this.has;
                this.x = nx;
                this.z = nz;
                this.has = true;
                if (!had) {
                    this.vx = this.vz = 0.0D;
                }
                this.age = 0;
                return;
            }
            int steps = Math.max(1, this.age + 1);
            double ivx = (nx - this.x) / steps;
            double ivz = (nz - this.z) / steps;
            if (ivx * ivx + ivz * ivz > 4.0D) {             // teleported / knocked far: start again
                this.x = nx;
                this.z = nz;
                this.vx = this.vz = 0.0D;
                this.age = 0;
                return;
            }
            double sp = Math.sqrt(this.vx * this.vx + this.vz * this.vz);
            double isp = Math.sqrt(ivx * ivx + ivz * ivz);
            this.turn = sp > 0.03D && isp > 0.03D ? Math.abs(angleBetween(this.vx, this.vz, ivx, ivz)) : 0.0D;
            // a sharp turn: follow the new heading at once (cut the corner), keep the smoothed speed
            double a = this.turn > 35.0D ? Math.max(alpha, 0.6D) : alpha;
            this.vx += a * (ivx - this.vx);
            this.vz += a * (ivz - this.vz);
            this.x = nx;
            this.z = nz;
            this.age = 0;
        }

        /** Not seen this tick. */
        public void coast() {
            if (this.has) this.age++;
        }

        public boolean has() {
            return this.has;
        }

        public double x() {
            return this.x;
        }

        public double z() {
            return this.z;
        }

        public double vx() {
            return this.vx;
        }

        public double vz() {
            return this.vz;
        }

        /**
         * Dead reckoning: where the quarry should be {@code ticks} after it was last seen, if it kept running the same
         * way (it slows down in the estimate: it may have stopped to hide).
         */
        public double[] predict(int ticks, int cap) {
            double t = Math.min(ticks, cap);
            double eff = t * (1.0D - 0.5D * t / Math.max(1.0D, cap));   // ease out: a quarry out of sight soon stops
            return new double[] {this.x + this.vx * eff, this.z + this.vz * eff};
        }
    }

    /**
     * Notices circling: the hunter stays close to the quarry (within {@code range}) but keeps sweeping round it
     * without closing in. {@link #update} returns true once it has swept more than {@code limitDeg} without getting
     * closer - the hunt goal then brakes, pivots and goes straight in.
     */
    public static final class OrbitWatch {
        private boolean has;
        private double lastAngle;
        private double swept;
        private double best;
        private int orbits;

        public void reset() {
            this.has = false;
            this.swept = 0.0D;
        }

        public boolean update(double hx, double hz, double px, double pz, double range, double limitDeg) {
            double dx = hx - px;
            double dz = hz - pz;
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d > range) {
                this.has = false;
                this.swept = 0.0D;
                return false;
            }
            double ang = Math.toDegrees(Math.atan2(dz, dx));
            if (!this.has) {
                this.has = true;
                this.lastAngle = ang;
                this.best = d;
                this.swept = 0.0D;
                return false;
            }
            double step = ang - this.lastAngle;
            while (step > 180.0D) step -= 360.0D;
            while (step < -180.0D) step += 360.0D;
            this.lastAngle = ang;
            this.swept += step;
            if (d < this.best - 0.75D) {                  // real progress: forgive the sweep so far
                this.best = d;
                this.swept *= 0.3D;
            }
            if (Math.abs(this.swept) > limitDeg) {
                this.swept = 0.0D;
                this.best = d;
                this.orbits++;
                return true;
            }
            return false;
        }

        /** How many orbits it has caught itself in (the simulator's metric). */
        public int orbits() {
            return this.orbits;
        }
    }

    /**
     * The dodge round a tree trunk (a rock, a pillar): the quarry keeps the obstacle between itself and the hunter and
     * circles with it. Following it round never ends (a big animal turns wider than a player); the trick is to go
     * round the OTHER way and meet it head-on. Feed it sightings of the quarry next to an obstacle; once the quarry
     * has swept more than ~150 degrees round the same obstacle (staying within 3 blocks of it), {@link #circling} is true for a while and
     * {@link #counterAim} gives the point to run to.
     */
    public static final class CircleWatch {
        private boolean has;
        private double cx;
        private double cz;
        private double lastAng;
        private double swept;
        private int sightings;
        private int sign;
        private int hold;
        private int tricks;

        /** A sighting of the quarry at (px, pz) with the obstacle it is next to at (ox, oz) - NaN: none near. */
        public void update(double ox, double oz, double px, double pz) {
            if (Double.isNaN(ox)) {
                this.swept *= 0.9D;
                return;
            }
            if (!this.has || Math.hypot(ox - this.cx, oz - this.cz) > 1.6D) {
                this.has = true;
                this.cx = ox;
                this.cz = oz;
                this.lastAng = Math.atan2(pz - oz, px - ox);
                this.swept = 0.0D;
                this.sightings = 0;
                return;
            }
            if (Math.hypot(px - this.cx, pz - this.cz) > 3.0D) {
                this.has = false;
                return;
            }
            double a = Math.atan2(pz - this.cz, px - this.cx);
            double step = a - this.lastAng;
            while (step > Math.PI) step -= Math.PI * 2.0D;
            while (step < -Math.PI) step += Math.PI * 2.0D;
            this.lastAng = a;
            this.swept = this.swept * 0.98D + step;
            this.sightings++;
            if (Math.abs(this.swept) > Math.toRadians(150.0D)) {
                int s = this.swept > 0.0D ? 1 : -1;
                if (this.hold <= 0 || s != this.sign) this.tricks++;
                this.sign = s;
                this.hold = 40;
                this.swept = 0.0D;
            }
        }

        /** Once a tick. */
        public void tick() {
            if (this.hold > 0) this.hold--;
        }

        public boolean circling() {
            return this.hold > 0;
        }

        /** How many times it went round the other way (the simulator's metric). */
        public int tricks() {
            return this.tricks;
        }

        /** Where to run: round the obstacle against the quarry's way round, about {@code radius} out. */
        public double[] counterAim(double hx, double hz, double radius) {
            double ah = Math.atan2(hz - this.cz, hx - this.cx);
            double a = ah - this.sign * Math.toRadians(70.0D);
            return new double[] {this.cx + Math.cos(a) * radius, this.cz + Math.sin(a) * radius};
        }

        public double centreX() {
            return this.cx;
        }

        public double centreZ() {
            return this.cz;
        }
    }

    /**
     * A lunge / pounce now? The quarry is just beyond the jaws ({@code dist} between {@code min} and {@code max}),
     * in a clear line, and pulling away or sideways (one coming toward it is simply met with the jaws).
     * {@code receding}: the quarry's speed away from the hunter (blocks / tick).
     */
    public static boolean lungeWindow(double dist, double min, double max, double receding, boolean clearLine) {
        return clearLine && dist >= min && dist <= max && receding > -0.02D;
    }

    /** Re-plan the path now? The aim has moved more than a fraction of the distance to it, or the path is stale. */
    public static boolean shouldRepath(double aimMoved, double distToAim, int ticksSincePath, int maxInterval, boolean pathDone) {
        if (pathDone) return ticksSincePath >= 2;
        if (ticksSincePath >= maxInterval) return true;
        return ticksSincePath >= 3 && aimMoved > Math.max(1.25D, 0.18D * distToAim);
    }

    /** The longest it waits before re-planning: often when close (every 4 ticks), rarely when far (12). */
    public static int repathInterval(double dist) {
        return dist < 12.0D ? 4 : dist < 28.0D ? 8 : 12;
    }
}
