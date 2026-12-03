package com.prehistoricreborn.entity;

/**
 * The Ankylosaurus' tail-club swing: ONE timeline and ONE set of curves, shared by the server (where the club is at
 * each tick, so what it strikes - Ankylosaurus#tickClub) and the client (the animation - AnkylosaurusPoser). The club
 * the player sees coming is the club that hits them, on the same tick.
 * <p>
 * The swing (side s = +1: the club sweeps to the animal's LEFT, -1: to its right - toward the side its target is on):
 * <ol>
 *   <li><b>Wind-up</b> (0 - 0.37): the weight shifts onto the far legs, the hips swing away and the tail curls round to
 *       the far side, the club cocked and lifted; the head turns to watch the target over its shoulder, the body sinks
 *       on braced legs.</li>
 *   <li>A held beat (0.37 - 0.41), then <b>the strike</b> (0.41 - 0.52): hips first, then the flexible base of the tail,
 *       then the stiff handle (its ossified tendons keep it nearly straight) - the club sweeps low and flat across the
 *       back and out to the target's side, driven down to leg height. It is moving fast enough to hurt from
 *       {@link #HIT_FROM} to {@link #HIT_TO}.</li>
 *   <li><b>Follow-through</b>: the club overshoots (0.565) and the body is carried after it, then the heavy tail swings
 *       slowly back to rest (recovery to 1.0).</li>
 * </ol>
 * Hunkered down ({@code hunker} 1) it swings shorter and flatter, low over the ground, the hips barely moving.
 * A calf's {@link #wagYaw playful wag} uses the same joints. Pure arithmetic (no Minecraft classes): the anim harness
 * checks {@link #clubPoint} against the real posed model.
 */
public final class AnkylosaurusClub {
    private AnkylosaurusClub() {
    }

    /** Length of the swing (ticks). */
    public static final int DURATION = 30;
    /** Progress window in which the club is moving fast enough to strike (from the release to the overshoot). */
    public static final float HIT_FROM = 0.445F, HIT_TO = 0.575F;
    /** The progress at which the club passes straight behind the animal (the whoosh). */
    public static final float RELEASE = 0.41F;
    /** Half-size of the club (model units): across the knobs, and top to bottom. */
    public static final float CLUB_HALF_WIDTH = 8.5F, CLUB_HALF_HEIGHT = 3.5F;

    // ---- the master curve P: 0 rest, -1 fully cocked to the far side, +1 the strike pose on the target's side
    private static final float[] SWING_T = {0.0F, 0.10F, 0.24F, 0.37F, 0.41F, 0.465F, 0.52F, 0.565F, 0.64F, 0.74F, 0.86F, 1.0F};
    private static final float[] SWING_P = {0.0F, -0.18F, -0.70F, -1.0F, -0.93F, 0.05F, 0.98F, 1.12F, 0.92F, 0.48F, 0.12F, 0.0F};
    // ---- the tail's lift: + raised (cocked), - driven down to leg height (the strike)
    private static final float[] LIFT_T = {0.0F, 0.30F, 0.40F, 0.47F, 0.53F, 0.62F, 0.80F, 1.0F};
    private static final float[] LIFT_V = {0.0F, 0.60F, 0.70F, 0.0F, -1.0F, -0.90F, -0.25F, 0.0F};
    // ---- bracing: the body sinks on flexed legs, the head tucks
    private static final float[] BRACE_T = {0.0F, 0.25F, 0.40F, 0.55F, 0.70F, 0.90F, 1.0F};
    private static final float[] BRACE_V = {0.0F, 0.75F, 1.0F, 1.0F, 0.75F, 0.15F, 0.0F};
    // ---- the head turned to watch the target
    private static final float[] LOOK_T = {0.0F, 0.15F, 0.55F, 0.80F, 1.0F};
    private static final float[] LOOK_V = {0.0F, 1.0F, 1.0F, 0.45F, 0.0F};
    private static final float[] SWING_M = tangents(SWING_T, SWING_P), LIFT_M = tangents(LIFT_T, LIFT_V),
            BRACE_M = tangents(BRACE_T, BRACE_V), LOOK_M = tangents(LOOK_T, LOOK_V);

    /** How the club's angle is shared out along the body: the strike is driven from the hips and the tail base... */
    private static final float[] STRIKE_SHARE = {0.14F, 0.24F, 0.20F, 0.15F, 0.11F, 0.04F, 0.04F, 0.04F, 0.04F};
    /** ...while winding up, the tail curls round further along, the hips hardly turning. */
    private static final float[] CURL_SHARE = {0.05F, 0.18F, 0.20F, 0.19F, 0.16F, 0.055F, 0.055F, 0.055F, 0.055F};
    /** Proximal to distal: each joint lags the one before it (progress units; ~0.7 tick from the hips to the club). */
    private static final float[] LAG = {0.0F, 0.004F, 0.008F, 0.012F, 0.016F, 0.020F, 0.021F, 0.022F, 0.023F};
    /** How far each joint drives the tail down / lifts it (radians at lift 1): the flexible base does it. */
    private static final float[] PITCH = {0.0F, 0.09F, 0.06F, 0.04F, 0.02F, 0.0F, 0.0F, 0.0F, 0.0F};

