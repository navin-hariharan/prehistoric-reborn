package com.prehistoricreborn.entity.pet;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Something it fears (a big predator, the flock's alarm): run away from it, and keep running while it follows. */
public class PetFleeGoal extends Goal {
    private final SmallPetDinosaur pet;
    private Vec3 goal;
    private int repath;

    public PetFleeGoal(SmallPetDinosaur pet) {
        this.pet = pet;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.pet.getFleeFrom() != null && !this.pet.isRetreating() && !this.pet.isSitting() && this.pet.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        Entity from = this.pet.getFleeFrom();
        return from != null && !this.pet.isSitting() && this.pet.distanceToSqr(from) < 40.0D * 40.0D;
    }

    @Override
    public void start() {
        IndominusState s = this.pet.getBehaviourState();
        if (s != IndominusState.IDLE) this.pet.setBehaviourState(IndominusState.IDLE);
        this.repath = 0;
        this.goal = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Entity from = this.pet.getFleeFrom();
        if (from == null) return;
        if (--this.repath <= 0 || this.pet.getNavigation().isDone()) {
            this.repath = 20;
            if (this.goal == null || this.pet.position().distanceToSqr(this.goal) < 4.0D || from.position().distanceToSqr(this.goal) < 100.0D) {
                this.goal = this.pet.fleePoint(from.position(), 18);
            }
            if (this.goal != null) this.pet.getNavigation().moveTo(this.goal.x, this.goal.y, this.goal.z, IndominusRex.SPEED_RUN);
        }
    }

    @Override
    public void stop() {
        this.pet.getNavigation().stop();
        this.goal = null;
    }
}
