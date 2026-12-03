package com.prehistoricreborn.entity.ecology;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;

/**
 * Added to vanilla animals, fish and wandering traders (goal-driven mobs; see {@link VanillaMobReactions}): it keeps out
 * of the way of a dinosaur that would eat it ({@link FoodChain#scares}) - sprinting when it is close. Not while it is
 * ridden, leashed or riding something.
 */
public class FleePredatorGoal extends AvoidEntityGoal<IndominusRex> {
    private final PathfinderMob self;

    public FleePredatorGoal(PathfinderMob mob, float range, double walkSpeed, double sprintSpeed) {
        super(mob, IndominusRex.class, e -> e instanceof IndominusRex r && FoodChain.scares(r, mob), range, walkSpeed, sprintSpeed, e -> true);
        this.self = mob;
    }

    @Override
    public boolean canUse() {
        if (!FoodChain.vanillaMobsReact() || this.self.isVehicle() || this.self.isPassenger() || this.self.isLeashed()) return false;
        return super.canUse();
    }
}
