package com.prehistoricreborn.entity.anim;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.swim.SwimStyle;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Client-side animation brain of one Indominus rex. Ticked once per client tick; the model reads it every
 * frame and interpolates with the partial tick, so every value below is smooth at any frame rate.
 * <p>
 * Contains: gait phase driven by real distance travelled (no foot sliding, reverses when backing up),
 * smoothed gait/state blend weights, springs for follow-through and jiggle, a body-yaw history used to make
 * the neck and tail trail the body by a few ticks, breathing, blinking (with double blinks), idle weight
 * shifts / foot shuffles, listening micro-motions (head tilt, crest twitches, tail flicks) and one-shot actions.
 * <p>
 * Pure maths + common classes only: safe to load on a dedicated server, but only instantiated on clients.
 */
public final class IndominusAnimState {

    public static final float TWO_PI = (float) (Math.PI * 2.0);
    /** Hip-to-ground length of the standing leg in model pixels (16 px = 1 block at model scale 1). */
    public static final float LEG_PX = 34.0F;
    /**
     * Effective swing radius of the foot (px) for the stride maths: the knee and ankle add to the hip-to-ground
     * length. Calibrated with tools/anim_harness SlipTest so the planted foot stays put on the ground.
     */
    public static final float STRIDE_PX = 44.0F;
    private static final IndominusAction[] ACTIONS = IndominusAction.values();
    private static final IndominusState[] STATES = IndominusState.values();

    private final IndominusRex rex;
    private final RandomSource random = RandomSource.create();
    private boolean first = true;

    // ------------------------------------------------------------------ locomotion
    private float phase, phaseO;
    public final Smooth speed = new Smooth();
    /** Active camouflage 0..1: fades in over ~4 s while lying in ambush, out over ~3 s when seen, at once on a strike. */
    public final Smooth camo = new Smooth();
    /** Chromatophore colour (0..1 RGB) the camouflaged skin is shifting toward: what surrounds it. */
    public final Smooth camoR = new Smooth(), camoG = new Smooth(), camoB = new Smooth();
    private float camoTargetR = 0.35F, camoTargetG = 0.68F, camoTargetB = 0.19F;
    private boolean camoColorKnown;
    public final Smooth move = new Smooth();
    public final Smooth trot = new Smooth();
    public final Smooth run = new Smooth();
    public final Smooth back = new Smooth();
    public final Smooth turn = new Smooth();
    public final Smooth turnStep = new Smooth();
    public final Smooth accel = new Smooth();
    /** Swimming 0..1 (deep water, feet off the bottom) and the paddling stroke phase. */
    public final Smooth swim = new Smooth();
    private float swimPhase, swimPhaseO;
    /** In the water on its feet, 0..1 the deeper it gets (the wading posture: head up, the tail lifted clear). */
    public final Smooth wade = new Smooth();
    /** Swimming under the surface 0..1 (the Spinosaurus' submerged glide, a dive after prey). */
    public final Smooth under = new Smooth();
    /** Stroke effort 0..1 (how fast it swims for its size): long, hard strokes - treading water at 0. */
    public final Smooth swimDrive = new Smooth();
    /** Body pitch while swimming (rad, + = nose down): diving, surfacing, heaving up a bank. */
    public final Smooth swimPitch = new Smooth();
    /** Hauling itself out of the water up a bank 0..1. */
    public final Smooth haul = new Smooth();
    /** The body plan's stroke pattern (the entity's, refreshed every tick). */
    private SwimStyle swimStyle = SwimStyle.THEROPOD;
    /** How far the model sinks into the water while swimming (model pixels, the entity's). */
    private float swimSink;
    /** Pending stroke (0 = none, else its strength) and on which side, for the splash (IndominusRex plays it). */
    private float stroke;
    private boolean strokeLeft;
    private float lastStrokeSin;
    /**
     * Leaping (the movement layer, IndominusRex#leapPhase): airborne 0..1 (legs tucked, arms forward, the tail held out
     * as a counterbalance), the landing absorb 0..1 (with the crouch, which the stalk weight carries: knees flex, feet
     * planted), and the body's pitch along the arc (rad, + = nose down as it comes down).
     */
    public final Smooth leapAir = new Smooth();
    public final Smooth leapLand = new Smooth();
    public final Smooth leapPitch = new Smooth();
    /** Climbing a wall / tree trunk 0..1 (Scorpios rex) and the hand-over-hand climbing phase. */
    public final Smooth climb = new Smooth();
    /** Holding prey up in its hand (Distortus rex). */
    public final Smooth hold = new Smooth();
    /** Playing dead (Indoraptor): collapses over ~1.5 s, springs back up in a few ticks. */
    public final Smooth feign = new Smooth();
    /** The neck frill fanned out (Dilophosaurus): it swings out fast, folds away more slowly. */
    public final Smooth frillFlare = new Smooth();
    /** In the air (Mutadon): the flight pose - legs tucked, wings out; gliding (wings held still); the dive. */
    public final Smooth fly = new Smooth();
    public final Smooth glide = new Smooth();
    public final Smooth dive = new Smooth();
    /** The wings opened out (spread in flight, folded against the arms on the ground). */
    public final Smooth wingSpread = new Smooth();
    /** In the air: the roll into a turn (rad, + = banking to its right, the right wing down) and the body's pitch with
     *  the flight path (rad, + = nose up, climbing; - = nose down, coming down). */
    public final Smooth bank = new Smooth();
    public final Smooth flyPitch = new Smooth();
    private float flapPhase, flapPhaseO;
    private float climbPhase, climbPhaseO;
    private float lastSpeed;
    private float lastBodyYaw;
    private float yawUnwrapped;
    private final History yawHistory = new History(48);
    private float lastSinL;
    private boolean wasOnGround = true;
    private float lastVy;
    /** Terrain: body pitch to the slope (rad, + = nose down) and the visual lag of stepping up a block. */
    public final Smooth slope = new Smooth();
    private float slopeTarget;
    private float stepOffset, stepOffsetO;
    /** Pending footfall (0 = none, else its strength 0..1) and which foot, for the step sound. */
    private float footfall;
    private boolean footfallLeft;

