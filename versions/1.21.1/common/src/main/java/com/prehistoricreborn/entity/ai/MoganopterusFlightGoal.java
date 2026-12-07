package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.Moganopterus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The Moganopterus' flight (the Quetzalcoatlus' and the Pteranodon's flight goals, reworked for the fishing
 * pterosaur). It vaults into the air (the quad launch: {@link Moganopterus#takeOff}) and:
 * <ul>
 *   <li><b>SKIM</b> - hungry over open water: it comes down low, lines up a run across the surface, drops its long
 *       lower jaw into the water and skims along it ({@link Moganopterus#skimTick}: the needle teeth sweep up the fish
 *       they meet), then climbs away - another run, or home;</li>
 *   <li><b>SHORE</b> - fish in the shallows near by (seen from the air): it lands on the bank by them, to wade in after
 *       them on foot (RiverFishing);</li>
 *   <li><b>SOAR</b> / <b>TRAVEL</b> - by day it circles up the thermals, wings held still, and glides off across its
 *       lakes, never far from its colony;</li>
 *   <li><b>HOME</b> / <b>PERCH</b> - back to its colony, to roost up high by the water (a cliff top, a treetop);</li>
 *   <li><b>ESCAPE</b> - something big went for it: up and away;</li>
 *   <li><b>LAND</b> - worn out or done: it glides down to dry ground.</li>
 * </ul>
 */
public class MoganopterusFlightGoal extends net.minecraft.world.entity.ai.goal.Goal {
    private enum Mode { SKIM, SHORE, SOAR, TRAVEL, HOME, PERCH, ESCAPE, LAND }

    private static final int MAX_FLIGHT = 4200;

    private final Moganopterus q;
    private Mode mode = Mode.LAND;
    private int ticks;
    private int modeTicks;
    /** Ticks until it looks round again for water to fish. */
    private int searchIn;
    private int cooldown = 200;
    private int soarIn = 200;
    private int legs;
    private int runs;
    private boolean caught;
    private float circle;
    private double soarTop;
    @Nullable
    private Vec3 point;
    /** A skim run: from here, along this direction, at this surface height. */
    @Nullable
    private Vec3 runStart, runDir;
    private double surface;

    public MoganopterusFlightGoal(Moganopterus q) {
        this.q = q;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    // =========================================================================== when it flies

    @Override
    public boolean canUse() {
        Moganopterus b = this.q;
        if (b.getCarried() != null) return false;                     // (a carried prey: FlightSnatch)
        if (b.isFlying()) {                                            // (caught the air from a fall, or loaded in the air)
            this.mode = Mode.LAND;
            b.consumeCaughtAir();
            return true;
        }
        if (this.cooldown > 0) this.cooldown--;
        if (this.soarIn > 0) this.soarIn--;
        if (b.isBaby() || b.isActionLocked() || b.isSleeping() || b.isPassenger() || b.getFlightStamina() < 0.3F
                || b.taming().isSitting() || b.isVehicle()) return false;
        if (b.getEscapeTicks() > 0 && b.getEscapeFrom() != null) return this.begin(Mode.ESCAPE, "escapes " + ModLog.who(b.getEscapeFrom()));
        if (this.cooldown > 0 || b.getTarget() != null || b.fishing().isFishing() || b.getNestPos() != null && b.isGaping()) return false;
        if (b.isInWater() && !b.isUnderWater() && b.getRandom().nextInt(40) == 0) return this.begin(Mode.HOME, "takes off from the water");
        if (this.searchIn > 0) this.searchIn--;
        if (b.wantsToSkim() && this.searchIn <= 0) {
            this.searchIn = 100;                                       // (a big search: if it finds nothing, not again for 5 s)
            Vec3 water = this.findOpenWater(40);
            if (water != null) {
                this.point = water;
                return this.begin(Mode.SKIM, "goes skim-fishing over the water at " + BlockPos.containing(water).toShortString());
            }
            BlockPos shallows = this.findShallowFish(40);
            if (shallows != null && b.distanceToSqr(Vec3.atCenterOf(shallows)) > 14.0D * 14.0D) {
                this.point = Vec3.atBottomCenterOf(shallows);
                return this.begin(Mode.SHORE, "flies to the shallows to fish at " + shallows.toShortString());
            }
        }
        if (b.isPerched()) {
            if (b.getPerchTicks() > (1400 + b.getRandom().nextInt(1200)) / com.prehistoricreborn.entity.flight.AirborneHabits.airborne()) return this.begin(Mode.SOAR, "leaves its roost to soar");
            return false;
        }
        BlockPos home = b.getHome();
        double range = IndominusConfig.mogaSoaringRange();
        if (home != null && home.distSqr(b.blockPosition()) > range * range && b.getRandom().nextInt(100) == 0) {
            return this.begin(Mode.HOME, "heads back to its colony");
        }
        if (this.soarIn <= 0 && (b.thermalsHere() || b.level().isDay()) && b.getHealth() >= b.getMaxHealth() * 0.6F
                && b.getFlightStamina() > 0.7F) {
            this.soarIn = com.prehistoricreborn.entity.flight.AirborneHabits.launchDelay(b.getRandom(), 500, 900);   // (mostly on the wing)
            return this.begin(Mode.SOAR, "launches to ride the thermals over its lakes");
        }
        if (!b.level().isDay() && home != null && b.getRandom().nextInt(400) == 0 && home.distSqr(b.blockPosition()) > 24 * 24) {
            return this.begin(Mode.HOME, "flies back to roost with its colony");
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
        return this.q.isFlying() && this.q.isAlive() && this.q.getCarried() == null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.modeTicks = 0;
        this.legs = 0;
        this.runs = 0;
        this.caught = false;
        this.runStart = null;
        this.circle = this.q.getRandom().nextFloat() * 6.2831855F;
        if (this.mode != Mode.SKIM && this.mode != Mode.SHORE) this.point = null;
        this.q.setPerched(false);
        if (!this.q.isFlying()) this.q.takeOff();
        if (this.mode == Mode.SOAR) this.startThermal();
    }

    @Override
    public void stop() {
        this.cooldown = 140 + this.q.getRandom().nextInt(140);
        this.q.setDiving(false);
        this.q.setRidingThermal(false);
        if (this.q.isSkimming()) this.q.skimDone(this.caught);
    }

    private void setMode(Mode m) {
        if (m != this.mode) ModLog.debug("{} flight: {} -> {}", ModLog.who(this.q), this.mode, m);
        if (this.mode == Mode.SKIM && m != Mode.SKIM && this.q.isSkimming()) this.q.skimDone(this.caught);
        this.mode = m;
        this.modeTicks = 0;
        this.point = null;
        if (m != Mode.SOAR) this.q.setRidingThermal(false);
    }

    // =========================================================================== flying

    @Override
    public void tick() {
        Moganopterus b = this.q;
        this.ticks++;
        this.modeTicks++;
        boolean worn = b.getFlightStamina() < 0.08F || this.ticks > MAX_FLIGHT;
        if (worn && this.mode != Mode.LAND && this.mode != Mode.SOAR && this.mode != Mode.PERCH) this.setMode(Mode.LAND);
        switch (this.mode) {
            case SKIM -> this.skim();
            case SHORE -> this.shore();
            case SOAR -> this.soar();
            case TRAVEL -> this.travel();
            case HOME -> this.home();
            case PERCH -> this.toPerch();
            case ESCAPE -> this.escape();
            case LAND -> this.descend();
        }
        // touched down on dry ground (not skimming): it lands
        if (b.isFlying() && this.ticks > 20 && b.onGround() && this.mode != Mode.SKIM && !b.isInWater()) b.land();
    }

    // ---- skim-fishing

    /** Open water near by: a surface block (open to the sky) with water under it and room around for a run. */
    @Nullable
    private Vec3 findOpenWater(int range) {
        Moganopterus b = this.q;
        Vec3 best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 40; i++) {
            int x = Mth.floor(b.getX()) + b.getRandom().nextInt(range * 2 + 1) - range;
            int z = Mth.floor(b.getZ()) + b.getRandom().nextInt(range * 2 + 1) - range;
            int y = b.groundBelow(x, z) - 1;
            BlockPos top = new BlockPos(x, y, z);
            if (!b.level().getFluidState(top).is(FluidTags.WATER) || !b.level().getFluidState(top.below()).is(FluidTags.WATER)) continue;
            // room for a run: water four blocks out on at least two sides
            int open = 0;
            for (int[] o : new int[][]{{5, 0}, {-5, 0}, {0, 5}, {0, -5}}) if (b.waterAt(x + o[0], z + o[1])) open++;
            if (open < 2) continue;
            double d = top.distSqr(b.blockPosition());
            if (d < bestD) {
                bestD = d;
                best = new Vec3(x + 0.5D, y + 1.0D, z + 0.5D);
            }
        }
        return best;
    }

    /** Fish in shallow water (one or two blocks deep) near the bank, seen from the air: where it can wade after them. */
    @Nullable
    private BlockPos findShallowFish(int range) {
        Moganopterus b = this.q;
        if (!IndominusConfig.mogaWadeFishing()) return null;
        List<AbstractFish> fish = b.level().getEntitiesOfClass(AbstractFish.class, b.getBoundingBox().inflate(range, 12.0D, range),
                f -> f.isAlive() && f.isInWater());
        for (AbstractFish f : fish) {
            BlockPos at = f.blockPosition();
            if (!b.level().getFluidState(at.below(2)).is(FluidTags.WATER)) {
                // a dry bank block next to it to land on
                for (int[] o : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}, {2, 2}, {-2, -2}, {2, -2}, {-2, 2}}) {
                    int x = at.getX() + o[0], z = at.getZ() + o[1];
                    if (!b.waterAt(x, z)) return new BlockPos(x, b.groundBelow(x, z), z);
                }
            }
        }
        return null;
    }

    private void skim() {
        Moganopterus b = this.q;
        if (this.point == null && this.runStart == null) {
            Vec3 water = this.findOpenWater(32);
            if (water == null || this.runs >= 3) {
                this.setMode(Mode.HOME);
                return;
            }
            this.point = water;
        }
        if (this.runStart == null) {
            // line up: come in low over the water toward the spot, along the way it is already flying
            Vec3 over = this.point;
            double flat = Math.sqrt(Mth.square(over.x - b.getX()) + Mth.square(over.z - b.getZ()));
            this.surface = over.y;
            b.setFlyTarget(new Vec3(over.x, over.y + Math.min(10.0D, 1.5D + flat * 0.3D), over.z), 0.75D);
            if (flat < 6.0D && b.getY() < this.surface + 4.0D || this.modeTicks > 400) {
                Vec3 dir = b.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D);
                dir = dir.lengthSqr() > 1.0E-4D ? dir.normalize() : b.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();
                this.runStart = b.position();
                this.runDir = dir;
                this.modeTicks = 0;
                b.resetSkimCatch();
                b.setSkimming(true);
                b.playAction(IndominusAction.CHIRP);
                ModLog.debug("{} starts a skim run", ModLog.who(b));
            }
            return;
        }
        // the run: just over the surface (the jaw tip in the water), straight on; off the water or the run done -> climb
        Vec3 ahead = b.position().add(this.runDir.scale(8.0D));
        boolean water = b.waterAt(b.getX() + this.runDir.x * 3.0D, b.getZ() + this.runDir.z * 3.0D);
        b.setFlyTarget(new Vec3(ahead.x, this.surface + 0.35D, ahead.z), 0.7D);
        if (b.isSkimming() && b.skimTick()) this.caught = true;
        boolean done = this.caught && b.getRandom().nextInt(20) == 0;
        if (!water || this.modeTicks > Moganopterus.SKIM_TICKS || done) {
            b.setSkimming(false);
            b.setDeltaMovement(b.getDeltaMovement().add(0.0D, 0.45D, 0.0D));          // up and away
            this.runs++;
            this.runStart = null;
            this.point = null;
            this.modeTicks = 0;
            if (this.caught && !b.wantsFood()) {
                b.skimDone(true);
                this.setMode(Mode.HOME);
            }
        }
    }

    // ---- to the shallows: land on the bank (RiverFishing takes over on foot)

    private void shore() {
        Moganopterus b = this.q;
        if (this.point == null) {
            this.setMode(Mode.LAND);
            return;
        }
        double flat = Math.sqrt(Mth.square(this.point.x - b.getX()) + Mth.square(this.point.z - b.getZ()));
        double alt = flat > 16.0D ? Math.max(b.groundBelow(b.getX(), b.getZ()), this.point.y) + 10.0D : this.point.y + 0.5D;
        b.setFlyTarget(new Vec3(this.point.x, alt, this.point.z), flat > 16.0D ? 0.75D : 0.4D);
        if (flat < 2.5D && b.getY() - this.point.y < 2.0D || this.modeTicks > 500) {
            if (!b.waterAt(b.getX(), b.getZ())) b.land();
            else this.setMode(Mode.LAND);
        }
    }

    // ---- riding the thermals and the glides across its lakes

    private void startThermal() {
        Moganopterus b = this.q;
        this.point = b.position();
        this.soarTop = b.groundBelow(b.getX(), b.getZ()) + 28.0D + b.getRandom().nextDouble() * 20.0D;
        b.setRidingThermal(true);
    }

    private void soar() {
        Moganopterus b = this.q;
        if (this.point == null) this.startThermal();
        if (this.modeTicks < 20) {
            b.setRidingThermal(false);
            b.setFlyTarget(b.position().add(b.getLookAngle().multiply(4.0D, 0.0D, 4.0D)).add(0.0D, 4.0D, 0.0D), 0.8D);
            return;
        }
        if (!b.thermalsHere()) {
            this.setMode(Mode.TRAVEL);
            return;
        }
        b.setRidingThermal(true);
        this.circle += 0.05F;
        double r = 8.0D;
        double y = Math.min(this.soarTop, b.getY() + b.thermalLift() * 30.0D);
        b.setFlyTarget(new Vec3(this.point.x + Mth.cos(this.circle) * r, y, this.point.z + Mth.sin(this.circle) * r), 0.65D);
        if (b.getY() >= this.soarTop - 1.0D || this.modeTicks > 800) {
            this.legs++;
            this.setMode(Mode.TRAVEL);
        }
    }

    private void travel() {
        Moganopterus b = this.q;
        if (this.point == null) {
            // somewhere across its lakes within its range of the colony - over water if it can find it
            BlockPos home = b.getHome() != null ? b.getHome() : b.blockPosition();
            double range = IndominusConfig.mogaSoaringRange();
            Vec3 c = Vec3.atCenterOf(home);
            Vec3 pick = null;
            for (int i = 0; i < 16; i++) {
                double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
                double d = 32.0D + b.getRandom().nextDouble() * 48.0D;
                double x = b.getX() + Math.cos(a) * d, z = b.getZ() + Math.sin(a) * d;
                if (Mth.square(x - c.x) + Mth.square(z - c.z) > range * range) continue;
                pick = new Vec3(x, b.groundBelow(x, z), z);
                if (b.waterAt(x, z)) break;
            }
            this.point = pick != null ? pick : c;
        }
        double flat = Math.sqrt(Mth.square(this.point.x - b.getX()) + Mth.square(this.point.z - b.getZ()));
        int ground = b.groundBelow(b.getX(), b.getZ());
        double alt = Math.max(ground + 8.0D, Math.min(b.getY(), this.point.y + 6.0D + flat * 0.25D));
        b.setFlyTarget(new Vec3(this.point.x, alt - 0.3D, this.point.z), 0.75D);
        if (flat < 10.0D || this.modeTicks > 1100) {
            if (b.wantsToSkim() && b.waterAt(b.getX(), b.getZ())) {
                this.setMode(Mode.SKIM);
            } else if (this.legs < 3 && b.thermalsHere() && b.getRandom().nextInt(3) != 0 && this.ticks < MAX_FLIGHT * 0.7D) {
                this.setMode(Mode.SOAR);
                this.startThermal();
            } else {
                this.setMode(Mode.HOME);
            }
        }
    }

    // ---- the colony, its roost

    private void home() {
        Moganopterus b = this.q;
        BlockPos home = b.getHome();
        if (home == null) {
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 h = Vec3.atBottomCenterOf(home);
        double flat = Math.sqrt(Mth.square(h.x - b.getX()) + Mth.square(h.z - b.getZ()));
        b.setFlyTarget(new Vec3(h.x, b.groundBelow(h.x, h.z) + (flat > 16.0D ? 16.0D : 4.0D), h.z), 0.8D);
        if (flat < 14.0D || this.modeTicks > 1600) {
            BlockPos perch = this.findPerch(home);
            if (perch != null) {
                this.setMode(Mode.PERCH);
                this.point = Vec3.atBottomCenterOf(perch);
            } else {
                this.setMode(Mode.LAND);
            }
        }
    }

    /** A high place near the colony: a cliff top or a treetop with open air above, preferring rock above water. */
    @Nullable
    private BlockPos findPerch(BlockPos around) {
        Moganopterus b = this.q;
        BlockPos best = null;
        int bestScore = Integer.MIN_VALUE;
        int ground = b.groundBelow(around.getX(), around.getZ());
        for (int i = 0; i < 48; i++) {
            int x = around.getX() + b.getRandom().nextInt(33) - 16;
            int z = around.getZ() + b.getRandom().nextInt(33) - 16;
            int y = b.groundBelow(x, z) - 1;
            BlockPos top = new BlockPos(x, y, z);
            BlockState state = b.level().getBlockState(top);
            if (state.isAir() || !state.getFluidState().isEmpty()) continue;
            if (!b.level().getBlockState(top.above()).isAir() || !b.level().getBlockState(top.above(2)).isAir()) continue;
            boolean tree = state.getBlock() instanceof LeavesBlock;
            boolean water = false;
            for (int[] o : new int[][]{{4, 0}, {-4, 0}, {0, 4}, {0, -4}}) water |= b.waterAt(x + o[0], z + o[1]);
            int score = y + (tree ? 1 : 3) + (water ? 4 : 0);
            if (y >= ground + 2 && score > bestScore) {
                bestScore = score;
                best = top.above();
            }
        }
        return best;
    }

    private void toPerch() {
        Moganopterus b = this.q;
        if (this.point == null) {
            this.setMode(Mode.LAND);
            return;
        }
        double d = b.position().distanceTo(this.point);
        b.setFlyTarget(d > 7.0D ? this.point.add(0.0D, 4.0D, 0.0D) : this.point.add(0.0D, 0.6D, 0.0D), d > 7.0D ? 0.6D : 0.35D);
        if (d < 1.6D || b.onGround() && d < 3.0D) {
            b.land();
            b.setPerched(true);
            ModLog.info("{} settles on its roost at {}", ModLog.who(b), BlockPos.containing(this.point).toShortString());
        } else if (this.modeTicks > 400) {
            this.setMode(Mode.LAND);
        }
    }

    // ---- escape, land

    private void escape() {
        Moganopterus b = this.q;
        LivingEntity from = b.getEscapeFrom();
        if (this.point == null) {
            Vec3 away = from != null ? b.position().subtract(from.position()).multiply(1.0D, 0.0D, 1.0D) : b.getLookAngle();
            away = away.lengthSqr() > 1.0E-4D ? away.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 p = b.position().add(away.scale(40.0D));
            this.point = new Vec3(p.x, b.groundBelow(p.x, p.z) + 16.0D, p.z);
        }
        b.setFlyTarget(this.point, 0.95D);
        if (b.position().distanceTo(this.point) < 8.0D || this.modeTicks > 600) {
            b.endEscape();
            this.setMode(Mode.HOME);
        }
    }

    private void descend() {
        Moganopterus b = this.q;
        if (this.point == null) {
            // glide down ahead to open, dry ground (the bank, never onto water)
            Vec3 ahead = b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            this.point = b.position().add(ahead.scale(8.0D));
            for (int i = 0; i < 16; i++) {
                double x = b.getX() + (i == 0 ? ahead.x * 8.0D : (b.getRandom().nextDouble() - 0.5D) * 40.0D);
                double z = b.getZ() + (i == 0 ? ahead.z * 8.0D : (b.getRandom().nextDouble() - 0.5D) * 40.0D);
                int y = b.groundBelow(x, z);
                if (!b.waterAt(x, z)) {
                    this.point = new Vec3(x, y, z);
                    break;
                }
            }
        }
        b.setFlyTarget(this.point, 0.45D);
        if (this.modeTicks > 360 && !b.level().getFluidState(b.blockPosition().below()).is(FluidTags.WATER)) b.land();
    }
}
