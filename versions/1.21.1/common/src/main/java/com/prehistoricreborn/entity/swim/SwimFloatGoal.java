package com.prehistoricreborn.entity.swim;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.world.entity.ai.goal.FloatGoal;

/**
 * Vanilla's float (jump whenever the water is over the jump threshold: a hop-and-sink bob), except while a real
 * swimmer floats on its own (SwimController#controlsBuoyancy: it rides smoothly at its own depth instead).
 */
public class SwimFloatGoal extends FloatGoal {
    private final IndominusRex rex;

    public SwimFloatGoal(IndominusRex rex) {
        super(rex);
        this.rex = rex;
    }

    @Override
    public boolean canUse() {
        return !SwimController.controlsBuoyancy(this.rex) && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return !SwimController.controlsBuoyancy(this.rex) && super.canContinueToUse();
    }
}
