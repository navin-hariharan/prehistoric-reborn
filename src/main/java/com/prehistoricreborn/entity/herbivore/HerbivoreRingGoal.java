package com.prehistoricreborn.entity.herbivore;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Standing in the calf ring ({@link CalfRing}): an adult trots to its place round the calves and stands there facing
 * outward - head low, horns, frill and spikes to the front (the threat display) - turning to face the hunter when it
 * comes round its side; a calf crowds into the middle and stays there. As soon as the adult has a target (the hunter
 * breached the ring, or something hit it) the goal gives way to HerbivoreDefendGoal.
 */
public class HerbivoreRingGoal extends Goal {
    private final HerbivoreDinosaur rex;
    private final CalfRing ring;
    private int repath;
    private int ticks;

    public HerbivoreRingGoal(HerbivoreDinosaur rex, CalfRing ring) {
        this.rex = rex;
        this.ring = ring;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!this.ring.isHolding() || this.rex.getTarget() != null || this.rex.isRetreating() || this.rex.isLethargic()) return false;
        IndominusState s = this.rex.getBehaviourState();
        if (s == IndominusState.SLEEP || s == IndominusState.SUBMIT) return false;
        return !this.rex.isBaby() || !this.rex.isFleeing();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.repath = 0;
        this.ticks = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        LivingEntity t = this.ring.getThreat();
        if (t == null) return;
        Vec3 spot = this.rex.isBaby() ? this.ring.calfSpot() : this.ring.slot();
        double d2 = this.rex.position().multiply(1, 0, 1).distanceToSqr(spot.multiply(1, 0, 1));
        double near = this.rex.isBaby() ? 1.2D : 1.0D + this.rex.getBbWidth() * 0.35D;
        if (d2 > near * near) {
            if (this.rex.getBehaviourState() == IndominusState.THREAT) this.rex.setBehaviourState(IndominusState.IDLE);
            if (--this.repath <= 0 || this.rex.getNavigation().isDone()) {
                this.repath = 10;
                double speed = d2 > 36.0D ? IndominusRex.SPEED_RUN : IndominusRex.SPEED_TROT;
                this.rex.getNavigation().moveTo(spot.x, spot.y, spot.z, speed);
            }
            return;
        }
        this.rex.getNavigation().stop();
        if (this.rex.isBaby()) {                                   // a calf: huddled in the middle, watching
            this.rex.getLookControl().setLookAt(t, 20.0F, 20.0F);
            return;
        }
        // in place: face outward - or the hunter, if it is on this side of the ring
        Vec3 out = spot.subtract(this.ring.getCentre());
        Vec3 toT = t.position().subtract(this.rex.position());
        float outYaw = (float) (Mth.atan2(out.z, out.x) * Mth.RAD_TO_DEG) - 90.0F;
        float tYaw = (float) (Mth.atan2(toT.z, toT.x) * Mth.RAD_TO_DEG) - 90.0F;
        boolean hunterThisSide = Math.abs(Mth.wrapDegrees(tYaw - outYaw)) < 75.0F;
        float want = hunterThisSide ? tYaw : outYaw;
        this.rex.setYRot(Mth.approachDegrees(this.rex.getYRot(), want, 8.0F));
        this.rex.yBodyRot = this.rex.getYRot();
        if (hunterThisSide) this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
        IndominusState s = this.rex.getBehaviourState();
        if (s == IndominusState.IDLE || s == IndominusState.ALERT || s == IndominusState.FEED) this.rex.setBehaviourState(IndominusState.THREAT);
        if (this.rex.getBehaviourState() == IndominusState.THREAT) this.rex.claimState();
        if (!this.rex.isActionLocked() && this.ticks % 60 == 30) {
            this.rex.playAction(hunterThisSide ? IndominusAction.FRILL_DISPLAY : IndominusAction.STOMP);
        }
    }

    @Override
    public void stop() {
        this.rex.getNavigation().stop();
        if (this.rex.getBehaviourState() == IndominusState.THREAT && this.rex.getTarget() == null) {
            this.rex.setBehaviourState(IndominusState.IDLE);
        }
    }
}
