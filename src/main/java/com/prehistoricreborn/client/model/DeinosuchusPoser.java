package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Deinosuchus' own layer over the shared quadruped rig (DeinosuchusModel is generated from QuadrupedModel.java.tpl;
 * this runs after its setupAnim - see DeinosuchusRenderer.Posed, and the anim harness DeinosuchusHarness). A crocodilian:
 * <ul>
 *   <li><b>The high walk</b>: the semi-erect legs turned out from the body (the geometry) swing a little further than
 *       the template's leg IK plans for an upright leg ({@link #SWING_GAIN_HIND} / {@link #SWING_GAIN_FORE}, calibrated
 *       with the harness' foot-slide test), the trunk bends from side to side with every stride, a wave down the tail,
 *       the long head held steady.</li>
 *   <li><b>The belly crawl</b> (sliding down a bank into the water, creeping up to lie in wait): the legs splay out
 *       wider, the body sinks toward its belly by just as much as the splayed legs are shorter - the feet stay put
 *       (fully while it creeps or stops; a quarter of it at a walking stride).</li>
 *   <li><b>Lying down</b> (rest, sleep, the nest, basking): flat on its belly, legs spread out to the sides.</li>
 *   <li><b>Basking</b>: the jaws AGAPE (to cool), the head a little raised, the eyes half closed.</li>
 *   <li><b>Lying in wait in the water</b>: the body sunk below the surface, the head level with only the eyes and the
 *       nostrils out, the legs spread and still, the tail barely moving.</li>
 *   <li><b>The bellow</b>: the back sinks and arches, head and tail lifted clear of the water, a shiver through the body
 *       (the infrasound); the jaws snap shut at the end (the slap - the hiss/roar actions open them).</li>
 *   <li><b>The jaw hold</b> (prey in its jaws: the shared hold weight): jaws clamped on it, the head jerking side to
 *       side; in the <b>DEATH ROLL</b> the legs fold in against the flanks (the renderer spins the body).</li>
 *   <li><b>Carrying a hatchling</b>: jaws just parted, the head carried a little higher.</li>
 *   <li><b>The hiss</b> (threat, the hiss action): jaws wide, the body raised and puffed up.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class DeinosuchusPoser {
    /** Extra swing of the out-turned upper legs (fore and hind) so the feet cover the ground the IK planned. */
    public static final float SWING_GAIN_HIND = 1.06F, SWING_GAIN_FORE = 1.06F;
    /** Strides per animation cycle (the geometry's RIG cadence). */
    private static final float CADENCE = 3.2F;
    /** The geometry: how far the thighs / upper arms are turned out (radians from the vertical), and their lengths. */
    private static final float SPLAY_H = 0.62F, SPLAY_F = 0.58F, THIGH = 7.25F, UPPER = 5.0F, SPAN = 42.0F;
    /** The belly crawl: how much further the legs splay out (radians). */
    private static final float CRAWL_SPREAD = 0.45F;
    /** How far the legs are spread out sideways when it lies flat (radians). */
    private static final float SPREAD = 0.4F;
    /** Lying down: how much less than the shared rig's drop the hips go down (the belly rests on the ground). */
    private static final float LIE_LIFT = 3.6F;
    private static final float PI = Mth.PI;

    private final DeinosuchusModel<?> m;
    private final ModelPart[] tail;
    private final float thighRestL, thighRestR, upperRestL, upperRestR;
    /** Bone lengths in each leg's plane (thigh, shin; upper arm, forearm), from the baked model's joint offsets. */
    private final float hindL1, hindL2, foreL1, foreL2;

    public DeinosuchusPoser(DeinosuchusModel<?> m) {
        this.m = m;
        this.tail = new ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8, m.tail9, m.tail10};
        // (built with the freshly baked model: its parts are still in their rest pose)
        this.thighRestL = m.leftThigh.xRot;
        this.thighRestR = m.rightThigh.xRot;
        this.upperRestL = m.leftUpperArm.xRot;
        this.upperRestR = m.rightUpperArm.xRot;
        this.hindL1 = (float) Math.hypot(m.leftShin.y, m.leftShin.z);
        this.hindL2 = (float) Math.hypot(m.leftMeta.y, m.leftMeta.z);
        this.foreL1 = (float) Math.hypot(m.leftForearm.y, m.leftForearm.z);
        this.foreL2 = (float) Math.hypot(m.leftHand.y, m.leftHand.z);
    }

    /**
     * @param a       the animal's animation state
     * @param pt      partial tick
     * @param age     ageInTicks
     * @param dying   0..1 how far into its death (the death collapse is the template's)
     * @param lurk    0..1 lying in wait in the water, only the eyes out
     * @param bask    0..1 basking, jaws agape
     * @param bellow  0..1 bellowing
     * @param roll    0..1 in a death roll (legs tucked)
     * @param carry   0..1 carrying a hatchling in its jaws
     * @param crawl   0..1 the belly crawl
     */
    public void pose(IndominusAnimState a, float pt, float age, float dying, float lurk, float bask, float bellow, float roll,
                     float carry, float crawl) {
        float life = 1.0F - IndominusAnimState.sstep(0.1F, 0.6F, dying);
        float down = Math.max(a.stateWeight(IndominusState.SLEEP, pt), Math.max(a.stateWeight(IndominusState.REST, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = a.swim.get(pt);
        float step = Math.max(a.move.get(pt), a.turnStep.get(pt)) * life * (1.0F - down) * (1.0F - swim);
        if (down < 0.01F) {                                 // (short legs: the shared stride's lift must not fold them up)
            DeinosuchusModel<?> m = this.m;
            limitFold(m.leftUpperArm, m.leftForearm, m.leftHand, this.foreL1, this.foreL2, false);
            limitFold(m.rightUpperArm, m.rightForearm, m.rightHand, this.foreL1, this.foreL2, false);
            limitFold(m.leftThigh, m.leftShin, m.leftMeta, this.hindL1, this.hindL2, true);
            limitFold(m.rightThigh, m.rightShin, m.rightMeta, this.hindL1, this.hindL2, true);
        }
        this.sprawl(step);
        if (down > 0.0F) this.lieFlat(down * life);
        this.spine(a, pt, step);
        this.m.tail1.xRot += 0.035F * life * (1.0F - down);  // the tail carried just clear of the ground as it walks
        // (the full sprawl when it creeps or lies still; a quarter of it at a walking stride, where the shared leg
        // solver - which works in an upright leg's plane - can no longer keep the splayed feet on the ground)
        float c = IndominusAnimState.smooth(Mth.clamp(crawl, 0.0F, 1.0F)) * life * (1.0F - down) * (1.0F - swim) * (1.0F - 0.75F * step);
        if (c > 0.0F) this.crawl(c);
        float stalk = IndominusAnimState.smooth(Mth.clamp(a.stalk.get(pt), 0.0F, 1.0F)) * life * (1.0F - down);
        if (stalk > 0.0F) this.stalk(stalk);
        float l = IndominusAnimState.smooth(Mth.clamp(lurk, 0.0F, 1.0F)) * life;
        if (l > 0.0F) this.lurk(l, age);
        float b = IndominusAnimState.smooth(Mth.clamp(bask, 0.0F, 1.0F)) * life;
        if (b > 0.0F) this.bask(b, age);
        float bw = IndominusAnimState.smooth(Mth.clamp(bellow, 0.0F, 1.0F)) * life;
        if (bw > 0.0F) this.bellow(bw, age);
        this.hiss(a, pt, age, life);
        float hold = Mth.clamp(a.hold.get(pt), 0.0F, 1.0F) * life;
        if (hold > 0.0F) this.hold(hold, age);
        float r = IndominusAnimState.smooth(Mth.clamp(roll, 0.0F, 1.0F)) * life;
        if (r > 0.0F) this.tuck(r);
        float cr = IndominusAnimState.smooth(Mth.clamp(carry, 0.0F, 1.0F)) * life;
        if (cr > 0.0F) this.carry(cr);
        this.m.jaw.xRot = Mth.clamp(this.m.jaw.xRot, -0.1F, 1.0F);
    }

    /** The shortest a leg may be folded to, as a share of its bones' total length. */
    private static final float MIN_REACH = 0.6F;

    /**
     * The shared stride lifts every foot by the same model units: on these short legs a running stride (or a charge)
     * would ask a fore foot to come up nearly to the shoulder, and the two-bone solver folds the elbow right back on
     * itself (the forearm flips over). Here the wrist is kept at least {@link #MIN_REACH} of the leg's length from the
     * shoulder and never above a third of it below the joint, in the same fore-and-aft direction (the stride's reach is
     * kept, only the lift is cut), re-solved with the same knee /
     * elbow bend, and the end segment (hand / metatarsus) keeps its absolute angle.
     */
    static void limitFold(ModelPart a, ModelPart b, ModelPart end, float l1, float l2, boolean kneeForward) {
        float t1 = a.xRot, t2 = b.xRot;
        float ty = l1 * Mth.cos(t1) + l2 * Mth.cos(t1 + t2);
        float tz = l1 * Mth.sin(t1) + l2 * Mth.sin(t1 + t2);
        float d = (float) Math.sqrt(ty * ty + tz * tz);
        float min = (l1 + l2) * MIN_REACH, low = (l1 + l2) * 0.35F;
        if (d >= min && ty >= low) return;
        ty = Math.max(ty, low);                             // never reaching up past the shoulder / hip
        float phi = (float) Math.atan2(tz, ty);
        float r = Mth.clamp((float) Math.sqrt(ty * ty + tz * tz), min, (l1 + l2) * 0.999F);
        float cy = r * Mth.cos(phi), cz = r * Mth.sin(phi);
        float alpha = (float) Math.acos(Mth.clamp((l1 * l1 + r * r - l2 * l2) / (2.0F * l1 * r), -1.0F, 1.0F));
        float n1 = kneeForward ? phi - alpha : phi + alpha;
        float n2 = Mth.wrapDegrees(((float) Math.atan2(cz - l1 * Mth.sin(n1), cy - l1 * Mth.cos(n1)) - n1) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        float before = t1 + t2;
        a.xRot = n1;
        b.xRot = n2;
        end.xRot -= (n1 + n2) - before;
    }

    /** The out-turned upper legs swing a little further than the IK planned (see SWING_GAIN). */
    private void sprawl(float step) {
        if (step <= 0.0F) return;
        float kh = (SWING_GAIN_HIND - 1.0F) * step, kf = (SWING_GAIN_FORE - 1.0F) * step;
        this.m.leftThigh.xRot += (this.m.leftThigh.xRot - this.thighRestL) * kh;
        this.m.rightThigh.xRot += (this.m.rightThigh.xRot - this.thighRestR) * kh;
        this.m.leftUpperArm.xRot += (this.m.leftUpperArm.xRot - this.upperRestL) * kf;
        this.m.rightUpperArm.xRot += (this.m.rightUpperArm.xRot - this.upperRestR) * kf;
    }

    /**
     * Lying down (rest, sleep, the nest, basking): the shared pose folds the legs under the belly as an upright animal
     * does; a crocodile lies flat with its legs spread out to the sides - most of the fold is undone, the upper bones
     * lifted out level with the belly, the shins and forearms reaching down beside it.
     */
    private void lieFlat(float d) {
        DeinosuchusModel<?> m = this.m;
        m.leftThigh.xRot += 0.6F * d;
        m.rightThigh.xRot += 0.6F * d;
        m.leftShin.xRot -= 1.35F * d;
        m.rightShin.xRot -= 1.35F * d;
        m.leftMeta.xRot += 0.45F * d;
        m.rightMeta.xRot += 0.45F * d;
        m.leftFoot.xRot += 0.3F * d;
        m.rightFoot.xRot += 0.3F * d;
        m.leftUpperArm.xRot -= 0.5F * d;
        m.rightUpperArm.xRot -= 0.5F * d;
        m.leftForearm.xRot += 1.5F * d;
        m.rightForearm.xRot += 1.5F * d;
        m.leftHand.xRot -= 0.8F * d;
        m.rightHand.xRot -= 0.8F * d;
        m.leftThigh.zRot -= SPREAD * d;
        m.rightThigh.zRot += SPREAD * d;
        m.leftShin.zRot += SPREAD * 0.6F * d;
        m.rightShin.zRot -= SPREAD * 0.6F * d;
        m.leftUpperArm.zRot -= SPREAD * d;
        m.rightUpperArm.zRot += SPREAD * d;
        m.leftForearm.zRot += SPREAD * 0.6F * d;
        m.rightForearm.zRot -= SPREAD * 0.6F * d;
        m.hips.y -= LIE_LIFT * d;                           // (the shared drop is for a deeper body: the belly just touches)
        m.tail1.xRot -= 0.26F * d;                          // the tail laid out flat on the ground
        m.neck1.xRot += 0.08F * d;                          // the chin down on the ground
    }

    /** The lizard's walk: the trunk bends from side to side, the long head held steady, a wave down the tail. */
    private void spine(IndominusAnimState a, float pt, float step) {
        float ph = a.phase(pt) * CADENCE;
        float trot = Math.max(a.trot.get(pt), a.run.get(pt));
        float amp = (0.05F + 0.04F * trot) * step;
        float s = Mth.sin(ph);
        this.m.hips.yRot += 0.45F * amp * s;
        this.m.body.yRot -= amp * s;
        this.m.neck1.yRot += 0.6F * amp * s;
        this.m.head.yRot += 0.3F * amp * s;
        this.m.body.zRot += 0.12F * amp * Mth.cos(ph);
        float w = amp * 1.2F;
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].yRot += w * Mth.sin(ph - 0.5F * (i + 1)) * (0.4F + 0.6F * i / this.tail.length);
        }
    }

    /**
     * The belly crawl: the thighs and upper arms turn out further (and the shins and forearms back the other way, so
     * they still come straight down); the body sinks by exactly what the splayed legs lose in height - the hips by the
     * thigh's, the shoulders by the upper arm's (the trunk pitched to match) - so the feet stay on the ground.
     */
    private void crawl(float c) {
        DeinosuchusModel<?> m = this.m;
        float d = CRAWL_SPREAD * c;
        m.leftThigh.zRot -= d;
        m.rightThigh.zRot += d;
        m.leftShin.zRot += d;
        m.rightShin.zRot -= d;
        m.leftUpperArm.zRot -= d;
        m.rightUpperArm.zRot += d;
        m.leftForearm.zRot += d;
        m.rightForearm.zRot -= d;
        float dropH = THIGH * (Mth.cos(SPLAY_H) - Mth.cos(SPLAY_H + d));
        float dropF = UPPER * (Mth.cos(SPLAY_F) - Mth.cos(SPLAY_F + d));
        m.hips.y += dropH;
        m.body.xRot -= (dropH - dropF) / SPAN;              // (the shoulders sink less: the front comes up to match)
        m.neck1.xRot += 0.06F * c;                          // the head low along the ground
        m.tail1.xRot += 0.05F * c;                          // the tail carried level (the hips are lower)
    }

    /** Stalking toward the water's edge: head low and level, the tail flat. */
    private void stalk(float k) {
        this.m.neck1.xRot += 0.08F * k;
        this.m.head.xRot -= 0.06F * k;
        this.m.tail1.xRot += 0.01F * k;
    }

    /** Lying in wait in the water: the body sunk, the head level with only the eyes and nostrils out, the legs spread. */
    private void lurk(float l, float age) {
        DeinosuchusModel<?> m = this.m;
        m.hips.y += 2.5F * l;                               // the body under the surface ...
        m.neck1.y -= 2.5F * l;                              // ... the head where it was: the eyes just out
        m.neck1.xRot *= 1.0F - 0.7F * l;                    // level
        m.head.xRot *= 1.0F - 0.7F * l;
        m.leftUpperArm.zRot -= 0.35F * l;                   // the legs spread wide and still, floating
        m.rightUpperArm.zRot += 0.35F * l;
        m.leftThigh.zRot -= 0.3F * l;
        m.rightThigh.zRot += 0.3F * l;
        m.leftThigh.xRot += 0.35F * l;                      // (the hind legs trailing back)
        m.rightThigh.xRot += 0.35F * l;
        m.jaw.xRot *= 1.0F - 0.8F * l;                      // the jaws shut
        for (int i = 0; i < this.tail.length; i++) {        // the tail barely moving
            this.tail[i].yRot = this.tail[i].yRot * (1.0F - 0.7F * l) + Mth.sin(age * 0.03F - 0.4F * i) * 0.01F * l;
        }
    }

    /** Basking: the jaws AGAPE, the head a little raised, the eyes half closed. */
    private void bask(float b, float age) {
        float gape = (0.5F + 0.02F * Mth.sin(age * 0.04F)) * b;
        this.m.jaw.xRot += gape;                            // the lower jaw stays on the ground ...
        this.m.head.xRot -= gape;                           // ... the skull tips up: the jaws agape
        this.m.neck1.xRot += 0.04F * b;
        this.m.eyelidL.y += 0.6F * b;
        this.m.eyelidR.y += 0.6F * b;
    }

    /** The bellow: the back sinks and arches, head and tail lifted clear of the water, a shiver through it. */
    private void bellow(float b, float age) {
        DeinosuchusModel<?> m = this.m;
        m.hips.y += 1.0F * b;
        m.body.xRot += 0.04F * b;                           // the middle of the back sags ...
        m.neck1.xRot -= 0.22F * b;                          // ... head up
        m.head.xRot -= 0.1F * b;
        m.tail1.xRot += 0.16F * b;                          // tail up
        m.tail2.xRot += 0.05F * b;
        m.jaw.xRot *= 1.0F - b;                             // jaws shut: it bellows with its mouth closed
        float shiver = Mth.sin(age * 3.1F) * 0.012F * b;    // the infrasound
        m.body.zRot += shiver;
        m.hips.zRot -= shiver * 0.6F;
        m.ribcage.yScale += 0.06F * b;                      // the lungs filled
    }

    /** The hiss (the hiss / threat): jaws wide, the body raised and puffed. */
    private void hiss(IndominusAnimState a, float pt, float age, float life) {
        float threat = a.stateWeight(IndominusState.THREAT, pt) * life;
        this.m.head.xRot -= 0.22F * threat;                 // (no horns to point: the shared threat's lowered head comes up)
        this.m.neck1.xRot -= 0.04F * threat;
        float h = threat * 0.7F;
        float t;
        if ((t = a.action(IndominusAction.HISS, pt)) >= 0.0F) h = Math.max(h, Mth.sin(t * PI));
        if ((t = a.action(IndominusAction.STARTLE, pt)) >= 0.0F) h = Math.max(h, 0.7F * Mth.sin(t * PI));
        h *= life;
        if (h <= 0.0F) return;
        this.m.jaw.xRot += 0.45F * h;
        this.m.head.xRot -= 0.3F * h;                       // the skull tips up as the jaws open: the lower jaw stays clear of the ground
        this.m.ribcage.xScale += 0.06F * h;                // inflated with air
        this.m.ribcage.yScale += 0.08F * h;
        this.m.tail1.yRot += Mth.sin(age * 0.2F) * 0.06F * h;
    }

    /** Prey held in its jaws: clamped on it, the head jerking from side to side. */
    private void hold(float h, float age) {
        this.m.jaw.xRot = this.m.jaw.xRot * (1.0F - h) + 0.22F * h;
        this.m.head.yRot += Mth.sin(age * 0.5F) * 0.1F * h;
        this.m.neck1.yRot += Mth.sin(age * 0.5F - 0.6F) * 0.06F * h;
        this.m.neck1.xRot -= 0.05F * h;
    }

    /** The death roll: the legs folded in along the flanks (the renderer spins the body about its long axis). */
    private void tuck(float r) {
        DeinosuchusModel<?> m = this.m;
        m.leftThigh.xRot += 0.9F * r;
        m.rightThigh.xRot += 0.9F * r;
        m.leftThigh.zRot += 0.35F * r;
        m.rightThigh.zRot -= 0.35F * r;
        m.leftUpperArm.xRot += 0.8F * r;
        m.rightUpperArm.xRot += 0.8F * r;
        m.leftUpperArm.zRot += 0.3F * r;
        m.rightUpperArm.zRot -= 0.3F * r;
        m.leftForearm.xRot -= 0.5F * r;
        m.rightForearm.xRot -= 0.5F * r;
        for (ModelPart t : this.tail) t.yRot *= 1.0F - 0.6F * r;      // the tail held straight to spin
    }

    /** Carrying a hatchling: the jaws just parted, the head carried a little higher. */
    private void carry(float c) {
        this.m.jaw.xRot = this.m.jaw.xRot * (1.0F - c) + 0.12F * c;
        this.m.neck1.xRot -= 0.08F * c;
    }
}