    // ------------------------------------------------------------------ states & flags
    private final Smooth[] stateWeights = new Smooth[STATES.length];
    public final Smooth charge = new Smooth();
    public final Smooth stalk = new Smooth();
    public final Smooth alert = new Smooth();
    public final Smooth exertion = new Smooth();

    // ------------------------------------------------------------------ springs
    public final Spring neckFollow = new Spring();
    public final Spring tailFollow = new Spring();
    public final Spring jiggle = new Spring();
    public final Spring roll = new Spring();
    public final Spring tailWhip = new Spring();
    public final Spring frill = new Spring();

    // ------------------------------------------------------------------ breathing / blinking / micro motion
    private float breath, breathO;
    private int blinkTimer = 40;
    private int blinkAge = -1;
    private int doubleBlinkIn = -1;
    public final Smooth shift = new Smooth();
    private float shiftTarget;
    private int shiftTimer = 120;
    private int shuffleAge = -1;
    private int shuffleLeg;
    public final Smooth tilt = new Smooth();
    private float tiltTarget;
    private int tiltTimer = 30;
    private int twitchTimer = 60;
    private int flickTimer = 80;
    private int flickAge = -1;
    private int flickSide = 1;

    // ------------------------------------------------------------------ Citadel leg solver heights (blocks)
    private float legLeft, legLeftO, legRight, legRightO;

    // ------------------------------------------------------------------ actions
    private final int[] actionAge = new int[ACTIONS.length];
    private final int[] actionSide = new int[ACTIONS.length];

    public IndominusAnimState(IndominusRex rex) {
        this.rex = rex;
        for (int i = 0; i < this.stateWeights.length; i++) this.stateWeights[i] = new Smooth();
        java.util.Arrays.fill(this.actionAge, -1);
        java.util.Arrays.fill(this.actionSide, 1);
        // start fully in the entity's current state so freshly loaded entities don't "blend in" from standing
        IndominusState current = rex.getBehaviourState();
        this.stateWeights[current.ordinal()].snap(1.0F);
    }

    // ================================================================== tick

