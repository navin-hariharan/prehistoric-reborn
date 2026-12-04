package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Majungasaurus;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * The Majungasaurus' ambush: hungry, it slips into thick cover (the dry forest, tall grass, a thicket), sinks low and
 * waits for something to pass, then bursts out at it - a short, explosive rush, and the bite that holds on. The work is
 * done by {@link Majungasaurus#tickLurk}; this goal only holds the legs and eyes meanwhile. Anything to fight ends it.
 */
public class MajungasaurusAmbushGoal extends Goal {
    private final Majungasaurus majunga;
    private int check;

    public MajungasaurusAmbushGoal(Majungasaurus majunga) {
        this.majunga = majunga;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.check > 0) return false;
        this.check = 20;
        return this.majunga.isAlive() && this.majunga.wantsToLurk();
    }

    @Override
    public boolean canContinueToUse() {
        return this.majunga.isAlive() && this.majunga.isLurking() && this.majunga.getTarget() == null && !this.majunga.isRetreating()
                && !this.majunga.isFleeing();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.majunga.tickLurk();
    }

    @Override
    public void stop() {
        if (this.majunga.getTarget() == null) this.majunga.endLurk(true);
        else this.majunga.endLurk(false);
        this.majunga.getNavigation().stop();
    }
}
