package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Smilodon;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * The Smilodon's ambush from cover: hungry, it slips into tall grass, bushes or a forest edge (a snowfield in its pale
 * winter coat; at night any dark place), crouches flat and waits for something to pass, then bursts out with a pounce.
 * The work is done by {@link Smilodon#tickLurk}; this goal only holds the legs and eyes meanwhile. Anything to fight
 * ends it at once.
 */
public class SmilodonAmbushGoal extends Goal {
    private final Smilodon smilo;
    private int check;

    public SmilodonAmbushGoal(Smilodon smilo) {
        this.smilo = smilo;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.check > 0) return false;
        this.check = 20;
        return this.smilo.isAlive() && this.smilo.wantsToLurk();
    }

    @Override
    public boolean canContinueToUse() {
        return this.smilo.isAlive() && this.smilo.isLurking() && this.smilo.getTarget() == null && !this.smilo.isRetreating()
                && !this.smilo.isFleeing();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.smilo.tickLurk();
    }

    @Override
    public void stop() {
        if (this.smilo.getTarget() == null) this.smilo.endLurk(true);
        else this.smilo.endLurk(false);
        this.smilo.getNavigation().stop();
    }
}
