package com.prehistoricreborn.entity.pet;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * A tamed pet told to wander potters about on its own (the shared stroll, foraging, its species' goals), but never
 * strays more than {@link SmallPetDinosaur#wanderRange()} blocks from where it was told: past that it walks back.
 */
public class PetWanderGoal extends Goal {
    private final SmallPetDinosaur pet;
    private int repath;
    private int ticks;

    public PetWanderGoal(SmallPetDinosaur pet) {
        this.pet = pet;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    private boolean strayed(double slack) {
        BlockPos home = this.pet.getHome();
        double r = this.pet.wanderRange() * slack;
        return home != null && this.pet.blockPosition().distSqr(home) > r * r;
    }

    @Override
    public boolean canUse() {
        return this.pet.isWandering() && this.pet.getTarget() == null && this.pet.getFleeFrom() == null && !this.pet.isRetreating()
                && this.pet.getBehaviourState() == IndominusState.IDLE && this.strayed(1.0D);
    }

    @Override
    public boolean canContinueToUse() {
        return this.pet.isWandering() && this.pet.getTarget() == null && this.pet.getFleeFrom() == null && this.ticks < 400
                && this.strayed(0.5D);
    }

    @Override
    public void start() {
        this.repath = 0;
        this.ticks = 0;
    }

    @Override
    public void tick() {
        this.ticks++;
        BlockPos home = this.pet.getHome();
        if (home == null || --this.repath > 0) return;
        this.repath = 20;
        if (this.pet.blockPosition().distSqr(home) > 48.0D * 48.0D) {
            PetFollowOwnerGoal.teleportNear(this.pet, home);
            return;
        }
        this.pet.getNavigation().moveTo(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D, IndominusRex.SPEED_WALK);
    }

    @Override
    public void stop() {
        this.pet.getNavigation().stop();
    }
}
