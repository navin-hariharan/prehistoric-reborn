package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Cearadactylus;
import com.prehistoricreborn.entity.IndominusAction;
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

/**
 * The Cearadactylus' flight (the Pteranodon's flight goal, reworked for a fish-grabber that skims). It launches off all
 * fours (the quad launch: {@link Cearadactylus#takeOff}) and:
 * <ul>
 *   <li><b>SKIM</b> - hungry, it flies out over open water, lines up a long straight run, drops to the surface and
 *       skims it, jaws parted, the toothed rosette cutting the water ({@link Cearadactylus#skimTick}); a catch and it
 *       pulls up and makes for a perch; nothing, and it comes round for another pass (up to three);</li>
 *   <li><b>HUNT / DIVE</b> - small prey, or whoever it is mobbing (its nest, its colony): it climbs over them, circles,
 *       then dives jaws first, strikes and pulls up, and comes round again (Crichton's aviary: up to the top, and
 *       down on them); a fish it has seen in the water it goes for with a skimming pass;</li>
 *   <li><b>PATROL</b> - long soaring circles over its range, then it settles on a high <b>PERCH</b> - a cliff top, a
 *       treetop - or goes <b>HOME</b> to its roost;</li>
 *   <li><b>ESCAPE</b> - a big predator came for it: up and away.</li>
 * </ul>
 * Gliding costs little stamina, flapping more; worn out it comes down to rest.
 */
public class CearadactylusFlightGoal extends net.minecraft.world.entity.ai.goal.Goal {
    private enum Mode { HUNT, DIVE, SKIM, PATROL, PERCH, HOME, ESCAPE, LAND }

    private static final int MAX_FLIGHT = 3000;
    private static final int MAX_PASSES = 3;

    private final Cearadactylus bird;
    private Mode mode = Mode.PATROL;
    private int ticks;
    private int modeTicks;
    private int cooldown = 100;
    private int patrolIn = 300;
    private float circle;
    private int dives;
    private int passes;
    @Nullable
    private BlockPos spot;
    @Nullable
    private Vec3 point;
    // ---- the skimming run: start, end, the water surface's height; whether it is on the run (low) yet
    @Nullable
    private Vec3 runStart, runEnd;
    private double surface;
    private boolean onRun;
    @Nullable
    private LivingEntity escapeFrom;

