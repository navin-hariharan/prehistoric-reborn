package com.prehistoricreborn.entity.locomotion;

/**
 * How one animal gets about on the ground: its body (the hitbox it must fit through gaps with), how high it steps,
 * how far it drops, whether - and how far - it leaps gaps and hops up ledges, whether it crashes through plants, how
 * fast it turns and accelerates. Pure data; {@code GaitTable} picks one per species (by size and build) and
 * {@link GroundPlanner} / the movement layer read it.
 * <p>
 * Builds (the user's choice "by size and build"):
 * <ul>
 *   <li>{@link Build#AGILE}: raptors, the small bipeds, the Smilodon - fox-like leaps across 2-4 block gaps and
 *       hops up 2-block ledges, safe drops of 4-6 blocks, tight turns;</li>
 *   <li>{@link Build#STRIDER}: the big theropods - a 1.5-block step, a long stride over 1-block gaps, no leaps;</li>
 *   <li>{@link Build#HADROSAUR}: the duck-bills - stride over a 1-block gap, otherwise walk round;</li>
 *   <li>{@link Build#HEAVY}: sauropods and heavy quadrupeds - never leave the ground, walk round gaps;</li>
 *   <li>{@link Build#FLIER}: pterosaurs on foot (they fly over gaps instead).</li>
 * </ul>
 */
public final class Gait {
    public enum Build { AGILE, STRIDER, HADROSAUR, HEAVY, FLIER }

    public final Build build;
    /** Hitbox width and height (blocks). */
    public final double width, bodyHeight;
    /** The footprint in whole cells: (int) (width + 1) - the same as vanilla's Path#getEntityPosAtNode. */
    public final int window;
    /** Highest step up taken without a jump (the STEP_HEIGHT attribute). */
    public final double stepUp;
    /** Deepest drop it walks off on purpose (blocks). */
    public final int safeDrop;
    /** Widest gap it leaps (blocks of gap between take-off and landing cell); 0 = never leaps. */
    public final int leapGap;
    /** Highest ledge a leap / hop reaches (blocks above the take-off floor). */
    public final double leapUp;
    /** Widest gap it simply strides over (0 = none; a body three cells wide bridges a 1-block gap anyway). */
    public final int strideGap;
    /** Plows through leaves and plants (mobGriefing permitting). */
    public final boolean crashes;
    public final boolean opensDoors, passesDoors;
    /** Extra cost per node of swimming (< 0 = never swims through deep water on a path) and of wading. */
    public final double swimCost, wadeCost;
    /** Water this deep or less (blocks) is waded, not swum. */
    public final double wadeDepth;
    /** Extra cost per node next to / on fire and hurting floors (< 0 = never). */
    public final double fireCost;
    /** Leap launch limits (blocks per tick). */
    public final double maxVh, maxVy;
    /** Anticipation crouch and landing absorb (ticks). */
    public final int crouchTicks, landTicks;
    /** Turn rates (degrees per tick) walking, running and charging. */
    public final float turnWalk, turnRun, turnCharge;
    /** Fraction of the wanted speed gained / shed per tick. */
    public final float accel, decel;

    private Gait(Builder b) {
        this.build = b.build;
        this.width = b.width;
        this.bodyHeight = b.height;
        this.window = Math.max(1, (int) (b.width + 1.0D));
        this.stepUp = b.stepUp;
        this.safeDrop = b.safeDrop;
        this.leapGap = b.leapGap;
        this.leapUp = Math.max(b.leapUp, b.stepUp);
        this.strideGap = b.strideGap;
        this.crashes = b.crashes;
        this.opensDoors = b.opensDoors;
        this.passesDoors = b.passesDoors;
        this.swimCost = b.swimCost;
        this.wadeCost = b.wadeCost;
        this.wadeDepth = b.wadeDepth < 0.0D ? Math.max(0.5D, b.height * 0.55D) : b.wadeDepth;
        this.fireCost = b.fireCost;
        this.maxVh = b.maxVh;
        this.maxVy = b.maxVy;
        this.crouchTicks = b.crouchTicks;
        this.landTicks = b.landTicks;
        this.turnWalk = b.turnWalk;
        this.turnRun = b.turnRun;
        this.turnCharge = b.turnCharge;
        this.accel = b.accel;
        this.decel = b.decel;
    }

    /** The same gait for a taller body (its head rides above its hitbox). */
    public Gait withHeight(double height) {
        return this.toBuilder().height(height).build();
    }

    /** Leaps gaps / hops ledges (fox-like). */
    public boolean leaps() {
        return this.leapGap > 0 || this.leapUp > this.stepUp + 0.01D;
    }

    /** Body cells high (rounded up). */
    public int cellsHigh() {
        return Math.max(1, (int) Math.ceil(this.bodyHeight - 1.0E-3D));
    }

