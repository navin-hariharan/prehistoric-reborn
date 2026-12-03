package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;

/** Wanders around at either a walk or a trot (the animation picks the gait from the real speed). */
public class IndominusStrollGoal extends WaterAvoidingRandomStrollGoal {
    private final IndominusRex rex;

    public IndominusStrollGoal(IndominusRex rex) {
        super(rex, IndominusRex.SPEED_WALK);
        this.rex = rex;
    }

    @Override
    public boolean canUse() {
        return this.rex.getBehaviourState() == IndominusState.IDLE && !this.rex.isActionLocked() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return this.rex.getBehaviourState() == IndominusState.IDLE && super.canContinueToUse();
    }

    @Override
    public void start() {
        double speed = this.rex.getRandom().nextFloat() < 0.25F ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK;
        this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, speed);
    }
}
