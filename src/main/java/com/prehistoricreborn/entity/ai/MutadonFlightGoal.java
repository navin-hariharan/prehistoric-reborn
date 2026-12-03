package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.Mutadon;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Mutadon on the wing. It takes off:
 * <ul>
 *   <li>to hunt from the air - its quarry is far off, up somewhere it can't walk to, across a gap or water, or one of
 *       its pack is already on it on the ground (or, now and then, just because the aerial ambush works);</li>
 *   <li>to patrol its range and settle on a high perch (treetops, cliffs, roofs) to watch the ground.</li>
 * </ul>
 * Hunting from the air it climbs above the quarry and circles; then it DIVES - wings swept back, claws forward - and
 * strikes on contact, landing on the victim. A missed dive pulls up and comes round again. After ~45 s on the wing it
 * comes down to rest.
 */
public class MutadonFlightGoal extends Goal {
    private enum Mode { HUNT, DIVE, PATROL, PERCH, LAND }

    private static final int MAX_FLIGHT = 900;

    private final Mutadon bird;
    private Mode mode = Mode.PATROL;
    private int ticks;
    private int modeTicks;
    private int cooldown = 100;
    private int patrolIn = 400;
    private float circle;
    private int dives;
    @Nullable
    private BlockPos perch;
    @Nullable
    private Vec3 patrolPoint;

    public MutadonFlightGoal(Mutadon bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        Mutadon b = this.bird;
        if (b.isFlying()) {                                           // (caught the air from a fall, or loaded in the air)
            if (b.consumeCaughtAir()) {
                LivingEntity t = b.getTarget();
                this.mode = t != null && t.isAlive() ? Mode.HUNT : Mode.LAND;
            }
            return true;
        }
        if (this.cooldown > 0) this.cooldown--;
        if (!IndominusConfig.tempFlight() || b.isBaby() || !b.onGround() || b.isInWater() || b.isActionLocked()
                || b.isSleeping() || this.cooldown > 0 || b.isFeigning()) {
            return false;
        }
        LivingEntity target = b.getTarget();
        if (target != null && target.isAlive()) {
            if (!b.isTargetVisible() && !b.isPerched()) return false;
            double dist = b.distanceTo(target);
            double up = target.getY() - b.getY();
            if (b.isPerched() && dist < 40.0D) return this.begin(Mode.DIVE, "dives from its perch at " + ModLog.who(target));
            if (up > 3.0D && dist < 40.0D) return this.begin(Mode.HUNT, ModLog.who(target) + " is up out of reach");
            if (dist > 16.0D && dist < 48.0D) return this.begin(Mode.HUNT, ModLog.who(target) + " is far off");
            if (!this.reachable(target) && dist < 40.0D) return this.begin(Mode.HUNT, "no way to " + ModLog.who(target) + " on foot");
            if (dist > 7.0D && dist < 30.0D && b.packmateOnGround(target) && b.getRandom().nextInt(10) == 0) {
                return this.begin(Mode.HUNT, "the pack has " + ModLog.who(target) + " on the ground - it comes from the air");
            }
            if (dist > 9.0D && dist < 30.0D && b.getRandom().nextInt(120) == 0) return this.begin(Mode.HUNT, "aerial ambush on " + ModLog.who(target));
            return false;
        }
        if (b.isPerched()) {
            if (b.getPerchTicks() > 900 + b.getRandom().nextInt(600)) return this.begin(Mode.PATROL, "leaves its perch");
            return false;
        }
        if (--this.patrolIn <= 0) {
            this.patrolIn = 600 + b.getRandom().nextInt(900);
            if (b.getHealth() >= b.getMaxHealth() * 0.5F) return this.begin(Mode.PATROL, "patrols its range");
        }
        return false;
    }

    private boolean begin(Mode mode, String why) {
        this.mode = mode;
        ModLog.info("{} takes to the air: {}", ModLog.who(this.bird), why);
        return true;
    }

    private boolean reachable(LivingEntity target) {
        Path path = this.bird.getNavigation().createPath(target, 1);
        return path != null && path.canReach();
    }

