package com.prehistoricreborn.entity;

/**
 * The Ankylodocus' tail-club swing: ONE timeline and ONE set of curves, shared by the server (where every joint of the
 * tail and the club are at each tick, so what they strike - Ankylodocus#tickClub) and the client (the animation -
 * AnkylodocusPoser). The club the player sees coming is the club that hits them, on the same tick.
 * <p>
 * It is the Ankylosaurus' club swing (AnkylosaurusClub: wind-up to the far side, a held beat, the strike, the
 * overshoot, the slow recovery) on a DIPLODOCUS tail: 15 flexible joints, so the swing is a whip - each joint lags the
 * one before it, a wave runs from the hips to the end and the club, at the end of 12 blocks of tail, arrives last and
 * fastest, like the ball of a flail. Side s = +1: the club sweeps to the animal's LEFT, -1: to its right (toward the side
 * its target is on). The club is moving fast enough to strike from {@link #HIT_FROM} to {@link #HIT_TO}; the thick of
 * the tail it passes sweeps aside what it meets on the way (a shove, not the club's blow).
 * <p>
 * Pure arithmetic (no Minecraft classes): the anim harness checks {@link #clubPoint} against the real posed model.
 */
public final class AnkylodocusClub {
    private AnkylodocusClub() {
    }

    /** Length of the swing (ticks): a 12-block tail is swung slowly - and arrives fast. */
    public static final int DURATION = 40;
    /** Progress window in which the club is moving fast enough to strike (the wave reaching the end of the tail). */
    public static final float HIT_FROM = 0.45F, HIT_TO = 0.58F;
    /** The progress at which the club passes straight behind the animal (the whoosh). */
    public static final float RELEASE = 0.475F;
    /** Half-size of the club (model units): across the knobs, and top to bottom. */
    public static final float CLUB_HALF_WIDTH = 10.0F, CLUB_HALF_HEIGHT = 4.0F;
    /** Number of tail joints. */
    public static final int JOINTS = 15;

    // ---- the master curve P: 0 rest, -1 fully cocked to the far side, +1 the strike pose on the target's side
    private static final float[] SWING_T = {0.0F, 0.10F, 0.24F, 0.37F, 0.41F, 0.465F, 0.52F, 0.565F, 0.64F, 0.74F, 0.86F, 1.0F};
    private static final float[] SWING_P = {0.0F, -0.18F, -0.70F, -1.0F, -0.93F, 0.05F, 0.98F, 1.12F, 0.92F, 0.48F, 0.12F, 0.0F};
    // ---- the tail's lift: + raised (cocked), - driven down to leg height (the strike)
    private static final float[] LIFT_T = {0.0F, 0.30F, 0.40F, 0.47F, 0.53F, 0.62F, 0.80F, 1.0F};
    private static final float[] LIFT_V = {0.0F, 0.60F, 0.70F, 0.0F, -1.0F, -0.90F, -0.25F, 0.0F};
    // ---- bracing: the body sinks on flexed legs, the head turns to watch
    private static final float[] BRACE_T = {0.0F, 0.25F, 0.40F, 0.60F, 0.75F, 0.90F, 1.0F};
    private static final float[] BRACE_V = {0.0F, 0.75F, 1.0F, 1.0F, 0.7F, 0.15F, 0.0F};
    private static final float[] LOOK_T = {0.0F, 0.15F, 0.60F, 0.82F, 1.0F};
    private static final float[] LOOK_V = {0.0F, 1.0F, 1.0F, 0.45F, 0.0F};
    private static final float[] SWING_M = tangents(SWING_T, SWING_P), LIFT_M = tangents(LIFT_T, LIFT_V),
            BRACE_M = tangents(BRACE_T, BRACE_V), LOOK_M = tangents(LOOK_T, LOOK_V);

