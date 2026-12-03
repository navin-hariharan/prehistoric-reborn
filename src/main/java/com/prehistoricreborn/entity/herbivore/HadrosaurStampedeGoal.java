package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The hadrosaurs' flight (an adult {@link HadrosaurDinosaur}; calves keep {@link HerbivoreFleeGoal} and run to the
 * adults): a STAMPEDE - it runs away from the predator on its hind legs, bending its line toward the way the rest of
 * the fleeing herd (any plant-eaters) is running, so they go as one. Running costs stamina: exhausted, it can only
 * trot until it has its breath back (the hunters' round-up in The Lost World ran the herd down this way).
 * The trampling is done by HadrosaurDinosaur itself while it flees.
 */
public class HadrosaurStampedeGoal extends Goal {
    private final HadrosaurDinosaur rex;
    private int repath;

    public HadrosaurStampedeGoal(HadrosaurDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return !this.rex.isBaby() && this.rex.isFleeing() && this.rex.getBehaviourState() != IndominusState.SLEEP
                && !this.rex.isLethargic();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.repath = 0;
        IndominusState s = this.rex.getBehaviourState();
        if (s != IndominusState.IDLE && s != IndominusState.SLEEP) this.rex.setBehaviourState(IndominusState.IDLE);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity predator = this.rex.getRunningFrom();
        if (predator == null) return;
        boolean tired = this.rex.isExhausted();
        if (!tired && this.rex.getDeltaMovement().horizontalDistanceSqr() > 0.01D) this.rex.useStamina(0.45F);
        if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
        this.repath = 10;
        Vec3 away = this.rex.position().subtract(predator.position()).multiply(1.0D, 0.0D, 1.0D);
        away = away.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.rex.getYRot()) : away.normalize();
        // the herd's heading: the mean velocity of the plant-eaters running nearby
        Vec3 herd = Vec3.ZERO;
        for (HerbivoreDinosaur h : this.rex.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.rex.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                h -> h != this.rex && h.isAlive() && h.isFleeing())) {
            herd = herd.add(h.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D));
        }
        Vec3 dir = away;
        if (herd.lengthSqr() > 1.0E-3D) {
            Vec3 hd = herd.normalize();
            if (hd.dot(away) > -0.2D) dir = away.scale(0.6D).add(hd.scale(0.4D)).normalize();
        }
        // fleePoint finds open ground away from a point: put that point behind it, along the chosen line
        Vec3 from = this.rex.position().subtract(dir.scale(8.0D));
        Vec3 to = this.rex.fleePoint(from, 18);
        if (to != null) this.rex.getNavigation().moveTo(to.x, to.y, to.z, tired ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_RUN);
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
    }
}
