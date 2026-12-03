package com.prehistoricreborn.entity.sound;

/**
 * Prey and sounds ({@link SoundResponse#PREY_FLEE}): which sounds frighten it, how far it runs, which way, how the herd
 * takes it up and how it calms down again. The rules, kept to plain numbers so the anim harness can test them
 * (PreyFrightTest); the entity side is entity.ai.SoundFrightGoal and the onHeard hooks of HerbivoreDinosaur and
 * SmallPetDinosaur.
 * <ul>
 *   <li><b>What frightens it</b> ({@link #frightens}): blasts (within 64 blocks), a lit fuse, something being hurt, a
 *       predator's roar or footfalls, and - close by - a player's footsteps (walking or sprinting; sneaking is silent and
 *       never heard), voices, blocks broken or placed, doors, bells and other mechanisms, a thrown or shot object
 *       landing. Never its own kind or herd, its owner's side, other animals' calls, rain or water.</li>
 *   <li><b>How far it runs</b> ({@link #fleeDistance}): from {@code min} to {@code max} blocks (config [prey]), further
 *       the closer and louder the sound was.</li>
 *   <li><b>Which way</b> ({@link #fleeDirection}): straight away from where the SOUND came from (not the way it was
 *       facing); a wall, a drop or deep water that way bends the line by 30, 60 then 90 degrees - never back toward the
 *       sound. No way out: it stays and watches.</li>
 *   <li><b>The herd</b> ({@link #herdDelay}): up to {@link #MAX_HERD} herd-mates within {@link #HERD_RADIUS} blocks run
 *       too, a few ticks apart (the nearest first) - and the alarm goes no further (they don't pass it on).</li>
 *   <li><b>Once per burst</b> ({@link State}): a stream of footsteps is one fright, not one per step; a frightening sound
 *       while it is already watching from a safe distance sends it off again (after {@link #REFLEE_TICKS}); it calms
 *       down and grazes again only after {@code calmTicks} without a new sound.</li>
 * </ul>
 */
public final class PreyFright {
    private PreyFright() {}

    /** Herd-mates within this many blocks take up the alarm. */
    public static final double HERD_RADIUS = 16.0D;
    /** At most this many herd-mates are told (the alarm is not passed on further). */
    public static final int MAX_HERD = 8;
    /** The last herd-mate sets off at most this many ticks after the first. */
    public static final int MAX_HERD_DELAY = 16;
    /** While it watches from a safe distance, a new frightening sound sends it off again - not sooner than this (ticks) after it stopped. */
    public static final int REFLEE_TICKS = 30;
    /** Two startle jumps at least this many ticks apart. */
    public static final int STARTLE_GAP = 60;
    /** The flight's bends tried in turn (degrees from straight away from the sound) - never more than 90: not toward it. */
    static final int[] BENDS = {0, 30, -30, 60, -60, 90, -90};

    /** Who made the sound, for the prey. */
    public enum Source {
        /** Nobody known (a door, a bell, a blast, a block). */
        NONE,
        /** Its own kind / herd. */
        KIN,
        /** Its owner's side, its imprinted friend. */
        FRIEND,
        /** A hunter that could take it. */
        PREDATOR,
        /** A player (or a villager, a boat...) - not its friend. */
        PLAYER,
        /** Any other creature (a plant-eater of another kind, a vanilla animal...). */
        OTHER
    }

    /** Within how many blocks a sound of this kind and volume frightens prey (0: never). */
    public static double frightRadius(SoundKind kind, float volume) {
        double v = Math.max(0.0D, Math.min(volume, 4.0F));
        return switch (kind) {
            case EXPLOSION -> 64.0D;
            case FUSE -> 16.0D;
            case THREAT -> 20.0D;
            case IMPACT -> 12.0D + 2.0D * Math.min(v, 2.0D);
            case MECHANISM -> 8.0D + 6.0D * Math.min(v, 2.0D);            // a door ~14, a bell ~20
            case NOISE, PLAYER -> 6.0D + 6.0D * Math.min(v, 2.0D);        // a block broken ~12
            case STEP -> 4.0D + 12.0D * Math.min(v, 1.0D);                // walking ~9, sprinting ~13
            case DINOSAUR, CONSPECIFIC -> 8.0D + 6.0D * v;                // footfalls ~11, a roar (4) 32
            case CREATURE -> 0.0D;
        };
    }

    /** Does this sound, {@code dist} blocks off, frighten prey? */
    public static boolean frightens(SoundKind kind, float volume, double dist, Source src) {
        if (src == Source.KIN || src == Source.FRIEND) return false;
        if (kind == SoundKind.CREATURE) return false;
        // another (harmless) creature: only a real alarm - its footsteps and calls are nothing to run from
        if (src == Source.OTHER && kind != SoundKind.EXPLOSION && kind != SoundKind.FUSE && kind != SoundKind.THREAT) return false;
        // a dinosaur's voice / steps matter only when it is a hunter
        if ((kind == SoundKind.DINOSAUR || kind == SoundKind.CONSPECIFIC) && src != Source.PREDATOR) return false;
        return dist <= frightRadius(kind, volume);
    }

