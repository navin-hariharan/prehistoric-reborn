package com.prehistoricreborn.entity;

/**
 * The Vectipelta's FLANK SWING on one timeline, shared by the server (when the spikes strike: Vectipelta#tickFlankSwing)
 * and the client (how the body moves: VectipeltaPoser), so what is drawn is what hits. It has no tail club: its weapon up
 * close is its own flank - the tall recurved blades over the shoulders and down the side. Something beside it gets the
 * whole body thrown sideways into it: a wind-up (the weight shifts onto the far legs, the body rolls away and coils), then
 * the strike (the hips and shoulders swing across and the body rolls hard toward the target, the shoulder blades
 * raking up and out through it), and the recovery. The feet stay planted throughout (the poser's leg IK).
 * <p>
 * Pure Java (no Minecraft classes), so the anim harness tests it with the real model (VectiHarness).
 */
public final class VectipeltaSwing {
    /** Ticks in one swing. */
    public static final int DURATION = 18;
    /** Progress through the swing (0..1) at which the spikes are in the target: the strike's window. */
    public static final float HIT_FROM = 0.38F, HIT_TO = 0.6F;
    /** The middle of the strike (the server applies the blow once, here). */
    public static final float HIT_AT = 0.47F;
    /** How far the body sinks in the defensive crouch (model units: the hips' drop) and how much the tail lowers. */
    public static final float CROUCH_DROP = 10.0F, CROUCH_TAIL_PITCH = 0.1F;

    private VectipeltaSwing() {
    }

    public static float smoothstep(float a, float b, float x) {
        float t = Math.max(0.0F, Math.min(1.0F, (x - a) / (b - a)));
        return t * t * (3.0F - 2.0F * t);
    }

    /**
     * The sideways throw of the body at progress t, toward the target's side: -1 coiled away (the wind-up, ~0.3), 0 at
     * rest, +1 thrown into it (the strike, ~0.5), easing back to 0 by the end.
     */
    public static float lean(float t) {
        if (t <= 0.0F || t >= 1.0F) return 0.0F;
        float coil = smoothstep(0.0F, 0.3F, t) * (1.0F - smoothstep(0.3F, 0.46F, t));
        float throwIn = smoothstep(0.32F, 0.5F, t) * (1.0F - smoothstep(0.62F, 1.0F, t));
        return throwIn - 0.6F * coil;
    }

    /** How braced the legs are (0..1): set wide for the wind-up and the blow, relaxing at the end. */
    public static float brace(float t) {
        if (t <= 0.0F || t >= 1.0F) return 0.0F;
        return smoothstep(0.0F, 0.2F, t) * (1.0F - smoothstep(0.7F, 1.0F, t));
    }

    /** The jolt of the impact (0..1): a short peak in the strike's window. */
    public static float impact(float t) {
        float d = (t - HIT_AT) / 0.1F;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float q = 1.0F - d * d;
        return q * q;
    }

    /** Is progress t (this tick: from..to) the moment the blow lands? */
    public static boolean strikesBetween(float from, float to) {
        return from < HIT_AT && to >= HIT_AT;
    }
}
