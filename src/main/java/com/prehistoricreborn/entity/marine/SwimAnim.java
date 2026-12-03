package com.prehistoricreborn.entity.marine;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.anim.IndominusAnimState.Smooth;
import com.prehistoricreborn.entity.anim.IndominusAnimState.Spring;
import net.minecraft.util.Mth;

/**
 * The swimmer's own client-side animation state (one per animal, ticked by {@link MarineAnimal#tick} on the client and
 * read by the swimmer rig's model - MarineModel.java.tpl). It works from the animal's REAL movement in three
 * dimensions (the shared IndominusAnimState only sees horizontal speed, so a swimmer climbing straight up to breathe or
 * charging up from below would look as if it were hovering):
 * <ul>
 *   <li><b>speed</b> in body sizes per tick (3-D), and from it <b>thrust</b> (how hard the tail drives), <b>burst</b>
 *       (a sprint / the charge), <b>glide</b> (coasting: decelerating with the tail almost still) and <b>hover</b>;</li>
 *   <li>the <b>wave</b>: the phase of the body wave, advanced at a beat frequency that rises with speed (a slow sweep
 *       hovering, quick strong strokes in a sprint - frequency changes never jump, the phase is integrated);</li>
 *   <li><b>turn</b> (yaw rate), <b>bank</b> (the roll into a turn, a spring), the <b>C-bend</b> of a turn on the spot,
 *       the <b>pitch</b> and its rate (the flippers angle for it, the tail lags it);</li>
 *   <li>the <b>surface</b> (eyes out of the water) and the <b>blow</b> when it comes up to breathe;</li>
 *   <li>a smooth weight for each hunting {@link MarinePhase} (the dive, the charge, the drag, the lunge, the slide back,
 *       the ram, breathing), the age of the current one and the death-roll phase while it drags prey.</li>
 * </ul>
 * No Minecraft classes beyond Mth: the anim harness drives it directly.
 */
public final class SwimAnim {

    /** An entity that carries one (MarineAnimal; the harness' stand-in). */
    public interface Holder {
        SwimAnim swimAnim();
    }

    private static final float TWO_PI = 6.2831855F;
    private static final MarinePhase[] PHASES = MarinePhase.values();

    /** Speed in body sizes per tick, 3-D. */
    public final Smooth speed = new Smooth();
    public final Smooth thrust = new Smooth();
    public final Smooth burst = new Smooth();
    public final Smooth glide = new Smooth();
    public final Smooth hover = new Smooth();
    /** Overall size of the body wave (0.2 hovering .. ~1.3 in a burst). */
    public final Smooth amp = new Smooth();
    /** Yaw rate, degrees per tick (+ = turning right). */
    public final Smooth turn = new Smooth();
    /** Turning on the spot, signed (+ = right): the body curls into a C. */
    public final Smooth cBend = new Smooth();
    /** Body pitch (degrees, + = nose down) and its rate. */
    public final Smooth pitch = new Smooth();
    public final Smooth pitchRate = new Smooth();
    /** Eyes out of the water (at the surface). */
    public final Smooth surface = new Smooth();
    /** Acceleration (smoothed, -1..1). */
    public final Smooth accel = new Smooth();
    /** The jaws opening in the charge / the lunge (0..1). */
    public final Smooth gape = new Smooth();
    /** Roll into a turn (radians). */
    public final Spring bank = new Spring();

    private final Smooth[] phaseWeight = new Smooth[PHASES.length];
    private MarinePhase current = MarinePhase.NONE;
    private int phaseAge;
    private float wave, waveO;
    private float scull, scullO;
    private float roll, rollO;
    private float lastYaw, lastPitch, lastSpeed;
    private int blowAge = -1;
    private boolean wasSurface = true;
    private boolean first = true;

    public SwimAnim() {
        for (int i = 0; i < this.phaseWeight.length; i++) this.phaseWeight[i] = new Smooth();
    }

