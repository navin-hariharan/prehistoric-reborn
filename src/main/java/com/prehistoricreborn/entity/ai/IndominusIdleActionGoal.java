package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Idle life while standing still: look-arounds, sniffing, scratching, grooming, dust shakes, neck / leg /
 * tail stretches, yawns and vocalisations (rumbles; hatchlings chirp a lot). Holds position while it plays.
 */
public class IndominusIdleActionGoal extends Goal {
    private final IndominusRex rex;
    private IndominusAction action;
    private int ticks;
    private int cooldown = 100;

    public IndominusIdleActionGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        return this.rex.getBehaviourState() == IndominusState.IDLE && this.rex.getTarget() == null && this.rex.onGround()
                && !this.rex.isActionLocked() && this.rex.getNavigation().isDone() && !this.rex.isInWater()
                && this.rex.getRandom().nextInt(80) == 0;
    }

    @Override
    public void start() {
        ModLog.debug("{} idle action", ModLog.who(this.rex));
        this.ticks = 0;
        this.action = this.pick();
        this.rex.getNavigation().stop();
        this.rex.playAction(this.action);
    }

    private IndominusAction pick() {
        boolean baby = this.rex.isBaby();
        boolean night = this.rex.level().isNight();
        IndominusAction[] pool = {
                IndominusAction.LOOK_AROUND, IndominusAction.LOOK_AROUND, IndominusAction.LOOK_AROUND,
                IndominusAction.SNIFF, IndominusAction.SNIFF,
                IndominusAction.SCRATCH, IndominusAction.GROOM,
                IndominusAction.SHAKE,
                IndominusAction.STRETCH_NECK, IndominusAction.STRETCH_LEGS, IndominusAction.STRETCH_TAIL,
                IndominusAction.RUMBLE, IndominusAction.RUMBLE,
                baby ? IndominusAction.CHIRP : IndominusAction.SNIFF,
                baby ? IndominusAction.CHIRP : IndominusAction.LOOK_AROUND,
                night ? IndominusAction.YAWN : IndominusAction.CHIRP
        };
        return pool[this.rex.getRandom().nextInt(pool.length)];
    }

    @Override
    public boolean canContinueToUse() {
        return this.action != null && this.ticks < this.action.duration && this.rex.getBehaviourState() == IndominusState.IDLE
                && this.rex.getTarget() == null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        this.rex.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.action = null;
        this.cooldown = 60 + this.rex.getRandom().nextInt(160);
    }
}
