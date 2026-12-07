package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Nothosaurus' own layer over the shared quadruped rig (NothosaurusModel is generated from QuadrupedModel.java.tpl on
 * the Deinosuchus' crocodile frame; this runs after its setupAnim - see NothosaurusRenderer.Posed, and the anim harness
 * NothosaurusHarness). The Deinosuchus' sprawl, made a nothosaur's:
 * <ul>
 *   <li><b>The sprawling walk</b>: the out-turned legs swing a little further than the template's leg IK plans for an
 *       upright leg, the long trunk bends from side to side with every stride, a wave down the tail, the long neck and
 *       head held steady.</li>
 *   <li><b>The galumph</b> (hauling itself over the shore like a seal): the legs splay out, the body sinks toward its
 *       belly by just as much as the splayed legs are shorter - the feet stay put.</li>
 *   <li><b>Hauled out</b> (rest, sleep, basking on the shore): flat on its belly, legs spread out to the sides, the
 *       neck and head raised a little like a seal's, the eyes half closed.</li>
 *   <li><b>Floating at the surface</b>: the body awash, the neck and head held up level, the paddles spread.</li>
 *   <li><b>The bark</b>: neck up, jaws snapping open and shut in short barks.</li>
 *   <li><b>Carrying a fish</b> (fetching it for its owner): jaws just parted round it, the head carried high.</li>
 *   <li><b>The hiss</b> and <b>the grip</b> (a fish or a foe in its needle-toothed jaws: the head jerking).</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class NothosaurusPoser {
    /** Extra swing of the out-turned upper legs (fore and hind) so the feet cover the ground the IK planned. */
    public static final float SWING_GAIN_HIND = 1.06F, SWING_GAIN_FORE = 1.06F;
    /** Strides per animation cycle (the geometry's RIG cadence). */
    private static final float CADENCE = 4.0F;
    /** The geometry: how far the thighs / upper arms are turned out (radians from the vertical), and their lengths. */
    private static final float SPLAY_H = 0.62F, SPLAY_F = 0.58F, THIGH = 5.75F, UPPER = 4.25F, SPAN = 34.0F;
    /** The belly crawl: how much further the legs splay out (radians). */
    private static final float CRAWL_SPREAD = 0.35F;
    /** How far the legs are spread out sideways when it lies flat (radians). */
    private static final float SPREAD = 0.4F;
    /** Lying down: how much less than the shared rig's drop the hips go down (the belly rests on the ground). */
    private static final float LIE_LIFT = 2.8F;
    private static final float PI = Mth.PI;

    private final NothosaurusModel<?> m;
    private final ModelPart[] tail;
    private final float thighRestL, thighRestR, upperRestL, upperRestR;
    /** Bone lengths in each leg's plane (thigh, shin; upper arm, forearm), from the baked model's joint offsets. */
    private final float hindL1, hindL2, foreL1, foreL2;

    public NothosaurusPoser(NothosaurusModel<?> m) {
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
     * @param floating 0..1 floating at the surface, the neck and head up
     * @param bask    0..1 hauled out, basking on the shore
     * @param bark    0..1 barking
     * @param carry   0..1 carrying a fish in its jaws
     * @param crawl   0..1 the galumph / belly slide
     */
    public void pose(IndominusAnimState a, float pt, float age, float dying, float floating, float bask, float bark, float carry,
                     float crawl) {
        float life = 1.0F - IndominusAnimState.sstep(0.1F, 0.6F, dying);
        float down = Math.max(a.stateWeight(IndominusState.SLEEP, pt), Math.max(a.stateWeight(IndominusState.REST, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = a.swim.get(pt);
        float step = Math.max(a.move.get(pt), a.turnStep.get(pt)) * life * (1.0F - down) * (1.0F - swim);
        if (down < 0.01F) {                                 // (short legs: the shared stride's lift must not fold them up)
            NothosaurusModel<?> m = this.m;
            limitFold(m.leftUpperArm, m.leftForearm, m.leftHand, this.foreL1, this.foreL2, false);
            limitFold(m.rightUpperArm, m.rightForearm, m.rightHand, this.foreL1, this.foreL2, false);
            limitFold(m.leftThigh, m.leftShin, m.leftMeta, this.hindL1, this.hindL2, true);
            limitFold(m.rightThigh, m.rightShin, m.rightMeta, this.hindL1, this.hindL2, true);
        }
        this.sprawl(step);
        if (down > 0.0F) this.lieFlat(down * life);
        this.spine(a, pt, step);
        this.m.tail1.xRot += 0.035F * life * (1.0F - down);  // the tail carried just clear of the ground as it walks
        float c = IndominusAnimState.smooth(Mth.clamp(crawl, 0.0F, 1.0F)) * life * (1.0F - down) * (1.0F - swim) * (1.0F - 0.75F * step);
        if (c > 0.0F) this.crawl(c);
        float stalk = IndominusAnimState.smooth(Mth.clamp(a.stalk.get(pt), 0.0F, 1.0F)) * life * (1.0F - down);
        if (stalk > 0.0F) this.stalk(stalk);
        float fl = IndominusAnimState.smooth(Mth.clamp(floating, 0.0F, 1.0F)) * life;
        if (fl > 0.0F) this.floatUp(fl, age);
        float b = IndominusAnimState.smooth(Mth.clamp(bask, 0.0F, 1.0F)) * life;
        if (b > 0.0F) this.bask(b, age);
        float bk = Mth.clamp(bark, 0.0F, 1.0F) * life;
        if (bk > 0.0F) this.bark(bk, age);
        this.hiss(a, pt, age, life);
        float hold = Mth.clamp(a.hold.get(pt), 0.0F, 1.0F) * life;
        if (hold > 0.0F) this.hold(hold, age);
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
     * Lying down (rest, sleep, basking): the shared pose folds the legs under the belly as an upright animal
     * does; a nothosaur lies flat with its legs spread out to the sides - most of the fold is undone, the upper bones
     * lifted out level with the belly, the shins and forearms reaching down beside it.
     */
    private void lieFlat(float d) {
        NothosaurusModel<?> m = this.m;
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

    /** The lizard's walk: the trunk bends from side to side, the long neck and head held steady, a wave down the tail. */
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
     * The galumph / belly slide: the thighs and upper arms turn out further (and the shins and forearms back the other way, so
     * they still come straight down); the body sinks by exactly what the splayed legs lose in height - the hips by the
     * thigh's, the shoulders by the upper arm's (the trunk pitched to match) - so the feet stay on the ground.
     */
    private void crawl(float c) {
        NothosaurusModel<?> m = this.m;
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

    /** Stalking fish in the shallows: head low and level, the tail flat. */
    private void stalk(float k) {
        this.m.neck1.xRot += 0.08F * k;
        this.m.head.xRot -= 0.06F * k;
        this.m.tail1.xRot += 0.01F * k;
    }

    /** Floating at the surface: the body awash, the neck and head held up level, the paddles spread and sculling. */
    private void floatUp(float l, float age) {
        NothosaurusModel<?> m = this.m;
        m.hips.y += 1.5F * l;                               // the body a little under the surface ...
        m.neck1.xRot -= 0.25F * l;                          // ... the long neck raised
        m.head.xRot += 0.2F * l;                            // the head level
        float scull = Mth.sin(age * 0.15F) * 0.12F * l;
        m.leftUpperArm.zRot -= 0.35F * l + scull;           // the fore paddles out, sculling
        m.rightUpperArm.zRot += 0.35F * l + scull;
        m.leftThigh.zRot -= 0.3F * l;
        m.rightThigh.zRot += 0.3F * l;
        m.leftThigh.xRot += 0.35F * l;                      // (the hind legs trailing back)
        m.rightThigh.xRot += 0.35F * l;
    }

    /** Hauled out on the shore, basking like a seal: flat, the neck and head lifted a little, the eyes half closed. */
    private void bask(float b, float age) {
        this.m.neck1.xRot -= (0.22F + 0.02F * Mth.sin(age * 0.04F)) * b;
        this.m.head.xRot += 0.12F * b;
        this.m.jaw.xRot *= 1.0F - 0.8F * b;
        this.m.shutEyes(0.5F * b);
    }

    /** The bark: neck up, the jaws snapping open and shut. */
    private void bark(float b, float age) {
        NothosaurusModel<?> m = this.m;
        m.neck1.xRot -= 0.25F * b;
        m.head.xRot -= 0.1F * b;
        m.jaw.xRot += (0.2F + 0.25F * Math.max(0.0F, Mth.sin(age * 1.3F))) * b;
        m.ribcage.yScale += 0.04F * b;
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

    /** A fish (or a foe) gripped in its needle-toothed jaws: clamped on it, the head jerking from side to side. */
    private void hold(float h, float age) {
        this.m.jaw.xRot = this.m.jaw.xRot * (1.0F - h) + 0.22F * h;
        this.m.head.yRot += Mth.sin(age * 0.5F) * 0.1F * h;
        this.m.neck1.yRot += Mth.sin(age * 0.5F - 0.6F) * 0.06F * h;
        this.m.neck1.xRot -= 0.05F * h;
    }

    /** Carrying a fish: the jaws just parted round it, the head carried a little higher. */
    private void carry(float c) {
        this.m.jaw.xRot = this.m.jaw.xRot * (1.0F - c) + 0.12F * c;
        this.m.neck1.xRot -= 0.08F * c;
    }
}