    /** How far it runs (blocks): {@code min}..{@code max}, further the closer and the louder the sound. */
    public static double fleeDistance(SoundKind kind, float volume, double dist, double min, double max) {
        double r = frightRadius(kind, volume);
        if (r <= 0.0D) return 0.0D;
        double near = clamp(1.0D - dist / r, 0.0D, 1.0D);
        double loud = clamp(volume / 4.0D, 0.0D, 1.0D);
        double t = clamp(0.25D + 0.55D * near + 0.2D * loud, 0.0D, 1.0D);
        return min + (Math.max(min, max) - min) * t;
    }

    /** Is the way out in this direction (unit x, z) blocked - a wall, a drop, deep water? */
    @FunctionalInterface
    public interface Blocked {
        boolean blocked(double dx, double dz);
    }

    /**
     * The way to run (unit {x, z}) for a listener at {@code lx, lz} from a sound at {@code sx, sz}: straight away from the
     * sound, bent up to 90 degrees round anything {@code blocked}; null if every way is blocked (it holds its ground).
     * A sound right on top of it ({@code < 0.5} blocks): the way it faces ({@code yawDeg}, Minecraft yaw) is "away".
     */
    public static double[] fleeDirection(double lx, double lz, double sx, double sz, float yawDeg, Blocked blocked) {
        double ax = lx - sx;
        double az = lz - sz;
        double len = Math.sqrt(ax * ax + az * az);
        if (len < 0.5D) {
            double yaw = Math.toRadians(yawDeg);
            ax = -Math.sin(yaw);
            az = Math.cos(yaw);
        } else {
            ax /= len;
            az /= len;
        }
        for (int bend : BENDS) {
            double a = Math.toRadians(bend);
            double c = Math.cos(a);
            double s = Math.sin(a);
            double dx = ax * c - az * s;
            double dz = ax * s + az * c;
            if (!blocked.blocked(dx, dz)) return new double[] {dx, dz};
        }
        return null;
    }

    /** Ticks after the first alarm the {@code index}-th herd-mate (0 = the nearest), {@code dist} blocks off, sets off. */
    public static int herdDelay(int index, double dist) {
        return Math.min(MAX_HERD_DELAY, 3 + 2 * Math.max(0, index) + (int) (Math.max(0.0D, dist) / 4.0D));
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    /** One animal's fright (server thread; game time in ticks). */
    public static final class State {
        public enum Phase {
            /** Grazing, nothing heard. */
            CALM,
            /** Told by the herd: sets off in a moment. */
            PENDING,
            /** Running away from the sound. */
            RUN,
            /** At a safe distance: turned round, watching where the sound came from. */
            WATCH
        }

        private static final long NEVER = Long.MIN_VALUE / 4;

        private Phase phase = Phase.CALM;
        private double sx;
        private double sy;
        private double sz;
        private double runDist;
        private long startAt = NEVER;
        private long watchSince = NEVER;
        private long quietSince = NEVER;
        private long lastStartle = NEVER;
        /** Its alarm calls: at most once per cooldown, herd-mates taking turns. */
        public final NoiseCallGate calls = new NoiseCallGate();

        /**
         * A frightening sound at {@code x, y, z}: true if this starts a NEW flight ({@code dist} blocks, after
         * {@code delay} ticks) - false while it is already off (the newest sound steers it, the run gets no shorter) or
         * it has only just stopped to watch.
         */
        public boolean fright(long now, double x, double y, double z, double dist, int delay) {
            this.quietSince = now;
            Phase p = this.phase(now);
            boolean fresh = p == Phase.CALM || p == Phase.WATCH && now - this.watchSince >= REFLEE_TICKS;
            this.sx = x;
            this.sy = y;
            this.sz = z;
            if (!fresh) {
                if (p == Phase.RUN || p == Phase.PENDING) this.runDist = Math.max(this.runDist, dist);
                return false;
            }
            this.runDist = dist;
            this.startAt = now + Math.max(0, delay);
            this.phase = delay > 0 ? Phase.PENDING : Phase.RUN;
            return true;
        }

        /** A sound that doesn't frighten it: while it is on edge it still keeps it watching (no calming down yet). */
        public void heard(long now) {
            if (this.phase != Phase.CALM) this.quietSince = now;
        }

        public Phase phase(long now) {
            if (this.phase == Phase.PENDING && now >= this.startAt) this.phase = Phase.RUN;
            return this.phase;
        }

        /** Game time of the last sound it heard while on edge (or of the fright itself). */
        public long lastHeard() {
            return this.quietSince;
        }

        public boolean isActive() {
            return this.phase != Phase.CALM;
        }

        /** Far enough (or as far as it could get): turn and watch. */
        public void arrived(long now) {
            if (this.phase == Phase.RUN || this.phase == Phase.PENDING) {
                this.phase = Phase.WATCH;
                this.watchSince = now;
                this.quietSince = Math.max(this.quietSince, now);
            }
        }

        /** Watching, and nothing heard for {@code calmTicks}: it calms down. */
        public boolean calmed(long now, int calmTicks) {
            return this.phase == Phase.WATCH && now - this.quietSince >= calmTicks;
        }

        public void calm() {
            this.phase = Phase.CALM;
        }

        /** The startle jump: once per {@link #STARTLE_GAP} at most. */
        public boolean mayStartle(long now) {
            if (now - this.lastStartle < STARTLE_GAP) return false;
            this.lastStartle = now;
            return true;
        }

        public double sourceX() {
            return this.sx;
        }

        public double sourceY() {
            return this.sy;
        }

        public double sourceZ() {
            return this.sz;
        }

        public double runDistance() {
            return this.runDist;
        }
    }
}
