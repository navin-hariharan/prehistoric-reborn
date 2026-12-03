package com.prehistoricreborn.entity.marine;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

/**
 * Swimming in three dimensions (like the dolphin's smooth swimming control, made for a big animal). Every tick:
 * <ul>
 *   <li><b>Yaw</b>: a turn RATE that eases toward what the heading error needs (no snapping and no jitter at the end of a
 *       turn), up to {@link MarineAnimal#turnRateDegrees()} a tick - tighter when it swims slowly, wider at speed.</li>
 *   <li><b>Pitch</b>: the body pitches toward the wanted point the same way (a pitch rate, {@link MarineAnimal#pitchRateDegrees()}),
 *       levelling out as it comes up under the surface or down to the floor, up to {@link MarineAnimal#pitchLimit()}
 *       (steep in the dive and the charge). The renderer pitches the model by it; the drive goes along it.</li>
 *   <li><b>Throttle</b>: it eases off while the heading is still far off and slows right down when the point is inside
 *       its turning circle (no endless orbiting), and as it arrives.</li>
 *   <li><b>Stuck</b>: against a wall it lifts over it; a run of blocked ticks (a wall, water too shallow ahead) is
 *       reported ({@link #isBlocked()}) so the goals pick another way.</li>
 *   <li><b>The surface</b>: the wanted point is never above {@link MarineAnimal#maxFeetY()} (its back and eyes out),
 *       except in a strike at something on the surface ({@link MarineAnimal#mayBreakSurface()}).</li>
 * </ul>
 * The drive goes out as the forward / vertical inputs that {@link MarineAnimal#travel} turns into motion. Like vanilla,
 * a wanted position holds for one tick: path following and the goals set it again every tick. Out of the water it has
 * no drive at all (stranded: the stranded goal; breaching / lunging: the leap carries it).
 */
public class MarineMoveControl extends MoveControl {
    private final MarineAnimal animal;
    private float yawVel;
    private float pitchVel;
    private int blockedTicks;

    public MarineMoveControl(MarineAnimal animal) {
        super(animal);
        this.animal = animal;
    }

    /** It has been pushing against a wall / the shallows for a while: the goals should pick another way. */
    public boolean isBlocked() {
        return this.blockedTicks > 15;
    }

    /** A goal has picked another way: start counting afresh. */
    public void clearBlocked() {
        this.blockedTicks = 0;
    }

