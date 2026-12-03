package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Fighting back (the herbivores' replacement for the hunt): it goes for its target with its own weapon
 * ({@link HerbivoreDinosaur#defenceStyle()}) - the horn CHARGE from a distance and the gore up close, short rushes and
 * HEADBUTTs, or turning side-on and swinging its TAIL - and chases it off rather than hunting it down: once the enemy
 * has been driven a good way from where the fight started, or out of sight for a while, it stops, bellows and lets it go.
 */
public class HerbivoreDefendGoal extends Goal {
    private final HerbivoreDinosaur rex;
    private Vec3 home = Vec3.ZERO;
    private int unseen;
    private int attackCooldown;
    private int repath;
    private int ticks;

    public HerbivoreDefendGoal(HerbivoreDinosaur rex) {
        this.rex = rex;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = this.rex.getTarget();
        return t != null && t.isAlive() && !this.rex.isBaby() && !this.rex.isRetreating() && !this.rex.isFleeing()
                && this.rex.getBehaviourState() != IndominusState.SUBMIT && this.rex.getBehaviourState() != IndominusState.SLEEP;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.home = this.rex.position();
        this.unseen = 0;
        this.ticks = 0;
        this.repath = 0;
        IndominusState s = this.rex.getBehaviourState();
        if (s != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
        LivingEntity t = this.rex.getTarget();
        if (t != null && !this.rex.isActionLocked()) {
            this.rex.turnBodyToward(t.getX(), t.getZ(), 40.0F);
            this.rex.playAction(IndominusAction.SNARL);                    // the snort and head toss: here it comes
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity t = this.rex.getTarget();
        if (t == null) return;
        this.ticks++;
        if (this.attackCooldown > 0) this.attackCooldown--;
        boolean sees = this.rex.hasLineOfSight(t);
        this.unseen = sees ? 0 : this.unseen + 1;
        double chase = 20.0D + 6.0D * this.rex.sizeScale();
        // chased off far enough / lost: let it go
        if (this.unseen > 120 || t.position().distanceToSqr(this.home) > chase * chase && this.rex.distanceToSqr(t) > 10.0D * 10.0D
                || this.rex.distanceToSqr(t) > 48.0D * 48.0D) {
            ModLog.info("{} has driven off {} - lets it go", ModLog.who(this.rex), ModLog.who(t));
            this.rex.setTarget(null);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
            return;
        }
        if (this.rex.isChargeBusy() || this.rex.isAttacking()) return;        // (the charge steers itself)
        this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
        double dist = Math.sqrt(this.rex.distanceToSqr(t));
        float size = this.rex.sizeScale() / IndominusRex.MODEL_SCALE;
        double close = 2.0D + 4.0D * size + t.getBbWidth() * 0.5D;
        switch (this.rex.defenceStyle()) {
            case CHARGE -> {
                if (sees && dist > close + 2.0D && dist < 26.0D && this.rex.canStartCharge() && Math.abs(t.getY() - this.rex.getY()) < 3.0D
                        && this.rex.getRandom().nextInt(4) == 0) {
                    this.rex.beginCharge(t, 18);
                    return;
                }
                if (this.butt(t, dist, close)) return;
            }
            case HEADBUTT -> {
                if (sees && dist > close + 1.0D && dist < 12.0D && this.rex.canStartCharge() && this.rex.getRandom().nextInt(6) == 0) {
                    this.rex.beginCharge(t, 8);
                    return;
                }
                if (this.butt(t, dist, close)) return;
            }
            case TAIL_SWING -> {
                if (this.attackCooldown <= 0 && this.rex.canWhip(t)) {
                    this.rex.startAttack(IndominusAction.TAIL_WHIP, t);
                    this.attackCooldown = 30;
                    return;
                }
                if (dist < close + 3.0D) {
                    // too close in front: turn side-on so the tail comes round (or butt it away)
                    if (this.rex.isFacing(t.getX(), t.getZ(), 40.0F) && this.attackCooldown <= 0 && dist < close) {
                        this.rex.startAttack(IndominusAction.HEADBUTT, t);
                        this.attackCooldown = 25;
                        return;
                    }
                    float away = (float) (Math.atan2(t.getZ() - this.rex.getZ(), t.getX() - this.rex.getX()) * (180.0D / Math.PI)) - 90.0F + 180.0F;
                    this.rex.setYRot(net.minecraft.util.Mth.approachDegrees(this.rex.getYRot(), away + 50.0F, 8.0F));
                    this.rex.yBodyRot = this.rex.getYRot();
                    this.rex.getNavigation().stop();
                    return;
                }
            }
        }
        if (--this.repath <= 0) {
            this.repath = 10;
            this.rex.getNavigation().moveTo(t, IndominusRex.SPEED_RUN);
        }
    }

    /** Up close: face it and drive the horns / head into it. */
    private boolean butt(LivingEntity t, double dist, double close) {
        if (dist > close) return false;
        this.rex.getNavigation().stop();
        if (!this.rex.isFacing(t.getX(), t.getZ(), 35.0F)) {
            this.rex.turnBodyToward(t.getX(), t.getZ(), 12.0F);
            return true;
        }
        if (this.attackCooldown <= 0) {
            this.rex.startAttack(IndominusAction.HEADBUTT, t);
            this.attackCooldown = 22 + this.rex.getRandom().nextInt(10);
        }
        return true;
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
    }
}
