package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.PachyRamAnim;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Pachycephalosaurus' own poses, layered over the shared biped rig's animation (PachycephalosaurusModel is
 * generated from the shared template; this runs after its setupAnim - see PachycephalosaurusRenderer.Posed, and the
 * anim harness PachyHarness). They play the barrier sequence ({@link PachyRamAnim}):
 * <ul>
 *   <li><b>Listening</b> (a bell, a goat horn, a note block): it draws itself up tall and goes still, neck upright, the
 *       head level and cocked one way then the other, eyes wide, with small quick flicks of the head.</li>
 *   <li><b>The ramming stance</b> (sizing up the door, pawing, backing up, the charge): crouched on bent legs, the body
 *       tipped forward, the neck stretched out low and the head bowed so the dome faces the front, the tail raised
 *       stiff behind for balance, the little arms tucked; the flanks heave with each snort.</li>
 *   <li><b>Pawing the ground</b>: the weight shifts onto the left leg and the right foot scrapes the ground twice - lift,
 *       reach forward, claws in, drag back, kick the dirt up behind - the head dipping with each scrape.</li>
 *   <li><b>The impact</b>: the blow runs back through the animal - the head snaps up, the neck buckles, the body is
 *       thrown back over its planted feet and rocks, the tail whips up and a wave runs down it, the arms fling forward,
 *       eyes squeezed shut, a grunt (heavier for an iron door or a stone wall).</li>
 *   <li><b>Dazed</b>: a fast, dog-like head shake that dies away, the head hanging a little, swaying on its feet,
 *       blinking.</li>
 *   <li><b>Smashing through</b>: the barrier gives way - it lurches forward through the gap, then tosses its head up
 *       and shakes the splinters off with a bellow.</li>
 *   <li><b>The nudge</b> (mobGriefing off): it lowers its head to the door, leans in and presses it open with the dome,
 *       then lifts its head to peer through.</li>
 *   <li><b>Barging in</b>: through the gap at last - a lunge off the mark (the hips thrown forward, a snort), then in
 *       through the doorway head low and dome first, ducking under the lintel, the shoulders driving and the long tail
 *       held out straight and level behind; the head bobs with the strides (the legs walk: the shared gait).</li>
 * </ul>
 * <b>Feet planted</b>: before posing it records where the shared animation put each foot (and the angle of the
 * metatarsus), and afterwards re-solves both legs (two-bone IK in the leg's plane, applied as a correction to the shared
 * angles) so the feet stay exactly there however the body crouches, rears, recoils or lurches - the pawing foot follows
 * its own scripted path instead. Pure ModelPart arithmetic (no Minecraft client classes): the harness runs it as is.
 */
public final class PachycephalosaurusPoser {
    /** The pawing foot's path through one scrape (model pixels: dz + = backward, dy - = up), periodic. */
    private static final float[] PAW_U = {0.0F, 0.17F, 0.33F, 0.42F, 0.72F, 0.85F, 1.0F};
    private static final float[] PAW_Z = {0.0F, -2.8F, -6.0F, -6.2F, 5.0F, 6.0F, 0.0F};
    private static final float[] PAW_Y = {0.0F, -4.2F, -1.4F, 0.0F, 0.0F, -2.6F, 0.0F};

    private final PachycephalosaurusModel<?> m;
    private final ModelPart[] tail;
    private final float lidRestL, lidRestR;
    // scratch: the feet before posing (model space), the hips' pitch before posing
    private final double[] footL = new double[3], footR = new double[3];
    private final double[] hipsBefore = new double[16];
    private float hipsPitchBefore;
    private final double[] tmpA = new double[16], tmpB = new double[16];
    /** The pawing foot's offset this frame (model pixels) and the extra tilt of its metatarsus / toes. */
    private float pawDz, pawDy, pawMeta, pawToe;
    /** Largest error of a planted foot after the IK this frame (pixels), for the harness. */
    public float lastLockError;

