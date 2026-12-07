package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.Pteranodon;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Pteranodon's own flight (the Mutadon's flight goal, reworked for a big soaring sea-bird). It takes off:
 * <ul>
 *   <li><b>to hunt from the air</b> - it climbs over its quarry, circles, then DIVES at its head: the beak stabs and
 *       it pulls up and comes round again (the snatch - grabbing prey and carrying it off to drop it from a height - is
 *       {@link com.prehistoricreborn.entity.flight.FlightSnatch}, a goal of its own that takes over the flight);</li>
 *   <li><b>to fish</b> - hungry (or, tamed, to fetch one for its owner) it flies out over water, plunges beak-first to
 *       the surface and scoops up a fish;</li>
 *   <li><b>to follow its owner</b> (tamed) when they get far ahead, climb high, or glide off with an elytra;</li>
 *   <li><b>to soar</b> over its range, then settle on a high perch - a cliff, a treetop, a roof - or go home to its
 *       roost.</li>
 * </ul>
 * Soaring costs little stamina, flapping more; worn out it comes down to rest.
 */
public class PteranodonFlightGoal extends net.minecraft.world.entity.ai.goal.Goal {
    private enum Mode { HUNT, DIVE, FISH, PATROL, PERCH, HOME, FOLLOW, LAND }

    private static final int MAX_FLIGHT = 2400;

    private final Pteranodon bird;
    private Mode mode = Mode.PATROL;
    private int ticks;
    private int modeTicks;
    private int cooldown = 100;
    private int patrolIn = 300;
    private float circle;
    private int dives;
    @Nullable
    private BlockPos spot;
    @Nullable
    private Vec3 point;

