package com.prehistoricreborn.entity.ecology;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;

/**
 * Added to vanilla animals, fish and wandering traders (goal-driven mobs; see {@link VanillaMobReactions}): it keeps out
 * of the way of a dinosaur that would eat it ({@link FoodChain#scares}) and moves off from any big meat-eater that comes
 * close ({@link FoodChain#frightens}) - sprinting when it is close; and when it bolts, the others of its kind around it
 * run too ({@link VanillaMobReactions#alarmHerd}), seen the hunter or not. Not while it is ridden, leashed or riding
 * something. Its speeds are multipliers of the animal's own walking speed, as vanilla's own panic and avoid goals use -
 * the animal's speed itself is never changed.
 */
public class FleePredatorGoal extends AvoidEntityGoal<IndominusRex> {
    private final PathfinderMob self;

    public FleePredatorGoal(PathfinderMob mob, float range, double walkSpeed, double sprintSpeed) {
        super(mob, IndominusRex.class, e -> e instanceof IndominusRex r && (FoodChain.frightens(r, mob) || VanillaMobReactions.alarmedBy(mob) == r),
                range, walkSpeed, sprintSpeed, e -> true);
        this.self = mob;
    }

    @Override
    public boolean canUse() {
        if (!FoodChain.vanillaMobsReact() || this.self.isVehicle() || this.self.isPassenger() || this.self.isLeashed()) return false;
        return super.canUse();
    }

    @Override
    public void start() {
        super.start();
        // (only from a hunter that would eat it, not from a big meat-eater it is merely making room for)
        if (this.toAvoid != null && FoodChain.scares(this.toAvoid, this.self)) VanillaMobReactions.alarmHerd(this.self, this.toAvoid);
    }
}
