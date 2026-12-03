package com.prehistoricreborn.entity.anim;

/**
 * The Pachycephalosaurus' barrier sequence, as the client sees it (the server's
 * {@link com.prehistoricreborn.entity.ai.PachycephalosaurusBarrierGoal} runs it; the phase is synced in one byte).
 * Keeps the timing the poses need: how long the current phase has run, the phase it replaced (faded out over a few
 * ticks so nothing pops when a phase is cut short), and two smoothed postures - the head-down ramming stance and the
 * head-up listening stance. Pure Java (no Minecraft classes), so the anim harness drives it exactly as the game does.
 * <p>
 * The one-shot phases (PAW, IMPACT, DAZED, SMASH, NUDGE, and the SIZE_UP / CHARGE accents) are clips: each starts and
 * ends at rest by its own envelope, so the server can chain them back to back. The server keeps each phase for exactly
 * the clip's length (the *_TICKS constants are shared). BARGE is held while it goes through the doorway (its lunge
 * is the first {@link #BARGE_LUNGE} ticks; after that a steady posture), and fades out when the chase takes over.
 */
public final class PachyRamAnim {
    public static final int NONE = 0;
    /** Heard a loud noise: head up and still, listening (then it decides what to do). */
    public static final int LISTEN = 1;
    /** Squares up to the barrier: head lowered, dome to the front, snorting. */
    public static final int SIZE_UP = 2;
    /** Scrapes the ground with one foot, like a bull. */
    public static final int PAW = 3;
    /** Backs away from the barrier for a run-up, head still down (the legs walk backwards: the shared gait). */
    public static final int BACK_UP = 4;
    /** The short charge at the barrier (the shared charge gait, the head driven fully down). */
    public static final int CHARGE = 5;
    /** The dome hits the barrier and it holds: the jolt runs back through the body, it recoils and staggers. */
    public static final int IMPACT = 6;
    /** Shakes its head after a ram. */
    public static final int DAZED = 7;
    /** The barrier gives way: it lurches through and tosses its head clear of the splinters. */
    public static final int SMASH = 8;
    /** mobGriefing off: it presses a door / gate open with its dome instead. */
    public static final int NUDGE = 9;
    /**
     * Through the gap at last: it barges in - a lunge off the mark, then head low and shoulders driving, straight in
     * through the doorway (held as long as it takes; not a clip).
     */
    public static final int BARGE = 10;

    public static final int LISTEN_TICKS = 26;
    public static final int SIZE_UP_TICKS = 18;
    /** Leaning onto the left leg, then two scrapes of the right foot, then setting it down. */
    public static final int PAW_TICKS = 34;
    public static final int PAW_LEAN = 3;
    public static final int PAW_SCRAPE = 14;
    public static final int IMPACT_TICKS = 14;
    public static final int DAZED_TICKS = 22;
    public static final int SMASH_TICKS = 18;
    public static final int NUDGE_TICKS = 24;
    /** The tick of the nudge at which the door swings open. */
    public static final int NUDGE_OPEN_TICK = 11;
    /** The lunge at the start of the barge (ticks). */
    public static final int BARGE_LUNGE = 7;

    /** Impact weight classes (scale the recoil): glass / fence, wooden door or gate, iron or stone (or a futile ram). */
    public static final int LIGHT = 0, MEDIUM = 1, HEAVY = 2;

    /** Ticks over which a phase that was cut short fades out. */
    private static final float FADE = 5.0F;

    private int phase = NONE;
    private int prev = NONE;
    /** Ticks since the current phase began. */
    private int age;
    /** How far the previous clip had got (it keeps running while it fades). */
    private int prevAge;
    private int strength;
    private int prevStrength;
    private float lower, lowerO, listen, listenO;

    /** Packs a phase and an impact weight class into the synced byte. */
    public static byte pack(int phase, int strength) {
        return (byte) ((phase & 15) | (strength & 7) << 4);
    }

    public static int phaseOf(byte packed) {
        return packed & 15;
    }

    public static int strengthOf(byte packed) {
        return (packed >> 4) & 7;
    }

    /** Client tick, with the synced value. */
    public void tick(byte packed) {
        int p = phaseOf(packed);
        if (p != this.phase) {
            this.prev = this.phase;
            this.prevAge = this.age + 1;                  // (the clip it replaces keeps running while it fades)
            this.prevStrength = this.strength;
            this.phase = p;
            this.age = 0;
        } else {
            this.age++;
            if (this.prev != NONE) {
                this.prevAge++;
                if (this.age >= FADE) this.prev = NONE;
            }
        }
        this.strength = strengthOf(packed);
        this.lowerO = this.lower;
        this.listenO = this.listen;
        float wantLower = switch (this.phase) {
            case SIZE_UP, PAW, BACK_UP, CHARGE -> 1.0F;
            case IMPACT, DAZED, SMASH -> 0.6F;
            case NUDGE -> 0.45F;
            case BARGE -> 0.55F;
            default -> 0.0F;
        };
        this.lower = approach(this.lower, wantLower, wantLower > this.lower ? 0.16F : 0.07F);
        this.listen = approach(this.listen, this.phase == LISTEN ? 1.0F : 0.0F, this.phase == LISTEN ? 0.2F : 0.08F);
    }

    /** Anything to pose at all? */
    public boolean active() {
        return this.phase != NONE || this.prev != NONE || this.lower > 0.0F || this.lowerO > 0.0F || this.listen > 0.0F || this.listenO > 0.0F;
    }

    public int phase() {
        return this.phase;
    }

    /** 0..1, eased: the head-down ramming stance. */
    public float lower(float pt) {
        return smooth(this.lowerO + (this.lower - this.lowerO) * pt);
    }

    /** 0..1, eased: the head-up listening stance. */
    public float listen(float pt) {
        return smooth(this.listenO + (this.listen - this.listenO) * pt);
    }

    /** Ticks into clip {@code p} (the current phase, or the previous one while it fades out); -1 if neither. */
    public float time(int p, float pt) {
        if (this.phase == p) return this.age + pt;
        if (this.prev == p) return this.prevAge + pt;
        return -1.0F;
    }

    /** Weight of clip {@code p}: 1 while current, fading to 0 over a few ticks once replaced (cut short). */
    public float weight(int p, float pt) {
        if (this.phase == p) return 1.0F;
        if (this.prev == p) return 1.0F - smooth((this.age + pt) / FADE);
        return 0.0F;
    }

    /** The impact weight class of clip {@code p}. */
    public int strength(int p) {
        return this.phase == p ? this.strength : this.prevStrength;
    }

    // ---- helpers

    public static float smooth(float x) {
        x = x < 0.0F ? 0.0F : Math.min(x, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    public static float sstep(float a, float b, float x) {
        return smooth((x - a) / (b - a));
    }

    /** A smooth bump centred on c, half-width hw (0 outside). */
    public static float bell(float t, float c, float hw) {
        float d = Math.abs(t - c) / hw;
        return d >= 1.0F ? 0.0F : smooth(1.0F - d);
    }

    private static float approach(float v, float target, float step) {
        return v < target ? Math.min(target, v + step) : Math.max(target, v - step);
    }
}