    public PteranodonFlightGoal(Pteranodon bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    // =========================================================================== when it flies

    @Override
    public boolean canUse() {
        Pteranodon b = this.bird;
        if (b.getControllingPassenger() != null || b.getCarried() != null) return false;     // (a carried prey: FlightSnatch)
        if (b.isFlying()) {                                            // (caught the air from a fall, or loaded in the air)
            LivingEntity t = b.getTarget();
            this.mode = t != null && t.isAlive() ? Mode.HUNT : Mode.LAND;
            b.consumeCaughtAir();
            return true;
        }
        if (this.cooldown > 0) this.cooldown--;
        if (b.isBaby() || b.isSitting() || b.isActionLocked() || b.isSleeping() || this.cooldown > 0 || b.getFlightStamina() < 0.35F) {
            return false;
        }
        if (b.isInWater() && !b.isUnderWater()) return this.begin(Mode.PATROL, "takes off from the water");
        LivingEntity owner = b.isTame() ? b.getOwner() : null;
        if (owner != null && owner.level() == b.level() && !b.hasFishForOwner()) {
            double d = b.distanceTo(owner);
            if (d > 22.0D || d > 8.0D && owner.getY() - b.getY() > 6.0D || owner.isFallFlying() && d > 6.0D) {
                return this.begin(Mode.FOLLOW, "flies after its owner");
            }
        }
        LivingEntity target = b.getTarget();
        if (target != null && target.isAlive()) {
            double dist = b.distanceTo(target);
            double up = target.getY() - b.getY();
            if (target instanceof AbstractFish && dist < 40.0D) return this.begin(Mode.HUNT, "goes for " + ModLog.who(target) + " in the water");
            if (!b.isTargetVisible() && !b.isPerched()) return false;
            if (b.isPerched() && dist < 40.0D) return this.begin(Mode.HUNT, "launches from its perch at " + ModLog.who(target));
            if (up > 2.5D && dist < 40.0D) return this.begin(Mode.HUNT, ModLog.who(target) + " is up out of reach");
            if (dist > 7.0D && dist < 48.0D) return this.begin(Mode.HUNT, "attacks " + ModLog.who(target) + " from the air");
            if (dist > 3.0D && b.getRandom().nextInt(30) == 0) return this.begin(Mode.HUNT, "takes to the air to dive at " + ModLog.who(target));
            return false;
        }
        if (b.wantsToFish() && (!b.isTame() || owner != null && b.distanceTo(owner) < 24.0D)) {
            BlockPos water = this.findWater(32);
            if (water != null) {
                this.spot = water;
                return this.begin(Mode.FISH, "goes fishing at " + water.toShortString());
            }
        }
        if (b.isTame()) return false;                                   // (a pet stays with its owner)
        if (b.isPerched()) {
            if (b.getPerchTicks() > (1200 + b.getRandom().nextInt(1200)) / com.prehistoricreborn.entity.flight.AirborneHabits.airborne()) return this.begin(Mode.PATROL, "leaves its perch to soar");
            return false;
        }
        BlockPos roost = b.getRoost();
        if (roost != null && roost.distSqr(b.blockPosition()) > 40 * 40 && b.getRandom().nextInt(200) == 0) {
            return this.begin(Mode.HOME, "heads back to its roost");
        }
        if (--this.patrolIn <= 0) {
            this.patrolIn = com.prehistoricreborn.entity.flight.AirborneHabits.launchDelay(b.getRandom(), 300, 500);   // (mostly on the wing)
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
        return this.bird.isFlying() && this.bird.isAlive() && this.bird.getControllingPassenger() == null && this.bird.getCarried() == null;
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
        this.point = null;
        this.circle = this.bird.getRandom().nextFloat() * 6.2831855F;
        this.bird.setPerched(false);
        if (!this.bird.isFlying()) this.bird.takeOff();
    }

    @Override
    public void stop() {
        this.cooldown = 80 + this.bird.getRandom().nextInt(80);
        this.bird.setDiving(false);
    }

    private void setMode(Mode m) {
        if (m != this.mode) ModLog.debug("{} flight: {} -> {}", ModLog.who(this.bird), this.mode, m);
        this.mode = m;
        this.modeTicks = 0;
        this.point = null;
    }

    // =========================================================================== flying

    @Override
    public void tick() {
        Pteranodon b = this.bird;
        this.ticks++;
        this.modeTicks++;
        LivingEntity target = b.getTarget();
        boolean hunting = target != null && target.isAlive();
        boolean worn = b.getFlightStamina() < 0.1F || this.ticks > MAX_FLIGHT;
        if (worn && this.mode != Mode.DIVE && this.mode != Mode.LAND && this.mode != Mode.PERCH) {
            this.setMode(Mode.LAND);
        }
        if (hunting && (this.mode == Mode.PATROL || this.mode == Mode.PERCH || this.mode == Mode.HOME)) this.setMode(Mode.HUNT);
        switch (this.mode) {
            case HUNT -> this.hunt(target);
            case DIVE -> this.dive(target);
            case FISH -> this.fish();
            case PATROL -> this.patrol();
            case PERCH, HOME -> this.toPerch();
            case FOLLOW -> this.follow();
            case LAND -> this.descend();
        }
        // touched down (not in a dive): it lands
        if (b.isFlying() && this.ticks > 15 && b.onGround() && this.mode != Mode.DIVE
                && this.mode != Mode.FISH && !b.isInWater()) {
            b.land();
        }
    }

    /** Climbs above the quarry and circles it, then dives. */
    private void hunt(@Nullable LivingEntity target) {
        Pteranodon b = this.bird;
        if (target == null || !target.isAlive()) {
            this.setMode(b.isTame() ? Mode.FOLLOW : Mode.PATROL);
            return;
        }
        double alt = Math.max(target.getY() + 8.0D, b.groundBelow(target.getX(), target.getZ()) + 8.0D);
        this.circle += 0.06F;
        double r = 8.0D;
        Vec3 p = new Vec3(target.getX() + Mth.cos(this.circle) * r, alt, target.getZ() + Mth.sin(this.circle) * r);
        b.setFlyTarget(p, 0.7D);
        b.getLookControl().setLookAt(target, 30.0F, 30.0F);
        boolean high = b.getY() > target.getY() + 4.0D;
        // (a quarry that has seen it overhead gets the stoop at once; an unaware one is circled, out of its eyes, first)
        boolean seen = b.quarryAware(target);
        if (high && this.modeTicks > (seen ? 10 : 30) && b.hasLineOfSight(target) && b.getRandom().nextInt(seen ? 2 : 8) == 0) {
            ModLog.info("{} folds its wings and DIVES at {}", ModLog.who(b), ModLog.who(target));
            b.playAction(IndominusAction.ROAR);
            b.setDiving(true);
            this.setMode(Mode.DIVE);
        } else if (this.modeTicks > 400) {
            this.setMode(Mode.LAND);
        }
    }

    /** Straight at the quarry's head; stabs on contact and pulls up. */
    private void dive(@Nullable LivingEntity target) {
        Pteranodon b = this.bird;
        if (target == null || !target.isAlive()) {
            b.setDiving(false);
            this.setMode(Mode.PATROL);
            return;
        }
        Vec3 aim = target.getEyePosition().add(target.getDeltaMovement().scale(3.0D));
        b.setFlyTarget(aim, 1.1D);
        b.getLookControl().setLookAt(target, 60.0F, 60.0F);
        double reach = Math.sqrt(target.getBoundingBox().distanceToSqr(b.position().add(0.0D, 0.5D, 0.0D)));
        if (reach < 1.8D) {
            b.diveStrike(target);
            b.setDiving(false);
            Vec3 v = b.getDeltaMovement();
            b.setDeltaMovement(v.x, 0.55D, v.z);                         // and pulls up
            this.setMode(++this.dives >= 4 ? Mode.LAND : Mode.HUNT);
            return;
        }
        if (this.modeTicks > 70 || b.onGround() && reach > 3.0D) {
            b.setDiving(false);
            b.setDeltaMovement(b.getDeltaMovement().x, 0.5D, b.getDeltaMovement().z);
            this.setMode(++this.dives >= 4 ? Mode.LAND : Mode.HUNT);
        }
    }

    // ---- fishing

    private void fish() {
        Pteranodon b = this.bird;
        if (this.spot == null) {
            this.setMode(Mode.LAND);
            return;
        }
        double surface = this.spot.getY() + 1.0D;
        Vec3 over = new Vec3(this.spot.getX() + 0.5D, surface, this.spot.getZ() + 0.5D);
        double flat = Math.sqrt(Mth.square(over.x - b.getX()) + Mth.square(over.z - b.getZ()));
        if (!b.isDiving()) {
            b.setFlyTarget(over.add(0.0D, 10.0D, 0.0D), 0.65D);
            if (flat < 5.0D && b.getY() > surface + 5.0D) {
                b.setDiving(true);                                   // the plunge
                b.playAction(IndominusAction.ROAR);
            } else if (this.modeTicks > 500) {
                this.setMode(Mode.LAND);
            }
            return;
        }
        b.setFlyTarget(over.add(0.0D, -0.5D, 0.0D), 1.0D);
        if (b.getY() < surface + 0.8D || b.isInWater()) {
            b.scoopFish();
            b.setDiving(false);
            b.setDeltaMovement(b.getDeltaMovement().x, 0.8D, b.getDeltaMovement().z);       // back up off the water
            this.spot = null;
            this.setMode(b.hasFishForOwner() ? Mode.FOLLOW : b.isTame() ? Mode.FOLLOW : Mode.PATROL);
        } else if (this.modeTicks > 120 && b.isDiving()) {
            b.setDiving(false);
            this.setMode(Mode.PATROL);
        }
    }

    /** A water surface (open to the sky) within range: the column's top block is water. */
    @Nullable
    private BlockPos findWater(int range) {
        Pteranodon b = this.bird;
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 48; i++) {
            int x = Mth.floor(b.getX()) + b.getRandom().nextInt(range * 2 + 1) - range;
            int z = Mth.floor(b.getZ()) + b.getRandom().nextInt(range * 2 + 1) - range;
            BlockPos top = new BlockPos(x, b.groundBelow(x, z) - 1, z);
            if (!b.level().getFluidState(top).is(FluidTags.WATER) || !b.level().getFluidState(top.below()).is(FluidTags.WATER)) continue;
            double d = top.distSqr(b.blockPosition());
            if (d < bestD) {
                bestD = d;
                best = top;
            }
        }
        return best;
    }

    // ---- soaring, perching, home

    private void patrol() {
        Pteranodon b = this.bird;
        if (this.point == null || b.position().distanceTo(this.point) < 4.0D || this.modeTicks % 240 == 0) {
            // wide soaring circles over its range (and its roost)
            BlockPos centre = b.getRoost() != null && b.getRoost().distSqr(b.blockPosition()) < 64 * 64 ? b.getRoost() : b.blockPosition();
            double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
            double d = 14.0D + b.getRandom().nextDouble() * 22.0D;
            double x = centre.getX() + Math.cos(a) * d;
            double z = centre.getZ() + Math.sin(a) * d;
            this.point = new Vec3(x, b.groundBelow(x, z) + 14.0D + b.getRandom().nextDouble() * 10.0D, z);
        }
        b.setFlyTarget(this.point, 0.6D);
        if (this.modeTicks > 300 + b.getRandom().nextInt(300) || b.getFlightStamina() < 0.25F) {
            BlockPos roost = b.getRoost();
            if (roost != null && roost.distSqr(b.blockPosition()) < 48 * 48 && !b.level().getBlockState(roost.below()).isAir()) {
                this.spot = roost;
                this.setMode(Mode.HOME);
            } else {
                this.spot = this.findPerch();
                this.setMode(this.spot != null ? Mode.PERCH : Mode.LAND);
            }
        }
    }

    /** A high place to watch from: a cliff top, a treetop, a roof - preferring bare rock high above its surroundings. */
    @Nullable
    private BlockPos findPerch() {
        Pteranodon b = this.bird;
        BlockPos best = null;
        int bestScore = Integer.MIN_VALUE;
        int ground = b.groundBelow(b.getX(), b.getZ());
        for (int i = 0; i < 48; i++) {
            int x = Mth.floor(b.getX()) + b.getRandom().nextInt(57) - 28;
            int z = Mth.floor(b.getZ()) + b.getRandom().nextInt(57) - 28;
            int y = b.groundBelow(x, z) - 1;
            BlockPos top = new BlockPos(x, y, z);
            BlockState state = b.level().getBlockState(top);
            if (state.isAir() || !state.getFluidState().isEmpty()) continue;
            if (!b.level().getBlockState(top.above()).isAir() || !b.level().getBlockState(top.above(2)).isAir()) continue;
            boolean tree = state.getBlock() instanceof LeavesBlock;
            // a cliff: much lower ground a few blocks away
            int drop = 0;
            for (int[] o : new int[][]{{4, 0}, {-4, 0}, {0, 4}, {0, -4}}) {
                drop = Math.max(drop, y - b.groundBelow(x + o[0], z + o[1]));
            }
            int score = y + (tree ? 1 : 3) + Math.min(drop, 12);
            if (y > ground + 3 && score > bestScore) {
                bestScore = score;
                best = top.above();
            }
        }
        return best;
    }

    private void toPerch() {
        Pteranodon b = this.bird;
        if (this.spot == null) {
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 s = Vec3.atBottomCenterOf(this.spot);
        double d = b.position().distanceTo(s);
        b.setFlyTarget(d > 7.0D ? s.add(0.0D, 4.0D, 0.0D) : s.add(0.0D, 0.6D, 0.0D), d > 7.0D ? 0.6D : 0.4D);
        if (d < 1.6D || b.onGround() && d < 3.0D) {
            b.land();
            b.setPerched(true);
            if (b.getRoost() == null) b.setRoost(this.spot);
            ModLog.info("{} settles at {} {}", ModLog.who(b), this.mode == Mode.HOME ? "its roost" : "a perch", this.spot.toShortString());
        } else if (this.modeTicks > 400) {
            this.setMode(Mode.LAND);
        }
    }

    // ---- with its owner

    private void follow() {
        Pteranodon b = this.bird;
        LivingEntity owner = b.getOwner();
        if (owner == null || owner.level() != b.level()) {
            this.setMode(Mode.LAND);
            return;
        }
        double flat = Math.sqrt(Mth.square(owner.getX() - b.getX()) + Mth.square(owner.getZ() - b.getZ()));
        boolean ownerFlying = owner.isFallFlying() || owner instanceof Player p && p.getAbilities().flying;
        double alt = ownerFlying ? owner.getY() + 2.0D : Math.max(owner.getY(), b.groundBelow(owner.getX(), owner.getZ())) + (flat > 10.0D ? 7.0D : 1.0D);
        Vec3 side = new Vec3(owner.getX() - b.getX(), 0.0D, owner.getZ() - b.getZ());
        Vec3 aim = flat > 4.0D ? new Vec3(owner.getX(), alt, owner.getZ()).subtract(side.normalize().scale(3.0D))
                : new Vec3(owner.getX() + 2.5D, alt, owner.getZ());
        b.setFlyTarget(aim, ownerFlying ? Math.min(1.4D, 0.6D + owner.getDeltaMovement().length()) : 0.65D);
        b.getLookControl().setLookAt(owner, 20.0F, 20.0F);
        if (!ownerFlying && flat < 5.0D) {
            if (b.hasFishForOwner()) b.deliverFish();                   // drops its catch at the owner's feet
            this.setMode(Mode.LAND);
        }
    }

    private void descend() {
        Pteranodon b = this.bird;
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
