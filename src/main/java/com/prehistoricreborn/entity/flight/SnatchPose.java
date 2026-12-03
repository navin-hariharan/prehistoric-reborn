package com.prehistoricreborn.entity.flight;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * Client-side animation state of a flier's snatch: smoothed weights and one-shot envelopes the species' Poser reads
 * every frame (with the partial tick) to layer the snatch animations over the shared rig's flight / ground poses.
 * Ticked once per client tick by the animal ({@link #tick}); the harness drives it the same way.
 * <ul>
 *   <li>{@link #reach}: diving at the quarry - feet thrown forward, talons open (or the beak lowered, jaws apart);</li>
 *   <li>{@link #grab}: the contact - the wings flare to brake, the body pitches up; the open talons / jaws of the
 *       dive ({@link #reach}) snap shut as the clutch of the carry takes over;</li>
 *   <li>{@link #carry} / {@link #load} / {@link #beak}: laden flight - legs (or neck) holding the prey, harder and
 *       deeper wingbeats the heavier it is;</li>
 *   <li>{@link #release}: the drop - grip opens, a big upstroke as the weight falls away, the head turns down to
 *       watch;</li>
 *   <li>{@link #land}: braking to land at the carcass;</li>
 *   <li>{@link #feed} + {@link #tearCycle} / {@link #swallowing}: the feeding cycle on the ground - grip, pull and
 *       tear (with a shake), and every third mouthful a swallow (head up, throat working).</li>
 * </ul>
 * Pure maths (no Minecraft client classes): safe on a dedicated server, testable in the anim harness.
 */
public final class SnatchPose {
    public static final int GRAB_TICKS = 12;
    public static final int DROP_TICKS = 16;
    /** One pull-and-tear (or swallow) of the feeding cycle, in ticks. */
    public static final int TEAR_TICKS = 24;

    public final IndominusAnimState.Smooth reach = new IndominusAnimState.Smooth();
    public final IndominusAnimState.Smooth carry = new IndominusAnimState.Smooth();
    public final IndominusAnimState.Smooth load = new IndominusAnimState.Smooth();
    public final IndominusAnimState.Smooth beak = new IndominusAnimState.Smooth();
    public final IndominusAnimState.Smooth land = new IndominusAnimState.Smooth();
    public final IndominusAnimState.Smooth feed = new IndominusAnimState.Smooth();
    /** The prey struggling / a blow landing: a damped jolt through the grip. */
    public final IndominusAnimState.Spring jolt = new IndominusAnimState.Spring();

    private SnatchPhase last = SnatchPhase.NONE;
    private int grabAge = -1;
    private int dropAge = -1;
    private int feedAge;

    /**
     * @param phase    the synced stage
     * @param holding  it really has something in its grip right now (the prey rides it)
     * @param loadNow  how heavy that is for it, 0..1
     * @param beakGrip held in the beak (else the feet)
     * @param nearGround coming down to land and close to the ground
     * @param struck   the prey struggled / hit it this tick
     */
    public void tick(SnatchPhase phase, boolean holding, float loadNow, boolean beakGrip, boolean nearGround, boolean struck) {
        if (phase != this.last) {
            if (phase == SnatchPhase.GRAB) this.grabAge = 0;
            if (phase == SnatchPhase.DROP) this.dropAge = 0;
            if (phase == SnatchPhase.FEED) this.feedAge = 0;
            this.last = phase;
        }
        if (this.grabAge >= 0 && ++this.grabAge > GRAB_TICKS) this.grabAge = -1;
        if (this.dropAge >= 0 && ++this.dropAge > DROP_TICKS) this.dropAge = -1;
        if (phase == SnatchPhase.FEED) this.feedAge++;
        // the open talons / jaws of the dive snap shut fast at the grab (as the carry's clutch takes over)
        this.reach.approach(phase == SnatchPhase.DIVE ? 1.0F : 0.0F, phase == SnatchPhase.GRAB ? 0.45F : 0.25F);
        boolean held = holding && phase.holding();
        this.carry.approach(held ? 1.0F : 0.0F, held ? 0.25F : 0.2F);
        if (held) this.load.approach(Mth.clamp(loadNow, 0.0F, 1.0F), 0.15F);
        // which grip: decided at the grab; it can only change while nothing is held (no cross-fade between the two)
        if (this.carry.value < 0.05F && this.reach.value < 0.05F || phase == SnatchPhase.DIVE && this.reach.value < 0.2F) {
            this.beak.snap(beakGrip ? 1.0F : 0.0F);
        } else {
            this.beak.approach(beakGrip ? 1.0F : 0.0F, 0.3F);
        }
        this.land.approach(phase == SnatchPhase.DESCEND && nearGround ? 1.0F : 0.0F, 0.2F);
        this.feed.approach(phase == SnatchPhase.FEED ? 1.0F : 0.0F, 0.1F);
        if (struck && held) this.jolt.kick(0.35F);
        this.jolt.step(0.0F, 0.25F, 0.18F);
    }

    /** The grab's flare envelope 0..1..0 (the brake: wings forward, body up). */
    public float grab(float pt) {
        if (this.grabAge < 0) return 0.0F;
        float t = Mth.clamp((this.grabAge + pt) / GRAB_TICKS, 0.0F, 1.0F);
        return IndominusAnimState.sstep(0.0F, 0.22F, t) * (1.0F - IndominusAnimState.sstep(0.55F, 1.0F, t));
    }

    /** The drop's envelope 0..1..0 (grip open, the upstroke). */
    public float release(float pt) {
        if (this.dropAge < 0) return 0.0F;
        float t = Mth.clamp((this.dropAge + pt) / DROP_TICKS, 0.0F, 1.0F);
        return IndominusAnimState.sstep(0.0F, 0.18F, t) * (1.0F - IndominusAnimState.sstep(0.5F, 1.0F, t));
    }

    /** How far through the drop (0..1; 0 when not dropping). */
    public float releaseProgress(float pt) {
        return this.dropAge < 0 ? 0.0F : Mth.clamp((this.dropAge + pt) / DROP_TICKS, 0.0F, 1.0F);
    }

    /** Position in the current feeding cycle, 0..1. */
    public float tearCycle(float pt) {
        float t = (this.feedAge + pt) / TEAR_TICKS;
        return t - Mth.floor(t);
    }

    /** This cycle is a swallow (every third), not a tear. */
    public boolean swallowing(float pt) {
        return Mth.floor((this.feedAge + pt) / TEAR_TICKS) % 3 == 2;
    }

    /** For the harness: a fresh state. */
    public void reset() {
        this.last = SnatchPhase.NONE;
        this.grabAge = -1;
        this.dropAge = -1;
        this.feedAge = 0;
        this.reach.snap(0.0F);
        this.carry.snap(0.0F);
        this.load.snap(0.0F);
        this.beak.snap(0.0F);
        this.land.snap(0.0F);
        this.feed.snap(0.0F);
    }
}