    public CearadactylusFlightGoal(Cearadactylus bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    // =========================================================================== when it flies

    @Override
    public boolean canUse() {
        Cearadactylus b = this.bird;
        if (b.getCarried() != null) return false;                         // (a carried prey: FlightSnatch)
        if (b.isFlying()) {                                            // (launched away, caught the air, loaded in the air)
            this.escapeFrom = b.takeEscapeFrom();
            LivingEntity t = b.getTarget();
            this.mode = this.escapeFrom != null ? Mode.ESCAPE : t != null && t.isAlive() ? Mode.HUNT : Mode.LAND;
            b.consumeCaughtAir();
            return true;
        }
        if (this.cooldown > 0) this.cooldown--;
        if (b.isBaby() || b.isActionLocked() || b.isSleeping() || this.cooldown > 0 || b.getFlightStamina() < 0.35F
                || !com.prehistoricreborn.IndominusConfig.cearaFlight()) {
            return false;
        }
        if (b.isInWater() && !b.isUnderWater()) return this.begin(Mode.PATROL, "takes off from the water");
        LivingEntity target = b.getTarget();
        if (target != null && target.isAlive()) {
            double dist = b.distanceTo(target);
            if (target instanceof AbstractFish && dist < 40.0D) return this.begin(Mode.HUNT, "goes for " + ModLog.who(target) + " in the water");
            if (!b.isTargetVisible() && !b.isPerched()) return false;
            if (b.isPerched() && dist < 40.0D) return this.begin(Mode.HUNT, "launches from its perch at " + ModLog.who(target));
            if (target.getY() - b.getY() > 2.0D && dist < 40.0D) return this.begin(Mode.HUNT, ModLog.who(target) + " is up out of reach");
            if (dist > 5.0D && dist < 48.0D) return this.begin(Mode.HUNT, "attacks " + ModLog.who(target) + " from the air");
            if (dist > 2.5D && b.getRandom().nextInt(20) == 0) return this.begin(Mode.HUNT, "takes to the air to dive at " + ModLog.who(target));
            return false;
        }
        if (b.wantsToFish() && b.getFlightStamina() > 0.5F && this.planRun(40)) {
            return this.begin(Mode.SKIM, "flies out to skim for fish");
        }
        if (b.isRestTime()) return false;
        if (b.isPerched()) {
            if (b.getPerchTicks() > 1200 + b.getRandom().nextInt(1200)) return this.begin(Mode.PATROL, "leaves its perch to soar");
            return false;
        }
        BlockPos roost = b.getRoost();
        if (roost != null && roost.distSqr(b.blockPosition()) > 40 * 40 && b.getRandom().nextInt(200) == 0) {
            return this.begin(Mode.HOME, "heads back to its roost");
        }
        if (--this.patrolIn <= 0) {
            this.patrolIn = 500 + b.getRandom().nextInt(900);
            if (b.getHealth() >= b.getMaxHealth() * 0.5F) return this.begin(Mode.PATROL, "soars over its range");
        }
        return false;
    }

    private boolean begin(Mode mode, String why) {
        this.mode = mode;
        ModLog.info("{} takes to the air: {}", ModLog.who(this.bird), why);
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.bird.isFlying() && this.bird.isAlive() && this.bird.getCarried() == null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.modeTicks = 0;
        this.dives = 0;
        this.passes = 0;
        this.onRun = false;
        this.point = null;
        this.circle = this.bird.getRandom().nextFloat() * 6.2831855F;
        this.bird.setPerched(false);
        if (!this.bird.isFlying()) this.bird.takeOff();
    }

    @Override
    public void stop() {
        this.cooldown = 60 + this.bird.getRandom().nextInt(80);
        this.bird.setDiving(false);
        this.bird.setSkimming(false);
        this.runStart = this.runEnd = null;
        this.escapeFrom = null;
    }

    private void setMode(Mode m) {
        if (m != this.mode) ModLog.debug("{} flight: {} -> {}", ModLog.who(this.bird), this.mode, m);
        if (this.mode == Mode.SKIM && m != Mode.SKIM) this.bird.setSkimming(false);
        this.mode = m;
        this.modeTicks = 0;
        this.point = null;
    }

    // =========================================================================== flying

    @Override
    public void tick() {
        Cearadactylus b = this.bird;
        this.ticks++;
        this.modeTicks++;
        LivingEntity target = b.getTarget();
        boolean hunting = target != null && target.isAlive();
        boolean worn = b.getFlightStamina() < 0.1F || this.ticks > MAX_FLIGHT;
        if (worn && this.mode != Mode.DIVE && this.mode != Mode.LAND && this.mode != Mode.PERCH && !(this.mode == Mode.SKIM && this.onRun)) {
            this.toPerchOrLand();
        }
        if (hunting && (this.mode == Mode.PATROL || this.mode == Mode.PERCH || this.mode == Mode.HOME)) this.setMode(Mode.HUNT);
        switch (this.mode) {
            case HUNT -> this.hunt(target);
            case DIVE -> this.dive(target);
            case SKIM -> this.skim();
            case PATROL -> this.patrol();
            case PERCH, HOME -> this.toPerch();
            case ESCAPE -> this.escape();
            case LAND -> this.descend();
        }
        // touched down (not in a dive, not over the water): it lands
        if (b.isFlying() && this.ticks > 15 && b.onGround() && this.mode != Mode.DIVE && this.mode != Mode.SKIM && !b.isInWater()) {
            b.land();
        }
    }

    // ---- the hunt: up over the quarry, circling, then the dive

    private void hunt(@Nullable LivingEntity target) {
        Cearadactylus b = this.bird;
        if (target == null || !target.isAlive()) {
            this.setMode(Mode.PATROL);
            return;
        }
        if (target instanceof AbstractFish && target.isInWater()) {              // a fish: a skimming pass right over it
            BlockPos top = BlockPos.containing(target.getX(), b.groundBelow(target.getX(), target.getZ()) - 1, target.getZ());
            Vec3 dir = new Vec3(target.getX() - b.getX(), 0.0D, target.getZ() - b.getZ());
            if (b.level().getFluidState(top).is(FluidTags.WATER) && this.setRun(top, dir)) {
                this.setMode(Mode.SKIM);
            } else {
                b.setTarget(null);
                this.setMode(Mode.PATROL);
            }
            return;
        }
        double alt = Math.max(target.getY() + 7.0D, b.groundBelow(target.getX(), target.getZ()) + 7.0D);
        this.circle += 0.07F;
        double r = 7.0D;
        b.setFlyTarget(new Vec3(target.getX() + Mth.cos(this.circle) * r, alt, target.getZ() + Mth.sin(this.circle) * r), 0.65D);
        b.getLookControl().setLookAt(target, 30.0F, 30.0F);
        boolean high = b.getY() > target.getY() + 3.5D;
        boolean seen = b.quarryAware(target);
        if (high && this.modeTicks > (seen ? 10 : 25) && b.hasLineOfSight(target) && b.getRandom().nextInt(seen ? 2 : 6) == 0) {
            ModLog.info("{} folds its wings and DIVES at {}", ModLog.who(b), ModLog.who(target));
            if (b.getRandom().nextInt(3) == 0) b.playAction(IndominusAction.ROAR);
            b.setDiving(true);
            this.setMode(Mode.DIVE);
        } else if (this.modeTicks > 400) {
            this.toPerchOrLand();
        }
    }

    /** Straight at it, jaws first; the stab on contact, then it pulls up and comes round again. */
    private void dive(@Nullable LivingEntity target) {
        Cearadactylus b = this.bird;
        if (target == null || !target.isAlive()) {
            b.setDiving(false);
            this.setMode(Mode.PATROL);
            return;
        }
        Vec3 aim = target.getEyePosition().add(0.0D, -0.2D, 0.0D).add(target.getDeltaMovement().scale(2.5D));
        b.setFlyTarget(aim, 1.0D);
        b.getLookControl().setLookAt(target, 60.0F, 60.0F);
        double reach = Math.sqrt(target.getBoundingBox().distanceToSqr(b.position().add(0.0D, 0.4D, 0.0D)));
        if (reach < 1.6D) {
            b.diveStrike(target);
            b.setDiving(false);
            Vec3 v = b.getDeltaMovement();
            b.setDeltaMovement(v.x, 0.55D, v.z);                         // and pulls up
            this.afterPass(target);
            return;
        }
        if (this.modeTicks > 70 || b.onGround() && reach > 2.5D) {
            b.setDiving(false);
            b.setDeltaMovement(b.getDeltaMovement().x, 0.5D, b.getDeltaMovement().z);
            this.afterPass(target);
        }
    }

    private void afterPass(LivingEntity target) {
        boolean again = target.isAlive() && ++this.dives < 5 && this.bird.getFlightStamina() > 0.15F;
        if (again) {
            this.setMode(Mode.HUNT);
        } else {
            this.toPerchOrLand();
        }
    }

    // ---- the skim: line up a run over open water, drop to the surface, skim it, climb away

    /** A straight run over open water within range: at least ~12 blocks of surface along one line. */
    private boolean planRun(int range) {
        Cearadactylus b = this.bird;
        for (int i = 0; i < 40; i++) {
            int x = Mth.floor(b.getX()) + b.getRandom().nextInt(range * 2 + 1) - range;
            int z = Mth.floor(b.getZ()) + b.getRandom().nextInt(range * 2 + 1) - range;
            BlockPos top = new BlockPos(x, b.groundBelow(x, z) - 1, z);
            if (!b.level().getFluidState(top).is(FluidTags.WATER)) continue;
            double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
            if (this.setRun(top, new Vec3(Math.cos(a), 0.0D, Math.sin(a)))) return true;
        }
        return false;
    }

    /** A run through {@code mid} along {@code dir}: open water (and open sky) the whole way. */
    private boolean setRun(BlockPos mid, Vec3 dir) {
        Cearadactylus b = this.bird;
        if (dir.lengthSqr() < 1.0E-4D) dir = new Vec3(1.0D, 0.0D, 0.0D);
        dir = dir.normalize();
        Vec3 c = Vec3.atBottomCenterOf(mid);
        for (int k = -6; k <= 6; k++) {
            double x = c.x + dir.x * k, z = c.z + dir.z * k;
            int top = b.groundBelow(x, z) - 1;
            if (top != mid.getY() || !b.level().getFluidState(BlockPos.containing(x, top, z)).is(FluidTags.WATER)) return false;
        }
        this.surface = mid.getY() + 1.0D;
        this.runStart = new Vec3(c.x - dir.x * 7.0D, this.surface, c.z - dir.z * 7.0D);
        this.runEnd = new Vec3(c.x + dir.x * 7.0D, this.surface, c.z + dir.z * 7.0D);
        this.onRun = false;
        return true;
    }

    private void skim() {
        Cearadactylus b = this.bird;
        if (this.runStart == null || this.runEnd == null) {
            this.setMode(Mode.PATROL);
            return;
        }
        Vec3 along = this.runEnd.subtract(this.runStart).normalize();
        if (!this.onRun) {
            // in from behind the start, a little high, lined up with the run
            Vec3 approach = this.runStart.subtract(along.scale(6.0D)).add(0.0D, 4.0D, 0.0D);
            double d = b.position().distanceTo(approach);
            Vec3 onLine = this.runStart.add(0.0D, 0.25D, 0.0D);
            if (d > 3.0D && this.modeTicks < 300 && b.position().distanceTo(onLine) > 4.0D) {
                b.setFlyTarget(approach, 0.6D);
                return;
            }
            this.onRun = true;
            this.modeTicks = 0;
            b.setSkimming(true);
            ModLog.debug("{} drops to the water for a skimming pass", ModLog.who(b));
        }
        // the pass: low and level, just above the surface, the rosette in the water
        Vec3 aim = this.runEnd.add(along.scale(3.0D)).add(0.0D, 0.25D, 0.0D);
        b.setFlyTarget(aim, 0.55D);
        double past = b.position().subtract(this.runStart).dot(along);
        boolean low = b.getY() < this.surface + 1.0D;
        if (low && b.skimTick()) {
            this.pullUp();
            this.spot = this.findPerch();
            this.setMode(this.spot != null ? Mode.PERCH : Mode.PATROL);  // (to eat it in peace)
            return;
        }
        if (past > 14.0D + 2.0D || this.modeTicks > 90) {
            boolean caught = low && b.endSkimPass();
            this.pullUp();
            if (caught) {
                this.spot = this.findPerch();
                this.setMode(this.spot != null ? Mode.PERCH : Mode.PATROL);
            } else if (++this.passes < MAX_PASSES && b.getFlightStamina() > 0.25F && this.planRun(24)) {
                this.onRun = false;
                this.modeTicks = 0;
            } else {
                this.setMode(Mode.PATROL);
            }
        }
    }

    private void pullUp() {
        Cearadactylus b = this.bird;
        b.setSkimming(false);
        Vec3 v = b.getDeltaMovement();
        b.setDeltaMovement(v.x, 0.45D, v.z);
        LivingEntity t = b.getTarget();
        if (t instanceof AbstractFish) b.setTarget(null);
    }

    // ---- soaring, perching, home

    private void patrol() {
        Cearadactylus b = this.bird;
        if (this.point == null || b.position().distanceTo(this.point) < 4.0D || this.modeTicks % 240 == 0) {
            BlockPos roost = b.getRoost();
            BlockPos centre = roost != null && roost.distSqr(b.blockPosition()) < 64 * 64 ? roost : b.blockPosition();
            double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
            double d = 12.0D + b.getRandom().nextDouble() * 20.0D;
            double x = centre.getX() + Math.cos(a) * d;
            double z = centre.getZ() + Math.sin(a) * d;
            this.point = new Vec3(x, b.groundBelow(x, z) + 12.0D + b.getRandom().nextDouble() * 10.0D, z);
        }
        b.setFlyTarget(this.point, 0.55D);
        if (this.modeTicks > 300 + b.getRandom().nextInt(300) || b.getFlightStamina() < 0.25F) this.toPerchOrLand();
    }

    private void toPerchOrLand() {
        Cearadactylus b = this.bird;
        b.setDiving(false);
        BlockPos roost = b.getRoost();
        if (roost != null && roost.distSqr(b.blockPosition()) < 48 * 48 && !b.level().getBlockState(roost.below()).isAir()) {
            this.spot = roost;
            this.setMode(Mode.HOME);
        } else {
            this.spot = this.findPerch();
            this.setMode(this.spot != null ? Mode.PERCH : Mode.LAND);
        }
    }

    /** A high place to watch from: a cliff top or a treetop, preferring bare rock high above its surroundings. */
    @Nullable
    private BlockPos findPerch() {
        Cearadactylus b = this.bird;
        BlockPos best = null;
        int bestScore = Integer.MIN_VALUE;
        int ground = b.groundBelow(b.getX(), b.getZ());
        for (int i = 0; i < 48; i++) {
            int x = Mth.floor(b.getX()) + b.getRandom().nextInt(49) - 24;
            int z = Mth.floor(b.getZ()) + b.getRandom().nextInt(49) - 24;
            int y = b.groundBelow(x, z) - 1;
            BlockPos top = new BlockPos(x, y, z);
            BlockState state = b.level().getBlockState(top);
            if (state.isAir() || !state.getFluidState().isEmpty()) continue;
            if (!b.level().getBlockState(top.above()).isAir() || !b.level().getBlockState(top.above(2)).isAir()) continue;
            boolean tree = state.getBlock() instanceof LeavesBlock;
            int drop = 0;
            for (int[] o : new int[][]{{4, 0}, {-4, 0}, {0, 4}, {0, -4}}) {
                drop = Math.max(drop, y - b.groundBelow(x + o[0], z + o[1]));
            }
            int score = y + (tree ? 2 : 3) + Math.min(drop, 12);
            if (y > ground + 2 && score > bestScore) {
                bestScore = score;
                best = top.above();
            }
        }
        return best;
    }

    private void toPerch() {
        Cearadactylus b = this.bird;
        if (this.spot == null) {
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 s = Vec3.atBottomCenterOf(this.spot);
        double d = b.position().distanceTo(s);
        b.setFlyTarget(d > 7.0D ? s.add(0.0D, 4.0D, 0.0D) : s.add(0.0D, 0.5D, 0.0D), d > 7.0D ? 0.55D : 0.35D);
        if (d < 1.5D || b.onGround() && d < 3.0D) {
            b.land();
            b.setPerched(true);
            if (b.getRoost() == null) b.setRoost(this.spot);
            ModLog.info("{} settles at {} {}", ModLog.who(b), this.mode == Mode.HOME ? "its roost" : "a perch", this.spot.toShortString());
        } else if (this.modeTicks > 400) {
            this.setMode(Mode.LAND);
        }
    }

    private void escape() {
        Cearadactylus b = this.bird;
        if (this.point == null) {
            LivingEntity from = this.escapeFrom;
            Vec3 away = from != null ? b.position().subtract(from.position()).multiply(1.0D, 0.0D, 1.0D) : b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            away = away.lengthSqr() > 1.0E-4D ? away.normalize() : new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 p = b.position().add(away.scale(24.0D));
            this.point = new Vec3(p.x, b.groundBelow(p.x, p.z) + 12.0D, p.z);
        }
        b.setFlyTarget(this.point, 0.75D);
        if (b.position().distanceTo(this.point) < 4.0D || this.modeTicks > 300) {
            this.escapeFrom = null;
            this.toPerchOrLand();
        }
    }

    private void descend() {
        Cearadactylus b = this.bird;
        if (this.point == null) {
            // glide down ahead to dry land (never onto water)
            Vec3 ahead = b.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
            this.point = b.position().add(ahead.scale(6.0D));
            for (int i = 0; i < 16; i++) {
                double x = b.getX() + (i == 0 ? ahead.x * 6.0D : (b.getRandom().nextDouble() - 0.5D) * 40.0D);
                double z = b.getZ() + (i == 0 ? ahead.z * 6.0D : (b.getRandom().nextDouble() - 0.5D) * 40.0D);
                int y = b.groundBelow(x, z);
                if (b.level().getFluidState(BlockPos.containing(x, y - 1, z)).isEmpty()) {
                    this.point = new Vec3(x, y, z);
                    break;
                }
            }
        }
        b.setFlyTarget(this.point, 0.45D);
        if (this.modeTicks > 260 && !b.level().getFluidState(b.blockPosition().below()).is(FluidTags.WATER)) b.land();
    }
}
