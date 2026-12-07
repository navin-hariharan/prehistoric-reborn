package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Pachycephalosaurus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * A Pachycephalosaurus contest (palaeontology: the healed lesions on real domes; the head-to-head versus flank-butting
 * debate). Now and then two healthy adult males square up - head bobbing, snorting - then:
 * <ul>
 *   <li><b>head to head</b>: both back off a few blocks, lower their heads and run at each other; the domes meet with
 *       a crack heard far off, both reel back dazed - and again;</li>
 *   <li>or <b>flank butting</b>: one walks up beside the other and drives its dome into its flank, shoving it aside.</li>
 * </ul>
 * After a few clashes one gives way and backs off (it submits; the winner bellows). A blow does a little damage;
 * nobody is killed - a contest that drags on, or leaves either badly hurt, ends.
 */
public class PachycephalosaurusContestGoal extends Goal {
    private enum Phase { DISPLAY, BACK_OFF, RUN, REEL, FLANK }

    private final Pachycephalosaurus rex;
    @Nullable
    private Pachycephalosaurus rival;
    private Phase phase = Phase.DISPLAY;
    private int phaseTicks;
    private int ticks;
    private int clashes;
    private int rounds;

    public PachycephalosaurusContestGoal(Pachycephalosaurus rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.rex.fitForContest() || this.rex.getRandom().nextInt(500) != 0) return false;
        for (Pachycephalosaurus p : this.rex.level().getEntitiesOfClass(Pachycephalosaurus.class, this.rex.getBoundingBox().inflate(16.0D),
                p -> p != this.rex && this.rex.isSameSpecies(p) && p.fitForContest())) {
            this.rival = p;
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        Pachycephalosaurus r = this.rival;
        return r != null && r.isAlive() && r.getContestPartner() == this.rex && this.rex.getContestPartner() == r && this.ticks < 900
                && this.rex.getTarget() == null && r.getTarget() == null && !this.rex.isFleeing() && !r.isFleeing()
                && this.rex.getHealth() > this.rex.getMaxHealth() * 0.5F && r.getHealth() > r.getMaxHealth() * 0.5F
                && this.rex.distanceToSqr(r) < 24.0D * 24.0D;
    }

    @Override
    public void start() {
        Pachycephalosaurus r = this.rival;
        if (r == null) return;
        ModLog.info("{} and {} square up - a HEAD-BUTTING CONTEST", ModLog.who(this.rex), ModLog.who(r));
        this.ticks = 0;
        this.clashes = 0;
        this.rounds = 0;
        this.rex.setContestPartner(r);
        r.setContestPartner(this.rex);
        this.enter(Phase.DISPLAY);
        this.rex.setBehaviourState(IndominusState.THREAT);
        r.setBehaviourState(IndominusState.THREAT);
        this.rex.playAction(IndominusAction.FRILL_DISPLAY);
        r.playAction(IndominusAction.FRILL_DISPLAY);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void enter(Phase p) {
        this.phase = p;
        this.phaseTicks = 0;
    }

    @Override
    public void tick() {
        Pachycephalosaurus r = this.rival;
        if (r == null || this.ticks >= 10000) return;            // (decided: a background tick can still come before stop)
        this.ticks++;
        this.phaseTicks++;
        this.rex.claimState();
        r.setBehaviourState(IndominusState.THREAT);              // (it owns the rival's state for the contest)
        double d = Math.sqrt(this.rex.distanceToSqr(r));
        double touch = (this.rex.getBbWidth() + r.getBbWidth()) * 0.5D + 0.6D;
        switch (this.phase) {
            case DISPLAY -> {                                    // face each other, heads bobbing
                this.face(this.rex, r, 10.0F);
                this.face(r, this.rex, 10.0F);
                this.rex.getNavigation().stop();
                r.getNavigation().stop();
                if (this.phaseTicks == 25) r.playAction(IndominusAction.SNARL);
                if (this.phaseTicks == 30) this.rex.playAction(IndominusAction.STOMP);
                if (this.phaseTicks >= 45) this.nextRound();
            }
            case BACK_OFF -> {                                   // both back away to a run-up apart
                this.backAway(this.rex, r);
                this.backAway(r, this.rex);
                if (d > 7.0D || this.phaseTicks > 50) {
                    this.rex.getNavigation().stop();
                    r.getNavigation().stop();
                    this.face(this.rex, r, 30.0F);
                    this.face(r, this.rex, 30.0F);
                    if (this.phaseTicks > 55 || d > 7.0D && this.rex.isFacing(r.getX(), r.getZ(), 25.0F)) {
                        this.rex.setCharging(true);
                        r.setCharging(true);
                        this.enter(Phase.RUN);
                    }
                }
            }
            case RUN -> {                                        // heads down, they run at each other
                this.rex.getNavigation().moveTo(r, IndominusRex.SPEED_CHARGE);
                r.getNavigation().moveTo(this.rex, IndominusRex.SPEED_CHARGE);
                if (d < touch) {
                    this.clash(this.rex, r, true);
                    this.enter(Phase.REEL);
                } else if (this.phaseTicks > 60) {
                    this.endRun();
                    this.nextRound();
                }
            }
            case FLANK -> {                                      // one walks up beside the other and butts its flank
                Vec3 side = Vec3.directionFromRotation(0.0F, r.getYRot() + 90.0F).scale(touch);
                Vec3 spot = r.position().add(side);
                r.getNavigation().stop();
                if (this.rex.position().distanceToSqr(spot) > 1.0D && this.phaseTicks < 80) {
                    this.rex.getNavigation().moveTo(spot.x, spot.y, spot.z, 0.7D);
                } else {
                    this.rex.getNavigation().stop();
                    this.face(this.rex, r, 30.0F);
                    if (this.phaseTicks % 20 == 0) {
                        this.clash(this.rex, r, false);
                        if (this.phaseTicks >= 60) this.enter(Phase.REEL);
                    }
                }
            }
            case REEL -> {                                       // dazed, they shake it off
                this.endRun();
                this.rex.getNavigation().stop();
                r.getNavigation().stop();
                if (this.phaseTicks >= 30) {
                    if (this.clashes >= 4 + this.rex.getRandom().nextInt(3)) this.decide();
                    else this.nextRound();
                }
            }
        }
    }

    private void nextRound() {
        this.rounds++;
        if (this.rounds > 8) {
            this.decide();
            return;
        }
        // mostly head to head; now and then a shoving match at the flank
        this.enter(this.rex.getRandom().nextInt(4) == 0 ? Phase.FLANK : Phase.BACK_OFF);
    }

    private void clash(Pachycephalosaurus a, Pachycephalosaurus b, boolean headOn) {
        this.clashes++;
        Vec3 mid = a.position().add(b.position()).scale(0.5D).add(0.0D, a.getBbHeight() * 0.6D, 0.0D);
        a.playAction(IndominusAction.HEADBUTT);
        a.crack(mid, headOn ? 2.6F : 1.4F);
        Vec3 dir = b.position().subtract(a.position());
        dir = dir.horizontalDistanceSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, a.getYRot()) : new Vec3(dir.x, 0.0D, dir.z).normalize();
        if (headOn) {
            ModLog.debug("{} and {} CRACK domes", ModLog.who(a), ModLog.who(b));
            b.playAction(IndominusAction.HEADBUTT);
            a.push(-dir.x * 0.5D, 0.1D, -dir.z * 0.5D);
            b.push(dir.x * 0.5D, 0.1D, dir.z * 0.5D);
            a.takeContestBlow(b, 1.0F);
            b.takeContestBlow(a, 1.0F);
            a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
            b.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
        } else {
            ModLog.debug("{} butts {} in the flank", ModLog.who(a), ModLog.who(b));
            b.push(dir.x * 0.6D, 0.05D, dir.z * 0.6D);
            b.takeContestBlow(a, 1.0F);
        }
        a.hurtMarked = true;
        b.hurtMarked = true;
    }

