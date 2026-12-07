package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** When thirsty, walks to the edge of nearby water, lowers its head and laps, swallowing every few laps. */
public class IndominusDrinkGoal extends Goal {
    private final IndominusRex rex;
    private BlockPos water;
    private BlockPos stand;
    private int ticks;
    private int drinkTicks;
    private int scanCooldown = 100;

    public IndominusDrinkGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.scanCooldown > 0) return false;
        this.scanCooldown = 100;
        if (!this.rex.isThirsty() || this.rex.getBehaviourState() != IndominusState.IDLE || this.rex.getTarget() != null
                || this.rex.isActionLocked() || this.rex.isInWater()) {
            return false;
        }
        return this.findWater();
    }

    private boolean findWater() {
        Level level = this.rex.level();
        BlockPos origin = this.rex.blockPosition();
        double best = Double.MAX_VALUE;
        this.water = null;
        this.stand = null;
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-14, -3, -14), origin.offset(14, 2, 14))) {
            if (!level.getFluidState(p).is(FluidTags.WATER) || !level.isEmptyBlock(p.above())) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos side = p.relative(d);
                BlockPos standPos = side.above();
                if (level.getFluidState(side).isEmpty() && level.getBlockState(side).isFaceSturdy(level, side, Direction.UP)
                        && level.isEmptyBlock(standPos)) {
                    double dist = standPos.distSqr(origin);
                    if (dist < best) {
                        best = dist;
                        this.water = p.immutable();
                        this.stand = standPos.immutable();
                    }
                }
            }
        }
        return this.water != null;
    }

    @Override
    public void start() {
        ModLog.debug("{} goes to drink", ModLog.who(this.rex));
        this.ticks = 0;
        this.drinkTicks = 0;
        this.rex.getNavigation().moveTo(this.stand.getX() + 0.5D, this.stand.getY(), this.stand.getZ() + 0.5D, IndominusRex.SPEED_WALK);
    }

    @Override
    public boolean canContinueToUse() {
        if (this.water == null || this.rex.getTarget() != null) return false;
        IndominusState s = this.rex.getBehaviourState();
        if (this.drinkTicks > 0) return s == IndominusState.DRINK && this.drinkTicks < 110;
        return s == IndominusState.IDLE && this.ticks < 400;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.rex.claimState();
        Vec3 w = Vec3.atCenterOf(this.water);
        this.rex.getLookControl().setLookAt(w.x, w.y, w.z, 30.0F, 40.0F);
        // (from where it stands to the water's edge: a small animal has to walk right up to it)
        double reach = Math.max(1.6D + this.rex.getBbWidth() * 0.5D, 5.5D * this.rex.sizeScale() / IndominusRex.MODEL_SCALE);
        double hx = w.x - this.rex.getX(), hz = w.z - this.rex.getZ();
        if (this.drinkTicks == 0) {
            if (hx * hx + hz * hz < reach * reach && Math.abs(w.y - this.rex.getY()) < 2.5D + this.rex.getBbHeight() * 0.5D) {
                this.rex.getNavigation().stop();
                if (!this.rex.isFacing(w.x, w.z, 25.0F)) {
                    this.rex.turnBodyToward(w.x, w.z, 5.0F);
                } else {
                    this.rex.setBehaviourState(IndominusState.DRINK);
                    this.drinkTicks = 1;
                }
            } else if (this.ticks % 20 == 0) {
                this.rex.getNavigation().moveTo(this.stand.getX() + 0.5D, this.stand.getY(), this.stand.getZ() + 0.5D, IndominusRex.SPEED_WALK);
            }
        } else {
            this.drinkTicks++;
            this.rex.getNavigation().stop();
            if (this.drinkTicks % 13 == 5) this.rex.playAction(IndominusAction.LAP);
            if (this.drinkTicks == 50 || this.drinkTicks == 100) this.rex.playAction(IndominusAction.SWALLOW);
            if (this.drinkTicks == 100) this.rex.onDrank();
        }
    }

    @Override
    public void stop() {
        if (this.rex.getBehaviourState() == IndominusState.DRINK) this.rex.setBehaviourState(IndominusState.IDLE);
        this.rex.getNavigation().stop();
        this.water = null;
        this.stand = null;
    }
}