    public Builder toBuilder() {
        Builder b = new Builder(this.build, this.width, this.bodyHeight);
        b.stepUp = this.stepUp;
        b.safeDrop = this.safeDrop;
        b.leapGap = this.leapGap;
        b.leapUp = this.leapUp;
        b.strideGap = this.strideGap;
        b.crashes = this.crashes;
        b.opensDoors = this.opensDoors;
        b.passesDoors = this.passesDoors;
        b.swimCost = this.swimCost;
        b.wadeCost = this.wadeCost;
        b.wadeDepth = this.wadeDepth;
        b.fireCost = this.fireCost;
        b.maxVh = this.maxVh;
        b.maxVy = this.maxVy;
        b.crouchTicks = this.crouchTicks;
        b.landTicks = this.landTicks;
        b.turnWalk = this.turnWalk;
        b.turnRun = this.turnRun;
        b.turnCharge = this.turnCharge;
        b.accel = this.accel;
        b.decel = this.decel;
        return b;
    }

    @Override
    public String toString() {
        return this.build + "[w=" + this.width + " h=" + this.bodyHeight + " win=" + this.window + " step=" + this.stepUp + " drop="
                + this.safeDrop + " leap=" + this.leapGap + "/" + this.leapUp + " stride=" + this.strideGap + (this.crashes ? " crash" : "") + "]";
    }

    /** Sensible defaults for a build at this size; then adjust. */
    public static Builder builder(Build build, double width, double height) {
        Builder b = new Builder(build, width, height);
        switch (build) {
            case AGILE -> {
                b.stepUp = 1.0D; b.safeDrop = 5; b.leapGap = 3; b.leapUp = 2.0D; b.maxVh = 0.95D; b.maxVy = 0.78D;
                b.crouchTicks = 4; b.landTicks = 4; b.turnWalk = 28.0F; b.turnRun = 20.0F; b.turnCharge = 14.0F; b.accel = 0.22F; b.decel = 0.35F;
            }
            case STRIDER -> {
                b.stepUp = 1.5D; b.safeDrop = 4; b.strideGap = 1; b.crashes = true; b.maxVh = 0.6D; b.maxVy = 0.42D;
                b.crouchTicks = 0; b.landTicks = 6; b.turnWalk = 14.0F; b.turnRun = 8.5F; b.turnCharge = 5.0F; b.accel = 0.06F; b.decel = 0.12F;
            }
            case HADROSAUR -> {
                b.stepUp = 1.25D; b.safeDrop = 3; b.strideGap = 1; b.crashes = true; b.maxVh = 0.55D; b.maxVy = 0.4D;
                b.crouchTicks = 0; b.landTicks = 6; b.turnWalk = 14.0F; b.turnRun = 9.0F; b.turnCharge = 6.0F; b.accel = 0.07F; b.decel = 0.13F;
            }
            case HEAVY -> {
                b.stepUp = 1.25D; b.safeDrop = 3; b.crashes = true; b.maxVh = 0.4D; b.maxVy = 0.3D;
                b.crouchTicks = 0; b.landTicks = 8; b.turnWalk = 12.0F; b.turnRun = 8.0F; b.turnCharge = 5.0F; b.accel = 0.05F; b.decel = 0.1F;
            }
            case FLIER -> {
                b.stepUp = 1.0D; b.safeDrop = 8; b.maxVh = 0.5D; b.maxVy = 0.4D;
                b.crouchTicks = 0; b.landTicks = 4; b.turnWalk = 16.0F; b.turnRun = 12.0F; b.turnCharge = 8.0F; b.accel = 0.15F; b.decel = 0.25F;
            }
        }
        return b;
    }

    public static final class Builder {
        final Build build;
        final double width;
        double height;
        double stepUp = 1.0D, leapUp, wadeDepth = -1.0D, fireCost = 8.0D, swimCost = 8.0D, wadeCost = 1.0D, maxVh = 0.5D, maxVy = 0.42D;
        int safeDrop = 3, leapGap, strideGap, crouchTicks, landTicks = 4;
        boolean crashes, opensDoors, passesDoors = true;
        float turnWalk = 14.0F, turnRun = 8.5F, turnCharge = 5.0F, accel = 0.1F, decel = 0.2F;

        Builder(Build build, double width, double height) {
            this.build = build;
            this.width = width;
            this.height = height;
        }

        public Builder height(double v) { this.height = v; this.wadeDepth = -1.0D; return this; }
        public Builder stepUp(double v) { this.stepUp = v; return this; }
        public Builder safeDrop(int v) { this.safeDrop = Math.max(1, v); return this; }
        public Builder leap(int gap, double up) { this.leapGap = gap; this.leapUp = up; return this; }
        public Builder stride(int gap) { this.strideGap = gap; return this; }
        public Builder crashes(boolean v) { this.crashes = v; return this; }
        public Builder doors(boolean pass, boolean open) { this.passesDoors = pass; this.opensDoors = open; return this; }
        public Builder water(double swim, double wade) { this.swimCost = swim; this.wadeCost = wade; return this; }
        public Builder wadeDepth(double v) { this.wadeDepth = v; return this; }
        public Builder fire(double v) { this.fireCost = v; return this; }
        public Builder launch(double vh, double vy) { this.maxVh = vh; this.maxVy = vy; return this; }
        public Builder timing(int crouch, int land) { this.crouchTicks = crouch; this.landTicks = land; return this; }
        public Builder turns(float walk, float run, float charge) { this.turnWalk = walk; this.turnRun = run; this.turnCharge = charge; return this; }
        public Builder accel(float up, float down) { this.accel = up; this.decel = down; return this; }

        public Gait build() {
            return new Gait(this);
        }
    }
}