    public PachycephalosaurusPoser(PachycephalosaurusModel<?> m) {
        this.m = m;
        this.tail = new ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8, m.tail9, m.tail10};
        this.lidRestL = m.eyelidL.y;
        this.lidRestR = m.eyelidR.y;
    }

    /**
     * @param r    the barrier sequence's client state
     * @param pt   partial tick
     * @param age  ageInTicks (for the small continuous motions)
     * @param life 1 alive, fading to 0 as it dies (the shared rig's collapse takes over)
     */
    public void pose(PachyRamAnim r, float pt, float age, float life) {
        this.lastLockError = 0.0F;
        if (r == null || !r.active() || life <= 0.0F) return;
        this.capture();
        this.pawDz = this.pawDy = this.pawMeta = this.pawToe = 0.0F;

        float low = r.lower(pt) * life;
        float lis = r.listen(pt) * life;
        if (low > 0.0F) this.stance(low, age, r.phase() == PachyRamAnim.SIZE_UP || r.phase() == PachyRamAnim.PAW);
        if (lis > 0.0F) this.listen(lis, r.time(PachyRamAnim.LISTEN, pt));
        this.clip(r, PachyRamAnim.SIZE_UP, pt, life);
        this.clip(r, PachyRamAnim.PAW, pt, life);
        this.clip(r, PachyRamAnim.BACK_UP, pt, life);
        this.clip(r, PachyRamAnim.CHARGE, pt, life);
        this.clip(r, PachyRamAnim.IMPACT, pt, life);
        this.clip(r, PachyRamAnim.DAZED, pt, life);
        this.clip(r, PachyRamAnim.SMASH, pt, life);
        this.clip(r, PachyRamAnim.NUDGE, pt, life);
        this.clip(r, PachyRamAnim.BARGE, pt, life);

        this.plantFeet();
    }

    private void clip(PachyRamAnim r, int phase, float pt, float life) {
        float w = r.weight(phase, pt) * life;
        if (w <= 0.0F) return;
        float t = r.time(phase, pt);
        if (t < 0.0F) return;
        float k = switch (r.strength(phase)) {
            case PachyRamAnim.LIGHT -> 0.7F;
            case PachyRamAnim.HEAVY -> 1.2F;
            default -> 0.95F;
        };
        switch (phase) {
            case PachyRamAnim.SIZE_UP -> this.sizeUp(t, w);
            case PachyRamAnim.PAW -> this.paw(t, w);
            case PachyRamAnim.BACK_UP -> this.backUp(t, w);
            case PachyRamAnim.CHARGE -> this.charge(t, w);
            case PachyRamAnim.IMPACT -> this.impact(t, w * k, r.strength(phase) == PachyRamAnim.HEAVY);
            case PachyRamAnim.DAZED -> this.dazed(t, w);
            case PachyRamAnim.SMASH -> this.smash(t, w);
            case PachyRamAnim.NUDGE -> this.nudge(t, w);
            case PachyRamAnim.BARGE -> this.barge(t, w);
            default -> { }
        }
    }

    // =========================================================================== the poses

    /** Head down, dome to the front: the ramming stance (0..1). */
    private void stance(float w, float age, boolean snorting) {
        PachycephalosaurusModel<?> m = this.m;
        m.hips.y += 2.2F * w;                                   // crouched on bent legs
        m.hips.xRot += 0.07F * w;                               // tipped forward
        m.body.xRot += 0.05F * w;
        m.neck1.xRot += 0.36F * w;                              // the neck stretched out forward, level with the back...
        m.neck2.xRot += 0.08F * w;
        m.neck3.xRot -= 0.06F * w;
        m.head.xRot += 0.68F * w;                               // ...and the head bowed: the dome faces the front
        m.jaw.xRot -= 0.04F * w;                                // mouth shut tight
        m.tail1.xRot -= 0.03F * w;                              // the tail held out straight and stiff behind
        m.tail2.xRot += 0.02F * w;
        m.tail3.xRot -= 0.02F * w;
        m.leftUpperArm.xRot += 0.30F * w;                       // little arms tucked in
        m.rightUpperArm.xRot += 0.30F * w;
        m.leftForearm.xRot -= 0.35F * w;
        m.rightForearm.xRot -= 0.35F * w;
        float heave = (snorting ? 0.022F : 0.010F) * w * (float) Math.sin(age * 0.55F);   // the flanks heave
        m.body.xRot += heave;
        m.neck1.xRot -= heave * 0.6F;
        m.hips.y += heave * 12.0F;
        if (snorting) {                                         // a tense quiver at the tip of the raised tail
            for (int i = 5; i < this.tail.length; i++) {
                this.tail[i].yRot += 0.035F * w * (float) Math.sin(age * 1.7F + i * 0.8F);
            }
        }
    }

    /** Head up, still, listening (0..1); t = ticks since it heard (or -1 once that phase is over). */
    private void listen(float w, float t) {
        PachycephalosaurusModel<?> m = this.m;
        float tt = Math.max(0.0F, t);
        m.hips.y -= 1.0F * w;                                   // drawn up tall
        m.hips.xRot -= 0.05F * w;
        m.body.xRot -= 0.04F * w;
        m.neck1.xRot -= 0.40F * w;                              // neck upright
        m.neck2.xRot -= 0.06F * w;
        m.neck3.xRot += 0.10F * w;
        m.head.xRot += 0.16F * w;                               // the head level, the eye toward the sound
        // cocked one way, then the other (each eye in turn), with small quick flicks
        float cock = PachyRamAnim.sstep(2.0F, 6.0F, tt) - 2.0F * PachyRamAnim.sstep(12.0F, 16.0F, tt) + PachyRamAnim.sstep(21.0F, 25.0F, tt);
        m.head.zRot += 0.16F * w * cock;
        m.head.yRot += w * (0.10F * PachyRamAnim.bell(tt, 8.0F, 2.0F) - 0.08F * PachyRamAnim.bell(tt, 18.0F, 2.0F));
        m.tail1.xRot -= 0.05F * w;
        m.leftUpperArm.xRot -= 0.12F * w;
        m.rightUpperArm.xRot -= 0.12F * w;
        m.jaw.xRot -= 0.04F * w;
        m.eyelidL.y -= 0.55F * w;                               // eyes wide
        m.eyelidR.y -= 0.55F * w;
    }

    /** Squaring up: a snort - the head jerks down and up - and a stamp of impatience. */
    private void sizeUp(float t, float w) {
        PachycephalosaurusModel<?> m = this.m;
        float snort = PachyRamAnim.bell(t, 5.0F, 3.0F) - 0.5F * PachyRamAnim.bell(t, 10.0F, 3.0F);
        m.neck1.xRot += 0.10F * w * snort;
        m.head.xRot -= 0.12F * w * snort;
        m.jaw.xRot += 0.06F * w * PachyRamAnim.bell(t, 5.0F, 2.0F);
        m.nostrilL.yScale += 0.3F * w * PachyRamAnim.bell(t, 5.0F, 2.5F);
        m.nostrilR.yScale += 0.3F * w * PachyRamAnim.bell(t, 5.0F, 2.5F);
    }

    /** Pawing: two scrapes of the right foot while the weight rides on the left leg. */
    private void paw(float t, float w) {
        PachycephalosaurusModel<?> m = this.m;
        float env = w * PachyRamAnim.sstep(0.0F, PachyRamAnim.PAW_LEAN + 1.0F, t)
                * (1.0F - PachyRamAnim.sstep(PachyRamAnim.PAW_TICKS - 3.0F, PachyRamAnim.PAW_TICKS, t));
        if (env <= 0.0F) return;
        float ts = Math.max(0.0F, Math.min(t - PachyRamAnim.PAW_LEAN, 2.0F * PachyRamAnim.PAW_SCRAPE - 1.0E-3F));
        float u = (ts % PachyRamAnim.PAW_SCRAPE) / PachyRamAnim.PAW_SCRAPE;
        float dz = curve(PAW_Z, u);
        float dy = Math.min(0.0F, curve(PAW_Y, u));
        float drag = PachyRamAnim.sstep(0.40F, 0.48F, u) * (1.0F - PachyRamAnim.sstep(0.68F, 0.76F, u));
        float lift = -dy / 4.2F;
        this.pawDz = dz * env;
        this.pawDy = dy * env;
        this.pawMeta = -0.35F * lift * env;                    // the heel comes up as the foot lifts
        this.pawToe = (0.15F * drag - 0.30F * lift) * env;     // claws dug in on the drag, curled up in the air
        // the weight over the left leg (left = +x), the right hip raised
        m.hips.x += 1.1F * env;
        m.hips.zRot += 0.045F * env;
        m.body.zRot -= 0.02F * env;
        // the head dips with each drag, the body sinks into it
        m.neck1.xRot += 0.07F * drag * env;
        m.head.xRot += 0.04F * drag * env;
        m.hips.y += 0.5F * drag * env;
        m.tail1.yRot += 0.05F * env * (float) Math.sin(u * Math.PI * 2.0F);
    }

    /** Backing up for the run-up: the head sways a little, eyes fixed on the barrier. */
    private void backUp(float t, float w) {
        float s = w * PachyRamAnim.sstep(0.0F, 4.0F, t);
        this.m.neck3.yRot += 0.05F * s * (float) Math.sin(t * 0.45F);
        this.m.head.yRot -= 0.04F * s * (float) Math.sin(t * 0.45F);
    }

    /** The charge: the head driven fully down, the tail stiff and high. */
    private void charge(float t, float w) {
        float c = w * PachyRamAnim.sstep(0.0F, 4.0F, t);
        this.m.neck1.xRot -= 0.06F * c;                         // (the shared charge already drops the neck)
        this.m.head.xRot += 0.16F * c;
        this.m.leftUpperArm.xRot += 0.15F * c;
        this.m.rightUpperArm.xRot += 0.15F * c;
    }

    /** The dome hits and the barrier holds: the jolt, the recoil, the rock back and the whip of the tail. */
    private void impact(float t, float k, boolean heavy) {
        PachycephalosaurusModel<?> m = this.m;
        float fe = 1.0F - PachyRamAnim.sstep(PachyRamAnim.IMPACT_TICKS - 5.0F, PachyRamAnim.IMPACT_TICKS, t);
        float p = PachyRamAnim.sstep(0.0F, 1.2F, t) * (float) Math.exp(-Math.max(0.0F, t - 1.2F) / 2.6F) * fe * k;
        float wob = (float) Math.sin((t - 1.2F) * 1.15F) * (float) Math.exp(-Math.max(0.0F, t - 1.2F) / 3.4F)
                * PachyRamAnim.sstep(0.6F, 1.8F, t) * fe * k;
        // the head snaps up and back, the neck buckles
        m.head.xRot -= 0.38F * p;
        m.neck3.xRot -= 0.16F * p;
        m.neck1.xRot -= 0.32F * p - 0.07F * wob;
        // the body is thrown back over the planted feet, sinks, rocks back - then rocks forward again
        m.hips.z += 2.4F * p;
        m.hips.y += 0.9F * p;
        m.hips.xRot -= 0.11F * p - 0.03F * wob;
        m.body.xRot -= 0.05F * p;
        // the tail whips up and a wave runs down it
        m.tail1.xRot += 0.18F * p;
        float decay = (float) Math.exp(-Math.max(0.0F, t - 1.0F) / 3.6F) * PachyRamAnim.sstep(0.5F, 1.5F, t) * fe * k;
        for (int i = 1; i < 7; i++) this.tail[i].xRot += 0.07F * decay * (float) Math.sin((t - 1.0F) * 1.15F - i * 0.65F);
        // the arms fling forward, the jaw drops (a grunt), the eyes squeeze shut
        m.leftUpperArm.xRot -= 0.50F * p;
        m.rightUpperArm.xRot -= 0.50F * p;
        m.leftForearm.xRot += 0.40F * p;
        m.rightForearm.xRot += 0.40F * p;
        m.jaw.xRot += 0.20F * p;
        this.squint(1.7F * p);
        // twisted by the blow (an iron door or a stone wall jars it more, and sideways)
        m.body.zRot += 0.05F * wob;
        m.neck3.yRot += 0.06F * wob;
        if (heavy) {
            m.head.zRot += 0.12F * wob;
            m.neck2.yRot -= 0.08F * wob;
        }
    }

    /** Shaking it off: a fast head shake that dies away, swaying, blinking. */
    private void dazed(float t, float w) {
        PachycephalosaurusModel<?> m = this.m;
        float env = w * PachyRamAnim.sstep(0.0F, 3.0F, t) * (1.0F - PachyRamAnim.sstep(PachyRamAnim.DAZED_TICKS - 6.0F, PachyRamAnim.DAZED_TICKS, t));
        if (env <= 0.0F) return;
        float shake = env * PachyRamAnim.bell(t, 7.0F, 7.0F);
        float f = 1.9F;
        m.head.yRot += 0.34F * shake * (float) Math.sin(f * t);
        m.neck3.yRot += 0.18F * shake * (float) Math.sin(f * t - 0.5F);
        m.neck2.yRot += 0.08F * shake * (float) Math.sin(f * t - 1.0F);
        m.head.zRot += 0.22F * shake * (float) Math.sin(f * t + 0.7F);
        m.neck1.xRot += 0.12F * env;                            // groggy: the head hangs a little
        m.head.xRot -= 0.05F * env;
        m.hips.zRot += 0.03F * env * (float) Math.sin(t * 0.45F);
        m.body.zRot -= 0.03F * env * (float) Math.sin(t * 0.45F + 0.6F);
        m.jaw.xRot += 0.10F * env;
        for (int i = 3; i < this.tail.length; i++) this.tail[i].yRot += 0.04F * env * (float) Math.sin(t * 0.45F - i * 0.4F);
        // eyes screwed shut, then blinking
        this.squint(2.0F * env * (1.0F - PachyRamAnim.sstep(4.0F, 9.0F, t)) + 2.2F * env * PachyRamAnim.bell(t, 14.0F, 1.5F));
    }

    /** The barrier gives way: the lurch through, then the head toss. */
    private void smash(float t, float w) {
        PachycephalosaurusModel<?> m = this.m;
        float fe = w * (1.0F - PachyRamAnim.sstep(PachyRamAnim.SMASH_TICKS - 5.0F, PachyRamAnim.SMASH_TICKS, t));
        float lunge = PachyRamAnim.sstep(0.0F, 2.0F, t) * (float) Math.exp(-Math.max(0.0F, t - 2.0F) / 4.0F) * fe;
        float toss = PachyRamAnim.bell(t, 9.5F, 4.5F) * fe;
        m.hips.z -= 2.6F * lunge;                               // the body lurches forward over its feet
        m.hips.y += 0.9F * lunge;
        m.hips.xRot += 0.06F * lunge;
        m.neck1.xRot += 0.20F * lunge - 0.60F * toss;           // head through, then tossed up high
        m.head.xRot += 0.15F * lunge - 0.32F * toss;
        m.neck3.xRot -= 0.10F * toss;
        m.head.yRot += 0.16F * toss * (float) Math.sin(t * 1.7F);   // shaking the splinters off
        m.jaw.xRot += 0.38F * toss;                             // the bellow
        m.tail1.xRot += 0.14F * lunge - 0.05F * toss;
        m.leftUpperArm.xRot -= 0.35F * lunge;
        m.rightUpperArm.xRot -= 0.35F * lunge;
        this.squint(1.2F * lunge);
    }

    /** mobGriefing off: lowers its head to the door and presses it open with the dome, then peers through. */
    private void nudge(float t, float w) {
        PachycephalosaurusModel<?> m = this.m;
        float reach = w * PachyRamAnim.sstep(2.0F, 8.0F, t) * (1.0F - PachyRamAnim.sstep(PachyRamAnim.NUDGE_TICKS - 8.0F, PachyRamAnim.NUDGE_TICKS, t));
        float push = w * PachyRamAnim.bell(t, PachyRamAnim.NUDGE_OPEN_TICK - 1.0F, 3.5F);
        float peer = w * PachyRamAnim.sstep(12.0F, 16.0F, t) * (1.0F - PachyRamAnim.sstep(PachyRamAnim.NUDGE_TICKS - 6.0F, PachyRamAnim.NUDGE_TICKS, t));
        m.neck1.xRot += 0.35F * reach + 0.10F * push - 0.25F * peer;
        m.neck2.xRot += 0.08F * reach;
        m.head.xRot += 0.22F * reach - 0.15F * peer;
        m.hips.z -= 1.8F * push;                                // leans in
        m.hips.xRot += 0.05F * push;
        m.tail1.xRot += 0.06F * reach;
        m.head.yRot += 0.10F * peer * (float) Math.sin((t - 12.0F) * 0.5F);
    }

    /** Barging in through the doorway: the lunge off the mark, then head low and ducked, shoulders driving (held). */
    private void barge(float t, float w) {
        PachycephalosaurusModel<?> m = this.m;
        float in = w * PachyRamAnim.sstep(0.0F, 3.0F, t);
        float lunge = w * PachyRamAnim.bell(t, 3.0F, 3.5F);              // (over by BARGE_LUNGE)
        float stride = (float) Math.sin(t * 0.55F);
        // the neck out low and level, ducked under the lintel; the head tipped so the dome leads but the eyes look ahead
        m.neck1.xRot += 0.16F * in + 0.12F * lunge;
        m.neck2.xRot += 0.03F * in;
        m.neck3.xRot -= 0.06F * in;
        m.head.xRot -= 0.10F * in - 0.06F * lunge;
        // the shoulders driving: tipped further forward; the lunge throws the hips forward over the planted feet
        m.hips.xRot += 0.04F * in + 0.05F * lunge;
        m.body.xRot += 0.03F * in;
        m.hips.z -= 1.6F * lunge;
        m.hips.y += 0.4F * lunge;
        // the head bobs with the strides and swings a little, eyes narrowed, a snort with the lunge
        m.neck3.xRot += 0.03F * in * stride;
        m.head.yRot += 0.03F * in * (float) Math.sin(t * 0.27F);
        m.jaw.xRot += 0.10F * lunge;
        m.nostrilL.yScale += 0.25F * lunge;
        m.nostrilR.yScale += 0.25F * lunge;
        // the long tail held out straight and level behind (through the doorway after it)
        m.tail1.xRot -= 0.04F * in;
        m.tail2.xRot += 0.02F * in;
        m.tail3.xRot += 0.01F * in;
        this.squint(0.5F * in);
    }

    // =========================================================================== feet planted

    /** Records the feet (and the hips) as the shared animation left them. */
    private void capture() {
        PachycephalosaurusModel<?> m = this.m;
        this.hipsPitchBefore = m.hips.xRot;
        identity(this.hipsBefore);
        mulPart(this.hipsBefore, m.root());
        mulPart(this.hipsBefore, m.hips);
        footWorld(this.hipsBefore, m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, this.footL);
        footWorld(this.hipsBefore, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, this.footR);
    }

    /** Re-solves both legs so each foot is back where it was (the right one plus the pawing offset). */
    private void plantFeet() {
        PachycephalosaurusModel<?> m = this.m;
        double[] after = this.tmpA;
        identity(after);
        mulPart(after, m.root());
        mulPart(after, m.hips);
        float dPitch = m.hips.xRot - this.hipsPitchBefore;
        this.solveLeg(after, m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, this.footL, 0.0F, 0.0F, dPitch, 0.0F, 0.0F);
        this.solveLeg(after, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, this.footR, this.pawDz, this.pawDy, dPitch,
                this.pawMeta, this.pawToe);
        // how well the planted foot held (harness)
        double[] chk = new double[3];
        footWorld(after, m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, chk);
        float err = (float) Math.sqrt(sq(chk[0] - this.footL[0]) + sq(chk[1] - this.footL[1]) + sq(chk[2] - this.footL[2]));
        if (this.pawDz == 0.0F && this.pawDy == 0.0F) {
            footWorld(after, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, chk);
            err = Math.max(err, (float) Math.sqrt(sq(chk[0] - this.footR[0]) + sq(chk[1] - this.footR[1]) + sq(chk[2] - this.footR[2])));
        }
        this.lastLockError = err;
    }

    /**
     * One leg: the foot's target (model space) into the hips' frame before and after posing, a two-bone solve (thigh,
     * shin) to the ankle with the metatarsus kept at its world angle for both, and the difference added to the shared
     * angles - so with nothing posed nothing changes, and the solve's simplifications cancel out.
     */
    private void solveLeg(double[] hipsAfter, ModelPart thigh, ModelPart shin, ModelPart meta, ModelPart foot, double[] target,
                          float dz, float dy, float dHipsPitch, float metaTilt, float toe) {
        double[] inv = this.tmpB;
        // before: the foot as it was, in the old hips frame
        invert(this.hipsBefore, inv);
        double x0 = inv[0] * target[0] + inv[1] * target[1] + inv[2] * target[2] + inv[3];
        double y0 = inv[4] * target[0] + inv[5] * target[1] + inv[6] * target[2] + inv[7];
        double z0 = inv[8] * target[0] + inv[9] * target[1] + inv[10] * target[2] + inv[11];
        // after: the (possibly moved) foot in the new hips frame
        double tx = target[0], ty = target[1] + dy, tz = target[2] + dz;
        invert(hipsAfter, inv);
        double x1 = inv[0] * tx + inv[1] * ty + inv[2] * tz + inv[3];
        double y1 = inv[4] * tx + inv[5] * ty + inv[6] * tz + inv[7];
        double z1 = inv[8] * tx + inv[9] * ty + inv[10] * tz + inv[11];
        // sideways (the body shifting its weight over one leg): the leg leans to keep the foot where it was
        double lean0 = Math.atan2(x0 - thigh.x, y0 - thigh.y);
        double lean1 = Math.atan2(x1 - thigh.x, y1 - thigh.y);
        thigh.zRot -= (float) (lean1 - lean0);

        float psi0 = thigh.xRot + shin.xRot + meta.xRot;          // the metatarsus' pitch in the hips frame
        float psi1 = psi0 - dHipsPitch + metaTilt;                 // kept at its world angle (plus the pawing tilt)
        double la = Math.hypot(shin.y, shin.z), pa = Math.atan2(shin.z, shin.y);
        double lb = Math.hypot(meta.y, meta.z), pb = Math.atan2(meta.z, meta.y);
        double lc = Math.hypot(foot.y, foot.z), pc = Math.atan2(foot.z, foot.y);
        double bendNow = shin.xRot + pb - pa;
        double sign = bendNow < 0.0D ? -1.0D : 1.0D;
        double[] s0 = solve(thigh.y, thigh.z, y0 - lc * Math.cos(psi0 + pc), z0 - lc * Math.sin(psi0 + pc), la, pa, lb, pb, sign);
        double[] s1 = solve(thigh.y, thigh.z, y1 - lc * Math.cos(psi1 + pc), z1 - lc * Math.sin(psi1 + pc), la, pa, lb, pb, sign);
        float d1 = (float) (s1[0] - s0[0]);
        float d2 = (float) (s1[1] - s0[1]);
        thigh.xRot += d1;
        shin.xRot += d2;
        meta.xRot += (psi1 - psi0) - d1 - d2;
        foot.xRot += toe;
    }

    /** Two-bone solve in the leg's plane (y, z): returns {thigh angle, shin angle} placing the ankle at (dy, dz). */
    private static double[] solve(double ty, double tz, double dy, double dz, double la, double pa, double lb, double pb, double sign) {
        double vy = dy - ty, vz = dz - tz;
        double l = Math.hypot(vy, vz);
        l = Math.max(Math.abs(la - lb) + 1.0E-3D, Math.min(la + lb - 1.0E-3D, l));
        double cosKnee = (la * la + lb * lb - l * l) / (2.0D * la * lb);
        double bend = sign * (Math.PI - Math.acos(Math.max(-1.0D, Math.min(1.0D, cosKnee))));
        double delta = Math.atan2(lb * Math.sin(bend), la + lb * Math.cos(bend));
        double dirA = Math.atan2(vz, vy) - delta;
        double t1 = dirA - pa;
        double t2 = bend + pa - pb;
        return new double[]{t1, t2};
    }

    private static void footWorld(double[] hips, ModelPart thigh, ModelPart shin, ModelPart meta, ModelPart foot, double[] out) {
        double[] m = hips.clone();
        mulPart(m, thigh);
        mulPart(m, shin);
        mulPart(m, meta);
        // the foot's pivot, in the metatarsus' frame
        out[0] = m[0] * foot.x + m[1] * foot.y + m[2] * foot.z + m[3];
        out[1] = m[4] * foot.x + m[5] * foot.y + m[6] * foot.z + m[7];
        out[2] = m[8] * foot.x + m[9] * foot.y + m[10] * foot.z + m[11];
    }

    // =========================================================================== small helpers

    /** Closes the eyelids by {@code amount} (2.25 = shut), never past shut. */
    private void squint(float amount) {
        if (amount <= 0.0F) return;
        this.m.eyelidL.y = Math.min(this.m.eyelidL.y + amount, this.lidRestL + 2.25F);
        this.m.eyelidR.y = Math.min(this.m.eyelidR.y + amount, this.lidRestR + 2.25F);
    }

    /** Periodic Catmull-Rom through keys (u ascending from 0 to 1, last key = first key). */
    static float curve(float[] keys, float u) {
        float[] us = PAW_U;
        int n = us.length - 1;
        int i = 0;
        while (i < n - 1 && u > us[i + 1]) i++;
        float s = (u - us[i]) / (us[i + 1] - us[i]);
        float p0 = keys[(i - 1 + n) % n], p1 = keys[i], p2 = keys[i + 1], p3 = keys[(i + 2) % n];
        float s2 = s * s, s3 = s2 * s;
        return 0.5F * (2.0F * p1 + (-p0 + p2) * s + (2.0F * p0 - 5.0F * p1 + 4.0F * p2 - p3) * s2 + (-p0 + 3.0F * p1 - 3.0F * p2 + p3) * s3);
    }

    private static double sq(double v) {
        return v * v;
    }

    private static void identity(double[] m) {
        java.util.Arrays.fill(m, 0.0D);
        m[0] = m[5] = m[10] = m[15] = 1.0D;
    }

    /** m = m * (translate, rotate Z-Y-X, scale) of the part - as ModelPart.translateAndRotate. */
    private static void mulPart(double[] m, ModelPart p) {
        double cx = Math.cos(p.xRot), sx = Math.sin(p.xRot);
        double cy = Math.cos(p.yRot), sy = Math.sin(p.yRot);
        double cz = Math.cos(p.zRot), sz = Math.sin(p.zRot);
        // R = Rz * Ry * Rx
        double r00 = cz * cy, r01 = cz * sy * sx - sz * cx, r02 = cz * sy * cx + sz * sx;
        double r10 = sz * cy, r11 = sz * sy * sx + cz * cx, r12 = sz * sy * cx - cz * sx;
        double r20 = -sy, r21 = cy * sx, r22 = cy * cx;
        double[] l = {
                r00 * p.xScale, r01 * p.yScale, r02 * p.zScale, p.x,
                r10 * p.xScale, r11 * p.yScale, r12 * p.zScale, p.y,
                r20 * p.xScale, r21 * p.yScale, r22 * p.zScale, p.z,
                0, 0, 0, 1};
        double[] r = new double[16];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                r[i * 4 + j] = m[i * 4] * l[j] + m[i * 4 + 1] * l[4 + j] + m[i * 4 + 2] * l[8 + j] + m[i * 4 + 3] * l[12 + j];
            }
        }
        System.arraycopy(r, 0, m, 0, 16);
    }

    /** Inverse of an affine 4x4 (row-major). */
    private static void invert(double[] m, double[] out) {
        double a = m[0], b = m[1], c = m[2], d = m[4], e = m[5], f = m[6], g = m[8], h = m[9], i = m[10];
        double A = e * i - f * h, B = -(d * i - f * g), C = d * h - e * g;
        double det = a * A + b * B + c * C;
        double k = Math.abs(det) < 1.0E-12D ? 0.0D : 1.0D / det;
        double i00 = A * k, i01 = -(b * i - c * h) * k, i02 = (b * f - c * e) * k;
        double i10 = B * k, i11 = (a * i - c * g) * k, i12 = -(a * f - c * d) * k;
        double i20 = C * k, i21 = -(a * h - b * g) * k, i22 = (a * e - b * d) * k;
        double tx = m[3], ty = m[7], tz = m[11];
        out[0] = i00; out[1] = i01; out[2] = i02; out[3] = -(i00 * tx + i01 * ty + i02 * tz);
        out[4] = i10; out[5] = i11; out[6] = i12; out[7] = -(i10 * tx + i11 * ty + i12 * tz);
        out[8] = i20; out[9] = i21; out[10] = i22; out[11] = -(i20 * tx + i21 * ty + i22 * tz);
        out[12] = 0; out[13] = 0; out[14] = 0; out[15] = 1;
    }
}
