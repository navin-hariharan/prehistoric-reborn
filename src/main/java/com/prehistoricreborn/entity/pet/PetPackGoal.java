package com.prehistoricreborn.entity.pet;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Wild ones keep together: one that has drifted further than {@code spread} blocks from the rest of its flock / pack walks back over. */
public class PetPackGoal extends Goal {
    private final SmallPetDinosaur pet;
    private final double spread;
    private SmallPetDinosaur mate;
    private int ticks;

    public PetPackGoal(SmallPetDinosaur pet, double spread) {
        this.pet = pet;
        this.spread = spread;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.pet.isTame() || this.pet.isBaby() || this.pet.getTarget() != null || this.pet.isRetreating()
                || this.pet.getBehaviourState() != IndominusState.IDLE || this.pet.getRandom().nextInt(40) != 0) return false;
        SmallPetDinosaur nearest = null;
        double best = Double.MAX_VALUE;
        for (SmallPetDinosaur o : this.pet.packmates(SmallPetDinosaur.class, 32.0D)) {
            double d = this.pet.distanceToSqr(o);
            if (d < best) {
                best = d;
                nearest = o;
            }
        }
        if (nearest == null || best < this.spread * this.spread) return false;
        this.mate = nearest;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        double close = this.spread * 0.4D;
        return this.mate != null && this.mate.isAlive() && this.ticks < 200 && this.pet.getTarget() == null
                && this.pet.distanceToSqr(this.mate) > close * close;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.pet.getNavigation().moveTo(this.mate, IndominusRex.SPEED_WALK);
    }

    @Override
    public void tick() {
        if (++this.ticks % 20 == 0) this.pet.getNavigation().moveTo(this.mate, IndominusRex.SPEED_WALK);
    }

    @Override
    public void stop() {
        this.mate = null;
        this.pet.getNavigation().stop();
    }
}
