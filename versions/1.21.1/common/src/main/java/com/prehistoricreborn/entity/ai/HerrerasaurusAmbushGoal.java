package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Herrerasaurus;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * The Herrerasaurus' ambush from cover: hungry, it slips into thick undergrowth (or, at night, any dark place),
 * crouches low and waits for something to pass, then bursts out with a pounce. The work is done by
 * {@link Herrerasaurus#tickLurk}; this goal only holds the legs and eyes meanwhile. Anything to fight ends it at once.
 */
public class HerrerasaurusAmbushGoal extends Goal {
    private final Herrerasaurus herrera;
    private int check;

    public HerrerasaurusAmbushGoal(Herrerasaurus herrera) {
        this.herrera = herrera;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.check > 0) return false;
        this.check = 20;
        return this.herrera.isAlive() && this.herrera.wantsToLurk();
    }

    @Override
    public boolean canContinueToUse() {
        return this.herrera.isAlive() && this.herrera.isLurking() && this.herrera.getTarget() == null && !this.herrera.isRetreating()
                && !this.herrera.isFleeing();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.herrera.tickLurk();
    }

    @Override
    public void stop() {
        if (this.herrera.getTarget() == null) this.herrera.endLurk(true);
        else this.herrera.endLurk(false);
        this.herrera.getNavigation().stop();
    }
}
