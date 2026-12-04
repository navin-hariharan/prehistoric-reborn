package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Mussaurus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The Mussaurus fighting back (it replaces the herbivores' HerbivoreDefendGoal): a grown one meets an enemy with the
 * REARING DISPLAY - up on its hind legs, arms raised and spread, the big thumb claws out, bellowing (Mussaurus#startDisplay)
 * - then closes in and fights with the THUMB CLAW at whatever is in front of it (a raking swipe that leaves a bleeding
 * gash) and the TAIL at whatever is behind or beside it (turning side-on to swing it, like the sauropods it is kin to).
 * Like the other plant-eaters it drives an enemy off rather than hunting it down: once it has been chased a good way
 * from where the fight started, or lost from sight, it lets it go.
 */
public class MussaurusFightGoal extends Goal {
    private final Mussaurus rex;
    private Vec3 home = Vec3.ZERO;
    private int unseen;
    private int attackCooldown;
    private int repath;

    public MussaurusFightGoal(Mussaurus rex) {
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
        this.repath = 0;
        this.attackCooldown = 0;
        if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
        LivingEntity t = this.rex.getTarget();
        if (t != null) this.rex.startDisplay(t);                          // up on its hind legs, thumb claws out
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity t = this.rex.getTarget();
        if (t == null) return;
        if (this.attackCooldown > 0) this.attackCooldown--;
        boolean sees = this.rex.hasLineOfSight(t);
        this.unseen = sees ? 0 : this.unseen + 1;
        double chase = 18.0D + 6.0D * this.rex.sizeScale();
        if (this.unseen > 120 || t.position().distanceToSqr(this.home) > chase * chase && this.rex.distanceToSqr(t) > 10.0D * 10.0D
                || this.rex.distanceToSqr(t) > 48.0D * 48.0D) {
            ModLog.info("{} has driven off {} - lets it go", ModLog.who(this.rex), ModLog.who(t));
            this.rex.setTarget(null);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
            return;
        }
        this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (this.rex.inDisplay()) {                                         // reared up: it holds its ground, facing it
            this.rex.getNavigation().stop();
            this.rex.turnBodyToward(t.getX(), t.getZ(), 10.0F);
            if (this.rex.distanceTo(t) < 2.4D * this.rex.ageSize() + t.getBbWidth() * 0.5D + 0.5D && this.rex.canSwipe(t)) {
                this.rex.swipe(t);                                          // comes down swiping at whatever comes close
            }
            return;
        }
        if (this.rex.isAttacking()) return;
        double dist = this.rex.distanceTo(t);
        double close = 2.4D * this.rex.ageSize() + t.getBbWidth() * 0.5D;
        // behind or beside it: the tail
        if (this.attackCooldown <= 0 && !this.rex.isFacing(t.getX(), t.getZ(), 60.0F) && this.rex.canWhip(t)) {
            this.rex.startAttack(IndominusAction.TAIL_WHIP, t);
            this.attackCooldown = 30;
            return;
        }
        if (dist <= close + 0.8D) {
            this.rex.getNavigation().stop();
            if (!this.rex.isFacing(t.getX(), t.getZ(), 40.0F)) {
                this.rex.turnBodyToward(t.getX(), t.getZ(), 12.0F);
                return;
            }
            if (this.attackCooldown <= 0 && this.rex.canSwipe(t)) {
                this.rex.swipe(t);                                          // the thumb claw
                this.attackCooldown = 18 + this.rex.getRandom().nextInt(10);
            } else if (this.attackCooldown <= 0 && this.rex.getRandom().nextInt(4) == 0) {
                // a big one up close: turn side-on so the tail comes round
                float away = (float) (Mth.atan2(t.getZ() - this.rex.getZ(), t.getX() - this.rex.getX()) * Mth.RAD_TO_DEG) - 90.0F + 180.0F;
                this.rex.setYRot(Mth.approachDegrees(this.rex.getYRot(), away + 60.0F, 10.0F));
                this.rex.yBodyRot = this.rex.getYRot();
            }
            return;
        }
        if (--this.repath <= 0) {
            this.repath = 10;
            this.rex.getNavigation().moveTo(t, IndominusRex.SPEED_RUN);
        }
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
    }
}
