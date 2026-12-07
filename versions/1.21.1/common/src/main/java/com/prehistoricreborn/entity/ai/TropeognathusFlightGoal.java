package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.Tropeognathus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Tropeognathus' flight (the Quetzalcoatlus' flight goal, reworked for an ocean-going soarer). It vaults into the
 * air (the quad launch, off the ground or the water: {@link Tropeognathus#takeOff}) and:
 * <ul>
 *   <li><b>SKIM</b> - hungry, it flies out over open water, drops to the surface and skims along it, the chin keel
 *       cutting the water, snapping up the fish it meets; it pulls up, wheels round and makes another pass until it has
 *       eaten;</li>
 *   <li><b>SEA_SOAR</b> - by day it goes out over the sea near its colony and soars the albatross way (dynamic soaring:
 *       a swoop down to the waves across the wind, a wheel up into it, again and again - hardly a wingbeat, and it gets
 *       its breath back);</li>
 *   <li><b>VOYAGE</b> - now and then a healthy adult sets out on a long voyage (Walking with Dinosaurs' migration): far
 *       out over the sea to a distant fishing ground, a fishing run there, then <b>HOME</b> to its colony;</li>
 *   <li><b>APPROACH</b> - small quarry on the ground far away: it flies over and comes down near it;</li>
 *   <li><b>ESCAPE</b> - a big predator went for it: up and away;</li>
 *   <li><b>LAND</b> - worn out, a storm coming, or done: it glides down to dry ground - out at sea with no land in reach,
 *       it settles on the water and rests there, and launches off it again once it has its breath back.</li>
 * </ul>
 */
public class TropeognathusFlightGoal extends net.minecraft.world.entity.ai.goal.Goal {
    private enum Mode { SKIM, SEA_SOAR, VOYAGE, APPROACH, TRAVEL, ESCAPE, HOME, LAND }

    private static final int MAX_FLIGHT = 6000;

    private final Tropeognathus t;
    private Mode mode = Mode.LAND;
    private int ticks;
    private int modeTicks;
    private int cooldown = 200;
    private int soarIn = 200;
    private int voyageIn;
    private int passes;
    /** The skim: 0 flying out to the water, 1 dropping to the surface, 2 the run along it, 3 pulling up and round. */
    private int skimStage;
    private double heading;
    private float phase;
    @Nullable
    private Vec3 point;
    @Nullable
    private BlockPos water;

    public TropeognathusFlightGoal(Tropeognathus t) {
        this.t = t;
        this.voyageIn = 12000 + t.getRandom().nextInt(24000);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    // =========================================================================== when it flies

    @Override
    public boolean canUse() {
        Tropeognathus b = this.t;
        if (b.isFlying()) {                                            // (caught the air from a fall, or loaded in the air)
            this.mode = Mode.LAND;
            b.consumeCaughtAir();
            return true;
        }
        if (this.cooldown > 0) this.cooldown--;
        if (this.soarIn > 0) this.soarIn--;
        if (this.voyageIn > 0) this.voyageIn--;
        if (b.isBaby() || b.isActionLocked() || b.isSleeping() || b.isDisplaying() || b.isPassenger() || b.getFlightStamina() < 0.3F
                || b.taming().isSitting() || b.isVehicle()) return false;
        if (b.isSheltering()) return false;                              // (sitting out the storm)
        if (b.getEscapeTicks() > 0 && b.getEscapeFrom() != null) return this.begin(Mode.ESCAPE, "escapes " + ModLog.who(b.getEscapeFrom()));
        // resting on the sea: once it has its breath back it launches off the water
        if (b.isInWater() && !b.isUnderWater() && b.getFlightStamina() > 0.45F) {
            BlockPos home = b.getHome();
            boolean far = home != null && home.distSqr(b.blockPosition()) > 24.0D * 24.0D;
            return this.begin(b.wantsToFish() ? Mode.SKIM : far ? Mode.HOME : Mode.SEA_SOAR, "launches off the water");
        }
        if (this.cooldown > 0) return false;
        if (b.wantsToFish()) {
            BlockPos w = this.findWater(56);
            if (w != null) {
                this.water = w;
                return this.begin(Mode.SKIM, "goes skim-fishing at " + w.toShortString());
            }
        }
        LivingEntity target = b.getTarget();
        if (target != null && target.isAlive()) {
            double dist = b.distanceTo(target);
            if (dist > 32.0D && dist < 96.0D && b.isTargetVisible()) return this.begin(Mode.APPROACH, "flies over to " + ModLog.who(target));
            return false;
        }
        BlockPos home = b.getHome();
        if (home != null && home.distSqr(b.blockPosition()) > 96.0D * 96.0D && b.getRandom().nextInt(100) == 0) {
            return this.begin(Mode.HOME, "heads back to its colony");
        }
        boolean fine = b.level().isDay() && !b.level().isRaining() && b.getHealth() >= b.getMaxHealth() * 0.6F;
        if (this.voyageIn <= 0 && fine && IndominusConfig.tropeoVoyages() && b.getHealth() >= b.getMaxHealth() * 0.8F
                && b.getFlightStamina() > 0.8F && !b.isInColour()) {
            this.voyageIn = 24000 + b.getRandom().nextInt(48000);
            this.point = null;
            return this.begin(Mode.VOYAGE, "sets out on a long voyage over the sea");
        }
        if (this.soarIn <= 0 && fine && b.getFlightStamina() > 0.7F && !b.isInColour()) {
            this.soarIn = com.prehistoricreborn.entity.flight.AirborneHabits.launchDelay(b.getRandom(), 500, 800);   // (mostly on the wing)
            BlockPos w = this.findWater(48);
            if (w != null) {
                this.water = w;
                return this.begin(Mode.SEA_SOAR, "goes out to soar over the sea");
            }
            return this.begin(Mode.TRAVEL, "takes a flight across country");
        }
        return false;
    }

    private boolean begin(Mode mode, String why) {
        this.mode = mode;
        ModLog.info("{} takes to the air: {}", ModLog.who(this.t), why);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.t.isFlying() && this.t.isAlive();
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
        this.skimStage = 0;
        this.point = null;
        this.phase = this.t.getRandom().nextFloat() * 6.2831855F;
        this.heading = this.t.getYRot() * Mth.DEG_TO_RAD;
        if (!this.t.isFlying()) this.t.takeOff();
        if (this.mode == Mode.VOYAGE) this.t.setVoyaging(true);
    }

    @Override
    public void stop() {
        this.cooldown = 140 + this.t.getRandom().nextInt(140);
        this.t.setDiving(false);
        this.t.setSkimming(false);
        this.t.setVoyaging(false);
    }

    private void setMode(Mode m) {
        if (m != this.mode) ModLog.debug("{} flight: {} -> {}", ModLog.who(this.t), this.mode, m);
        this.mode = m;
        this.modeTicks = 0;
        this.point = null;
        this.skimStage = 0;
        if (m != Mode.SKIM) this.t.setSkimming(false);
        if (m != Mode.VOYAGE && m != Mode.HOME) this.t.setVoyaging(false);
    }

    // =========================================================================== flying

    @Override
    public void tick() {
        Tropeognathus b = this.t;
        this.ticks++;
        this.modeTicks++;
        boolean worn = b.getFlightStamina() < 0.08F && !b.isSoaring() || this.ticks > MAX_FLIGHT;
        if ((worn || b.isSheltering()) && this.mode != Mode.LAND) this.setMode(Mode.LAND);
        switch (this.mode) {
            case SKIM -> this.skim();
            case SEA_SOAR -> this.seaSoar();
            case VOYAGE -> this.voyage();
            case APPROACH -> this.approach(b.getTarget());
            case TRAVEL -> this.travel();
            case ESCAPE -> this.escape();
            case HOME -> this.home();
            case LAND -> this.descend();
        }
        // touched down on dry ground: it lands
        if (b.isFlying() && this.ticks > 20 && b.onGround() && !b.isInWater()) b.land();
    }

    // ---- skim-fishing

    private void skim() {
        Tropeognathus b = this.t;
        if (this.water == null) {
            this.water = this.findWater(56);
            if (this.water == null) {
                this.setMode(Mode.LAND);
                return;
            }
        }
        double surface = this.water.getY() + 1.0D;
        switch (this.skimStage) {
            case 0 -> {                                                // out to the water, fairly high
                Vec3 w = Vec3.atBottomCenterOf(this.water);
                b.setFlyTarget(new Vec3(w.x, surface + 9.0D, w.z), 0.8D);
                double flat = Math.sqrt(Mth.square(w.x - b.getX()) + Mth.square(w.z - b.getZ()));
                if (flat < 6.0D || this.modeTicks > 700) {
                    this.heading = b.getYRot() * Mth.DEG_TO_RAD;
                    this.skimStage = 1;
                    this.modeTicks = 0;
                }
            }
            case 1 -> {                                                // down to the surface, gliding
                Vec3 ahead = this.dir(this.heading);
                b.setFlyTarget(b.position().add(ahead.scale(10.0D)).multiply(1.0D, 0.0D, 1.0D).add(0.0D, surface + 0.1D, 0.0D), 0.6D);
                if (b.getY() < surface + 0.9D || this.modeTicks > 120) {
                    b.setSkimming(true);
                    this.skimStage = 2;
                    this.modeTicks = 0;
                    ModLog.debug("{} skims the surface", ModLog.who(b));
                }
            }
            case 2 -> {                                                // the run: the chin keel in the water
                Vec3 ahead = this.dir(this.heading);
                Vec3 next = b.position().add(ahead.scale(10.0D));
                b.setFlyTarget(new Vec3(next.x, surface + 0.1D, next.z), 0.55D);
                boolean caught = b.skimTick();
                boolean waterAhead = b.waterBelow(b.getX() + ahead.x * 6.0D, b.getZ() + ahead.z * 6.0D);
                if (caught || !waterAhead || this.modeTicks > 80) {
                    b.setSkimming(false);
                    Vec3 v = b.getDeltaMovement();
                    b.setDeltaMovement(v.x, 0.45D, v.z);                // pulls up
                    this.passes++;
                    this.skimStage = 3;
                    this.modeTicks = 0;
                }
            }
            default -> {                                               // up and round for another pass (or done)
                this.heading += 0.035D;
                Vec3 ahead = this.dir(this.heading);
                b.setFlyTarget(b.position().add(ahead.scale(10.0D)).multiply(1.0D, 0.0D, 1.0D).add(0.0D, surface + 7.0D, 0.0D), 0.65D);
                if (this.modeTicks > 90) {
                    if (b.wantsToFish() && this.passes < 5) {
                        this.skimStage = 1;
                        this.modeTicks = 0;
                    } else {
                        this.setMode(b.getHome() != null && b.getHome().distSqr(b.blockPosition()) > 48.0D * 48.0D ? Mode.HOME : Mode.SEA_SOAR);
                    }
                }
            }
        }
    }

    // ---- the albatross' soaring over the sea

    /** One step of dynamic soaring along a heading: a swoop down to the waves, a wheel up across the wind, again. */
    private void dynamicSoar(double heading, double speed) {
        Tropeognathus b = this.t;
        this.phase += 0.05F;
        Vec3 ahead = this.dir(heading);
        Vec3 side = new Vec3(-ahead.z, 0.0D, ahead.x);
        int ground = b.groundBelow(b.getX() + ahead.x * 12.0D, b.getZ() + ahead.z * 12.0D);
        double alt = b.overSea() ? ground + 3.0D + 9.0D * (0.5D + 0.5D * Mth.sin(this.phase))
                : Math.max(ground + 14.0D, b.getY());                    // (over land: it keeps well up)
        Vec3 p = b.position().add(ahead.scale(12.0D)).add(side.scale(Mth.sin(this.phase * 0.5F) * 7.0D));
        b.setFlyTarget(new Vec3(p.x, alt, p.z), speed);
    }

    private void seaSoar() {
        Tropeognathus b = this.t;
        BlockPos centre = this.water != null ? this.water : b.getHome() != null ? b.getHome() : b.blockPosition();
        // wheel about the stretch of sea: steer back toward it when it strays, else run across the wind
        double dx = centre.getX() + 0.5D - b.getX(), dz = centre.getZ() + 0.5D - b.getZ();
        double off = Math.sqrt(dx * dx + dz * dz);
        double want = off > 40.0D ? Math.atan2(-dx, dz) : b.windAngle() + Math.PI / 2.0D + (this.passes % 2 == 0 ? 0.0D : Math.PI);
        this.heading = approachAngle(this.heading, want, 0.03D);
        if (off < 12.0D && this.modeTicks % 200 == 199) this.passes++;
        this.dynamicSoar(this.heading, 0.75D);
        if (this.modeTicks > 1400 + b.getRandom().nextInt(20) || b.wantsToFish()) {
            this.setMode(b.wantsToFish() ? Mode.SKIM : Mode.HOME);
        }
    }

    // ---- the long voyage: far out over the sea, fish there, and home

    private void voyage() {
        Tropeognathus b = this.t;
        if (this.point == null) {
            BlockPos home = b.getHome() != null ? b.getHome() : b.blockPosition();
            double range = IndominusConfig.tropeoVoyageRange();
            Vec3 best = null;
            for (int i = 0; i < 16; i++) {
                double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
                double d = range * (0.6D + 0.4D * b.getRandom().nextDouble());
                double x = home.getX() + Math.cos(a) * d, z = home.getZ() + Math.sin(a) * d;
                best = new Vec3(x, b.groundBelow(x, z), z);
                if (b.level().hasChunkAt(BlockPos.containing(x, 64, z)) && b.waterBelow(x, z)) break;   // (the sea, if it can find it)
            }
            this.point = best;
            ModLog.info("{} voyages out to {}", ModLog.who(b), BlockPos.containing(best).toShortString());
        }
        double dx = this.point.x - b.getX(), dz = this.point.z - b.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        this.heading = approachAngle(this.heading, Math.atan2(-dx, dz), 0.04D);
        this.dynamicSoar(this.heading, 0.95D);
        if (flat < 16.0D || this.modeTicks > 3600) {
            this.water = b.waterBelow(b.getX(), b.getZ()) ? BlockPos.containing(b.getX(), b.groundBelow(b.getX(), b.getZ()) - 1, b.getZ()) : null;
            if (this.water != null && b.wantsToFish()) {
                this.setMode(Mode.SKIM);
            } else {
                b.setVoyaging(true);
                this.setMode(Mode.HOME);
            }
        }
    }

    private void home() {
        Tropeognathus b = this.t;
        BlockPos home = b.getHome();
        if (home == null) {
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 h = Vec3.atBottomCenterOf(home);
        double dx = h.x - b.getX(), dz = h.z - b.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (flat > 24.0D) {
            this.heading = approachAngle(this.heading, Math.atan2(-dx, dz), 0.05D);
            this.dynamicSoar(this.heading, 0.9D);
        } else {
            b.setFlyTarget(new Vec3(h.x, b.groundBelow(h.x, h.z) + 1.0D, h.z), 0.5D);
        }
        if (flat < 10.0D || this.modeTicks > 4000) this.setMode(Mode.LAND);
    }

    // ---- to quarry on the ground: fly over and come down near it

    private void approach(@Nullable LivingEntity target) {
        Tropeognathus b = this.t;
        if (target == null || !target.isAlive()) {
            this.setMode(Mode.LAND);
            return;
        }
        double flat = Math.sqrt(Mth.square(target.getX() - b.getX()) + Mth.square(target.getZ() - b.getZ()));
        Vec3 dir = new Vec3(target.getX() - b.getX(), 0.0D, target.getZ() - b.getZ());
        dir = dir.lengthSqr() > 1.0E-4D ? dir.normalize() : Vec3.ZERO;
        Vec3 spot = target.position().subtract(dir.scale(6.0D));
        int ground = b.groundBelow(spot.x, spot.z);
        double alt = flat > 20.0D ? Math.max(b.groundBelow(b.getX(), b.getZ()), ground) + 12.0D : ground + 0.5D;
        b.setFlyTarget(new Vec3(spot.x, alt, spot.z), flat > 20.0D ? 0.8D : 0.45D);
        b.getLookControl().setLookAt(target, 20.0F, 20.0F);
        if (flat < 10.0D && b.getY() - ground < 3.0D || this.modeTicks > 500) this.setMode(Mode.LAND);
    }

    // ---- a flight across country (no sea about)

    private void travel() {
        Tropeognathus b = this.t;
        if (this.point == null) {
            BlockPos home = b.getHome() != null ? b.getHome() : b.blockPosition();
            double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
            double d = 24.0D + b.getRandom().nextDouble() * 40.0D;
            double x = home.getX() + Math.cos(a) * d, z = home.getZ() + Math.sin(a) * d;
            this.point = new Vec3(x, b.groundBelow(x, z), z);
        }
        double flat = Math.sqrt(Mth.square(this.point.x - b.getX()) + Mth.square(this.point.z - b.getZ()));
        int ground = b.groundBelow(b.getX(), b.getZ());
        b.setFlyTarget(new Vec3(this.point.x, Math.max(ground + 10.0D, this.point.y + 8.0D + flat * 0.2D), this.point.z), 0.75D);
        if (flat < 10.0D || this.modeTicks > 900) this.setMode(Mode.LAND);
    }

    private void escape() {
        Tropeognathus b = this.t;
        LivingEntity from = b.getEscapeFrom();
        if (this.point == null) {
            Vec3 away = from != null ? b.position().subtract(from.position()).multiply(1.0D, 0.0D, 1.0D) : b.getLookAngle();
            away = away.lengthSqr() > 1.0E-4D ? away.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 p = b.position().add(away.scale(40.0D));
            this.point = new Vec3(p.x, b.groundBelow(p.x, p.z) + 16.0D, p.z);
        }
        b.setFlyTarget(this.point, 1.0D);
        if (b.position().distanceTo(this.point) < 8.0D || this.modeTicks > 600) {
            b.endEscape();
            this.setMode(Mode.LAND);
        }
    }

    /** Down to open, dry ground; out at sea with no land within reach it settles on the water. */
    private void descend() {
        Tropeognathus b = this.t;
        if (this.point == null) {
            Vec3 ahead = b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            Vec3 dry = null;
            for (int i = 0; i < 24; i++) {
                double r = i < 8 ? 12.0D : i < 16 ? 32.0D : 64.0D;
                double x = b.getX() + (i == 0 ? ahead.x * 10.0D : (b.getRandom().nextDouble() - 0.5D) * 2.0D * r);
                double z = b.getZ() + (i == 0 ? ahead.z * 10.0D : (b.getRandom().nextDouble() - 0.5D) * 2.0D * r);
                int y = b.groundBelow(x, z);
                if (b.level().getFluidState(BlockPos.containing(x, y - 1, z)).isEmpty()) {
                    dry = new Vec3(x, y, z);
                    break;
                }
            }
            if (dry == null) {                                          // no land in reach: down onto the sea
                dry = b.position().add(ahead.scale(10.0D)).multiply(1.0D, 0.0D, 1.0D).add(0.0D, b.groundBelow(b.getX(), b.getZ()), 0.0D);
                ModLog.info("{} settles on the sea to rest", ModLog.who(b));
            }
            this.point = dry;
        }
        b.setFlyTarget(this.point, 0.5D);
        boolean overWater = b.level().getFluidState(b.blockPosition().below()).is(FluidTags.WATER) || b.isInWater();
        boolean landOnWater = overWater && !b.level().getFluidState(BlockPos.containing(this.point).below()).isEmpty();
        if (b.isInWater() && landOnWater) {
            b.land();                                                  // (it floats: Tropeognathus#customServerAiStep)
        } else if (this.modeTicks > 500 && !overWater) {
            b.land();
        }
    }

    // ---- helpers

    private Vec3 dir(double heading) {
        return new Vec3(-Math.sin(heading), 0.0D, Math.cos(heading));
    }

    private static double approachAngle(double from, double to, double step) {
        double d = Mth.wrapDegrees((to - from) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        return from + Mth.clamp(d, -step, step);
    }

    /** A stretch of open water (open to the sky, at least two deep, wide enough) within range. */
    @Nullable
    private BlockPos findWater(int range) {
        Tropeognathus b = this.t;
        for (int i = 0; i < 24; i++) {
            double x = b.getX() + (b.getRandom().nextDouble() - 0.5D) * 2.0D * range;
            double z = b.getZ() + (b.getRandom().nextDouble() - 0.5D) * 2.0D * range;
            int y = b.groundBelow(x, z);
            BlockPos top = BlockPos.containing(x, y - 1, z);
            if (!b.level().getFluidState(top).is(FluidTags.WATER) || !b.level().getFluidState(top.below()).is(FluidTags.WATER)) continue;
            if (!b.waterBelow(x + 5.0D, z) || !b.waterBelow(x - 5.0D, z) || !b.waterBelow(x, z + 5.0D) || !b.waterBelow(x, z - 5.0D)) continue;
            return top;
        }
        return null;
    }
}
