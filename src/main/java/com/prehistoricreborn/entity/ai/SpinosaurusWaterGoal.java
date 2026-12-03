package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Spinosaurus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Spinosaurus' river life, when it has nothing better to do (by day):
 * <ol>
 *   <li><b>To the water</b>: it walks to the nearest river or lake within reach (deep enough to swim in).</li>
 *   <li><b>Along the banks</b>: it wades and swims from one stretch of water to the next a few times.</li>
 *   <li><b>Lying in wait</b>: it sinks low in deep water - only the sail showing - turning its head now and then, and
 *       waits up to a minute (longer when it is hungry). Whatever comes to the bank and gets spotted is ambushed from
 *       the water (Spinosaurus#specialAttack: it creeps closer along the bottom, then bursts out).</li>
 * </ol>
 * Interrupted by a hunt, an alarm, nightfall or a lack of breath (it comes up again by itself).
 */
public class SpinosaurusWaterGoal extends Goal {
    private static final int TO_WATER = 0;
    private static final int PATROL = 1;
    private static final int LURK = 2;

    private final Spinosaurus spino;
    private int phase;
    private int ticks;
    private int phaseTicks;
    private int lurkFor;
    private int hops;
    private int cooldown = 200;
    @Nullable
    private Vec3 spot;

    public SpinosaurusWaterGoal(Spinosaurus spino) {
        this.spino = spino;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean idle() {
        return this.spino.canLurk() && this.spino.getBehaviourState() == IndominusState.IDLE && !this.spino.isActionLocked();
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (!this.idle()) return false;
        // now and then; more often when it is hungry (an ambush hunter goes to the water to feed)
        if (this.spino.getRandom().nextInt(this.spino.wantsFood() ? 60 : 200) != 0) return false;
        if (this.deepEnough(this.spino.blockPosition())) {
            this.phase = this.spino.getRandom().nextInt(3) == 0 ? PATROL : LURK;
            this.spot = this.phase == PATROL ? this.findWater(16) : null;
            if (this.phase == PATROL && this.spot == null) this.phase = LURK;
            return true;
        }
        this.spot = this.findWater(24);
        if (this.spot == null) {
            this.cooldown = 300;                            // no water around: try again later
            return false;
        }
        this.phase = TO_WATER;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.idle() && this.ticks < 3000;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.phaseTicks = 0;
        this.hops = 1 + this.spino.getRandom().nextInt(3);
        this.spino.setWaterGoalActive(true);
        if (this.spot != null) {
            ModLog.debug("{} heads for the water at {}", ModLog.who(this.spino), ModLog.pos(this.spot));
            this.spino.getNavigation().moveTo(this.spot.x, this.spot.y, this.spot.z, IndominusRex.SPEED_WALK);
        } else {
            this.beginLurk();
        }
    }

    @Override
    public void stop() {
        this.spino.setWaterGoalActive(false);
        // a hunt from the water keeps it low until it strikes (Spinosaurus#tickWater surfaces it after a while)
        if (this.spino.getTarget() == null && this.spino.getBehaviourState() != IndominusState.ALERT) this.spino.setLurking(false);
        this.spot = null;
        this.cooldown = 400 + this.spino.getRandom().nextInt(800);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.phaseTicks++;
        switch (this.phase) {
            case TO_WATER, PATROL -> {
                Vec3 s = this.spot;
                boolean arrived = s == null || this.spino.position().distanceToSqr(s.x, this.spino.getY(), s.z) < 3.0D * 3.0D
                        || this.spino.getNavigation().isDone() && this.spino.isInWater();
                if (arrived) {
                    if (this.phase == PATROL && --this.hops > 0) {
                        this.spot = this.findWater(16);
                        if (this.spot != null) {
                            this.phaseTicks = 0;
                            this.spino.getNavigation().moveTo(this.spot.x, this.spot.y, this.spot.z, IndominusRex.SPEED_WALK);
                            return;
                        }
                    }
                    if (this.deepEnough(this.spino.blockPosition())) {
                        this.beginLurk();
                    } else if (this.phase == TO_WATER && this.spino.isInWater()) {
                        this.phase = PATROL;                 // in the shallows: wade on to deeper water
                        this.spot = this.findWater(12);
                        if (this.spot == null) this.ticks = 99999;
                        else this.spino.getNavigation().moveTo(this.spot.x, this.spot.y, this.spot.z, IndominusRex.SPEED_WALK);
                        this.phaseTicks = 0;
                    } else {
                        this.ticks = 99999;                  // couldn't get there
                    }
                } else if (this.phaseTicks > 500 || this.spino.getNavigation().isDone() && !this.spino.isInWater()) {
                    this.ticks = 99999;
                } else if (s != null && this.spino.isInWater() && this.spino.getNavigation().isDone()) {
                    // navigation can give up in water: steer straight for it
                    this.spino.getMoveControl().setWantedPosition(s.x, s.y, s.z, IndominusRex.SPEED_WALK);
                }
            }
            case LURK -> {
                this.spino.getNavigation().stop();
                if (this.phaseTicks >= this.lurkFor || !this.spino.isInWater()) {
                    this.ticks = 99999;
                    return;
                }
                // still as a log; the head turns slowly to watch the bank
                if (this.phaseTicks % 70 == 0) {
                    float yaw = this.spino.getYHeadRot() + (this.spino.getRandom().nextFloat() - 0.5F) * 120.0F;
                    Vec3 eye = this.spino.eyePoint();
                    this.spino.getLookControl().setLookAt(eye.x - Mth.sin(yaw * Mth.DEG_TO_RAD) * 10.0D, eye.y,
                            eye.z + Mth.cos(yaw * Mth.DEG_TO_RAD) * 10.0D, 4.0F, 10.0F);
                }
            }
            default -> { }
        }
    }

    private void beginLurk() {
        this.phase = LURK;
        this.phaseTicks = 0;
        this.lurkFor = (this.spino.wantsFood() ? 900 : 500) + this.spino.getRandom().nextInt(700);
        this.spino.getNavigation().stop();
        this.spino.setLurking(true);
    }

    /** Water at least two blocks deep here (or just under it). */
    private boolean deepEnough(BlockPos pos) {
        var level = this.spino.level();
        BlockPos p = pos;
        if (!level.getFluidState(p).is(FluidTags.WATER)) p = p.below();
        return level.getFluidState(p).is(FluidTags.WATER) && level.getFluidState(p.below()).is(FluidTags.WATER);
    }

    /** A random stretch of water at least two blocks deep within the radius, the nearest of a handful of tries. */
    @Nullable
    private Vec3 findWater(int radius) {
        var level = this.spino.level();
        Vec3 best = null;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < 24; i++) {
            int x = Mth.floor(this.spino.getX()) + this.spino.getRandom().nextInt(radius * 2 + 1) - radius;
            int z = Mth.floor(this.spino.getZ()) + this.spino.getRandom().nextInt(radius * 2 + 1) - radius;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            if (Math.abs(top - this.spino.getY()) > 8.0D) continue;
            BlockPos surface = new BlockPos(x, top, z);
            if (!level.getFluidState(surface).is(FluidTags.WATER) || !level.getFluidState(surface.below()).is(FluidTags.WATER)) continue;
            Vec3 v = new Vec3(x + 0.5D, top, z + 0.5D);
            double d = v.distanceToSqr(this.spino.position());
            if (d > 4.0D && d < bestD) {
                bestD = d;
                best = v;
            }
        }
        return best;
    }
}