    /** How the club's angle is shared out along the body for the strike (joint 0 the hips, 1..15 the tail)... */
    private static final float[] STRIKE_SHARE = {0.05F, 0.15F, 0.14F, 0.12F, 0.10F, 0.09F, 0.07F, 0.06F, 0.05F, 0.04F, 0.035F,
            0.03F, 0.025F, 0.02F, 0.015F, 0.01F};
    /** ...and while winding up: the long tail curls round all along its length, the hips hardly turning. */
    private static final float[] CURL_SHARE = {0.02F, 0.09F, 0.09F, 0.09F, 0.085F, 0.08F, 0.075F, 0.07F, 0.065F, 0.06F, 0.055F,
            0.05F, 0.045F, 0.04F, 0.035F, 0.03F};
    /** The flail: each joint lags the one before it (progress units; ~2.5 ticks from the hips to the club). */
    private static final float LAG_PER_JOINT = 0.0042F;
    /** How far each joint lifts the tail (radians at lift +1) and drives it down (at lift -1): the flexible base does it. */
    private static final float[] PITCH_UP = {0.0F, 0.04F, 0.03F, 0.025F, 0.02F, 0.012F, 0.008F, 0.005F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
            0.0F, 0.0F, 0.0F};
    private static final float[] PITCH_DOWN = {0.0F, 0.014F, 0.012F, 0.01F, 0.008F, 0.004F, 0.002F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
            0.0F, 0.0F, 0.0F, 0.0F};

    // ---- the rest geometry of the generated AnkylodocusModel (model units: x = its left, y = down, z = back; ground at
    //      y = 24): the hips' pivot, each tail joint's offset and rest pitch, then the club's centre (geometry_ankylodocus.py)
    private static final float[] HIPS = {0.0F, -9.18F, 14.0F};
    private static final float[] TAIL_OFFSET_Z = {10.0F, 8.25F, 8.25F, 7.75F, 7.75F, 7.5F, 7.25F, 7.0F, 6.75F, 6.75F, 6.5F, 6.5F,
            6.25F, 6.25F, 6.0F};
    /** tail1 hangs 3.5 units above the hips' pivot; every other joint is straight behind the one before. */
    private static final float TAIL1_Y = -3.5F;
    public static final float[] TAIL_REST_PITCH = {-0.22F, -0.05F, -0.03F, -0.01F, 0.0F, 0.01F, 0.02F, 0.02F, 0.02F, 0.02F, 0.02F,
            0.01F, 0.01F, 0.0F, 0.0F};
    /** The club's centre in the last tail joint's frame (the club part's pivot (0, 0.25, 3.5) + the middle of the knobs). */
    public static final float[] CLUB_CENTRE = {0.0F, 0.25F, 7.5F};
    /** Ground level in model units. */
    public static final float GROUND_Y = 24.0F;
    /** Half-width of the tail at each joint (model units: what the thick of the tail sweeps through). */
    public static final float[] TAIL_HALF_WIDTH = {6.75F, 6.0F, 5.25F, 4.6F, 4.0F, 3.5F, 3.1F, 2.75F, 2.5F, 2.4F, 2.25F, 2.25F, 2.1F,
            2.1F, 2.1F};

    // =========================================================================== the curves

    /** The master swing curve at progress t (0..1). */
    public static float swing(float t) {
        return hermite(SWING_T, SWING_P, SWING_M, t);
    }

    /** The tail's lift (+ cocked up, - driven down). */
    public static float lift(float t) {
        return hermite(LIFT_T, LIFT_V, LIFT_M, t);
    }

    /** The brace (0..1): the body sinks a little on flexed legs, the neck lowers. */
    public static float brace(float t) {
        return Math.max(0.0F, hermite(BRACE_T, BRACE_V, BRACE_M, t));
    }

    /** The head turned back toward the target (0..1). */
    public static float look(float t) {
        return Math.max(0.0F, hermite(LOOK_T, LOOK_V, LOOK_M, t));
    }

    /** The jolt of the club landing (a short bell around the strike). */
    public static float impact(float t) {
        float d = (t - 0.55F) / 0.07F;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float k = 1.0F - d * d;
        return k * k;
    }

    /**
     * How much of the tail the swing owns (0..1): eased in over the first ticks and out over the last, so the tail
     * comes from (and goes back to) the shared animation's idle sway without a jump - and is exactly the swing's in
     * between (the hit window included: the server strikes with the swing alone).
     */
    public static float hold(float t) {
        return smoothstep(0.0F, 0.12F, t) * (1.0F - smoothstep(0.88F, 1.0F, t));
    }

