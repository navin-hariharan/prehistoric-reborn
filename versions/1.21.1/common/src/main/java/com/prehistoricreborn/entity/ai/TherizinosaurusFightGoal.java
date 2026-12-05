package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Therizinosaurus;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * The Therizinosaurus fighting (it replaces the herbivores' HerbivoreDefendGoal): it closes in - charging home from a
 * distance, the charge ending in a slash - and fights with its scythe claws: sweeping SLASHES at whatever is in front
 * of it, and against a big opponent the IMPALE, both arms driven in together.
 * <p>
 * It is near-blind (Jurassic World Dominion): it only tracks what MOVES (or makes a noise, or touches it). When its
 * quarry keeps still it loses it: it goes to where it last saw it, stands over the spot sniffing and turning its
 * head, and after a while gives up - unless the quarry moves again. Like the other plant-eaters it drives an enemy
 * off rather than hunting it down: once the enemy is a good way from where the fight started, it lets it go.
 */
public class TherizinosaurusFightGoal extends Goal {
    /** Ticks it keeps searching for a quarry it can no longer see or hear before it gives up. */
    private static final int GIVE_UP = 140;

    private final Therizinosaurus rex;
    private Vec3 home = Vec3.ZERO;
    private int unseen;
    private int attackCooldown;
    private int repath;

    public TherizinosaurusFightGoal(Therizinosaurus rex) {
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
        if (this.rex.getBehaviourState() != IndominusState.IDLE) this.rex.setBehaviourState(IndominusState.IDLE);
        LivingEntity t = this.rex.getTarget();
        if (t != null) {
            this.rex.setLastKnown(t.position());
            if (!this.rex.isActionLocked()) {
                this.rex.turnBodyToward(t.getX(), t.getZ(), 40.0F);
                this.rex.playAction(IndominusAction.FRILL_DISPLAY);           // up on its toes, arms flung wide, hissing
            }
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
        if (this.attackCooldown > 0) this.attackCooldown--;
        double chase = 22.0D + 6.0D * this.rex.sizeScale();
        if (t.position().distanceToSqr(this.home) > chase * chase && this.rex.distanceToSqr(t) > 10.0D * 10.0D
                || this.rex.distanceToSqr(t) > 48.0D * 48.0D) {
            ModLog.info("{} has driven off {} - lets it go", ModLog.who(this.rex), ModLog.who(t));
            this.rex.setTarget(null);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
            return;
        }
        if (this.rex.isChargeBusy() || this.rex.isAttacking()) return;       // (the charge steers itself)

        boolean sees = this.rex.hasLineOfSight(t);                            // movement, sound or touch (Therizinosaurus)
        if (!sees) {
            this.search(t);
            return;
        }
        if (this.unseen > 20) ModLog.info("{} finds {} again", ModLog.who(this.rex), ModLog.who(t));
        this.unseen = 0;
        this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
        double dist = Math.sqrt(this.rex.distanceToSqr(t));
        float size = this.rex.sizeScale() / IndominusRex.MODEL_SCALE;
        double close = 5.0D * size + t.getBbWidth() * 0.5D;

        // from a distance: charge home (the rush ends in a slash: Therizinosaurus#gore)
        if (dist > close + 3.0D && dist < 22.0D && this.rex.canStartCharge() && Math.abs(t.getY() - this.rex.getY()) < 3.0D
                && this.rex.getRandom().nextInt(5) == 0) {
            this.rex.beginCharge(t, 14);
            return;
        }
        if (dist <= close + 0.5D) {
            this.rex.getNavigation().stop();
            if (!this.rex.isFacing(t.getX(), t.getZ(), 30.0F)) {
                this.rex.turnBodyToward(t.getX(), t.getZ(), 12.0F);
                return;
            }
            if (this.attackCooldown <= 0) {
                if (this.rex.canImpale(t) && (t.getHealth() < t.getMaxHealth() * 0.5F || this.rex.getRandom().nextInt(3) == 0)) {
                    this.rex.impale(t);
                    this.attackCooldown = 34;
                } else if (this.rex.canSlash(t)) {
                    this.rex.slash(t);
                    this.attackCooldown = 20 + this.rex.getRandom().nextInt(10);
                }
            }
            return;
        }
        if (--this.repath <= 0) {
            this.repath = 10;
            this.rex.getNavigation().moveTo(t, IndominusRex.SPEED_RUN);
        }
    }

    /** It has lost its quarry (it keeps still and quiet): to where it last saw it, then sniff about there. */
    private void search(LivingEntity t) {
        this.unseen++;
        if (this.unseen == 1) ModLog.info("{} LOSES {} (it keeps still)", ModLog.who(this.rex), ModLog.who(t));
        if (this.unseen > GIVE_UP) {
            ModLog.info("{} gives up on {} - it never saw it move again", ModLog.who(this.rex), ModLog.who(t));
            this.rex.setTarget(null);
            this.rex.ignoreTarget(t, 60);
            this.rex.setLastKnown(null);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.CALM_SETTLE);
            return;
        }
        Vec3 spot = this.rex.getLastKnown();
        if (spot == null) spot = t.position();
        double d = Math.sqrt(this.rex.distanceToSqr(spot));
        float size = this.rex.sizeScale() / IndominusRex.MODEL_SCALE;
        if (d > 3.5D * size + 1.0D) {
            // it walks up to the spot - not onto it: it leans in, its beak close, and doesn't see what keeps still
            if (--this.repath <= 0) {
                this.repath = 15;
                this.rex.getNavigation().moveTo(spot.x, spot.y, spot.z, IndominusRex.SPEED_WALK);
            }
        } else {
            this.rex.getNavigation().stop();
        }
        // head low over the spot, turning this way and that; a sniff now and then
        double sweep = Math.sin(this.unseen * 0.08D) * 3.0D;
        this.rex.getLookControl().setLookAt(spot.x + sweep, spot.y + 0.5D, spot.z - sweep, 10.0F, 20.0F);
        if (this.unseen % 45 == 20 && !this.rex.isActionLocked()) this.rex.playAction(IndominusAction.SNIFF);
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
    }
}