    // ---- the rest geometry of the generated AnkylosaurusModel (model units: x = its left, y = down, z = back;
    //      ground at y = 24): the hips' pivot, then each tail joint's offset and rest pitch, then the club's centre
    private static final float[] HIPS = {0.0F, -3.0F, 16.0F};
    private static final float[][] TAIL_OFFSET = {{0.0F, -3.5F, 13.0F}, {0.0F, 0.0F, 8.75F}, {0.0F, 0.0F, 8.25F}, {0.0F, 0.0F, 7.75F},
            {0.0F, 0.0F, 7.25F}, {0.0F, 0.0F, 7.25F}, {0.0F, 0.0F, 6.75F}, {0.0F, 0.0F, 6.75F}};
    private static final float[] TAIL_REST_PITCH = {-0.1F, -0.03F, 0.0F, 0.02F, 0.02F, 0.01F, 0.0F, 0.0F};
    /** The club's centre in tail8's frame (its pivot (0, 0.25, 3.5) plus the middle of its knobs). */
    public static final float[] CLUB_CENTRE = {0.0F, 0.25F, 6.0F};
    /** Ground level in model units. */
    public static final float GROUND_Y = 24.0F;

    // =========================================================================== the curves

    /** The master swing curve at progress t (0..1). */
    public static float swing(float t) {
        return hermite(SWING_T, SWING_P, SWING_M, t);
    }

    /** The tail's lift (+ cocked up, - driven down). */
    public static float lift(float t) {
        return hermite(LIFT_T, LIFT_V, LIFT_M, t);
    }

    /** The brace (0..1): the body sinks on flexed legs and the head tucks in. */
    public static float brace(float t) {
        return Math.max(0.0F, hermite(BRACE_T, BRACE_V, BRACE_M, t));
    }

    /** The head turned toward the target (0..1). */
    public static float look(float t) {
        return Math.max(0.0F, hermite(LOOK_T, LOOK_V, LOOK_M, t));
    }

    /** The jolt of the club landing (a short bell around the strike). */
    public static float impact(float t) {
        float d = (t - 0.505F) / 0.07F;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float k = 1.0F - d * d;
        return k * k;
    }

    /** The club's angle (radians, + toward the target's side) for a value of the master curve. */
    private static float angle(float p, float hunker) {
        float deg = 57.5F * p + 17.5F * p * p;          // -40 degrees cocked, +75 at the strike pose, ~86 at the overshoot
        return deg * (1.0F - 0.2F * hunker) * (float) (Math.PI / 180.0D);
    }

    /**
     * The yaw (radians) a joint adds for a swing toward side +1 (negate for side -1): joint 0 is the hips, 1..8 the
     * tail. Hunkered, the hips hardly turn and the arc is shorter.
     */
    public static float jointYaw(int joint, float t, float hunker) {
        float p = swing(clamp01(t - LAG[joint]));
        float w = smoothstep(-0.4F, 0.4F, p);
        float share = CURL_SHARE[joint] + (STRIKE_SHARE[joint] - CURL_SHARE[joint]) * w;
        if (joint == 0) share *= 1.0F - 0.5F * hunker;
        return angle(p, hunker) * share;
    }

    /** The pitch (radians, + lifts) a joint adds: the tail cocked up, then driven down through the strike. */
    public static float jointPitch(int joint, float t, float hunker) {
        float l = lift(clamp01(t - LAG[joint]));
        return PITCH[joint] * l * (l < 0.0F ? 1.0F - 0.25F * hunker : 1.0F - 0.5F * hunker);
    }

    /** Sideways shift of the hips (model units, toward side +1): onto the far legs, then carried through. */
    public static float hipShift(float t, float hunker) {
        return 0.9F * swing(t) * (1.0F - 0.5F * hunker);
    }

    /** The hips' roll (radians, toward side +1): the body leans into the weight shift. */
    public static float hipRoll(float t, float hunker) {
        return 0.035F * swing(t) * (1.0F - 0.5F * hunker);
    }

    /** How far the hips sink (model units, + = down) as it braces for the swing. */
    public static float hipDrop(float t, float hunker) {
        return 1.6F * brace(t) * (1.0F - 0.6F * hunker);
    }

    /** A calf's playful wag of its little club (radians at the tail base; the rest follows): no blow. */
    public static float wagYaw(int joint, float t) {
        float env = smoothstep(0.0F, 0.15F, t) * (1.0F - smoothstep(0.75F, 1.0F, t));
        float w = (float) Math.sin(2.0D * Math.PI * (2.5D * t - joint * 0.03D));
        float share = joint == 0 ? 0.25F : joint <= 4 ? 0.3F : 0.12F;
        return 0.45F * w * env * share;
    }