    /**
     * One tick.
     * @param dx dy dz  how far it moved this tick (blocks)
     * @param bodyYaw   body yaw (degrees)
     * @param pitchDeg  body pitch (degrees, + = nose down: the entity's x rotation)
     * @param size      its size (the model scale: body sizes are measured in it)
     * @param inWater   in the water
     * @param atSurface its eyes are out of the water while it swims (breathing, cruising at the top)
     * @param alive     not dying
     * @param phase     what the server says it is doing
     */
    public void tick(double dx, double dy, double dz, float bodyYaw, float pitchDeg, float size, boolean inWater,
                     boolean atSurface, boolean alive, MarinePhase phase) {
        float sz = Math.max(0.05F, size);
        float v = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (this.first || !alive || v > 4.0F) v = 0.0F;                 // spawn / teleport / death guard
        this.speed.approach(v / sz, 0.3F);
        float s = this.speed.value;
        this.accel.approach(Mth.clamp((s - this.lastSpeed) * 30.0F, -1.0F, 1.0F), 0.2F);
        this.lastSpeed = s;
        boolean charging = phase == MarinePhase.CHARGE || phase == MarinePhase.LUNGE || phase == MarinePhase.RAM;
        this.thrust.approach(IndominusAnimState.sstep(0.012F, 0.26F, s), 0.12F);
        this.burst.approach(charging ? 1.0F : 0.6F * IndominusAnimState.sstep(0.3F, 0.42F, s), charging ? 0.2F : 0.07F);
        boolean coasting = s > 0.04F && this.accel.value < -0.12F && !charging && phase != MarinePhase.DIVE;
        this.glide.approach(coasting ? 1.0F : 0.0F, coasting ? 0.06F : 0.1F);
        this.hover.approach(1.0F - IndominusAnimState.sstep(0.01F, 0.07F, s), 0.1F);

        // turning and pitching
        float dYaw = this.first ? 0.0F : Mth.wrapDegrees(bodyYaw - this.lastYaw);
        if (Math.abs(dYaw) > 60.0F || !alive) dYaw = 0.0F;
        this.lastYaw = bodyYaw;
        this.turn.approach(dYaw, 0.25F);
        float dPitch = this.first || !alive ? 0.0F : Mth.clamp(pitchDeg - this.lastPitch, -20.0F, 20.0F);
        this.lastPitch = pitchDeg;
        this.pitchRate.approach(dPitch, 0.25F);
        this.pitch.approach(alive ? pitchDeg : 0.0F, 0.3F);
        float slow = 1.0F - IndominusAnimState.sstep(0.03F, 0.12F, s);
        float spin = Mth.clamp(Math.abs(this.turn.value) / 5.0F, 0.0F, 1.0F) * slow * Math.signum(this.turn.value);
        this.cBend.approach(inWater ? spin : 0.0F, 0.12F);
        this.bank.step(inWater ? Mth.clamp(-this.turn.value * 0.035F, -0.45F, 0.45F) * IndominusAnimState.sstep(0.02F, 0.1F, s) : 0.0F,
                0.12F, 0.35F);
        this.surface.approach(inWater && atSurface ? 1.0F : 0.0F, 0.1F);

        // the body wave: beat frequency rises with speed (cycles per tick), more in a burst
        float freq = Math.min(0.11F, (0.009F + s / 6.0F) * (1.0F + 0.6F * this.burst.value));
        if (!inWater) freq = 0.012F;
        this.waveO = this.wave;
        this.wave += TWO_PI * freq;
        float target = (0.22F + 0.78F * this.thrust.value + 0.35F * this.burst.value) * (1.0F - 0.55F * this.glide.value);
        this.amp.approach(target, 0.08F);
        this.scullO = this.scull;
        this.scull += 0.085F + 0.05F * this.thrust.value;
        this.rollO = this.roll;
        if (phase == MarinePhase.DRAG) this.roll += 0.2F;
        if (this.wave > TWO_PI * 50.0F) {
            this.wave -= TWO_PI * 50.0F;
            this.waveO -= TWO_PI * 50.0F;
        }
        if (this.scull > TWO_PI * 50.0F) {
            this.scull -= TWO_PI * 50.0F;
            this.scullO -= TWO_PI * 50.0F;
        }
        if (this.roll > TWO_PI * 50.0F) {
            this.roll -= TWO_PI * 50.0F;
            this.rollO -= TWO_PI * 50.0F;
        }

        // hunting phases
        for (int i = 0; i < this.phaseWeight.length; i++) {
            MarinePhase p = PHASES[i];
            float rate = p == MarinePhase.LUNGE || p == MarinePhase.CHARGE || p == MarinePhase.RAM ? 0.25F : 0.12F;
            this.phaseWeight[i].approach(alive && p == phase && p != MarinePhase.NONE ? 1.0F : 0.0F, rate);
        }
        if (phase != this.current) {
            this.current = phase;
            this.phaseAge = 0;
        } else if (this.phaseAge < 100000) {
            this.phaseAge++;
        }
        float gapeTarget = !alive ? 0.0F : phase == MarinePhase.CHARGE ? IndominusAnimState.sstep(4.0F, 14.0F, this.phaseAge)
                : phase == MarinePhase.LUNGE ? 1.0F : 0.0F;
        this.gape.approach(gapeTarget, gapeTarget > this.gape.value ? 0.25F : 0.35F);
        // the blow: coming up to breathe
        boolean surf = inWater && atSurface && alive;
        if (surf && !this.wasSurface && phase == MarinePhase.BREATHE || phase == MarinePhase.BREATHE && this.phaseAge == 6 && this.blowAge < 0) {
            this.blowAge = 0;
        }
        this.wasSurface = surf;
        if (this.blowAge >= 0 && ++this.blowAge > 30) this.blowAge = -1;
        this.first = false;
    }

    /** The phase of the body wave (radians). */
    public float wave(float pt) {
        return Mth.lerp(pt, this.waveO, this.wave);
    }

    /** The slow sculling cycle of the fins (radians). */
    public float scull(float pt) {
        return Mth.lerp(pt, this.scullO, this.scull);
    }

    /** The death-roll cycle (radians) while it drags prey. */
    public float rollPhase(float pt) {
        return Mth.lerp(pt, this.rollO, this.roll);
    }

    /** Weight of a hunting phase 0..1. */
    public float phase(MarinePhase p, float pt) {
        return this.phaseWeight[p.ordinal()].get(pt);
    }

    /** The blow (0..1: the exhale spray), a short pulse when it surfaces to breathe. */
    public float blow(float pt) {
        if (this.blowAge < 0) return 0.0F;
        float t = (this.blowAge + pt) / 30.0F;
        if (t >= 1.0F) return 0.0F;
        float k = t < 0.2F ? t / 0.2F : 1.0F - (t - 0.2F) / 0.8F;
        return IndominusAnimState.smooth(k);
    }
}
