package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Mussaurus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * The Mussaurus young keep with their OWN AGE (Pol et al. 2021: at the nesting site the eggs and hatchlings lay in one
 * place, the juveniles together in another, the adults alone or in pairs) - it replaces the herbivores' calf-follows-an-
 * adult goal:
 * <ul>
 *   <li>a player it imprinted on comes first (it trots after them, like any herbivore chick);</li>
 *   <li>a HATCHLING (on all fours) stays in the CRECHE: within {@link IndominusConfig#mussCrecheRadius()} blocks of the
 *       nesting ground it hatched at, close to the other hatchlings (it toddles over to the nearest if it is alone);</li>
 *   <li>a JUVENILE (on two legs) keeps with the juveniles' COHORT: it follows the oldest juvenile near (trotting when it
 *       has fallen behind); the oldest leads, wandering with the herbivores' stroll; with no other juveniles about it
 *       keeps near the nearest adult.</li>
 * </ul>
 */
public class MussaurusCohortGoal extends Goal {
    private final Mussaurus rex;
    @Nullable
    private LivingEntity leader;
    @Nullable
    private Vec3 spot;
    private double keep;
    private int repath;

    public MussaurusCohortGoal(Mussaurus rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    private boolean idle() {
        return this.rex.getBehaviourState() == IndominusState.IDLE && this.rex.getTarget() == null && !this.rex.isActionLocked()
                && !this.rex.isFleeing();
    }

    /** Where it wants to be: sets {@link #leader} or {@link #spot} (and how close is close enough); false: it's there. */
    private boolean pick() {
        this.leader = null;
        this.spot = null;
        Player friend = this.rex.getFriend();
        if (friend != null && !friend.isSpectator() && this.rex.distanceToSqr(friend) < 40.0D * 40.0D) {
            this.leader = friend;
            this.keep = 3.0D;
            return this.rex.distanceToSqr(friend) > this.keep * this.keep * 2.0D;
        }
        if (this.rex.isHatchling()) {
            BlockPos home = this.rex.getNestingGround();
            double r = IndominusConfig.mussCrecheRadius();
            if (home != null && this.rex.distanceToSqr(Vec3.atBottomCenterOf(home)) > r * r) {
                this.spot = Vec3.atBottomCenterOf(home);                    // back to the creche
                this.keep = r * 0.5D;
                return true;
            }
            LivingEntity near = null;
            double best = 12.0D * 12.0D;
            for (Mussaurus m : this.rex.crecheNear(12.0D)) {
                double d = this.rex.distanceToSqr(m);
                if (d < best) {
                    best = d;
                    near = m;
                }
            }
            this.leader = near;                                              // huddle up with the others
            this.keep = 2.5D;
            return near != null && best > 4.0D * 4.0D;
        }
        if (!this.rex.isJuvenile()) return false;
        Mussaurus lead = this.rex.cohortLeader();
        if (lead != null) {
            this.leader = lead;
            this.keep = 4.0D + lead.getBbWidth();
            return this.rex.distanceToSqr(lead) > this.keep * this.keep * 2.0D;
        }
        if (!this.rex.cohortNear(32.0D).isEmpty()) return false;            // it leads the cohort
        LivingEntity adult = null;                                         // no cohort: keeps near an adult
        double best = 24.0D * 24.0D;
        for (Mussaurus m : this.rex.level().getEntitiesOfClass(Mussaurus.class, this.rex.getBoundingBox().inflate(24.0D),
                m -> this.rex.isSameSpecies(m) && m.isAlive() && !m.isBaby())) {
            double d = this.rex.distanceToSqr(m);
            if (d < best) {
                best = d;
                adult = m;
            }
        }
        this.leader = adult;
        this.keep = 6.0D + (adult == null ? 0.0D : adult.getBbWidth());
        return adult != null && best > this.keep * this.keep * 2.0D;
    }

    @Override
    public boolean canUse() {
        if (!this.rex.isBaby() || !this.idle() || this.rex.getRandom().nextInt(5) != 0) return false;
        return this.pick();
    }

    @Override
    public boolean canContinueToUse() {
        if (!this.rex.isBaby() || !this.idle()) return false;
        if (this.spot != null) return this.rex.position().distanceToSqr(this.spot) > this.keep * this.keep;
        return this.leader != null && this.leader.isAlive() && this.rex.distanceToSqr(this.leader) > this.keep * this.keep
                && this.rex.distanceToSqr(this.leader) < 48.0D * 48.0D;
    }

    @Override
    public void start() {
        this.repath = 0;
    }

    @Override
    public void tick() {
        if (this.leader != null) this.rex.getLookControl().setLookAt(this.leader, 20.0F, 20.0F);
        if (--this.repath > 0) return;
        this.repath = 10;
        if (this.spot != null) {
            this.rex.getNavigation().moveTo(this.spot.x, this.spot.y, this.spot.z, IndominusRex.SPEED_WALK);
            return;
        }
        if (this.leader == null) return;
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
        this.spot = null;
    }
}
