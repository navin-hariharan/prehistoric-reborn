package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * A calf keeps close: to the player it imprinted on (like Bumpy and Ben in Camp Cretaceous: it trots after them and
 * nuzzles them when it catches up), otherwise to the nearest adult of its kind (its mother, in practice).
 */
public class HerbivoreFollowGoal extends Goal {
    private final HerbivoreDinosaur rex;
    @Nullable
    private LivingEntity leader;
    private int repath;

    public HerbivoreFollowGoal(HerbivoreDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Nullable
    private LivingEntity pick() {
        Player friend = this.rex.getFriend();
        if (friend != null && !friend.isSpectator() && this.rex.distanceToSqr(friend) < 40.0D * 40.0D) return friend;
        LivingEntity best = null;
        double bestD = 24.0D * 24.0D;
        for (HerbivoreDinosaur h : this.rex.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.rex.getBoundingBox().inflate(24.0D),
                h -> h.isAlive() && !h.isBaby() && this.rex.isSameSpecies(h))) {
            double d = this.rex.distanceToSqr(h);
            if (d < bestD) {
                bestD = d;
                best = h;
            }
        }
        return best;
    }

    private double keep() {
        return this.leader instanceof Player ? 3.0D : 5.0D + (this.leader == null ? 0.0D : this.leader.getBbWidth());
    }

    @Override
    public boolean canUse() {
        if (!this.rex.isBaby() || !HerbivoreDinosaur.idle(this.rex) || this.rex.getRandom().nextInt(5) != 0) return false;
        this.leader = this.pick();
        return this.leader != null && this.rex.distanceToSqr(this.leader) > this.keep() * this.keep() * 2.0D;
    }

    @Override
    public boolean canContinueToUse() {
        return this.leader != null && this.leader.isAlive() && this.rex.isBaby() && HerbivoreDinosaur.idle(this.rex)
                && this.rex.distanceToSqr(this.leader) > this.keep() * this.keep() && this.rex.distanceToSqr(this.leader) < 48.0D * 48.0D;
    }

    @Override
    public void start() {
        this.repath = 0;
    }

    @Override
    public void tick() {
        if (this.leader == null) return;
        this.rex.getLookControl().setLookAt(this.leader, 20.0F, 20.0F);
        if (--this.repath > 0) return;
        this.repath = 10;
        double d = this.rex.distanceToSqr(this.leader);
        this.rex.getNavigation().moveTo(this.leader, d > 12.0D * 12.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT);
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
        if (this.leader instanceof Player && this.leader.isAlive() && this.rex.distanceToSqr(this.leader) < 4.0D * 4.0D
                && this.rex.getRandom().nextInt(3) == 0) {
            this.rex.playAction(IndominusAction.NUZZLE);                  // caught up with its friend
        }
        this.leader = null;
    }
}
