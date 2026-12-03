package com.prehistoricreborn.entity.ai;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.locomotion.DinoNavigation;
import com.prehistoricreborn.entity.locomotion.Gait;
import com.prehistoricreborn.entity.locomotion.Locomotion;
import com.prehistoricreborn.entity.locomotion.SteerMath;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

/**
 * Vanilla MoveControl snaps a mob up to 90 degrees per tick toward its next waypoint - fine for a zombie, wrong for a
 * 16-block animal. This limits the turn rate by speed (a charging Indominus commits to its line and can be
 * side-stepped, then skids and swings round) and slows down while the turn is still large, so it pivots instead
 * of orbiting a waypoint. On the dinosaurs' navigation it also:
 * <ul>
 *   <li>slows down BEFORE a sharp corner of its path, just enough to make the turn at its turn rate (no overshooting,
 *       no circling a waypoint), and eases in to the end of its path;</li>
 *   <li>speeds up and slows down smoothly - a light raptor is at a sprint in a few ticks, a 10-ton animal takes a
 *       second to get going (no jitter when a goal re-plans);</li>
 *   <li>turns tightly for the agile animals (raptors, the small bipeds, the Smilodon);</li>
 *   <li>gives no leg input at all while it crouches, flies and lands in a leap (Locomotion owns the body then).</li>
 * </ul>
 */
public class IndominusMoveControl extends MoveControl {
    private final IndominusRex rex;
    /** The speed it is really driving at (attribute units), ramped toward the wanted one. */
    private double driven;

    public IndominusMoveControl(IndominusRex rex) {
        super(rex);
        this.rex = rex;
    }

    /** Degrees per tick the body may turn while walking at the current speed modifier. */
    private float turnRate() {
        if (this.rex.isCharging() || this.speedModifier >= IndominusRex.SPEED_CHARGE - 0.01D) return 5.0F;
        if (this.speedModifier >= IndominusRex.SPEED_RUN - 0.01D) return 8.5F;
        if (this.speedModifier >= IndominusRex.SPEED_TROT - 0.01D) return 11.0F;
        return this.rex.isBaby() ? 30.0F : 14.0F;
    }

    /** The turn rate with the species' agility. */
    public float effectiveTurnRate() {
        float limit = this.turnRate();
        // the Carnotaurus: a superb sprinter that turns badly at speed (its stiff tail, its long legs)
        if (this.rex instanceof com.prehistoricreborn.entity.Carnotaurus carno) limit *= carno.turnAgility(this.speedModifier);
        // small pets: a little animal darts and jinks (the Compsognathus turns on the spot)
        else if (this.rex instanceof com.prehistoricreborn.entity.pet.SmallPetDinosaur pet) limit *= pet.turnAgility();
        // the Gallimimus: a light, long-legged runner - the flock wheels together like birds
        else if (this.rex instanceof com.prehistoricreborn.entity.Gallimimus galli) limit *= galli.turnAgility();
        // the other agile hunters (raptors, the Smilodon, the Dilophosaurus...): they jink and cut corners tight
        else if (this.rex.locomotion().gait().build == Gait.Build.AGILE && !this.rex.isBaby()) {
            // (the lighter, the tighter: a 0.7-wide raptor x2.4, the Smilodon x2.1, the Scorpios x1.8)
            limit *= Mth.clamp(2.6F - 0.5F * this.rex.getBbWidth(), 1.6F, 2.4F);
        } else if (!this.rex.isBaby() && this.rex.getBbWidth() < 2.0F) {
            limit *= 1.25F;                  // mid-size theropods (Allosaurus, Ceratosaurus, Baryonyx...) out-turn the giants
        }
        return limit;
    }

    @Override
    public void tick() {
        Locomotion loco = this.rex.locomotion();
        if (loco.isLeaping()) {
            // crouching, in the air, landing: the legs don't drive (the leap's own physics does)
            this.operation = MoveControl.Operation.WAIT;
            this.rex.setSpeed(0.0F);
            this.rex.setZza(0.0F);
            this.rex.setXxa(0.0F);
            this.driven *= 0.5D;
            return;
        }
        boolean moving = this.operation == MoveControl.Operation.MOVE_TO;
        boolean strafing = this.operation == MoveControl.Operation.STRAFE;
        double wx = this.wantedX;
        double wz = this.wantedZ;
        super.tick();
        if (!this.rex.isAlive() || !(moving || strafing) || this.rex.getSpeed() <= 0.0F) {
            Gait g = loco.gait();
            this.driven = Math.max(0.0D, this.driven - g.decel * this.ref());
            return;
        }
        float factor = this.rex.isBaby() ? 0.62F : 1.0F;      // hatchlings take short, quick steps
        if (moving) {
            double dx = wx - this.rex.getX();
            double dz = wz - this.rex.getZ();
            if (dx * dx + dz * dz > 0.01D) {
                float desired = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                float error = Math.abs(Mth.wrapDegrees(desired - this.rex.getYRot()));
                if (error > 35.0F) {
                    // still turning hard: ease off the forward drive so it pivots instead of orbiting the waypoint
                    factor *= Mth.clamp(1.0F - (error - 35.0F) / 80.0F, 0.3F, 1.0F);
                }
            }
            // the path ahead: slow down before a sharp corner (enough to make it), ease in at the end
            if (this.rex.getNavigation() instanceof DinoNavigation nav && nav.isInProgress()) {
                double s = this.rex.getSpeed();
                double v = 2.2D * s * s;                                          // blocks per tick (see IndominusRex)
                float reach = Math.max(0.45F, Math.min(1.2F, this.rex.getBbWidth() * 0.45F));
                factor *= SteerMath.cornerFactor(v, this.effectiveTurnRate(), nav.cornerDeg(), nav.cornerDist(), reach);
                if (nav.onLastLeg()) factor *= SteerMath.arriveFactor(nav.remaining(), v, loco.gait().decel * 0.25F);
            }
        }
        // smooth acceleration / deceleration toward the wanted speed
        Gait g = loco.gait();
        double wanted = this.rex.getSpeed() * factor;
        this.driven = SteerMath.ramp(this.driven, wanted, this.ref(), g.accel, g.decel);
        float speed = (float) this.driven;
        if (moving) {
            this.rex.setSpeed(speed);                                             // Mob.setSpeed also sets the forward input
        } else {
            this.rex.setSpeed(speed);
            this.rex.setZza(this.strafeForwards);                               // keep the strafe inputs super.tick() set
            this.rex.setXxa(this.strafeRight);
        }
    }

    /** Its top speed (attribute x the charge modifier): the scale of its acceleration. */
    private double ref() {
        return this.rex.getAttributeValue(Attributes.MOVEMENT_SPEED) * IndominusRex.SPEED_CHARGE;
    }

    @Override
    protected float rotlerp(float from, float to, float maxChange) {
        float error = Math.abs(Mth.wrapDegrees(to - from));
        float limit = this.effectiveTurnRate();
        if (error > 70.0F) limit *= 1.6F;      // big corrections (target behind) turn faster
        if (error < 1.0F) return from;          // (no hunting back and forth over a degree: no wobble)
        return super.rotlerp(from, to, Math.min(maxChange, limit));
    }
}