    // =========================================================================== where the club is

    /**
     * The centre of the club at progress t, in model units of the adult model (x = the animal's left, y = down,
     * ground at {@link #GROUND_Y}, z = back), swinging toward {@code side}; written into {@code out} (length 3).
     * Follows the same joints as the animation (rest geometry + the swing), so the server strikes where the client
     * draws the club.
     */
    public static float[] clubPoint(float t, int side, float hunker, float[] out) {
        float s = side >= 0 ? 1.0F : -1.0F;
        // the hips: their pivot, shifted, dropped (the brace and the hunker), yawed
        float px = HIPS[0] + s * hipShift(t, hunker);
        float py = HIPS[1] + hipDrop(t, hunker) + HUNKER_DROP * hunker;
        float pz = HIPS[2];
        float[] m = mul(rotZ(s * hipRoll(t, hunker)), rotY(s * jointYaw(0, t, hunker)));
        for (int j = 0; j < 8; j++) {
            float[] o = TAIL_OFFSET[j];
            px += m[0] * o[0] + m[1] * o[1] + m[2] * o[2];
            py += m[3] * o[0] + m[4] * o[1] + m[5] * o[2];
            pz += m[6] * o[0] + m[7] * o[1] + m[8] * o[2];
            float pitch = TAIL_REST_PITCH[j] + (j == 0 ? HUNKER_TAIL_PITCH * hunker : 0.0F) + jointPitch(j + 1, t, hunker);
            m = mul(m, mul(rotY(s * jointYaw(j + 1, t, hunker)), rotX(pitch)));
        }
        float[] c = CLUB_CENTRE;
        out[0] = px + m[0] * c[0] + m[1] * c[1] + m[2] * c[2];
        out[1] = py + m[3] * c[0] + m[4] * c[1] + m[5] * c[2];
        out[2] = pz + m[6] * c[0] + m[7] * c[1] + m[8] * c[2];
        return out;
    }

    /** How far the body sinks when hunkered down (model units), and the tail base's pitch then (the poser's hunker). */
    public static final float HUNKER_DROP = 6.5F, HUNKER_TAIL_PITCH = 0.06F;

    // =========================================================================== maths

    private static float clamp01(float t) {
        return t < 0.0F ? 0.0F : Math.min(t, 1.0F);
    }

    public static float smoothstep(float a, float b, float x) {
        float t = clamp01((x - a) / (b - a));
        return t * t * (3.0F - 2.0F * t);
    }

    /** Monotone cubic (Fritsch-Carlson) tangents: a smooth curve through the keys with no overshoot between them. */
    private static float[] tangents(float[] t, float[] v) {
        int n = t.length;
        float[] d = new float[n - 1];
        float[] m = new float[n];
        for (int i = 0; i < n - 1; i++) d[i] = (v[i + 1] - v[i]) / (t[i + 1] - t[i]);
        m[0] = 0.0F;                         // every curve starts and ends at rest, at rest
        m[n - 1] = 0.0F;
        for (int i = 1; i < n - 1; i++) {
            if (d[i - 1] * d[i] <= 0.0F) {
                m[i] = 0.0F;                     // a turning point: flat
            } else {
                float w1 = 2.0F * (t[i + 1] - t[i]) + (t[i] - t[i - 1]);
                float w2 = (t[i + 1] - t[i]) + 2.0F * (t[i] - t[i - 1]);
                m[i] = (w1 + w2) / (w1 / d[i - 1] + w2 / d[i]);
            }
        }
        return m;
    }

    private static float hermite(float[] t, float[] v, float[] m, float x) {
        if (x <= t[0]) return v[0];
        int n = t.length;
        if (x >= t[n - 1]) return v[n - 1];
        int i = 0;
        while (x > t[i + 1]) i++;
        float h = t[i + 1] - t[i];
        float u = (x - t[i]) / h;
        float u2 = u * u, u3 = u2 * u;
        return (2 * u3 - 3 * u2 + 1) * v[i] + (u3 - 2 * u2 + u) * h * m[i] + (-2 * u3 + 3 * u2) * v[i + 1] + (u3 - u2) * h * m[i + 1];
    }

    private static float[] rotY(float a) {
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        return new float[] {c, 0, s, 0, 1, 0, -s, 0, c};
    }

    private static float[] rotZ(float a) {
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        return new float[] {c, -s, 0, s, c, 0, 0, 0, 1};
    }

    private static float[] rotX(float a) {
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        return new float[] {1, 0, 0, 0, c, -s, 0, s, c};
    }

    private static float[] mul(float[] a, float[] b) {
        float[] r = new float[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
            }
        }
        return r;
    }
}
