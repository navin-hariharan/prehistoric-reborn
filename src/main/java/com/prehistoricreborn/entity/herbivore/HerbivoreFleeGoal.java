package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Running from a predator (see {@link HerbivoreDinosaur#fleeFrom}): a calf runs to the nearest adult of its kind and
 * shelters on its far side; a timid species stampedes away with its herd, re-planning its way out as the hunter closes.
 */
public class HerbivoreFleeGoal extends Goal {
    private final HerbivoreDinosaur rex;
    private int repath;

    public HerbivoreFleeGoal(HerbivoreDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.rex.isFleeing() && this.rex.getBehaviourState() != IndominusState.SLEEP && !this.rex.isLethargic();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.repath = 0;
        IndominusState s = this.rex.getBehaviourState();
        if (s == IndominusState.FEED || s == IndominusState.REST || s == IndominusState.DRINK || s == IndominusState.THREAT
                || s == IndominusState.ALERT) {
            this.rex.setBehaviourState(IndominusState.IDLE);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity predator = this.rex.getRunningFrom();
        if (predator == null) return;
        if (--this.repath > 0 && !this.rex.getNavigation().isDone()) return;
        this.repath = 10;
        Vec3 to = null;
        if (this.rex.isBaby()) {
            HerbivoreDinosaur guard = this.nearestAdult();
            if (guard != null) {
                // behind the adult, on the side away from the predator
                Vec3 away = guard.position().subtract(predator.position());
                away = away.horizontalDistanceSqr() < 1.0E-4D ? new Vec3(1, 0, 0) : new Vec3(away.x, 0, away.z).normalize();
                to = guard.position().add(away.scale(2.0D + guard.getBbWidth()));
            }
        }
        if (to == null) to = this.rex.fleePoint(predator.position(), 16);
        if (to != null) this.rex.getNavigation().moveTo(to.x, to.y, to.z, IndominusRex.SPEED_RUN);
    }

    @Nullable
    private HerbivoreDinosaur nearestAdult() {
        HerbivoreDinosaur best = null;
        double bestD = 28.0D * 28.0D;
        for (HerbivoreDinosaur h : this.rex.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.rex.getBoundingBox().inflate(28.0D),
                h -> h.isAlive() && !h.isBaby() && this.rex.isSameSpecies(h))) {
            double d = this.rex.distanceToSqr(h);
            if (d < bestD) {
                bestD = d;
                best = h;
            }
        }
        return best;
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
    }
}
