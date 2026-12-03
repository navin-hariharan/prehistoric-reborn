package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Sits / crouches to rest for a while during the day; still looks around (LOOK flag left free). */
public class IndominusRestGoal extends Goal {
    private final IndominusRex rex;
    private int ticks;
    private int duration;
    private int cooldown = 400;

    public IndominusRestGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.rex.getBehaviourState() == IndominusState.REST && this.rex.getTarget() == null) return true;   // resumed (reload)
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        return this.rex.getBehaviourState() == IndominusState.IDLE && this.rex.getTarget() == null && this.rex.onGround()
                && !this.rex.isInWater() && !this.rex.isActionLocked() && !this.rex.isInLove()
                && this.rex.getRandom().nextInt(700) == 0;
    }

    @Override
    public void start() {
        ModLog.debug("{} rests", ModLog.who(this.rex));
        this.ticks = 0;
        this.duration = 300 + this.rex.getRandom().nextInt(400);
        this.rex.getNavigation().stop();
        this.rex.setBehaviourState(IndominusState.REST);
        this.rex.claimState();
    }

    @Override
    public boolean canContinueToUse() {
        return this.rex.getBehaviourState() == IndominusState.REST && this.rex.getTarget() == null && this.ticks < this.duration;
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
        if (this.ticks % 140 == 70 && this.rex.getRandom().nextInt(3) == 0) {
            this.rex.playAction(this.rex.getRandom().nextBoolean() ? IndominusAction.RUMBLE : IndominusAction.YAWN);
        }
    }

    @Override
    public void stop() {
        if (this.rex.getBehaviourState() == IndominusState.REST) {
            this.rex.setBehaviourState(IndominusState.IDLE);
            this.rex.playAction(IndominusAction.GET_UP);
        }
        this.cooldown = 800 + this.rex.getRandom().nextInt(800);
    }
}