    public void tick() {
        float size = this.rex.sizeScale();
        boolean alive = this.rex.deathTime <= 0;

        // ---------------- movement in the body frame
        double dx = this.rex.getX() - this.rex.xo;
        double dz = this.rex.getZ() - this.rex.zo;
        float yawRad = this.rex.yBodyRot * Mth.DEG_TO_RAD;
        float forward = (float) (dx * -Mth.sin(yawRad) + dz * Mth.cos(yawRad));
        float horizontal = (float) Math.sqrt(dx * dx + dz * dz);
        if (this.first || !alive || horizontal > 4.0F) {   // spawn / teleport / death guard
            forward = 0.0F;
            horizontal = 0.0F;
        }
        float normSpeed = horizontal / size;
        this.speed.approach(normSpeed, 0.3F);
        float s = this.speed.value;
        this.move.approach(sstep(0.008F, 0.05F, s), 0.25F);
        // gait thresholds in body-sizes per tick, matched to the navigation speeds in IndominusRex
        // (adult: walk ~0.11, trot ~0.18, run ~0.27, charge ~0.35)
        this.trot.approach(sstep(0.13F, 0.19F, s), 0.15F);
        this.run.approach(sstep(0.22F, 0.28F, s), 0.12F);
        this.back.approach(forward < -0.01F * size ? 1.0F : 0.0F, 0.15F);
        this.accel.approach(Mth.clamp((s - this.lastSpeed) * 8.0F, -1.0F, 1.0F), 0.25F);
        this.lastSpeed = s;

        // ---------------- swimming: deep water, feet off the bottom -> paddle; stroke rate rises with speed
        boolean swimming = alive && this.rex.isSwimmingDeep();
        this.swim.approach(swimming ? 1.0F : 0.0F, 0.12F);
        SwimStyle style = this.swimStyle = this.rex.swimStyle();
        this.swimSink = this.rex.swimSinkPx();
        boolean wet = alive && this.rex.isInWater();
        // wading: deeper and deeper water on its feet (the depth relative to the depth it would swim at)
        this.wade.approach(wet && !swimming ? sstep(0.12F, 0.8F, this.rex.waterDepthRatio()) : 0.0F, 0.1F);
        this.under.approach(swimming && this.rex.isUnderWater() ? 1.0F : 0.0F, 0.06F);
        // stroke effort from the real speed through the water, for its size; the stroke rate rises with it (a small
        // animal paddles faster, a giant slower)
        float drive = swimming ? Mth.clamp(horizontal / size / style.fullDrive, 0.0F, 1.25F) : 0.0F;
        this.swimDrive.approach(drive, 0.08F);
        float vyWater = this.first ? 0.0F : (float) (this.rex.getY() - this.rex.yo);
        if (!alive || Math.abs(vyWater) > 2.0F) vyWater = 0.0F;
        float pitch = swimming ? (float) Math.atan2(-vyWater, Math.max(horizontal, 0.06F * size)) * (0.35F + 0.65F * this.under.value) : 0.0F;
        this.swimPitch.approach(Mth.clamp(pitch, -0.55F, 0.55F), 0.08F);
        boolean hauling = wet && vyWater > 0.09F * Math.min(1.0F, size);
        this.haul.approach(hauling ? 1.0F : 0.0F, hauling ? 0.2F : 0.07F);
        float sizeK = Mth.clamp((float) Math.sqrt(1.0F / Math.max(0.05F, size)), 0.7F, 2.6F);
        this.swimPhaseO = this.swimPhase;
        this.swimPhase += style == SwimStyle.FLIER ? 0.16F + 2.2F * Math.min(0.15F, horizontal / size)   // (the fliers' old paddle)
                : (style.baseRate + style.driveRate * this.swimDrive.value) * sizeK;
        if (this.swimPhase > TWO_PI * 50.0F) {
            this.swimPhase -= TWO_PI * 50.0F;
            this.swimPhaseO -= TWO_PI * 50.0F;
        }
        // each stroke (a leg's power stroke, a beat of the tail) at the surface -> a splash (IndominusRex plays it)
        float strokeSin = Mth.sin(this.swimPhase);
        if (!this.first && this.swim.value > 0.5F && (this.lastStrokeSin < 0.0F) != (strokeSin < 0.0F)) {
            this.stroke = 0.25F + 0.75F * Math.min(1.0F, this.swimDrive.value);
            this.strokeLeft = strokeSin >= 0.0F;
        }
        this.lastStrokeSin = strokeSin;

        // ---------------- climbing (Scorpios): hand over hand, faster the faster it goes up or down
        this.climb.approach(alive && this.rex.isWallClimbing() ? 1.0F : 0.0F, 0.15F);
        this.hold.approach(alive && this.rex.isHoldingPrey() ? 1.0F : 0.0F, 0.2F);
        boolean feigning = alive && this.rex.isFeigning();
        this.feign.approach(feigning ? 1.0F : 0.0F, feigning ? 0.06F : 0.25F);
        boolean flared = alive && this.rex.isFrillFlared();
        this.frillFlare.approach(flared ? 1.0F : 0.0F, flared ? 0.25F : 0.08F);
        // ---------------- flight (Mutadon): wingbeats quicken climbing, slow to a still glide, sweep back in a dive
        boolean flying = alive && this.rex.isFlying();
        this.fly.approach(flying ? 1.0F : 0.0F, 0.15F);
        this.glide.approach(flying && this.rex.isGliding() ? 1.0F : 0.0F, 0.08F);
        this.dive.approach(flying && this.rex.isDiving() ? 1.0F : 0.0F, 0.22F);
        this.wingSpread.approach(flying ? 1.0F : 0.0F, flying ? 0.3F : 0.1F);
        this.flapPhaseO = this.flapPhase;
        if (this.fly.value > 0.01F) {
            double climb = this.rex.getY() - this.rex.yo;
            // (a big wing beats slowly: each species sets its own rate - IndominusRex#wingbeatRate)
            this.flapPhase += (0.42F + (float) Mth.clamp(climb, 0.0D, 0.4D) * 0.6F) * (1.0F - 0.8F * this.glide.value) * this.rex.wingbeatRate();
            if (this.flapPhase > 6.2831855F * 64.0F) {
                this.flapPhase -= 6.2831855F * 64.0F;
                this.flapPhaseO -= 6.2831855F * 64.0F;
            }
        }
        this.climbPhaseO = this.climbPhase;
        double dy = this.rex.getY() - this.rex.yo;
        this.climbPhase += 0.08F + 2.5F * Math.min(0.3F, (float) Math.abs(dy) / size);
        if (this.climbPhase > TWO_PI * 50.0F) {
            this.climbPhase -= TWO_PI * 50.0F;
            this.climbPhaseO -= TWO_PI * 50.0F;
        }

        // ---------------- turning (unwrapped body yaw history drives neck/tail lag)
        float bodyYaw = this.rex.yBodyRot;
        float dYaw = this.first ? 0.0F : Mth.wrapDegrees(bodyYaw - this.lastBodyYaw);
        if (Math.abs(dYaw) > 60.0F || !alive) dYaw = 0.0F;
        this.lastBodyYaw = bodyYaw;
        this.yawUnwrapped += dYaw;
        if (Math.abs(this.yawUnwrapped) > 36000.0F) {        // keep floats precise forever
            float off = this.yawUnwrapped > 0 ? 36000.0F : -36000.0F;
            this.yawUnwrapped -= off;
            this.yawHistory.offsetAll(-off);
        }
        if (this.first) this.yawHistory.fill(this.yawUnwrapped);
        this.yawHistory.push(this.yawUnwrapped);
        this.turn.approach(dYaw, 0.35F);
        // in the air it banks into its turns (the harder the turn, the steeper, up to ~50 degrees) and pitches with its
        // flight path - nose up climbing, down in a descent (a dive tips it right over: the dive pose does that)
        boolean airborne = alive && this.rex.isFlying();
        float climbV = this.first ? 0.0F : (float) (this.rex.getY() - this.rex.yo);
        if (Math.abs(climbV) > 2.0F) climbV = 0.0F;
        this.bank.approach(airborne ? Mth.clamp(dYaw * 0.09F, -0.85F, 0.85F) : 0.0F, airborne ? 0.1F : 0.2F);
        this.flyPitch.approach(airborne ? Mth.clamp((float) Math.atan2(climbV, Math.max(horizontal, 0.05F)) * 0.6F, -0.45F, 0.4F) : 0.0F, 0.1F);
        this.turnStep.approach(Mth.clamp(Math.abs(this.turn.value) / 6.0F, 0.0F, 1.0F) * (1.0F - this.move.value), 0.2F);

        // ---------------- gait phase: advance by real distance. The cycle length is exactly the ground a planted foot
        // covers with this swing amplitude (4 x leg length x sin(amplitude)), so the feet never slide: the faster it
        // goes, the faster the legs pump, and running strides are longer.
        this.phaseO = this.phase;
        float amp = thighAmp(this.trot.value, this.run.value, this.stalk.value);
        float cycle = Math.max(2.0F * size, 4.0F * (STRIDE_PX / 16.0F) * size * Mth.sin(amp));
        this.phase += TWO_PI * forward / cycle;
        this.phase += TWO_PI * Math.abs(dYaw) / 140.0F * (1.0F - this.move.value);  // stepping while turning on the spot
        if (Math.abs(this.phase) > 600.0F) {
            float off = (float) (Math.floor(this.phase / (TWO_PI * 50.0F)) * (TWO_PI * 50.0F));
            this.phase -= off;
            this.phaseO -= off;
        }
        // footfalls -> soft-body jiggle impulses + a footstep sound (IndominusRex plays it, in sync with the legs)
        float sinL = Mth.sin(this.phase);
        if (this.lastSinL < 0.0F && sinL >= 0.0F || this.lastSinL > 0.0F && sinL <= 0.0F) {
            float impact = 0.02F * this.move.value + 0.05F * this.trot.value + 0.14F * this.run.value;
            if (impact > 0.02F) this.jiggle.kick(impact);
            if (!this.first && alive && this.swim.value < 0.5F && this.climb.value < 0.5F && (this.move.value > 0.25F || this.turnStep.value > 0.35F)) {
                this.footfall = 0.4F + 0.25F * this.trot.value + 0.35F * this.run.value
                        - 0.3F * (1.0F - Math.max(this.move.value, this.turnStep.value));
                this.footfallLeft = this.lastSinL < 0.0F;
            }
        }
        this.lastSinL = sinL;
        // landing impulse
        float vy = (float) (this.rex.getY() - this.rex.yo);
        boolean onGround = this.rex.onGround();
        if (!this.first && onGround && !this.wasOnGround && this.lastVy < -0.15F) {
            this.jiggle.kick(Math.min(0.5F, -this.lastVy * 1.0F));
        }
        this.wasOnGround = onGround;
        this.lastVy = vy;
        // stepping up a block: Minecraft lifts the hitbox instantly - let the body rise over a few ticks instead
        this.stepOffsetO = this.stepOffset;
        if (!this.first && alive && onGround && vy > 0.3F && vy < 1.7F) this.stepOffset -= vy;   // (a jump leaves the ground)
        this.stepOffset *= 0.62F;
        if (Math.abs(this.stepOffset) < 0.002F) this.stepOffset = 0.0F;
        this.stepOffset = Mth.clamp(this.stepOffset, -1.6F, 0.0F);
        // body pitches to the slope (smoothed; flat while asleep / dead)
        this.slope.approach(alive ? this.slopeTarget : 0.0F, 0.12F);

        // ---------------- state blend weights & flags
        int current = this.rex.getBehaviourState().ordinal();
        for (int i = 0; i < this.stateWeights.length; i++) {
            this.stateWeights[i].approach(i == current ? 1.0F : 0.0F, STATES[i].blendRate);
        }
        this.charge.approach(this.rex.isCharging() ? 1.0F : 0.0F, 0.15F);
        // (ducking for a doorway / under a low ceiling is quicker than settling into a stalk; breaking out of the stalk
        //  into the chase - spotted, or the ambush - rises out of the crouch quickly but still blended: no pop)
        boolean crouch = this.rex.isStalking() || this.rex.isCrouchedLow();
        // a leap: the anticipation crouch and the landing absorb are the same planted-feet crouch, quicker
        int leap = alive ? this.rex.leapPhase() : 0;
        float leapDip = leap == 1 ? 1.0F : leap == 3 ? 0.55F * (1.0F - this.run.value) : 0.0F;   // (running on: no crouch)
        this.stalk.approach(Math.max(crouch ? 1.0F : 0.0F, leapDip), leap == 1 ? 0.2F : leap == 3 ? 0.12F : leap == 2 ? 0.35F : this.rex.isCrouchedLow() ? 0.16F : crouch ? 0.08F
                : this.rex.isCharging() || this.run.value > 0.3F ? 0.22F : 0.12F);
        this.leapAir.approach(leap == 2 ? 1.0F : 0.0F, leap == 3 ? 0.38F : 0.25F);       // (touch-down: the legs take the weight at once)
        this.leapLand.approach(leap == 3 ? 1.0F : 0.0F, leap == 3 ? 0.35F : 0.15F);
        float arc = leap == 2 ? (float) Math.atan2(-(this.rex.getY() - this.rex.yo), Math.max(horizontal, 0.05F * size)) * 0.6F
                : leap == 3 ? Math.max(this.leapPitch.value, 0.0F) : 0.0F;      // (held through the landing: legs stay down)
        this.leapPitch.approach(Mth.clamp(arc, -0.4F, 0.4F), 0.3F);
        // camouflage: fades in over ~4 s; when it is SEEN it fades out slowly (~3 s, the reveal); a strike drops it at once
        boolean camouflaged = this.rex.isCamouflaged() && alive;
        boolean revealing = camouflaged && this.rex.isRevealing();
        this.camo.approach(camouflaged && !revealing ? 1.0F : 0.0F, revealing ? 0.045F : camouflaged ? 0.025F : 0.35F);
        // the skin's colour drifts toward its surroundings over ~1 s (snaps the first time it is sampled)
        this.camoR.approach(this.camoTargetR, 0.08F);
        this.camoG.approach(this.camoTargetG, 0.08F);
        this.camoB.approach(this.camoTargetB, 0.08F);
        this.alert.approach(this.rex.getAlertLevel(), 0.2F);
        this.exertion.approach(this.run.value, this.run.value > this.exertion.value ? 0.02F : 0.004F);

        // ---------------- springs
        // well damped (one soft overshoot, no lingering wobble): a 10-ton animal is heavy and stable
        this.neckFollow.step(-this.accel.value * 0.2F, 0.12F, 0.45F);
        this.tailFollow.step(this.accel.value * 0.15F, 0.10F, 0.42F);
        this.jiggle.step(0.0F, 0.22F, 0.55F);
        this.roll.step(Mth.clamp(-this.turn.value * 0.015F, -0.12F, 0.12F) * this.move.value, 0.15F, 0.5F);
        this.tailWhip.step(Mth.clamp(-this.turn.value * 0.02F, -0.25F, 0.25F), 0.10F, 0.42F);
        this.frill.step(0.0F, 0.30F, 0.6F);

        // ---------------- breathing (faster after running, slow when asleep)
        this.breathO = this.breath;
        float sleepW = this.state(IndominusState.SLEEP).value;
        this.breath += 0.065F + 0.16F * this.exertion.value - 0.03F * sleepW + 0.025F * this.alert.value;
        if (this.breath > TWO_PI * 50.0F) {
            this.breath -= TWO_PI * 50.0F;
            this.breathO -= TWO_PI * 50.0F;
        }

        // ---------------- blinking (with occasional double blinks; eyes stay shut when asleep / dead)
        boolean eyesShut = sleepW > 0.5F || !alive;
        if (this.blinkAge >= 0 && ++this.blinkAge > 6) this.blinkAge = -1;
        if (this.doubleBlinkIn > 0 && --this.doubleBlinkIn == 0 && !eyesShut) this.blinkAge = 0;
        if (!eyesShut && --this.blinkTimer <= 0) {
            this.blinkAge = 0;
            if (this.random.nextFloat() < 0.18F) this.doubleBlinkIn = 7;
            this.blinkTimer = (this.alert.value > 0.3F ? 140 : 55) + this.random.nextInt(120);
        }

        // ---------------- idle weight shifting & foot shuffles
        float idleness = (1.0F - this.move.value) * this.state(IndominusState.IDLE).value;
        if (--this.shiftTimer <= 0) {
            this.shiftTimer = 110 + this.random.nextInt(170);
            float target = this.random.nextInt(3) - 1;
            if (target != this.shiftTarget && idleness > 0.6F && this.shuffleAge < 0) {
                this.shuffleLeg = target > this.shiftTarget ? 1 : 0;
                this.shuffleAge = 0;
            }
            this.shiftTarget = target;
        }
        this.shift.approach(this.shiftTarget * idleness, 0.03F);
        if (this.shuffleAge >= 0 && ++this.shuffleAge > 16) this.shuffleAge = -1;

        // ---------------- listening micro-motion (head tilts, crest twitches, slow tail flicks)
        float alertW = this.state(IndominusState.ALERT).value;
        float curiosity = this.rex.getCuriosity();
        float boldness = this.rex.getBoldness();
        // (a small pet peering at something cocks its head right over, one side then the other, like a bird)
        float peer = Mth.clamp(this.rex.peeringAt(), 0.0F, 1.0F);
        if (--this.tiltTimer <= 0) {
            this.tiltTimer = (int) ((25 + this.random.nextInt(40)) * (1.4F - 0.8F * curiosity));   // curious = more head tilts
            this.tiltTarget = (this.random.nextFloat() - 0.5F) * 0.22F;
            if (peer > 0.3F) {
                this.tiltTimer = 18 + this.random.nextInt(26);
                this.tiltTarget = (this.random.nextBoolean() ? 1.0F : -1.0F) * (0.32F + 0.2F * this.random.nextFloat());
            }
        }
        this.tilt.approach(this.tiltTarget * Math.max(alertW, peer), peer > 0.3F ? 0.14F : 0.06F);
        if (--this.twitchTimer <= 0) {
            this.twitchTimer = alertW > 0.3F ? 30 + this.random.nextInt(50) : 160 + this.random.nextInt(240);
            if (alive && sleepW < 0.5F) {
                this.frill.kick((this.random.nextFloat() - 0.5F) * (0.08F + 0.2F * alertW) * (1.3F - 0.6F * boldness)); // timid = jumpier crest
            }
        }
        if (--this.flickTimer <= 0) {
            this.flickTimer = alertW > 0.3F ? 80 + this.random.nextInt(80) : 220 + this.random.nextInt(240);
            if (alive) {
                this.flickAge = 0;
                this.flickSide = this.random.nextBoolean() ? 1 : -1;
            }
        }
        if (this.flickAge >= 0 && ++this.flickAge > 14) this.flickAge = -1;
        if (alive && sleepW > 0.9F && this.random.nextInt(160) == 0) this.start(IndominusAction.DREAM_TWITCH);

        // ---------------- one-shot actions
        for (int i = 0; i < this.actionAge.length; i++) {
            if (this.actionAge[i] >= 0) {
                this.actionAge[i]++;
                if (ACTIONS[i] == IndominusAction.STOMP && this.actionAge[i] == IndominusAction.STOMP.hitTick) {
                    this.jiggle.kick(0.5F);
                }
                if (this.actionAge[i] >= ACTIONS[i].duration) this.actionAge[i] = -1;
            }
        }
        this.first = false;
    }

