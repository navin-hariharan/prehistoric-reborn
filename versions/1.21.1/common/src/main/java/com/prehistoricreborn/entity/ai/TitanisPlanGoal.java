package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Titanis;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * The Titanis' own plans: hungry, it slips into long grass and lies in wait (the burst and the ambush strike); called by
 * its partner's hunting whistle, it runs wide round to the far side of the quarry and lies low there (the ambusher);
 * hungry, it marches up to a smaller hunter on its kill, displays and takes the kill. The work is done by
 * {@link Titanis#tickPlan}; this goal only holds the legs and eyes meanwhile. Anything to fight ends it at once.
 */
public class TitanisPlanGoal extends Goal {
    private final Titanis bird;
    private int check;

    public TitanisPlanGoal(Titanis bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.bird.hasPlan()) return this.bird.isAlive() && this.bird.getTarget() == null;
        if (--this.check > 0) return false;
        this.check = 20;
        return this.bird.isAlive() && this.bird.wantsPlan();
    }

    @Override
    public boolean canContinueToUse() {
        return this.bird.isAlive() && this.bird.hasPlan() && this.bird.getTarget() == null && !this.bird.isRetreating()
                && !this.bird.isFleeing();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.bird.tickPlan();
    }

    @Override
    public void stop() {
        if (this.bird.hasPlan()) this.bird.endPlan(this.bird.getTarget() == null);
        this.bird.getNavigation().stop();
    }
}
