package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Holds the entity in place while a locking action plays (get up, calm settle, shake, stretches, idle actions...).
 * Only applies in the plain IDLE state without a target: goals that own a state (hunt, alert, nest, social...)
 * handle locks themselves so their own roars/hisses/nudges never interrupt them.
 */
public class IndominusActionLockGoal extends Goal {
    private final IndominusRex rex;

    public IndominusActionLockGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.rex.isActionLocked() && this.rex.getTarget() == null
                && this.rex.getBehaviourState() == com.prehistoricreborn.entity.IndominusState.IDLE;
    }

    @Override
    public void start() {
        this.rex.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.rex.getNavigation().stop();
        LivingEntity target = this.rex.getTarget();
        if (target != null) {
            this.rex.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
    }
}
