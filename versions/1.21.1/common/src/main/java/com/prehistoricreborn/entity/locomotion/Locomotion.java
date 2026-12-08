package com.prehistoricreborn.entity.locomotion;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * The movement layer of one dinosaur (server side): its {@link Gait}, its leaps, crashing through plants, and getting
 * itself unstuck. Reached through {@code rex.locomotion()}.
 *
 * <h2>API (for goals - hunting, fleeing, pets...)</h2>
 * <ul>
 *   <li>{@code rex.getNavigation().moveTo(...)} as always - paths now leap, stride, squeeze and crash on their own;</li>
 *   <li>{@link #canLeap()} - an agile animal, on its feet, free to leap now;</li>
 *   <li>{@link #canLeapTo(Vec3)} - a leap from here could land there (distance, height, the arc clear of blocks);</li>
 *   <li>{@link #leapAt(Vec3, Predicate)} - pounce: turn, crouch, launch, land on that spot; the predicate is asked every
 *       tick of the crouch (and just before take-off) - return false to call it off (the prey bolted out of reach);
 *       {@link #leapTo(Vec3)} is the same without a predicate. Both return false (and do nothing) if the leap can't
 *       be made;</li>
 *   <li>{@link #isLeaping()} / {@link #phase()} / {@link #cancelLeap()};</li>
 *   <li>{@link #maxLeapDistance()}, {@link #maxLeapUp()}, {@link #gait()};</li>
 *   <li>{@link #stuckLevel()} - 0 fine, 1..3 recovering, and the navigation's {@code isStuck()} after it gave up.</li>
 * </ul>
 */
public final class Locomotion {
    public enum Phase {
        NONE(0), PREP(0), CROUCH(1), AIR(2), LAND(3), STRIDE(4);

        /** Synced to the client for the animation (0 none, 1 crouch, 2 airborne, 3 landing, 4 a stride's hop). */
        public final byte sync;

        Phase(int sync) {
            this.sync = (byte) sync;
        }
    }

    private final IndominusRex rex;
    @Nullable
    private Gait gait;
    private float gaitWidth = -1.0F;
    private boolean gaitBaby;
    private int gaitTime = -1000;

    // ---- the leap in progress
    private Phase phase = Phase.NONE;
    private int phaseTicks;
    @Nullable
    private Vec3 landing;
    @Nullable
    private LeapMath.Launch launch;
    @Nullable
    private Predicate<IndominusRex> keepGoing;
    private boolean pathLeap, stride;
    private double ux, uz;
    private int leapCooldown;

    // ---- stuck recovery
    private final StuckMonitor monitor = new StuckMonitor();
    private int maneuverTicks;
    private StuckMonitor.Action maneuver = StuckMonitor.Action.NONE;
    private Vec3 maneuverTo = Vec3.ZERO;
    private int trampleTick;

    public Locomotion(IndominusRex rex) {
        this.rex = rex;
    }

    // =========================================================================================== gait & rules

    /** The gait for its current size (refreshed when it grows, or every few seconds). */
    public Gait gait() {
        boolean baby = this.rex.isBaby();
        if (this.gait == null || this.gaitWidth != this.rex.getBbWidth() || this.gaitBaby != baby || this.rex.tickCount - this.gaitTime > 200
                || this.rex.tickCount < this.gaitTime) {
            Gait g = GaitTable.of(this.rex);
            double head = this.rex.headTopAboveFeet();
            // its head rides higher than its hitbox: plan for the whole animal (leaves at head height count)
            // (theropods: a sauropod's neck browses in the canopy, it doesn't plan round it)
            if (head > g.bodyHeight + 0.3D && (g.build == Gait.Build.STRIDER || g.build == Gait.Build.AGILE)) g = g.withHeight(head - 0.3D);
            // leaping switched off in the config: no leaps or strides on its paths either
            if (!IndominusConfig.leaping() && (g.leaps() || g.strideGap > 0)) g = g.toBuilder().leap(0, 0.0D).stride(0).build();
            this.gait = g;
            this.gaitWidth = this.rex.getBbWidth();
            this.gaitBaby = baby;
            this.gaitTime = this.rex.tickCount;
        }
        return this.gait;
    }

    /** Plants may be broken through: the config, mobGriefing, a big crasher, not a hatchling. */
    public boolean crashAllowed() {
        return IndominusConfig.crashThroughPlants() && IndominusConfig.breakLeaves() && this.gait().crashes && !this.rex.isBaby()
                && !(this.rex instanceof com.prehistoricreborn.entity.marine.MarineAnimal)
                && this.rex.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** Moving with a purpose (chasing, fleeing, charging, running): plants are crashed through, not walked round. */
    public boolean purposeful() {
        if (this.rex.getTarget() != null || this.rex.isCharging() || this.rex.isFleeing() || this.rex.isRetreating()) return true;
        PathNavigation nav = this.rex.getNavigation();
        return nav.isInProgress() && this.rex.getMoveControl().getSpeedModifier() >= IndominusRex.SPEED_TROT + 0.05D;
    }

    // =========================================================================================== leap API

    public boolean canLeap() {
        return IndominusConfig.leaping() && this.gait().leaps() && this.phase == Phase.NONE && this.leapCooldown <= 0 && this.rex.onGround()
                && !this.rex.isInWater() && !this.rex.isPassenger() && !this.rex.isVehicle() && this.rex.isAlive() && !this.rex.isActionLocked();
    }

    public int maxLeapDistance() {
        return this.gait().leapGap + 1;
    }

    public double maxLeapUp() {
        return this.gait().leapUp;
    }

    public boolean isLeaping() {
        return this.phase != Phase.NONE;
    }

    public Phase phase() {
        return this.phase;
    }

    /** Could a leap from where it stands land at {@code spot} (feet position)? */
    public boolean canLeapTo(Vec3 spot) {
        if (!this.canLeap()) return false;
        return this.solve(spot) != null;
    }

    public boolean leapTo(Vec3 spot) {
        return this.leapAt(spot, null);
    }

    /**
     * Pounce on / leap to {@code spot} (feet position): turn, crouch, launch, land. {@code keepGoing} (may be null) is
     * asked every tick until take-off; false calls the leap off. Returns false if the leap can't be made from here.
     */
    public boolean leapAt(Vec3 spot, @Nullable Predicate<IndominusRex> keepGoing) {
        if (!this.canLeap()) return false;
        Vec3 land = this.solveLanding(spot);
        if (land == null) return false;
        this.begin(land, keepGoing, false, false);
        return true;
    }

    /**
     * A pounce on a quarry: leap to {@code landing} (where it will be) if a leap can get there; called off during the
     * crouch if the quarry dies, or gets more than a leap and a half away from the landing spot. The hunt goal's
     * IndominusRex#tryPounce can simply return {@code rex.locomotion().pounce(target, landing)} when this is true.
     */
    public boolean pounce(net.minecraft.world.entity.LivingEntity target, Vec3 landing) {
        double reach = this.maxLeapDistance() + 1.5D;
        return this.leapAt(landing, r -> target.isAlive() && !target.isRemoved() && target.position().distanceToSqr(landing) < reach * reach);
    }

    /** Navigation: leap / stride to the next node of the path. */
    boolean startPathLeap(Vec3 spot, boolean strideOnly) {
        if (this.phase != Phase.NONE || !this.rex.onGround() || this.rex.isPassenger()) return false;
        if (!strideOnly && !IndominusConfig.leaping()) return false;
        if (this.solve(spot) == null) return false;
        this.begin(spot, null, true, strideOnly || this.gait().crouchTicks <= 0);
        return true;
    }

    public void cancelLeap() {
        if (this.phase == Phase.PREP || this.phase == Phase.CROUCH) this.end(false);
    }

    /** The spot on the ground at {@code spot}: its floor; null if there's nowhere to land there. */
    @Nullable
    private Vec3 solveLanding(Vec3 spot) {
        Gait g = this.gait();
        McTerrain t = this.terrain();
        double floor = GroundPlanner.standFloor(t, g, Mth.floor(spot.x), Mth.floor(spot.z), spot.y, 1.0D, Math.max(2.0D, g.safeDrop));
        if (Double.isNaN(floor)) return null;
        Vec3 land = new Vec3(spot.x, floor, spot.z);
        return this.solve(land) == null ? null : land;
    }

    /** The launch from here to a landing spot (feet), or null (too far, too high, no room to land, blocked on the way). */
    @Nullable
    private LeapMath.Launch solve(Vec3 land) {
        Gait g = this.gait();
        McTerrain t = this.terrain();
        double dx = land.x - this.rex.getX(), dz = land.z - this.rex.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        double dy = land.y - this.rex.getY();
        if (dist > g.leapGap + 1.6D + g.width * 0.5D || dy > g.leapUp + 0.05D || dy < -g.safeDrop - 0.05D) {
            if (!(g.strideGap > 0 && dist <= g.strideGap + 1.5D && Math.abs(dy) <= g.stepUp)) return null;
        }
        // never into lava or the void; room for the body where it lands
        int below = t.kind(Mth.floor(land.x), Mth.floor(land.y - 0.05D), Mth.floor(land.z));
        if (Terrain.has(below, Terrain.LAVA | Terrain.HURT_FLOOR | Terrain.TRAP)) return null;
        if (!GroundPlanner.bodyFits(t, g, this.crashAllowed(), land.x, land.z, land.y)) return null;
        return GroundPlanner.leapArc(t, g, this.crashAllowed(), this.rex.getX(), this.rex.getY(), this.rex.getZ(), land.x, land.y, land.z);
    }

    private McTerrain terrain() {
        if (this.rex.getNavigation() instanceof DinoNavigation nav) {
            nav.terrain().refresh();
            return nav.terrain();
        }
        if (this.fallbackTerrain == null) this.fallbackTerrain = new McTerrain(this.rex.level());
        this.fallbackTerrain.refresh();
        return this.fallbackTerrain;
    }

    @Nullable
    private McTerrain fallbackTerrain;

    private void begin(Vec3 land, @Nullable Predicate<IndominusRex> keep, boolean fromPath, boolean strideOnly) {
        this.landing = land;
        this.keepGoing = keep;
        this.pathLeap = fromPath;
        this.stride = strideOnly;
        double dx = land.x - this.rex.getX(), dz = land.z - this.rex.getZ();
        double d = Math.max(1.0E-4D, Math.sqrt(dx * dx + dz * dz));
        this.ux = dx / d;
        this.uz = dz / d;
        this.setPhase(Phase.PREP);
        ModLog.debugThrottled(this.rex, "leap", 20, "{} {} to {} ({} blocks, {} up)", ModLog.who(this.rex), strideOnly ? "strides" : "leaps",
                ModLog.pos(land), ModLog.num(d, 1), ModLog.num(land.y - this.rex.getY(), 1));
    }

    private void setPhase(Phase p) {
        this.phase = p;
        this.phaseTicks = 0;
        Phase shown = p == Phase.PREP ? Phase.NONE : this.stride && (p == Phase.AIR || p == Phase.CROUCH) ? Phase.STRIDE : p;
        if (this.stride && p == Phase.LAND) shown = Phase.NONE;
        this.rex.setLeapPhase(shown.sync);
    }

    private void end(boolean landedOnTarget) {
        boolean wasPath = this.pathLeap;
        this.setPhase(Phase.NONE);
        this.landing = null;
        this.launch = null;
        this.keepGoing = null;
        this.pathLeap = false;
        this.leapCooldown = this.stride ? 2 : 6;
        this.stride = false;
        this.monitor.reset();
        if (wasPath && this.rex.getNavigation() instanceof DinoNavigation nav) nav.onLanded(landedOnTarget);
    }

    // =========================================================================================== server tick

    /** Once per server tick, after the navigation and before the move control (IndominusRex#customServerAiStep). */
    public void tick() {
        if (this.leapCooldown > 0) this.leapCooldown--;
        if (!this.rex.isAlive()) {
            if (this.phase != Phase.NONE) this.end(false);
            return;
        }
        if (this.phase != Phase.NONE) {
            this.tickLeap();
        } else if (this.maneuverTicks > 0) {
            this.tickManeuver();
        } else {
            this.tickDirectGap();
            if (this.phase == Phase.NONE) this.tickStuck();
        }
        if (this.phase == Phase.NONE) this.trample();
    }

    private void tickLeap() {
        Vec3 land = this.landing;
        if (land == null) {
            this.end(false);
            return;
        }
        this.phaseTicks++;
        Gait g = this.gait();
        switch (this.phase) {
            case PREP -> {
                // face the leap (an agile animal whips round), then crouch
                float want = SteerMath.yaw(land.x - this.rex.getX(), land.z - this.rex.getZ());
                float err = Math.abs(SteerMath.wrap(want - this.rex.yBodyRot));
                this.rex.turnBodyToward(land.x, land.z, g.build == Gait.Build.AGILE ? 30.0F : 12.0F);
                this.brake(0.5D);
                if (!this.stillWanted()) {
                    this.end(false);
                } else if (err < 20.0F || this.phaseTicks > 10) {
                    if (this.stride || g.crouchTicks <= 0) this.takeOff();
                    else this.setPhase(Phase.CROUCH);
                }
            }
            case CROUCH -> {
                this.brake(0.4D);
                this.rex.turnBodyToward(land.x, land.z, 20.0F);
                if (!this.stillWanted()) {
                    this.end(false);
                } else if (this.phaseTicks >= g.crouchTicks) {
                    this.takeOff();
                }
            }
            case AIR -> {
                LeapMath.Launch l = this.launch;
                if (l != null && l.delay() > 0 && this.phaseTicks == l.delay()) {
                    // a climbing hop: up first, then forward onto the ledge
                    Vec3 v = this.rex.getDeltaMovement();
                    this.rex.setDeltaMovement(this.ux * l.vh(), v.y, this.uz * l.vh());
                }
                this.faceTravel();
                if (this.phaseTicks > 1 && (this.rex.onGround() || this.rex.isInWater()) || this.phaseTicks > (l == null ? 20 : l.ticks()) + 30) {
                    if (this.stride) {
                        this.end(this.closeTo(land));
                    } else {
                        this.setPhase(Phase.LAND);
                        this.rex.playSound(SoundEvents.GENERIC_SMALL_FALL, 0.4F + 0.4F * (float) Math.min(1.0D, g.width), 0.8F + this.rex.getRandom().nextFloat() * 0.2F);
                    }
                }
            }
            case LAND -> {
                this.brake(0.35D);                                      // the legs absorb it
                if (this.phaseTicks >= g.landTicks) this.end(this.closeTo(land));
            }
            default -> this.end(false);
        }
    }

    private boolean closeTo(Vec3 land) {
        double dx = land.x - this.rex.getX(), dz = land.z - this.rex.getZ();
        return dx * dx + dz * dz < 1.2D * 1.2D && Math.abs(land.y - this.rex.getY()) < 1.2D;
    }

    private boolean stillWanted() {
        if (this.keepGoing != null && !this.keepGoing.test(this.rex)) return false;
        return this.rex.onGround() && !this.rex.isInWater();
    }

    private void takeOff() {
        Vec3 land = this.landing;
        if (land == null) {
            this.end(false);
            return;
        }
        LeapMath.Launch l = this.solve(land);
        if (l == null) {                                                // something moved into the way
            this.end(false);
            return;
        }
        double dx = land.x - this.rex.getX(), dz = land.z - this.rex.getZ();
        double d = Math.max(1.0E-4D, Math.sqrt(dx * dx + dz * dz));
        this.ux = dx / d;
        this.uz = dz / d;
        this.launch = l;
        double vh = l.delay() > 0 ? 0.0D : l.vh();
        this.rex.setDeltaMovement(this.ux * vh, l.vy(), this.uz * vh);
        this.rex.hasImpulse = true;
        this.rex.resetFallDistance();
        this.setPhase(Phase.AIR);
        if (!this.stride && this.rex.level() instanceof ServerLevel) {
            this.rex.playSound(SoundEvents.GOAT_LONG_JUMP, 0.25F + 0.25F * (float) Math.min(1.0D, this.gait().width), 1.4F - 0.3F * (float) Math.min(1.0D, this.gait().width));
        }
    }

    private void faceTravel() {
        Vec3 v = this.rex.getDeltaMovement();
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float yaw = SteerMath.yaw(v.x, v.z);
            this.rex.setYRot(yaw);
            this.rex.yBodyRot = yaw;
        }
    }

    private void brake(double keep) {
        Vec3 v = this.rex.getDeltaMovement();
        this.rex.setDeltaMovement(v.x * keep, v.y, v.z * keep);
    }

    // =========================================================================================== direct steering

    /**
     * A goal steering straight at something without a path (moveControl.setWantedPosition - a chase at close range):
     * an agile animal that runs up to a hole / a ditch / a ledge on that line leaps it instead of stopping at the edge.
     */
    private void tickDirectGap() {
        if ((this.rex.tickCount + this.rex.getId()) % 2 != 0 || this.rex.getNavigation().isInProgress() || !this.rex.getMoveControl().hasWanted()) return;
        if (!this.canLeap()) return;
        double wx = this.rex.getMoveControl().getWantedX() - this.rex.getX(), wz = this.rex.getMoveControl().getWantedZ() - this.rex.getZ();
        double d = Math.sqrt(wx * wx + wz * wz);
        if (d < 1.5D) return;
        double fx = wx / d, fz = wz / d;
        Gait g = this.gait();
        McTerrain t = this.terrain();
        // the ground just ahead of the body: is there a step it can take?
        double ahead = g.width * 0.5D + 0.6D;
        int ax = Mth.floor(this.rex.getX() + fx * ahead), az = Mth.floor(this.rex.getZ() + fz * ahead);
        double floor = GroundPlanner.standFloor(t, g, ax, az, this.rex.getY(), g.stepUp, g.stepUp);
        if (!Double.isNaN(floor)) return;                               // walkable: nothing to leap
        Vec3 land = this.leapAhead(fx, fz);
        if (land == null || land.distanceToSqr(this.rex.position()) > d * d + 4.0D) return;
        ModLog.debugThrottled(this.rex, "gap-leap", 40, "{} leaps a gap on its run", ModLog.who(this.rex));
        this.begin(land, null, false, false);
    }

    // =========================================================================================== stuck recovery

    private void tickStuck() {
        PathNavigation nav = this.rex.getNavigation();
        // (in the water too: a swimmer that has stalled against something on its way - the edge of the shallows, a bank -
        // floated there for good, its route never given up)
        boolean moving = (nav.isInProgress() || this.rex.getMoveControl().hasWanted()) && (this.rex.onGround() || this.rex.isInWater())
                && !this.rex.isActionLocked();
        double s = this.rex.getSpeed();
        double speed = 2.2D * s * s;                                    // blocks per tick at that speed (see IndominusRex)
        if (!moving || !(nav instanceof DinoNavigation)) {
            this.monitor.tick(this.rex.getX(), this.rex.getZ(), false, 0.0D, false, false, false, false);
            return;
        }
        boolean collided = this.rex.horizontalCollision || this.rex.isHeadBlocked();
        StuckMonitor.Action a = StuckMonitor.Action.NONE;
        if (collided || this.rex.tickCount % 5 == 0) {
            float yaw = this.rex.yBodyRot * Mth.DEG_TO_RAD;
            double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
            Gait g = this.gait();
            McTerrain t = this.terrain();
            double side = g.width * 0.5D + 0.9D;
            boolean left = GroundPlanner.bodyFits(t, g, this.crashAllowed(), this.rex.getX() + fz * side, this.rex.getZ() - fx * side, this.rex.getY());
            boolean right = GroundPlanner.bodyFits(t, g, this.crashAllowed(), this.rex.getX() - fz * side, this.rex.getZ() + fx * side, this.rex.getY());
            Vec3 leap = this.canLeap() ? this.leapAhead(fx, fz) : null;
            a = this.monitor.tick(this.rex.getX(), this.rex.getZ(), true, speed, collided, left, right, leap != null);
            if (a == StuckMonitor.Action.LEAP && leap != null) {
                ModLog.debugThrottled(this.rex, "unstuck", 40, "{} stuck - leaps clear", ModLog.who(this.rex));
                this.begin(leap, null, false, false);
                ((DinoNavigation) nav).forceRepath();
                return;
            }
        } else {
            a = this.monitor.tick(this.rex.getX(), this.rex.getZ(), true, speed, false, true, true, false);
        }
        if (a == StuckMonitor.Action.NONE) return;
        DinoNavigation dn = (DinoNavigation) nav;
        ModLog.debugThrottled(this.rex, "unstuck", 40, "{} stuck (level {}) - {}", ModLog.who(this.rex), this.monitor.level(), a);
        this.markObstacleAhead();
        if (a == StuckMonitor.Action.GIVE_UP) {
            dn.giveUp();
            return;
        }
        float yaw = this.rex.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        double step = Math.max(1.5D, this.gait().width + 0.8D);
        this.maneuver = a;
        switch (a) {
            case SIDESTEP_LEFT -> this.maneuverTo = this.rex.position().add(fz * step - fx * 0.5D, 0.0D, -fx * step - fz * 0.5D);
            case SIDESTEP_RIGHT -> this.maneuverTo = this.rex.position().add(-fz * step - fx * 0.5D, 0.0D, fx * step - fz * 0.5D);
            default -> this.maneuverTo = this.rex.position().add(-fx * step, 0.0D, -fz * step);
        }
        this.maneuverTicks = a == StuckMonitor.Action.BACK_UP ? 14 : 10;
        dn.forceRepath();
    }

    /** A landing spot straight ahead, past whatever it is stuck on. */
    @Nullable
    private Vec3 leapAhead(double fx, double fz) {
        Gait g = this.gait();
        McTerrain t = this.terrain();
        for (int d = 2; d <= g.leapGap + 1; d++) {
            double x = this.rex.getX() + fx * (d + g.width * 0.5D), z = this.rex.getZ() + fz * (d + g.width * 0.5D);
            double floor = GroundPlanner.standFloor(t, g, Mth.floor(x), Mth.floor(z), this.rex.getY(), g.leapUp, Math.min(g.safeDrop, 3));
            if (Double.isNaN(floor)) continue;
            Vec3 land = new Vec3(x, floor, z);
            if (this.solve(land) != null) return land;
        }
        return null;
    }

    private void tickManeuver() {
        this.maneuverTicks--;
        if (this.maneuver == StuckMonitor.Action.BACK_UP) {
            this.rex.getMoveControl().strafe(-0.55F, 0.0F);
        } else {
            this.rex.getMoveControl().setWantedPosition(this.maneuverTo.x, this.maneuverTo.y, this.maneuverTo.z, IndominusRex.SPEED_WALK);
        }
        double dx = this.maneuverTo.x - this.rex.getX(), dz = this.maneuverTo.z - this.rex.getZ();
        if (this.maneuverTicks <= 0 || dx * dx + dz * dz < 0.3D) {
            this.maneuverTicks = 0;
            this.maneuver = StuckMonitor.Action.NONE;
            this.rex.getMoveControl().setWantedPosition(this.rex.getX(), this.rex.getY(), this.rex.getZ(), 0.0D);
            if (this.rex.getNavigation() instanceof DinoNavigation nav) nav.forceRepath();
        }
    }

    public boolean isManeuvering() {
        return this.maneuverTicks > 0;
    }

    public int stuckLevel() {
        return this.monitor.level();
    }

    /** Marks the blocks in front of the body (the trunk it walked into) as obstacles for its next paths (15 s). */
    public void markObstacleAhead() {
        float yaw = this.rex.yBodyRot * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
        AABB box = this.rex.getBoundingBox().move(fx * 0.6D, 0.0D, fz * 0.6D).deflate(0.05D, 0.0D, 0.05D);
        double top = this.rex.getY() + Math.max(this.rex.getBbHeight(), this.rex.headTopAboveFeet());
        this.markColumns(new AABB(box.minX, this.rex.getY() + 0.55D, box.minZ, box.maxX, top, box.maxZ));
        AABB head = this.rex.headBox();
        if (head != null && this.rex.isHeadBlocked()) this.markColumns(head.move(fx * 0.4D, 0.0D, fz * 0.4D));
    }

    private void markColumns(AABB box) {
        McTerrain t = this.terrain();
        int y0 = Mth.floor(this.rex.getY() + 0.01D);
        int h = Math.max(1, Mth.ceil(Math.max(this.rex.getBbHeight(), this.rex.headTopAboveFeet())));
        for (int x = Mth.floor(box.minX); x <= Mth.floor(box.maxX); x++) {
            for (int z = Mth.floor(box.minZ); z <= Mth.floor(box.maxZ); z++) {
                boolean solid = false;
                for (int y = Mth.floor(box.minY); y <= Mth.floor(box.maxY) && !solid; y++) {
                    int k = t.kind(x, y, z);
                    solid = Terrain.has(k, Terrain.COLLIDE) && !(Terrain.has(k, Terrain.PLANT) && this.crashAllowed());
                }
                if (!solid) continue;
                // the whole column at body height reads as blocked, so the next path keeps the body (and head) off it
                for (int y = y0; y < y0 + h; y++) t.avoid(new BlockPos(x, y, z), 300);
            }
        }
    }

    // =========================================================================================== plants

    /**
     * Pushing through plants with a purpose: the leaves, bushes, flowers, grass, ferns and crops its legs and body
     * plough into are broken (particles and sound), a few per tick. (Leaves in its way are also broken on contact by
     * IndominusRex - this handles the plants it has no collision with, and those just ahead of it.)
     */
    private void trample() {
        if (++this.trampleTick % 3 != 0 || !this.crashAllowed() || !this.purposeful()) return;
        if (this.rex.getDeltaMovement().horizontalDistanceSqr() < 0.004D) return;
        Vec3 v = this.rex.getDeltaMovement();
        AABB box = this.rex.getBoundingBox().expandTowards(v.x * 3.0D, 0.0D, v.z * 3.0D).inflate(0.2D, 0.0D, 0.2D);
        int broken = 0;
        for (BlockPos p : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(this.rex.getY() + 0.05D), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState st = this.rex.level().getBlockState(p);
            if (st.isAir() || !st.is(McTerrain.CRASHABLE)) continue;
            // grass and ferns just get flattened (no drops); leaves, saplings, crops, berries drop as usual
            boolean drop = !st.canBeReplaced();
            if (this.rex.level().destroyBlock(p, drop, this.rex) && ++broken >= 6) break;
        }
        if (broken > 0) {
            this.rex.level().playSound(null, this.rex.getX(), this.rex.getY(), this.rex.getZ(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL,
                    0.6F, 0.8F + this.rex.getRandom().nextFloat() * 0.3F);
        }
    }
}