    /** New sample of the surroundings' colour (RGB int) for the chromatophore camouflage. */
    public void setCamoTarget(int rgb) {
        this.camoTargetR = ((rgb >> 16) & 0xFF) / 255.0F;
        this.camoTargetG = ((rgb >> 8) & 0xFF) / 255.0F;
        this.camoTargetB = (rgb & 0xFF) / 255.0F;
        if (!this.camoColorKnown) {
            this.camoColorKnown = true;
            this.camoR.snap(this.camoTargetR);
            this.camoG.snap(this.camoTargetG);
            this.camoB.snap(this.camoTargetB);
        }
    }

    /** Current camouflage colour as RGB int (interpolated). */
    public int camoColor(float pt) {
        int r = Mth.clamp((int) (this.camoR.get(pt) * 255.0F), 0, 255);
        int g = Mth.clamp((int) (this.camoG.get(pt) * 255.0F), 0, 255);
        int b = Mth.clamp((int) (this.camoB.get(pt) * 255.0F), 0, 255);
        return r << 16 | g << 8 | b;
    }

    /** Swing amplitude of the thighs (rad) for this gait mix: longer strides when trotting / running, short when stalking. */
    public static float thighAmp(float trot, float run, float stalk) {
        return 0.40F + 0.06F * trot + 0.10F * run - 0.10F * stalk;
    }