    @Override
    public void tick() {
        MarineAnimal a = this.animal;
        boolean blockedNow = a.horizontalCollision || a.wasShallowBlocked();
        if (blockedNow && this.operation == MoveControl.Operation.MOVE_TO) this.blockedTicks++;
        else if (this.blockedTicks > 0) this.blockedTicks -= 2;
        if (this.operation == MoveControl.Operation.MOVE_TO && a.isInWater() && !a.isBreaching() && !a.isLunging() && a.isAlive()) {
            this.operation = MoveControl.Operation.WAIT;
            double top = a.mayBreakSurface() ? a.surfaceY(a.getX(), a.getZ(), a.getY()) - a.getBbHeight() * 0.35D : a.maxFeetY();
            double wy = Math.min(this.wantedY, top);
            double dx = this.wantedX - a.getX();
            double dy = wy - a.getY();
            double dz = this.wantedZ - a.getZ();
            double h = Math.sqrt(dx * dx + dz * dz);
            double dist = Math.sqrt(h * h + dy * dy);
            if (dist < 0.05D) {
                this.stop();
                this.drift(a);
                return;
            }
            float size = Math.max(0.3F, a.sizeFactor());
            double v = a.getDeltaMovement().horizontalDistance();
            // turn: tight when slow, wide arcs at speed; the turn rate eases in and out
            float slowness = (float) Mth.clamp(1.0D - v / 0.35D, 0.0D, 1.0D);
            float rate = a.turnRateDegrees() * (0.85F + 0.75F * slowness) * (a.getMarinePhase() == MarinePhase.CHARGE ? 1.25F : 1.0F);
            float yawErr = 0.0F;
            if (h > 0.05D) {
                float want = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                yawErr = Mth.wrapDegrees(want - a.getYRot());
                float desired = Mth.clamp(yawErr * 0.35F, -rate, rate);
                this.yawVel += Mth.clamp(desired - this.yawVel, -rate * 0.35F, rate * 0.35F);
            } else {
                this.yawVel *= 0.7F;
            }
            a.setYRot(Mth.wrapDegrees(a.getYRot() + this.yawVel));
            a.yBodyRot = a.getYRot();
            // pitch toward it (steeper when it is right above / below), levelling out near the surface and the floor
            float lim = a.pitchLimit();
            float wantP = (float) -(Mth.atan2(dy, Math.max(h, 0.5D)) * Mth.RAD_TO_DEG);
            wantP = Mth.clamp(wantP, -lim, lim);
            if (Math.abs(dy) < 0.25D) wantP = 0.0F;
            if (wantP < 0.0F && !a.mayBreakSurface()) {
                double room = top - a.getY();
                if (room < 1.5D) wantP *= (float) Mth.clamp(room / 1.5D, 0.0D, 1.0D);
            }
            float prate = a.pitchRateDegrees();
            float desiredP = Mth.clamp((wantP - a.getXRot()) * 0.3F, -prate, prate);
            this.pitchVel += Mth.clamp(desiredP - this.pitchVel, -prate * 0.4F, prate * 0.4F);
            a.setXRot(Mth.clamp(a.getXRot() + this.pitchVel, -85.0F, 85.0F));
            // the drive
            float accel = (float) (this.speedModifier * a.getAttributeValue(Attributes.MOVEMENT_SPEED) * a.swimSpeedFactor());
            float err = Math.abs(yawErr);
            if (err > 30.0F) accel *= Mth.clamp(1.0F - (err - 30.0F) / 120.0F, 0.25F, 1.0F);
            // the point is inside its turning circle: slow down so the circle tightens (no orbiting round it forever)
            double omega = Math.max(0.02D, rate * Mth.DEG_TO_RAD);
            double circle = 2.2D * v / omega;
            if (err > 50.0F && h < circle) accel *= (float) Mth.clamp(h / circle, 0.15D, 1.0D);
            double near = 2.5D * size;
            if (dist < near && a.getMarinePhase() != MarinePhase.CHARGE) accel *= (float) Math.max(0.3D, dist / near);
            if (a.isBaby()) accel *= 0.75F;
            a.setSpeed(accel);
            float p = a.getXRot() * Mth.DEG_TO_RAD;
            float fwd = Mth.cos(p);
            float up = -Mth.sin(p);
            // straight up / down (breathing, the vertical charge): drive vertically before the body has pitched round
            if (h < 1.0D && Math.abs(dy) > 0.6D) {
                up = (float) Math.signum(dy) * Math.max(Math.abs(up), 0.8F);
                fwd *= 0.4F;
            }
            // against a wall: lift over it
            if (a.horizontalCollision && this.blockedTicks > 4) up = Math.max(up, 0.6F);
            a.setXxa(0.0F);
            a.setZza(fwd);
            a.setYya(up);
            return;
        }
        this.operation = MoveControl.Operation.WAIT;
        this.stop();
        this.drift(a);
    }

    /** No drive: the turn and pitch rates die away, the body levels out as it drifts. */
    private void drift(MarineAnimal a) {
        this.yawVel *= 0.6F;
        this.pitchVel *= 0.6F;
        if (Math.abs(this.yawVel) > 0.05F && a.isInWater()) {
            a.setYRot(Mth.wrapDegrees(a.getYRot() + this.yawVel));
            a.yBodyRot = a.getYRot();
        }
        if (a.isBreaching() || a.isLunging()) return;
        if (a.isInWater()) {
            a.setXRot(Mth.approachDegrees(a.getXRot(), 0.0F, 1.2F));
        } else if (a.onGround()) {
            a.setXRot(Mth.approachDegrees(a.getXRot(), 0.0F, 6.0F));
        }
    }

    private void stop() {
        this.mob.setSpeed(0.0F);
        this.mob.setXxa(0.0F);
        this.mob.setYya(0.0F);
        this.mob.setZza(0.0F);
    }
}