    @Override
    public boolean canContinueToUse() {
        return this.bird.isFlying() && this.bird.isAlive();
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
        this.circle = this.bird.getRandom().nextFloat() * 6.2831855F;
        this.perch = null;
        this.patrolPoint = null;
        this.bird.setPerched(false);
        if (!this.bird.isFlying()) this.bird.takeOff();
        if (this.mode == Mode.DIVE && this.bird.getTarget() != null) this.bird.setDiving(true);
    }

    @Override
    public void stop() {
        this.cooldown = 100 + this.bird.getRandom().nextInt(100);
        this.bird.setDiving(false);
    }

    private void setMode(Mode m) {
        if (m != this.mode) ModLog.debug("{} flight: {} -> {}", ModLog.who(this.bird), this.mode, m);
        this.mode = m;
        this.modeTicks = 0;
    }

    @Override
    public void tick() {
        Mutadon b = this.bird;
        this.ticks++;
        this.modeTicks++;
        LivingEntity target = b.getTarget();
        boolean hunting = target != null && target.isAlive();
        if (this.ticks > MAX_FLIGHT && this.mode != Mode.DIVE && this.mode != Mode.LAND) this.setMode(Mode.LAND);
        if (hunting && (this.mode == Mode.PATROL || this.mode == Mode.PERCH)) this.setMode(Mode.HUNT);
        switch (this.mode) {
            case HUNT -> this.hunt(target);
            case DIVE -> this.dive(target);
            case PATROL -> this.patrol();
            case PERCH -> this.toPerch();
            case LAND -> this.descend();
        }
        // touched down (not in a dive): it lands
        if (b.isFlying() && this.ticks > 15 && b.onGround() && this.mode != Mode.DIVE) b.land();
    }

    /** Climbs above the quarry and circles it, then dives. */
    private void hunt(@Nullable LivingEntity target) {
        Mutadon b = this.bird;
        if (target == null || !target.isAlive()) {
            this.setMode(Mode.LAND);
            return;
        }
        double alt = Math.max(target.getY() + 9.0D, b.groundBelow(target.getX(), target.getZ()) + 9.0D);
        this.circle += 0.07F;
        double r = 7.0D;
        Vec3 point = new Vec3(target.getX() + Mth.cos(this.circle) * r, alt, target.getZ() + Mth.sin(this.circle) * r);
        b.setFlyTarget(point, 0.7D);
        b.getLookControl().setLookAt(target, 30.0F, 30.0F);
        boolean high = b.getY() > target.getY() + 5.0D;
        // (a quarry that has seen it overhead gets the stoop at once; an unaware one is circled, out of its eyes, first)
        boolean seen = b.quarryAware(target);
        if (high && this.modeTicks > (seen ? 10 : 40) && b.hasLineOfSight(target) && b.getRandom().nextInt(seen ? 2 : 10) == 0) {
            ModLog.info("{} folds its wings and DIVES at {}", ModLog.who(b), ModLog.who(target));
            b.playAction(IndominusAction.ROAR);
            b.setDiving(true);
            this.setMode(Mode.DIVE);
        } else if (this.modeTicks > 400) {
            this.setMode(Mode.LAND);                               // it can't get a clear dive: it comes down
        }
    }

    /** Straight at the quarry, claws forward; strikes on contact. */
    private void dive(@Nullable LivingEntity target) {
        Mutadon b = this.bird;
        if (target == null || !target.isAlive()) {
            b.setDiving(false);
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 aim = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D).add(target.getDeltaMovement().scale(3.0D));
        b.setFlyTarget(aim, 1.05D);
        b.getLookControl().setLookAt(target, 60.0F, 60.0F);
        double reach = Math.sqrt(target.getBoundingBox().distanceToSqr(b.position().add(0.0D, 0.6D, 0.0D)));
        if (reach < 2.0D) {
            b.diveStrike(target);
            b.setDiving(false);
            b.land();                                              // it comes down on top of it
            return;
        }
        if (this.modeTicks > 70 || (b.onGround() && reach > 3.0D)) {
            ModLog.debug("{} misses the dive at {} - pulls up", ModLog.who(b), ModLog.who(target));
            b.setDiving(false);
            if (++this.dives >= 3) {
                this.setMode(Mode.LAND);
            } else {
                b.setDeltaMovement(b.getDeltaMovement().x, 0.5D, b.getDeltaMovement().z);
                this.setMode(Mode.HUNT);
            }
        }
    }

