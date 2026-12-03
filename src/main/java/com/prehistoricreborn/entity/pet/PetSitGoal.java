package com.prehistoricreborn.entity.pet;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** A tamed pet told to sit stays put, settled down (until its owner tells it to get up, or something hurts it). */
public class PetSitGoal extends Goal {
    private final SmallPetDinosaur pet;

    public PetSitGoal(SmallPetDinosaur pet) {
        this.pet = pet;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.pet.isSitting() && !this.pet.isInWater() && this.pet.onGround();
    }

    @Override
    public boolean canContinueToUse() {
        return this.pet.isSitting() && !this.pet.isInWater();
    }

    @Override
    public void start() {
        this.pet.getNavigation().stop();
        if (this.pet.getBehaviourState() != IndominusState.SLEEP) this.pet.setBehaviourState(IndominusState.REST);
    }

    @Override
    public void tick() {
        this.pet.getNavigation().stop();
        IndominusState s = this.pet.getBehaviourState();
        if (s != IndominusState.REST && s != IndominusState.SLEEP) this.pet.setBehaviourState(IndominusState.REST);
        this.pet.claimState();
    }

    @Override
    public void stop() {
        if (this.pet.getBehaviourState() == IndominusState.REST) {
            this.pet.setBehaviourState(IndominusState.IDLE);
            this.pet.playAction(IndominusAction.GET_UP);
        }
    }
}