    private void endRun() {
        this.rex.setCharging(false);
        if (this.rival != null) this.rival.setCharging(false);
    }

    private void face(Pachycephalosaurus a, Pachycephalosaurus b, float step) {
        a.turnBodyToward(b.getX(), b.getZ(), step);
        a.getLookControl().setLookAt(b, 30.0F, 30.0F);
    }

    private void backAway(Pachycephalosaurus a, Pachycephalosaurus from) {
        Vec3 away = a.position().subtract(from.position());
        away = away.horizontalDistanceSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, a.getYRot() + 180.0F) : new Vec3(away.x, 0.0D, away.z).normalize();
        Vec3 to = a.position().add(away.scale(4.0D));
        if (a.getNavigation().isDone()) a.getNavigation().moveTo(to.x, a.getY(), to.z, 0.6D);
    }

    private void decide() {
        Pachycephalosaurus r = this.rival;
        if (r == null) return;
        float mine = this.rex.getHealth() / this.rex.getMaxHealth() + this.rex.getBoldness() * 0.2F + this.rex.getRandom().nextFloat() * 0.25F;
        float theirs = r.getHealth() / r.getMaxHealth() + r.getBoldness() * 0.2F + r.getRandom().nextFloat() * 0.25F;
        Pachycephalosaurus winner = mine >= theirs ? this.rex : r;
        Pachycephalosaurus loser = winner == this.rex ? r : this.rex;
        ModLog.info("{} wins the contest - {} backs off", ModLog.who(winner), ModLog.who(loser));
        this.endRun();
        loser.setBehaviourState(IndominusState.IDLE);
        winner.setBehaviourState(IndominusState.IDLE);
        loser.beginSubmit(winner, 120, true);
        winner.playAction(IndominusAction.ROAR);
        this.ticks = 10000;                                      // (ends the goal)
    }

    @Override
    public void stop() {
        this.endRun();
        Pachycephalosaurus r = this.rival;
        if (r != null) {
            r.setContestPartner(null);
            r.setContestCooldown(3000 + r.getRandom().nextInt(3000));
            r.getNavigation().stop();
            if (r.getBehaviourState() == IndominusState.THREAT) r.setBehaviourState(IndominusState.IDLE);
        }
        this.rex.setContestPartner(null);
        this.rex.setContestCooldown(3000 + this.rex.getRandom().nextInt(3000));
        this.rex.getNavigation().stop();
        if (this.rex.getBehaviourState() == IndominusState.THREAT) this.rex.setBehaviourState(IndominusState.IDLE);
        this.rival = null;
    }
}