    /**
     * Where a foot is along the stride right now, ahead (+) or behind (-) the hip, in blocks before scaling - fed to
     * the leg solver so each foot reads the ground where it actually lands, not under the hip.
     */
    public float footForward(boolean left) {
        float p = left ? this.phase : this.phase + Mth.PI;
        float amp = thighAmp(this.trot.value, this.run.value, this.stalk.value) * Math.max(this.move.value, this.turnStep.value);
        return STRIDE_PX / 16.0F * Mth.sin(Mth.cos(p) * amp);
    }

    /** Ground height ahead of / behind the body (blocks relative to its feet) -> target body pitch. */
    public void setTerrain(float groundFront, float groundBack, float span) {
        float pitch = (float) Math.atan2(groundBack - groundFront, Math.max(1.0F, span));
        this.slopeTarget = Mth.clamp(pitch * 0.75F, -0.32F, 0.32F);
    }

    /** A swimming stroke this tick: its strength (0..1, 0 = none), cleared on read. */
    public float consumeStroke() {
        float f = this.stroke;
        this.stroke = 0.0F;
        return f;
    }

    public boolean strokeLeft() {
        return this.strokeLeft;
    }

    /** The body plan's stroke pattern. */
    public SwimStyle swimStyle() {
        return this.swimStyle;
    }

