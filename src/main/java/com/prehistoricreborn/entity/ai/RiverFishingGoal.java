package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.RiverFishing;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Fishing (the spinosaurids: Baryonyx, Suchomimus): hungry - or now and then just peckish - with a fish in a river or
 * lake nearby, it wades in, holds still over the water, strikes, holds the fish up in its jaws and swallows it. The work
 * is done by {@link RiverFishing}; this goal only holds the legs and eyes while it fishes, so it doesn't wander off (or
 * swim for the bank) in the middle of it. Anything to fight ends it at once.
 */
public class RiverFishingGoal extends Goal {
    private final IndominusRex rex;
    private final RiverFishing fishing;
    private int check;

    public RiverFishingGoal(IndominusRex rex, RiverFishing fishing) {
        this.rex = rex;
        this.fishing = fishing;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (--this.check > 0) return false;
        this.check = 20;
        return this.rex.isAlive() && this.fishing.wantsToFish();
    }

    @Override
    public boolean canContinueToUse() {
        return this.rex.isAlive() && this.fishing.isFishing() && this.rex.getTarget() == null && !this.rex.isRetreating();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.fishing.tickFishing();
    }

    @Override
    public void stop() {
        this.fishing.abandon();
        this.rex.getNavigation().stop();
    }
}
