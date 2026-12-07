package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.Quetzalcoatlus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Quetzalcoatlus' flight (the Pteranodon's flight goal, reworked for the giant azhdarchid). It vaults into the air
 * (the quad launch: {@link Quetzalcoatlus#takeOff}) and:
 * <ul>
 *   <li><b>INTERCEPT / STRIKE</b> - something flies through its airspace (an elytra, a player on a Pteranodon, a
 *       phantom): it climbs after it, leads it, and rams it (Jurassic World Dominion's attack on the plane), pulls
 *       away, comes round again - up to four passes, until its quarry is down;</li>
 *   <li><b>SOAR</b> - by day over warm, dry ground it finds a thermal and circles up it, wings held still, then
 *       <b>TRAVEL</b>s: a long glide across country to somewhere within its range, where it may find the next thermal
 *       or come down to hunt (Prehistoric Planet: it flies vast distances on the rising air);</li>
 *   <li><b>APPROACH</b> - quarry on the ground far away: it flies over and lands near it, to stalk it on foot;</li>
 *   <li><b>ESCAPE</b> - a big predator went for it: up and away;</li>
 *   <li><b>HOME</b> - too far from its home ground: back it goes.</li>
 * </ul>
 * Soaring costs little stamina and a thermal gives it back; flapping costs more; worn out it comes down to rest.
 */
public class QuetzalcoatlusFlightGoal extends net.minecraft.world.entity.ai.goal.Goal {
    private enum Mode { INTERCEPT, STRIKE, CLEAR, APPROACH, SOAR, TRAVEL, ESCAPE, HOME, LAND }

    private static final int MAX_FLIGHT = 4800;
    private static final int MAX_PASSES = 4;

    private final Quetzalcoatlus q;
    private Mode mode = Mode.LAND;
    private int ticks;
    private int modeTicks;
    private int cooldown = 200;
    private int soarIn = 200;
    private int passes;
    private int legs;
    private float circle;
    private double soarTop;
    @Nullable
    private Vec3 point;

    public QuetzalcoatlusFlightGoal(Quetzalcoatlus q) {
        this.q = q;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    // =========================================================================== when it flies

    @Override
    public boolean canUse() {
        Quetzalcoatlus b = this.q;
        LivingEntity target = b.getTarget();
        boolean live = target != null && target.isAlive();
        if (b.isFlying()) {                                            // (caught the air from a fall, or loaded in the air)
            this.mode = live && Quetzalcoatlus.isAircraft(target) ? Mode.INTERCEPT : Mode.LAND;
            b.consumeCaughtAir();
            return true;
        }
        if (this.cooldown > 0) this.cooldown--;
        if (this.soarIn > 0) this.soarIn--;
        if (b.isBaby() || b.isActionLocked() || b.isSleeping() || b.isDisplaying() || b.isPassenger() || b.getFlightStamina() < 0.3F
                || b.taming().isSitting() || b.isVehicle()) return false;
        if (b.getEscapeTicks() > 0 && b.getEscapeFrom() != null) return this.begin(Mode.ESCAPE, "escapes " + ModLog.who(b.getEscapeFrom()));
        if (this.cooldown > 0) return false;
        if (live) {
            double dist = b.distanceTo(target);
            if ((Quetzalcoatlus.isAircraft(target) || !target.onGround() && target.getY() - b.getY() > 4.0D) && dist < 80.0D) {
                return this.begin(Mode.INTERCEPT, ModLog.who(target) + " is flying through its airspace");
            }
            if (dist > 36.0D && dist < 96.0D && b.isTargetVisible()) return this.begin(Mode.APPROACH, "flies over to " + ModLog.who(target));
            return false;
        }
        BlockPos home = b.getHome();
        double range = IndominusConfig.quetzSoaringRange();
        if (home != null && home.distSqr(b.blockPosition()) > range * range * 1.2D && b.getRandom().nextInt(100) == 0) {
            return this.begin(Mode.HOME, "heads back to its home ground");
        }
        // (on the wing most of its days: up again soon after it lands - riding a thermal by day, else a long flight)
        if (this.soarIn <= 0 && b.getHealth() >= b.getMaxHealth() * 0.6F && b.getFlightStamina() > 0.7F) {
            this.soarIn = com.prehistoricreborn.entity.flight.AirborneHabits.launchDelay(b.getRandom(), 500, 900);
            if (b.thermalsHere()) return this.begin(Mode.SOAR, "launches to ride the thermals");
            if (b.level().isDay() || b.getRandom().nextInt(3) == 0) return this.begin(Mode.TRAVEL, "takes a flight across country");
        }
        return false;
    }

    private boolean begin(Mode mode, String why) {
        this.mode = mode;
        ModLog.info("{} takes to the air: {}", ModLog.who(this.q), why);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.q.isFlying() && this.q.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.modeTicks = 0;
        this.passes = 0;
        this.legs = 0;
        this.point = null;
        this.circle = this.q.getRandom().nextFloat() * 6.2831855F;
        if (!this.q.isFlying()) this.q.takeOff();
        if (this.mode == Mode.SOAR) this.startThermal();
    }

    @Override
    public void stop() {
        this.cooldown = 160 + this.q.getRandom().nextInt(160);
        this.q.setDiving(false);
        this.q.setRidingThermal(false);
    }

    private void setMode(Mode m) {
        if (m != this.mode) ModLog.debug("{} flight: {} -> {}", ModLog.who(this.q), this.mode, m);
        this.mode = m;
        this.modeTicks = 0;
        this.point = null;
        if (m != Mode.SOAR) this.q.setRidingThermal(false);
        if (m != Mode.STRIKE) this.q.setDiving(false);
    }

    // =========================================================================== flying

    @Override
    public void tick() {
        Quetzalcoatlus b = this.q;
        this.ticks++;
        this.modeTicks++;
        LivingEntity target = b.getTarget();
        boolean live = target != null && target.isAlive();
        boolean worn = b.getFlightStamina() < 0.08F || this.ticks > MAX_FLIGHT;
        if (worn && this.mode != Mode.STRIKE && this.mode != Mode.LAND && this.mode != Mode.SOAR) this.setMode(Mode.LAND);
        // a flier comes into its airspace: it breaks off whatever it was doing
        if (live && Quetzalcoatlus.isAircraft(target) && (this.mode == Mode.SOAR || this.mode == Mode.TRAVEL || this.mode == Mode.HOME
                || this.mode == Mode.LAND) && !worn && this.passes < MAX_PASSES && b.isHuntable(target)) {
            this.setMode(Mode.INTERCEPT);
        }
        switch (this.mode) {
            case INTERCEPT -> this.intercept(target);
            case STRIKE -> this.strike(target);
            case CLEAR -> this.clear(target);
            case APPROACH -> this.approach(target);
            case SOAR -> this.soar();
            case TRAVEL -> this.travel();
            case ESCAPE -> this.escape();
            case HOME -> this.home();
            case LAND -> this.descend();
        }
        // touched down (not in a strike): it lands
        if (b.isFlying() && this.ticks > 20 && b.onGround() && this.mode != Mode.STRIKE && !b.isInWater()) b.land();
    }

    // ---- the airspace: intercept, strike, clear away and come round again

    /** Climbs after the flier, leading it, until it is close enough to commit to the strike. */
    private void intercept(@Nullable LivingEntity target) {
        Quetzalcoatlus b = this.q;
        if (target == null || !target.isAlive() || !b.isHuntable(target)) {
            this.afterChase(target);
            return;
        }
        Vec3 lead = target.position().add(target.getDeltaMovement().scale(Math.min(12.0D, b.distanceTo(target) * 0.3D)));
        // it comes in from a little above: the strike is a shallow dive
        b.setFlyTarget(lead.add(0.0D, 3.0D, 0.0D), 1.25D);
        b.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double dist = b.distanceTo(target);
        if (dist < 14.0D && b.getY() >= target.getY() - 1.0D) {
            ModLog.info("{} commits to the strike on {}", ModLog.who(b), ModLog.who(target));
            b.playAction(IndominusAction.ROAR);
            b.setDiving(true);
            this.setMode(Mode.STRIKE);
        } else if (dist > 110.0D || this.modeTicks > 600) {
            this.afterChase(target);
        }
    }

    /** Straight at it, beak first; the ram on contact, then it pulls up and away. */
    private void strike(@Nullable LivingEntity target) {
        Quetzalcoatlus b = this.q;
        if (target == null || !target.isAlive()) {
            this.afterChase(target);
            return;
        }
        Vec3 aim = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D).add(target.getDeltaMovement().scale(3.0D));
        b.setFlyTarget(aim, 1.6D);
        b.getLookControl().setLookAt(target, 60.0F, 60.0F);
        float s = b.sizeScale() / com.prehistoricreborn.entity.IndominusRex.MODEL_SCALE;
        double reach = Math.sqrt(target.getBoundingBox().distanceToSqr(b.position().add(0.0D, b.getBbHeight() * 0.6D, 0.0D)));
        if (reach < 2.2D + 2.0D * s) {
            b.airStrike(target);
            b.setDiving(false);
            Vec3 v = b.getDeltaMovement();
            b.setDeltaMovement(v.x, 0.55D, v.z);                         // pulls up
            this.passes++;
            this.setMode(Mode.CLEAR);
            return;
        }
        if (this.modeTicks > 80 || b.onGround()) {
            b.setDiving(false);
            b.setDeltaMovement(b.getDeltaMovement().x, 0.5D, b.getDeltaMovement().z);
            this.passes++;
            this.setMode(Mode.CLEAR);
        }
    }

    /** After a pass: it carries on, climbing away, then comes round for the next one (or gives up). */
    private void clear(@Nullable LivingEntity target) {
        Quetzalcoatlus b = this.q;
        if (this.point == null) {
            Vec3 ahead = b.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
            ahead = ahead.lengthSqr() > 1.0E-4D ? ahead.normalize() : b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            this.point = b.position().add(ahead.scale(18.0D)).add(0.0D, 6.0D, 0.0D);
        }
        b.setFlyTarget(this.point, 1.0D);
        if (this.modeTicks > 40 || b.position().distanceTo(this.point) < 4.0D) {
            if (this.passes >= MAX_PASSES || target == null || !target.isAlive() || !Quetzalcoatlus.isAircraft(target) && !b.isHuntable(target)) {
                this.afterChase(target);
            } else {
                this.setMode(Mode.INTERCEPT);
            }
        }
    }

    /** The flier is down (or gone): if it is food it comes down after it; otherwise it lets it go and soars on. */
    private void afterChase(@Nullable LivingEntity target) {
        Quetzalcoatlus b = this.q;
        if (target != null && target.isAlive() && b.isHuntable(target) && !Quetzalcoatlus.isAircraft(target) && target.onGround()) {
            this.setMode(Mode.APPROACH);
            return;
        }
        if (target != null && b.getTarget() == target && !(target.isAlive() && Quetzalcoatlus.isAircraft(target))) b.setTarget(null);
        this.setMode(b.getFlightStamina() > 0.4F && b.thermalsHere() && this.ticks < MAX_FLIGHT / 2 ? Mode.TRAVEL : Mode.LAND);
    }

    // ---- to quarry on the ground: fly over and land near it (then it stalks it on foot)

    private void approach(@Nullable LivingEntity target) {
        Quetzalcoatlus b = this.q;
        if (target == null || !target.isAlive()) {
            this.setMode(Mode.LAND);
            return;
        }
        double flat = Math.sqrt(Mth.square(target.getX() - b.getX()) + Mth.square(target.getZ() - b.getZ()));
        Vec3 dir = new Vec3(target.getX() - b.getX(), 0.0D, target.getZ() - b.getZ());
        dir = dir.lengthSqr() > 1.0E-4D ? dir.normalize() : Vec3.ZERO;
        // a spot short of it, on dry ground
        Vec3 spot = target.position().subtract(dir.scale(8.0D));
        int ground = b.groundBelow(spot.x, spot.z);
        double alt = flat > 24.0D ? Math.max(b.groundBelow(b.getX(), b.getZ()), ground) + 14.0D : ground + 0.5D;
        b.setFlyTarget(new Vec3(spot.x, alt, spot.z), flat > 24.0D ? 0.85D : 0.45D);
        b.getLookControl().setLookAt(target, 20.0F, 20.0F);
        if (flat < 12.0D && b.getY() - ground < 3.0D || this.modeTicks > 500) {
            if (!b.level().getFluidState(BlockPos.containing(b.getX(), b.groundBelow(b.getX(), b.getZ()) - 1, b.getZ())).is(FluidTags.WATER)) {
                b.land();
            } else {
                this.setMode(Mode.LAND);
            }
        }
    }

    // ---- riding the thermals and the long glide across country

    private void startThermal() {
        Quetzalcoatlus b = this.q;
        this.point = b.position();
        this.soarTop = b.groundBelow(b.getX(), b.getZ()) + 36.0D + b.getRandom().nextDouble() * 24.0D;
        b.setRidingThermal(true);
        ModLog.debug("{} circles up a thermal to y={}", ModLog.who(b), (int) this.soarTop);
    }

    private void soar() {
        Quetzalcoatlus b = this.q;
        if (this.point == null) this.startThermal();
        if (this.modeTicks < 20) {                                     // (clear of the ground first: a few wingbeats)
            b.setRidingThermal(false);
            b.setFlyTarget(b.position().add(b.getLookAngle().multiply(4.0D, 0.0D, 4.0D)).add(0.0D, 4.0D, 0.0D), 0.8D);
            return;
        }
        if (!b.thermalsHere()) {                                       // no lift here after all: glide on
            this.setMode(Mode.TRAVEL);
            return;
        }
        b.setRidingThermal(true);
        this.circle += 0.045F;
        double r = 10.0D;
        double y = Math.min(this.soarTop, b.getY() + b.thermalLift() * 30.0D);
        b.setFlyTarget(new Vec3(this.point.x + Mth.cos(this.circle) * r, y, this.point.z + Mth.sin(this.circle) * r), 0.7D);
        if (b.getY() >= this.soarTop - 1.0D || this.modeTicks > 900) {
            this.legs++;
            this.setMode(Mode.TRAVEL);
        }
    }

    private void travel() {
        Quetzalcoatlus b = this.q;
        if (this.point == null) {
            // somewhere across country, within its range of home (it drifts toward home when far out)
            BlockPos home = b.getHome() != null ? b.getHome() : b.blockPosition();
            double range = IndominusConfig.quetzSoaringRange();
            Vec3 c = Vec3.atCenterOf(home);
            for (int i = 0; i < 12; i++) {
                double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
                double d = 48.0D + b.getRandom().nextDouble() * 64.0D;
                double x = b.getX() + Math.cos(a) * d, z = b.getZ() + Math.sin(a) * d;
                if (Mth.square(x - c.x) + Mth.square(z - c.z) <= range * range || i == 11) {
                    this.point = new Vec3(x, b.groundBelow(x, z), z);
                    break;
                }
            }
            if (this.point == null) this.point = c;
        }
        double flat = Math.sqrt(Mth.square(this.point.x - b.getX()) + Mth.square(this.point.z - b.getZ()));
        int ground = b.groundBelow(b.getX(), b.getZ());
        double alt = Math.max(ground + 10.0D, Math.min(b.getY(), this.point.y + 8.0D + flat * 0.25D));
        b.setFlyTarget(new Vec3(this.point.x, alt - 0.3D, this.point.z), 0.8D);
        if (flat < 10.0D || this.modeTicks > 1200) {
            if (this.legs < 3 && b.thermalsHere() && b.getRandom().nextInt(3) != 0 && this.ticks < MAX_FLIGHT * 0.7D) {
                this.setMode(Mode.SOAR);
                this.startThermal();
            } else if (this.legs < 4 && this.ticks < MAX_FLIGHT * 0.7D && b.getFlightStamina() > 0.35F
                    && b.getRandom().nextFloat() < 0.45F * com.prehistoricreborn.entity.flight.AirborneHabits.airborne()) {
                this.legs++;
                this.setMode(Mode.TRAVEL);                                 // on to somewhere else
            } else {
                this.setMode(Mode.LAND);
            }
        }
    }

    // ---- escape, home, land

    private void escape() {
        Quetzalcoatlus b = this.q;
        LivingEntity from = b.getEscapeFrom();
        if (this.point == null) {
            Vec3 away = from != null ? b.position().subtract(from.position()).multiply(1.0D, 0.0D, 1.0D) : b.getLookAngle();
            away = away.lengthSqr() > 1.0E-4D ? away.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 p = b.position().add(away.scale(48.0D));
            this.point = new Vec3(p.x, b.groundBelow(p.x, p.z) + 18.0D, p.z);
        }
        b.setFlyTarget(this.point, 1.0D);
        if (b.position().distanceTo(this.point) < 8.0D || this.modeTicks > 600) {
            b.endEscape();
            this.setMode(Mode.LAND);
        }
    }

    private void home() {
        Quetzalcoatlus b = this.q;
        BlockPos home = b.getHome();
        if (home == null) {
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 h = Vec3.atBottomCenterOf(home);
        double flat = Math.sqrt(Mth.square(h.x - b.getX()) + Mth.square(h.z - b.getZ()));
        b.setFlyTarget(new Vec3(h.x, b.groundBelow(h.x, h.z) + (flat > 16.0D ? 20.0D : 1.0D), h.z), 0.85D);
        if (flat < 12.0D || this.modeTicks > 1600) this.setMode(Mode.LAND);
    }

    private void descend() {
        Quetzalcoatlus b = this.q;
        if (this.point == null) {
            // glide down ahead to open, dry ground (never onto water)
            Vec3 ahead = b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            this.point = b.position().add(ahead.scale(10.0D));
            for (int i = 0; i < 16; i++) {
                double x = b.getX() + (i == 0 ? ahead.x * 10.0D : (b.getRandom().nextDouble() - 0.5D) * 48.0D);
                double z = b.getZ() + (i == 0 ? ahead.z * 10.0D : (b.getRandom().nextDouble() - 0.5D) * 48.0D);
                int y = b.groundBelow(x, z);
                if (b.level().getFluidState(BlockPos.containing(x, y - 1, z)).isEmpty()) {
                    this.point = new Vec3(x, y, z);
                    break;
                }
            }
        }
        b.setFlyTarget(this.point, 0.5D);
        if (this.modeTicks > 400 && !b.level().getFluidState(b.blockPosition().below()).is(FluidTags.WATER)) b.land();
    }
}