    /** How far the model sinks into the water while swimming (model pixels). */
    public float swimSink() {
        return this.swimSink;
    }

    /** A foot hit the ground this tick: its strength (0..1, 0 = none), cleared on read. */
    public float consumeFootfall() {
        float f = this.footfall;
        this.footfall = 0.0F;
        return f;
    }

    public boolean footfallLeft() {
        return this.footfallLeft;
    }

    /** Visual height offset (blocks, <= 0) while the body catches up with a step it just climbed. */
    public float stepOffset(float pt) {
        return Mth.lerp(pt, this.stepOffsetO, this.stepOffset);
    }

    /** Latest Citadel LegSolver heights (blocks the ground lies below each foot), set once per client tick. */
    public void setLegHeights(float left, float right) {
        this.legLeftO = this.legLeft;
        this.legRightO = this.legRight;
        // same 0.25 block/tick limit as Citadel's LegSolver fall/rise speed - guards against teleports and chunk pops
        this.legLeft = this.legLeft + Mth.clamp(left - this.legLeft, -0.25F, 0.25F);
        this.legRight = this.legRight + Mth.clamp(right - this.legRight, -0.25F, 0.25F);
    }

    public float legHeight(boolean left, float pt) {
        return left ? Mth.lerp(pt, this.legLeftO, this.legLeft) : Mth.lerp(pt, this.legRightO, this.legRight);
    }

