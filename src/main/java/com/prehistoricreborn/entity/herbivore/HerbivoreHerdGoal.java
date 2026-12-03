package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Keeping with the herd: an adult that has wandered more than {@link HerbivoreDinosaur#herdRadius()} from the herd
 * leader (the oldest adult of its kind nearby) walks back to it - trotting if it has fallen far behind - so a herd
 * drifts across the land together, following its leader's strolls.
 */
public class HerbivoreHerdGoal extends Goal {
    private final HerbivoreDinosaur rex;
    @Nullable
    private HerbivoreDinosaur leader;
    private int repath;

    public HerbivoreHerdGoal(HerbivoreDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.rex.isBaby() || !HerbivoreDinosaur.idle(this.rex) || this.rex.getRandom().nextInt(10) != 0) return false;
        this.leader = this.rex.getHerdLeader();
        double r = this.rex.herdRadius();
        return this.leader != null && this.rex.distanceToSqr(this.leader) > r * r;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.leader == null || !this.leader.isAlive() || !HerbivoreDinosaur.idle(this.rex)) return false;
        double r = this.rex.herdRadius() * 0.5D;
        return this.rex.distanceToSqr(this.leader) > r * r;
    }

    @Override
    public void start() {
        this.repath = 0;
    }

    @Override
    public void tick() {
        if (this.leader == null || --this.repath > 0) return;
        this.repath = 20;
        double far = this.rex.herdRadius() * 2.0D;
        double speed = this.rex.distanceToSqr(this.leader) > far * far ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_WALK;
        this.rex.getNavigation().moveTo(this.leader, speed);
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
        this.leader = null;
    }
}