    /** Wanders its range high up, then looks for a perch (or comes down). */
    private void patrol() {
        Mutadon b = this.bird;
        if (this.patrolPoint == null || b.position().distanceTo(this.patrolPoint) < 3.0D || this.modeTicks % 200 == 0) {
            double a = b.getRandom().nextDouble() * Math.PI * 2.0D;
            double d = 12.0D + b.getRandom().nextDouble() * 20.0D;
            double x = b.getX() + Math.cos(a) * d;
            double z = b.getZ() + Math.sin(a) * d;
            this.patrolPoint = new Vec3(x, b.groundBelow(x, z) + 10.0D + b.getRandom().nextDouble() * 6.0D, z);
        }
        b.setFlyTarget(this.patrolPoint, 0.6D);
        if (this.modeTicks > 240 + b.getRandom().nextInt(200)) {
            this.perch = this.findPerch();
            this.setMode(this.perch != null ? Mode.PERCH : Mode.LAND);
        }
    }

    /** A high spot to watch from: the top of a tree, a cliff or a roof, with room to stand on it. */
    @Nullable
    private BlockPos findPerch() {
        Mutadon b = this.bird;
        BlockPos best = null;
        int bestY = Integer.MIN_VALUE;
        int ground = b.groundBelow(b.getX(), b.getZ());
        for (int i = 0; i < 40; i++) {
            int x = Mth.floor(b.getX()) + b.getRandom().nextInt(49) - 24;
            int z = Mth.floor(b.getZ()) + b.getRandom().nextInt(49) - 24;
            int y = b.groundBelow(x, z) - 1;                         // the top block there
            BlockPos top = new BlockPos(x, y, z);
            BlockState state = b.level().getBlockState(top);
            if (state.isAir() || !state.getFluidState().isEmpty()) continue;
            if (!b.level().getBlockState(top.above()).isAir() || !b.level().getBlockState(top.above(2)).isAir()) continue;
            boolean tree = state.getBlock() instanceof LeavesBlock;
            int score = y + (tree ? 2 : 0);
            if (y > ground + 4 && score > bestY) {
                bestY = score;
                best = top;
            }
        }
        return best;
    }

    private void toPerch() {
        Mutadon b = this.bird;
        if (this.perch == null) {
            this.setMode(Mode.LAND);
            return;
        }
        Vec3 spot = Vec3.atBottomCenterOf(this.perch.above());
        Vec3 approach = b.position().distanceTo(spot) > 6.0D ? spot.add(0.0D, 3.0D, 0.0D) : spot.add(0.0D, 0.6D, 0.0D);
        b.setFlyTarget(approach, 0.5D);
        if (b.position().distanceTo(spot) < 1.6D || (b.onGround() && b.position().distanceTo(spot) < 3.0D)) {
            b.land();
            b.setPerched(true);
            ModLog.info("{} settles on a perch at {}", ModLog.who(b), this.perch.toShortString());
        } else if (this.modeTicks > 300) {
            this.setMode(Mode.LAND);
        }
    }

    private void descend() {
        Mutadon b = this.bird;
        b.setGliding(true);                                          // it glides down
        LivingEntity target = b.getTarget();
        double x = target != null ? target.getX() + (b.getX() - target.getX()) * 0.3D : b.getX() + b.getLookAngle().x * 4.0D;
        double z = target != null ? target.getZ() + (b.getZ() - target.getZ()) * 0.3D : b.getZ() + b.getLookAngle().z * 4.0D;
        b.setFlyTarget(new Vec3(x, b.groundBelow(x, z), z), 0.45D);
        if (this.modeTicks > 200) b.land();                          // (it drops the last bit)
    }
}