    /** Called when the server broadcasts an action (or locally for cosmetic ones). */
    public void start(IndominusAction action) {
        int i = action.ordinal();
        this.actionAge[i] = 0;
        this.actionSide[i] = this.random.nextBoolean() ? 1 : -1;
        switch (action) {
            case STAGGER -> this.jiggle.kick(0.45F);
            case FLINCH -> this.jiggle.kick(0.2F);
            case RECOIL, STARTLE -> this.jiggle.kick(0.18F);
            case HEADBUTT -> this.jiggle.kick(0.22F);
            case ALERT_SNAP -> this.frill.kick(0.3F);
            default -> { }
        }
    }

    // ================================================================== queries (pt = partial tick)

    public Smooth state(IndominusState state) {
        return this.stateWeights[state.ordinal()];
    }

    public float stateWeight(IndominusState state, float pt) {
        return smooth(this.stateWeights[state.ordinal()].get(pt));
    }

    /** Wingbeat phase (radians). */
    public float flapPhase(float pt) {
        return Mth.lerp(pt, this.flapPhaseO, this.flapPhase);
    }

    public float phase(float pt) {
        return Mth.lerp(pt, this.phaseO, this.phase);
    }

    public float climbPhase(float pt) {
        return Mth.lerp(pt, this.climbPhaseO, this.climbPhase);
    }