    private static float lag(int joint) {
        return LAG_PER_JOINT * joint;
    }

    /** The club's angle (radians, + toward the target's side) for a value of the master curve. */
    private static float angle(float p) {
        float deg = 57.5F * p + 17.5F * p * p;          // -40 degrees cocked, +75 at the strike pose, ~86 at the overshoot
        return deg * (float) (Math.PI / 180.0D);
    }

    /** The yaw (radians) a joint adds for a swing toward side +1 (negate for side -1): joint 0 is the hips, 1..15 the tail. */
    public static float jointYaw(int joint, float t) {
        float p = swing(clamp01(t - lag(joint)));
        float w = smoothstep(-0.4F, 0.4F, p);
        float share = CURL_SHARE[joint] + (STRIKE_SHARE[joint] - CURL_SHARE[joint]) * w;
        return angle(p) * share;
    }

    /** The pitch (radians, + lifts) a joint adds: the tail cocked up, then driven down through the strike. */
    public static float jointPitch(int joint, float t) {
        float l = lift(clamp01(t - lag(joint)));
        return l >= 0.0F ? PITCH_UP[joint] * l : PITCH_DOWN[joint] * l;
    }

    /** Sideways shift of the hips (model units, toward side +1): onto the far legs, then carried through. */
    public static float hipShift(float t) {
        return 0.6F * swing(t);
    }

    /** The hips' roll (radians, toward side +1): the body leans into the weight shift. */
    public static float hipRoll(float t) {
        return 0.02F * swing(t);
    }

    /** How far the hips sink (model units, + = down) as it braces for the swing. */
    public static float hipDrop(float t) {
        return 1.2F * brace(t);
    }

    // =========================================================================== where the tail and the club are

    /**
     * Every joint of the tail and the club's centre at progress t, in model units of the adult model (x = the
     * animal's left, y = down, ground at {@link #GROUND_Y}, z = back), swinging toward {@code side}: out[0..14] the
     * tail joints' pivots, out[15] the club's centre (each a float[3]). Follows the same joints as the animation (rest
     * geometry + the swing), so the server strikes where the client draws the tail.
     */
    public static float[][] tailPoints(float t, int side, float[][] out) {
        float s = side >= 0 ? 1.0F : -1.0F;
        float px = HIPS[0] + s * hipShift(t);
        float py = HIPS[1] + hipDrop(t);
        float pz = HIPS[2];
        float[] m = mul(rotZ(s * hipRoll(t)), rotY(s * jointYaw(0, t)));
        for (int j = 0; j < JOINTS; j++) {
            float oy = j == 0 ? TAIL1_Y : 0.0F, oz = TAIL_OFFSET_Z[j];
            px += m[1] * oy + m[2] * oz;
            py += m[4] * oy + m[5] * oz;
            pz += m[7] * oy + m[8] * oz;
            out[j][0] = px;
            out[j][1] = py;
            out[j][2] = pz;
            m = mul(m, mul(rotY(s * jointYaw(j + 1, t)), rotX(TAIL_REST_PITCH[j] + jointPitch(j + 1, t))));
        }
        float[] c = CLUB_CENTRE;
        out[JOINTS][0] = px + m[0] * c[0] + m[1] * c[1] + m[2] * c[2];
        out[JOINTS][1] = py + m[3] * c[0] + m[4] * c[1] + m[5] * c[2];
        out[JOINTS][2] = pz + m[6] * c[0] + m[7] * c[1] + m[8] * c[2];
        return out;
    }

    /** Just the club's centre (see {@link #tailPoints}); written into {@code out} (length 3). */
    public static float[] clubPoint(float t, int side, float[] out) {
        float[][] pts = tailPoints(t, side, newPoints());
        System.arraycopy(pts[JOINTS], 0, out, 0, 3);
        return out;
    }

    /** Scratch space for {@link #tailPoints}. */
    public static float[][] newPoints() {
        return new float[JOINTS + 1][3];
    }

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
        for (int i = 1; i < n - 1; i++) {
            if (d[i - 1] * d[i] <= 0.0F) {
                m[i] = 0.0F;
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
