package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.Mutadon;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Perched up high (a treetop, a cliff, a roof): the Mutadon stays put and watches the ground below, turning its
 * head now and then. Anything it spots down there gets the dive (MutadonFlightGoal).
 */
public class MutadonPerchGoal extends Goal {
    private final Mutadon bird;
    private int lookIn;

    public MutadonPerchGoal(Mutadon bird) {
        this.bird = bird;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.bird.isPerched() && !this.bird.isFlying() && this.bird.getTarget() == null && this.bird.onGround();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.bird.getNavigation().stop();
        this.lookIn = 0;
    }

    @Override
    public void tick() {
        this.bird.getNavigation().stop();
        if (--this.lookIn <= 0) {
            this.lookIn = 30 + this.bird.getRandom().nextInt(60);
            double a = this.bird.getRandom().nextDouble() * Math.PI * 2.0D;
            this.bird.getLookControl().setLookAt(this.bird.getX() + Math.cos(a) * 10.0D, this.bird.getY() - 6.0D,
                    this.bird.getZ() + Math.sin(a) * 10.0D, 10.0F, 30.0F);
        }
    }
}