    public float swimPhase(float pt) {
        return Mth.lerp(pt, this.swimPhaseO, this.swimPhase);
    }

    public float breath(float pt) {
        return Mth.sin(Mth.lerp(pt, this.breathO, this.breath));
    }

    /** 0 = open, 1 = closed. */
    public float blink(float pt) {
        if (this.blinkAge < 0) return 0.0F;
        float t = this.blinkAge + pt;
        if (t < 2.0F) return t / 2.0F;
        if (t < 3.0F) return 1.0F;
        return Math.max(0.0F, 1.0F - (t - 3.0F) / 3.0F);
    }

    /** -1 when the action is not playing, otherwise its progress 0..1. */
    public float action(IndominusAction action, float pt) {
        int age = this.actionAge[action.ordinal()];
        if (age < 0) return -1.0F;
        return Mth.clamp((age + pt) / action.duration, 0.0F, 1.0F);
    }

    public int actionSide(IndominusAction action) {
        return this.actionSide[action.ordinal()];
    }

    /** Shuffle-step progress 0..1 (or -1) and which leg (0 = left, 1 = right). */
    public float shuffle(float pt) {
        return this.shuffleAge < 0 ? -1.0F : Mth.clamp((this.shuffleAge + pt) / 16.0F, 0.0F, 1.0F);
    }

    public int shuffleLeg() {
        return this.shuffleLeg;
    }

    public float tailFlick(float pt) {
        if (this.flickAge < 0) return 0.0F;
        float t = (this.flickAge + pt) / 14.0F;
        return Mth.sin(Mth.clamp(t, 0.0F, 1.0F) * Mth.PI) * this.flickSide;
    }

    /** Degrees the body has turned during the last {@code ticksAgo} ticks (positive = yaw decreased since). */
    public float yawLag(float ticksAgo, float pt) {
        return this.yawHistory.sample(ticksAgo, pt) - this.yawHistory.sample(0.0F, pt);
    }

    // ================================================================== helpers

    public static float sstep(float a, float b, float x) {
        float t = Mth.clamp((x - a) / (b - a), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** Exponentially smoothed value with previous-tick copy for interpolation. */
    public static final class Smooth {
        public float value;
        private float prev;

        public void approach(float target, float rate) {
            this.prev = this.value;
            this.value += (target - this.value) * rate;
            if (Math.abs(this.value) < 1.0E-5F) this.value = 0.0F;
        }

        public void snap(float v) {
            this.value = v;
            this.prev = v;
        }

        public float get(float pt) {
            return Mth.lerp(pt, this.prev, this.value);
        }
    }

    /** Damped spring (under-damped values overshoot = follow-through / jiggle). */
    public static final class Spring {
        private float x, v, prev;

        public void step(float target, float stiffness, float damping) {
            this.prev = this.x;
            this.v += (target - this.x) * stiffness;
            this.v *= 1.0F - damping;
            this.x += this.v;
            if (!Float.isFinite(this.x) || !Float.isFinite(this.v)) {
                this.x = 0.0F;
                this.v = 0.0F;
            }
            this.x = Mth.clamp(this.x, -3.0F, 3.0F);
        }

        public void kick(float impulse) {
            this.v += impulse;
        }

        public float get(float pt) {
            return Mth.lerp(pt, this.prev, this.x);
        }
    }

    /** Ring buffer of per-tick values, sampled with sub-tick precision in the past. */
    public static final class History {
        private final float[] buffer;
        private int head;

        History(int size) {
            this.buffer = new float[size];
        }

        void push(float v) {
            this.head = (this.head + 1) % this.buffer.length;
            this.buffer[this.head] = v;
        }

        void fill(float v) {
            java.util.Arrays.fill(this.buffer, v);
        }

        void offsetAll(float d) {
            for (int i = 0; i < this.buffer.length; i++) this.buffer[i] += d;
        }

        private float at(int ticksAgo) {
            int n = this.buffer.length;
            int i = Mth.clamp(ticksAgo, 0, n - 1);
            return this.buffer[((this.head - i) % n + n) % n];
        }

        /** Render time is (previous tick + pt), so "now" is 1 - pt ticks behind the newest sample. */
        float sample(float ticksAgo, float pt) {
            float s = Math.max(0.0F, 1.0F - pt + ticksAgo);
            int i = Mth.floor(s);
            float f = s - i;
            return Mth.lerp(f, this.at(i), this.at(i + 1));
        }
    }
}
