package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * A contest between rivals ({@link HerbivoreDinosaur#sparsWithRivals()}: the healed horn wounds on real Triceratops
 * skulls are thought to come from these): now and then two healthy adult males of a kind square up - frills flared,
 * snorting - walk head to head, lock horns and shove and twist, butting again and again, until one gives way and backs
 * off (it submits; the winner bellows). A shove does a little damage; nobody is killed - a contest that drags on, or
 * leaves either of them hurt, ends.
 */
public class HerbivoreSparGoal extends Goal {
    private final HerbivoreDinosaur rex;
    @Nullable
    private HerbivoreDinosaur rival;
    private int ticks;
    private int clashes;

    public HerbivoreSparGoal(HerbivoreDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean fit(HerbivoreDinosaur h) {
        return h.isAlive() && !h.isBaby() && !h.isFemale() && h.sparPartner == null && h.sparCooldown <= 0 && !h.isLethargic()
                && h.getHealth() > h.getMaxHealth() * 0.75F && HerbivoreDinosaur.idle(h) && !h.isInLove() && !h.isFleeing();
    }

    @Override
    public boolean canUse() {
        if (!this.rex.sparsWithRivals() || !this.fit(this.rex) || this.rex.getRandom().nextInt(400) != 0) return false;
        for (HerbivoreDinosaur h : this.rex.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.rex.getBoundingBox().inflate(14.0D),
                h -> h != this.rex && this.rex.isSameSpecies(h) && this.fit(h))) {
            this.rival = h;
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        HerbivoreDinosaur r = this.rival;
        return r != null && r.isAlive() && r.sparPartner == this.rex && this.ticks < 500 && this.rex.getTarget() == null
                && r.getTarget() == null && this.rex.getHealth() > this.rex.getMaxHealth() * 0.6F && r.getHealth() > r.getMaxHealth() * 0.6F
                && this.rex.getBehaviourState() == IndominusState.THREAT && !this.rex.isFleeing() && !r.isFleeing();
    }

    @Override
    public void start() {
        HerbivoreDinosaur r = this.rival;
        if (r == null) return;
        ModLog.info("{} and {} square up - a CONTEST", ModLog.who(this.rex), ModLog.who(r));
        this.ticks = 0;
        this.clashes = 0;
        this.rex.sparPartner = r;
        r.sparPartner = this.rex;
        this.rex.setBehaviourState(IndominusState.THREAT);
        r.setBehaviourState(IndominusState.THREAT);
        this.rex.playAction(IndominusAction.FRILL_DISPLAY);
        r.playAction(IndominusAction.FRILL_DISPLAY);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        HerbivoreDinosaur r = this.rival;
        if (r == null) return;
        this.ticks++;
        this.rex.claimState();
        r.setBehaviourState(IndominusState.THREAT);              // (it owns the rival's state for the contest)
        r.getNavigation().stop();
        double gap = (this.rex.getBbWidth() + r.getBbWidth()) * 0.5D + 3.0D * this.rex.sizeScale();
        double d = Math.sqrt(this.rex.distanceToSqr(r));
        r.turnBodyToward(this.rex.getX(), this.rex.getZ(), 8.0F);
        r.getLookControl().setLookAt(this.rex, 30.0F, 30.0F);
        this.rex.getLookControl().setLookAt(r, 30.0F, 30.0F);
        if (this.ticks < 40) {                                   // the display: frills up, snorting
            this.rex.turnBodyToward(r.getX(), r.getZ(), 8.0F);
            if (this.ticks == 30) r.playAction(IndominusAction.SNARL);
            return;
        }
        if (d > gap + 0.5D) {                                    // walk up head to head
            this.rex.getNavigation().moveTo(r, 0.6D);
            return;
        }
        this.rex.getNavigation().stop();
        this.rex.turnBodyToward(r.getX(), r.getZ(), 8.0F);
        // horns locked: they shove at each other, twisting - one gains a little ground, then the other
        if (this.ticks % 30 == 0) {
            HerbivoreDinosaur pusher = (this.clashes % 2 == 0) ? this.rex : r;
            HerbivoreDinosaur pushed = pusher == this.rex ? r : this.rex;
            pusher.playAction(IndominusAction.HEADBUTT);
            Vec3 dir = pushed.position().subtract(pusher.position());
            dir = dir.horizontalDistanceSqr() < 1.0E-4D ? Vec3.ZERO : new Vec3(dir.x, 0.0D, dir.z).normalize();
            pushed.push(dir.x * 0.35D, 0.0D, dir.z * 0.35D);
            pushed.sparShove(pusher, 1.0F);
            this.clashes++;
        }
        if (this.clashes >= 6 + this.rex.getRandom().nextInt(4)) this.decide();
    }

    private void decide() {
        HerbivoreDinosaur r = this.rival;
        if (r == null) return;
        float mine = this.rex.getHealth() / this.rex.getMaxHealth() + this.rex.getBoldness() * 0.2F + this.rex.getRandom().nextFloat() * 0.2F;
        float theirs = r.getHealth() / r.getMaxHealth() + r.getBoldness() * 0.2F + r.getRandom().nextFloat() * 0.2F;
        HerbivoreDinosaur winner = mine >= theirs ? this.rex : r;
        HerbivoreDinosaur loser = winner == this.rex ? r : this.rex;
        ModLog.info("{} wins the contest - {} backs off", ModLog.who(winner), ModLog.who(loser));
        loser.setBehaviourState(IndominusState.IDLE);
        winner.setBehaviourState(IndominusState.IDLE);
        loser.beginSubmit(winner, 120, true);
        winner.playAction(IndominusAction.ROAR);
        this.ticks = 10000;                                      // (ends the goal)
    }

    @Override
    public void stop() {
        HerbivoreDinosaur r = this.rival;
        if (r != null) {
            r.sparPartner = null;
            r.sparCooldown = 3000 + r.getRandom().nextInt(3000);
            if (r.getBehaviourState() == IndominusState.THREAT) r.setBehaviourState(IndominusState.IDLE);
        }
        this.rex.sparPartner = null;
        this.rex.sparCooldown = 3000 + this.rex.getRandom().nextInt(3000);
        if (this.rex.getBehaviourState() == IndominusState.THREAT) this.rex.setBehaviourState(IndominusState.IDLE);
        this.rival = null;
    }
}
