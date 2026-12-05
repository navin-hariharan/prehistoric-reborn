package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** SUBMIT state: head low, tail tucked, faces the dominant animal and backs away from it. */
public class IndominusSubmitGoal extends Goal {
    private final IndominusRex rex;
    private int ticks;

    public IndominusSubmitGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.rex.getBehaviourState() == IndominusState.SUBMIT;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.rex.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.rex.claimState();
        this.rex.getNavigation().stop();
        Entity dominant = this.rex.getSubmitTo();
        if (dominant != null && dominant.isAlive()) {
            this.rex.getLookControl().setLookAt(dominant, 20.0F, 20.0F);
            if (!this.rex.isFacing(dominant.getX(), dominant.getZ(), 40.0F)) {
                this.rex.turnBodyToward(dominant.getX(), dominant.getZ(), 4.0F);
            }
            int backTicks = this.rex.isSubmitRetreat() ? 70 : 35;
            if (this.ticks < backTicks && this.rex.distanceTo(dominant) < 16.0F * this.rex.sizeScale()) {
                this.rex.getMoveControl().strafe(-0.35F, 0.0F);      // backing up (reverse gait animation)
            }
        }
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
    }
}
