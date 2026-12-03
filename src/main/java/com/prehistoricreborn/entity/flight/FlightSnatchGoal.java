package com.prehistoricreborn.entity.flight;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Runs a flier's {@link FlightSnatch} (register it at priority 0: once it starts, the snatch owns the animal's movement
 * until it has fed or given up - the species' own flight goal takes over again afterwards).
 */
public class FlightSnatchGoal extends Goal {
    private final IndominusRex mob;
    private final SnatchingFlier flier;

    public <T extends IndominusRex & SnatchingFlier> FlightSnatchGoal(T flier) {
        this.mob = flier;
        this.flier = flier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.flier.snatch().wantsToStart();
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.isAlive() && this.flier.snatch().active();
    }

    @Override
    public boolean isInterruptable() {
        return false;                                       // (nothing cuts in mid-snatch: it lets go only for its own reasons)
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.flier.snatch().start();
    }

    @Override
    public void tick() {
        this.flier.snatch().tick();
    }

    @Override
    public void stop() {
        this.flier.snatch().onGoalStop();
    }
}
