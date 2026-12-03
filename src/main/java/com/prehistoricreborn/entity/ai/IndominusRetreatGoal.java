package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.util.ModLog;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Badly hurt (below 30 %) by anything except a rival Indominus: it breaks off, runs to shelter (dense foliage or an
 * overhang, away from the threat), lies low there and regenerates quickly. Once back above half health it leaves
 * cover; while still below 60 % it hunts prey and feeds to heal faster, and it re-engages players only once it is
 * strong enough again (IndominusRex#isHuntable). Fights against rivals are always to the death - no retreat.
 */
public class IndominusRetreatGoal extends Goal {
    private final IndominusRex rex;
    private Vec3 shelter;
    private int ticks;
    private boolean arrived;
    private int repath;
    /** Shelters it has tried this retreat (no path / stuck / attacked there). */
    private int attempts;
    private int noPath;
    private int stuck;
    private Vec3 checkPos;

    public IndominusRetreatGoal(IndominusRex rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.rex.isRetreating() && this.rex.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return this.rex.isRetreating() && this.rex.isAlive() && this.ticks < 6000;
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.attempts = 0;
        this.pickShelter();
    }

    /** Choose where to run: real cover away from the threat, else simply a spot well away from it. */
    private void pickShelter() {
        this.arrived = false;
        this.repath = 0;
        this.noPath = 0;
        this.stuck = 0;
        this.checkPos = this.rex.position();
        Vec3 from = this.rex.getRetreatFrom();
        if (from == null) from = this.rex.position();
        this.shelter = this.rex.findShelter(from);
        if (this.shelter != null) {
            ModLog.debug("{} retreat: shelter {} (try {})", ModLog.who(this.rex), ModLog.pos(this.shelter), this.attempts + 1);
        } else {
            this.shelter = this.rex.fleePoint(from, 24);
            ModLog.debug("{} retreat: no shelter nearby - running away to {}", ModLog.who(this.rex), ModLog.pos(this.shelter));
        }
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
        this.rex.setSheltered(false);
        if (this.rex.getBehaviourState() == IndominusState.REST) {
            this.rex.setBehaviourState(IndominusState.IDLE);
            this.rex.playAction(IndominusAction.GET_UP);
        }
        this.rex.endRetreat();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.rex.consumeRetreatRelocate() && this.attempts < 4) {
            // shot / stabbed where it lay: this place is no good, up and away (away from the attacker)
            this.attempts++;
            this.rex.setSheltered(false);
            if (this.rex.getBehaviourState() == IndominusState.REST) this.rex.setBehaviourState(IndominusState.IDLE);
            this.pickShelter();
        }
        if (!this.arrived) {
            if (--this.repath <= 0) {
                // runs while it can, limps on at a trot
                double speed = this.rex.isExhausted() ? IndominusRex.SPEED_TROT : IndominusRex.SPEED_RUN;
                if (!this.rex.isExhausted()) this.rex.useStamina(0.5F);
                if (!this.rex.getNavigation().moveTo(this.shelter.x, this.shelter.y, this.shelter.z, speed)) this.noPath++;
                this.repath = 20;
            }
            double d = this.rex.position().distanceToSqr(this.shelter);
            if (d < 3.0D * 3.0D) {
                this.arrive(true);
                return;
            }
            if (this.ticks % 40 == 0) {
                // not getting anywhere (no path, a cliff, wedged): try somewhere else, then just hunker down
                boolean moved = this.rex.position().distanceToSqr(this.checkPos) > 1.5D * 1.5D;
                this.checkPos = this.rex.position();
                this.stuck = moved ? 0 : this.stuck + 1;
                if (this.noPath >= 2 || this.stuck >= 2) {
                    if (++this.attempts >= 4) {
                        this.arrive(false);
                    } else {
                        ModLog.debug("{} retreat: can't get to {} - tries elsewhere", ModLog.who(this.rex), ModLog.pos(this.shelter));
                        this.pickShelter();
                    }
                    return;
                }
            }
            if (this.ticks > 900) this.arrive(false);
            return;
        }
        // lying low: rest, heal (fast in real cover - IndominusRex regen), keep an eye out
        this.rex.getNavigation().stop();
        this.rex.claimState();
        if (this.rex.getBehaviourState() != IndominusState.REST) this.rex.setBehaviourState(IndominusState.REST);
        if (this.rex.getHealth() >= this.rex.getMaxHealth() * 0.5F) this.rex.recoverFromRetreat();   // -> stop(); then back after its enemy
    }

    private void arrive(boolean reached) {
        this.arrived = true;
        this.rex.getNavigation().stop();
        boolean covered = reached && this.rex.coverAround(this.rex.position(), 3, 7) >= 6.0D;
        if (covered) {
            this.rex.setSheltered(true);                         // logs "reached shelter"
        } else {
            ModLog.info("{} can't find anywhere better - lies low where it is ({})", ModLog.who(this.rex), ModLog.pos(this.rex.position()));
            this.rex.setSheltered(false);
        }
        this.rex.setBehaviourState(IndominusState.REST);        // lies low
        this.rex.playAction(IndominusAction.RUMBLE);
    }
}
