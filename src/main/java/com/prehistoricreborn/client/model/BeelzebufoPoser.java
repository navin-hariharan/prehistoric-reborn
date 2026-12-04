package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.BeelzebufoHop;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The devil frog's own body plan, layered over the shared QUADRUPED rig's animation (BeelzebufoModel is generated from
 * QuadrupedModel.java.tpl; this runs after its setupAnim - see BeelzebufoRenderer.Posed and the anim harness's
 * BeelzebufoHarness). The shared rig gives the slow crawl on all fours, the head look, the breathing, the blinks and the
 * death; on top of it:
 * <ul>
 *   <li><b>The hop</b> ({@link BeelzebufoHop}): faster than a crawl it hops - lands on its fore feet, squats, kicks off
 *       with both hind legs together and flies, the legs trailing straight out behind, then tucks them and reaches for the
 *       next landing. While the feet are down they are PLANTED (two-bone IK on every leg: they slide back under it exactly
 *       as far as it moves on).</li>
 *   <li><b>The frog kick</b> in the water: both hind legs drive back together, the arms folded back along the flanks;
 *       a tadpole sculls with its tail.</li>
 *   <li><b>Buried</b> (lying in wait, Beelzebufo#isBuried): sunk into the mud up to its eyes, only the top of its head
 *       and the bulging eyes showing; with the LURE (hungry) a hind foot is raised to the surface and its long toes
 *       wriggle like a worm (the pedal luring of the horned frogs).</li>
 *   <li><b>The tongue</b> (GRAB): the mouth opens, the broad sticky tongue shoots out and is reeled back in; the gulp
 *       after it - the eyes pulled down into the head to push the food down (a frog swallows with its eyes).</li>
 *   <li><b>The gulp bite</b> (BITE): the whole head gapes (the Pac-Man mouth hinged far back) and the body throws itself
 *       forward; <b>the leap strike</b> (POUNCE): the legs trail out behind, the mouth wide open.</li>
 *   <li><b>The threat</b> (Beelzebufo#inflateBlend, HISS): it gulps air and PUFFS UP, rises tall on its legs, gapes and
 *       screams.</li>
 *   <li><b>The call</b> (ROAR: the long-distance call; CHIRP: a croak): the throat balloons out and the flanks pump - with
 *       the mouth shut, as frogs call; the buccal pumping of the throat at rest.</li>
 *   <li><b>Resting</b>: flattened onto its belly (the shared rig's lying-down is undone: a frog has no knees to fold).</li>
 *   <li><b>The tadpole</b>: a hatchling has no legs and a deep finned tail; the legs grow out and the tail shrinks away
 *       through the froglet stage (Beelzebufo#tadpoleBlend, #tailBlend). On the adult the tail is folded away inside
 *       the rump.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it against the real model.
 */
public final class BeelzebufoPoser {
    /** How far it sinks into the mud, buried (model units): up to its eyes. */
    public static final float BURY = 16.0F;
    /** The hop's flight: where the ankle goes relative to its rest spot {back, up} (model units) and the tarsus' angle from
     *  straight down (+ = trailing back): kicked out behind, then folded up tight under the body. */
    private static final float REST_TARSUS = -1.35F;
    private static final float[] KICK = {14.0F, 2.5F, 1.0F, 2.8F}, TUCK = {1.75F, 3.5F, -0.4F, 0.3F};
    /** The tarsus' and the foot's length (model units: the geometry's). */
    private static final float TARSUS_LEN = 6.5F, FOOT_LEN = 6.5F;
    /** The share of a hop's touch-down after which the fore feet are lifted (the kick-off is on the hind feet). */
    private static final float FORE_OFF = 0.55F;
    /** How far the body sinks to lie flat (model units). */
    private static final float LIE = 1.75F;
    /** The shared rig's lying-down drop (QuadrupedModel: HIND_PX * 0.5). */
    private static final float RIG_LIE_DROP = 7.75F * 0.5F;

    /** What the entity tells the poser each frame (all 0..1 unless noted). */
    public static final class In {
        /** The hop cycle (one per hop, counting up), the own ground speed (own blocks per tick) and the blend into the
         *  hop (BeelzebufoHop.State). */
        public float hopPhase, speed, hop;
        public float buried, lure, inflate;
        /** 1 = a legless tadpole .. 0 = legs grown; the tadpole's tail: 1 = full .. 0 = gone. */
        public float tadpole, tail;

        public In clear() {
            hopPhase = speed = hop = buried = lure = inflate = tadpole = tail = 0.0F;
            return this;
        }
    }

    private final BeelzebufoModel<?> m;
    private final float hipsY0, body0;
    /** How far in front of the trunk's pivot the shoulders are (model units): tipping the trunk by a lowers them by ~ lever * a. */
    private final float shoulderLever;
    /** The hip joint's height above the ground and the ankle's depth below it, at rest (model units). */
    private final float hipH0, ankleDrop0;
    /** The legs' rest angles (the shared rig's fast crawl can wind a joint a full turn round: brought back within half a turn). */
    private final ModelPart[] legs;
    private final float[] legs0;
    /** Rest angles: thigh, shin, meta, foot / upper arm, forearm, hand. */
    private final float thigh0, shin0, meta0, foot0, upper0, fore0, hand0;
    /** Segment lengths (hip-knee, knee-ankle / shoulder-elbow, elbow-wrist). */
    private final float h1, h2, f1, f2;
    /** The rest pitch of the fore legs' frame (the body's rest pitch). */
    private final float forePitch;
    private final ModelPart[] toesL;
    private final float tail1z0;

    public BeelzebufoPoser(BeelzebufoModel<?> m) {
        this.m = m;
        this.hipsY0 = m.hips.y;
        this.body0 = m.body.xRot;
        this.shoulderLever = Math.max(4.0F, -m.leftUpperArm.z);
        this.legs = new ModelPart[] {m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.rightUpperArm, m.rightForearm, m.rightHand};
        this.legs0 = new float[this.legs.length];
        for (int i = 0; i < this.legs.length; i++) this.legs0[i] = this.legs[i].xRot;
        this.thigh0 = m.leftThigh.xRot;
        this.shin0 = m.leftShin.xRot;
        this.meta0 = m.leftMeta.xRot;
        this.foot0 = m.leftFoot.xRot;
        this.upper0 = m.leftUpperArm.xRot;
        this.fore0 = m.leftForearm.xRot;
        this.hand0 = m.leftHand.xRot;
        this.h1 = (float) Math.hypot(m.leftShin.y, m.leftShin.z);
        this.h2 = (float) Math.hypot(m.leftMeta.y, m.leftMeta.z);
        this.f1 = (float) Math.hypot(m.leftForearm.y, m.leftForearm.z);
        this.f2 = (float) Math.hypot(m.leftHand.y, m.leftHand.z);
        this.forePitch = m.hips.xRot + m.body.xRot;
        this.toesL = new ModelPart[] {m.leftFoot.getChild("leftToe0"), m.leftFoot.getChild("leftToe1"), m.leftFoot.getChild("leftToe2"),
                m.leftFoot.getChild("leftToe3")};
        this.tail1z0 = m.tail1.z;
        this.hipH0 = -(m.hips.y + m.leftThigh.y);
        this.ankleDrop0 = this.h1 * Mth.cos(this.thigh0) + this.h2 * Mth.cos(this.thigh0 + this.shin0);
    }

    /**
     * @param a    the animation state (the gait, the states, the actions, the swim)
     * @param pt   partial tick
     * @param age  ageInTicks (the rhythms)
     * @param life 1 alive .. 0 dead (the death collapse owns the body)
     * @param in   the frog's own state this frame
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, In in) {
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        for (int i = 0; i < this.legs.length; i++) this.legs[i].xRot = wrapNear(this.legs[i].xRot, this.legs0[i]);
        this.undoLieDown(a, pt, life);
        float t;
        if ((t = a.action(IndominusAction.ROAR, pt)) >= 0.0F) this.undoBellow(t, life);
        float buried = IndominusAnimState.smooth(Mth.clamp(in.buried, 0.0F, 1.0F)) * life;
        float tad = Mth.clamp(in.tadpole, 0.0F, 1.0F);
        // ---- the hop (not in the water, buried or as a legless tadpole)
        float hop = IndominusAnimState.smooth(Mth.clamp(in.hop, 0.0F, 1.0F)) * (1.0F - swim) * (1.0F - a.climb.get(pt)) * (1.0F - buried)
                * (1.0F - tad) * life;
        if (hop > 0.001F) this.hop(in, hop);
        // ---- the frog kick
        if (swim > 0.001F) this.swim(a, pt, age, swim * life, tad);
        // ---- buried in the mud, the lure
        if (buried > 0.001F) this.buried(buried, Mth.clamp(in.lure, 0.0F, 1.0F) * buried, age);
        // ---- the threat: puffed up
        float inflate = IndominusAnimState.smooth(Mth.clamp(in.inflate, 0.0F, 1.0F)) * life * (1.0F - buried);
        if (inflate > 0.001F) this.inflate(inflate, age);
        // ---- its own actions
        if ((t = a.action(IndominusAction.GRAB, pt)) >= 0.0F) this.tongue(t, life);
        if ((t = a.action(IndominusAction.BITE, pt)) >= 0.0F) this.gulpBite(t, life);
        if ((t = a.action(IndominusAction.POUNCE, pt)) >= 0.0F) this.leapStrike(t, life);
        if ((t = a.action(IndominusAction.HISS, pt)) >= 0.0F) this.scream(t, life);
        if ((t = a.action(IndominusAction.SNARL, pt)) >= 0.0F) this.snap(t, life);
        if ((t = a.action(IndominusAction.ROAR, pt)) >= 0.0F) this.call(t, age, life);
        if ((t = a.action(IndominusAction.CHIRP, pt)) >= 0.0F) this.croak(t, life);
        if ((t = a.action(IndominusAction.SWALLOW, pt)) >= 0.0F) this.swallow(t, life);
        // ---- always: the throat pumps air (buccal pumping), a little faster when it is excited
        float pump = 0.5F + 0.5F * Mth.sin(age * (0.9F + 0.6F * a.exertion.get(pt)));
        this.m.throat.yScale += 0.12F * pump * life;
        this.m.throat.y += 0.25F * pump * life;
        // ---- the tadpole and its tail
        this.tadpole(tad, Mth.clamp(in.tail, 0.0F, 1.0F), age, swim);
        this.m.jaw.xRot = Mth.clamp(this.m.jaw.xRot, -0.1F, 1.25F);
        // a wide gape tips the head up (the lower jaw would dig into the ground: frogs lift the head to gape)
        float gape = Math.max(0.0F, this.m.jaw.xRot - 0.3F) * life * (1.0F - buried);
        this.m.neck1.xRot -= 0.3F * gape;
        this.m.head.xRot -= 0.25F * gape;
    }

    private static float wrapNear(float a, float ref) {
        float d = a - ref;
        d -= 2.0F * Mth.PI * Mth.floor((d + Mth.PI) / (2.0F * Mth.PI));
        return ref + d;
    }

    // =============================================================================================== undo the rig

    /** The shared rig lies a quadruped down by folding mammal knees under it: a frog just flattens onto its belly. */
    private void undoLieDown(IndominusAnimState a, float pt, float life) {
        float sleep = a.stateWeight(IndominusState.SLEEP, pt);
        float down = Math.max(sleep, Math.max(a.stateWeight(IndominusState.REST, pt), a.stateWeight(IndominusState.NEST, pt)));
        float d = down * life;
        if (d > 0.0F) {
            this.m.hips.y -= RIG_LIE_DROP * d;
            this.m.body.xRot -= 0.06F * d;
            for (ModelPart th : new ModelPart[] {this.m.leftThigh, this.m.rightThigh}) th.xRot += 0.85F * d;
            this.m.leftThigh.zRot += 0.12F * d;
            this.m.rightThigh.zRot -= 0.12F * d;
            this.m.leftShin.xRot -= 1.75F * d;
            this.m.rightShin.xRot -= 1.75F * d;
            this.m.leftMeta.xRot += 0.55F * d;
            this.m.rightMeta.xRot += 0.55F * d;
            this.m.leftFoot.xRot += 0.35F * d;
            this.m.rightFoot.xRot += 0.35F * d;
            this.m.leftUpperArm.xRot -= 0.65F * d;
            this.m.rightUpperArm.xRot -= 0.65F * d;
            this.m.leftUpperArm.zRot += 0.1F * d;
            this.m.rightUpperArm.zRot -= 0.1F * d;
            this.m.leftForearm.xRot += 1.9F * d;
            this.m.rightForearm.xRot += 1.9F * d;
            this.m.leftHand.xRot -= 1.0F * d;
            this.m.rightHand.xRot -= 1.0F * d;
            this.m.tail1.xRot -= 0.28F * d;
            this.m.neck1.xRot += (0.3F - 0.12F * sleep) * d;
            this.m.head.xRot += (0.12F - 0.1F * sleep) * d;
            // flattened onto its belly: the legs fold a little tighter, the feet stay where they are
            this.lowerAll(LIE * d);
            this.m.neck1.xRot += 0.06F * d;
            this.m.head.zRot -= 0.12F * sleep;
        }
    }

    /** The shared rig's bellow throws the head up and opens the mouth: a frog calls with its mouth SHUT. */
    private void undoBellow(float t, float life) {
        float inhale = bell(t, 0.1F, 0.1F) * life;
        float hold = env(t, 0.25F, 0.25F) * IndominusAnimState.sstep(0.12F, 0.22F, t) * life;
        this.m.ribcage.yScale -= 0.05F * inhale + 0.03F * hold;
        this.m.neck1.xRot -= 0.12F * inhale - 0.35F * hold;
        this.m.head.xRot -= 0.05F * inhale - 0.25F * hold;
        this.m.jaw.xRot -= 0.7F * hold;
        this.m.leftUpperArm.xRot += 0.1F * hold;
        this.m.rightUpperArm.xRot += 0.1F * hold;
    }

    // =============================================================================================== the hop

    private void hop(In in, float w) {
        float c = BeelzebufoHop.contactShare(in.speed);
        float f = in.hopPhase - Mth.floor(in.hopPhase);
        float D = BeelzebufoHop.contactUnits();
        float[] hind = new float[3], fore = new float[3];
        float lift, pitch = 0.0F, footAbs = 0.0F;
        // the fore feet leave the ground first (at FORE_OFF of the touch-down, before the kick lifts the shoulders)
        float cf = c * FORE_OFF;
        if (f < c) {
            // on the ground: the hind feet planted, sliding back under it; the squat into the landing, the rise of the kick
            float k = f / c;
            float drop = BeelzebufoHop.contactDrop(k);
            this.hindIK(D * (k - 0.5F), drop, hind);
            lift = -drop;
        } else {
            // in the air: the ankle follows a path from the take-off - kicked out straight behind, then folded up tight
            // under the body, then forward to meet the ground (two-bone IK at each moment), the tarsus turning from
            // flat on the ground to trailing straight back and round again
            float x = (f - c) / (1.0F - c);
            lift = BeelzebufoHop.flightLift(x, in.speed);
            float[][] key = {{D * 0.5F, BeelzebufoHop.contactDrop(1.0F), REST_TARSUS, 0.0F}, KICK, TUCK, {-D * 0.5F, 0.0F, REST_TARSUS, 0.0F}};
            float[] at = {0.0F, 0.3F, 0.64F, 1.0F};
            int seg = x < at[1] ? 0 : x < at[2] ? 1 : 2;
            float u = IndominusAnimState.smooth((x - at[seg]) / (at[seg + 1] - at[seg]));
            float back = Mth.lerp(u, key[seg][0], key[seg + 1][0]);
            float up = Mth.lerp(u, key[seg][1], key[seg + 1][1]);
            float tarsus = Mth.lerp(u, key[seg][2], key[seg + 1][2]);
            footAbs = Mth.lerp(u, key[seg][3], key[seg + 1][3]);
            // the foot must clear the ground: the ankle is lifted (the leg folds) as far as the tarsus and the toes
            // reach down below it (the toes are the last to leave the ground)
            float reachDown = TARSUS_LEN * Math.max(0.0F, Mth.cos(tarsus)) + FOOT_LEN * Math.max(0.0F, Mth.sin(footAbs)) + 1.0F;
            float ankleH = this.hipH0 + lift - (this.ankleDrop0 - up);
            if (ankleH < reachDown) up += reachDown - ankleH;
            up = Math.min(up, this.ankleDrop0 - 2.5F);                          // (never folded right up into the hip)
            this.hindIK(back, up, hind);
            hind[2] = this.meta0 + (tarsus - REST_TARSUS) - ((hind[0] + hind[1]) - (this.thigh0 + this.shin0));
            pitch = 0.42F * Mth.sin(Mth.PI * x) * (2.0F * x - 1.0F);             // nose up off the ground, down to land
        }
        if (f < cf) {
            float k = f / c;                                                    // (the same body travel as the hind feet)
            this.foreIK(D * (k - 0.5F), BeelzebufoHop.contactDrop(k), fore);
        } else {
            // lifted off, then reaching forward for the ground (the fore feet land first)
            float xf = (f - cf) / (1.0F - cf);
            float[] f0 = new float[3], f1 = new float[3];
            this.foreIK(D * (FORE_OFF - 0.5F), BeelzebufoHop.contactDrop(FORE_OFF), f0);
            this.foreIK(-D * 0.5F, 0.0F, f1);
            float land = IndominusAnimState.smooth((xf - 0.25F) / 0.75F);
            float reach = Mth.sin(Mth.PI * Mth.clamp((xf - 0.1F) / 0.8F, 0.0F, 1.0F));
            float[] r = {-0.55F - this.upper0, -0.1F - this.fore0, 0.0F};       // the arms reaching for the ground
            for (int i = 0; i < 3; i++) fore[i] = Mth.lerp(land, f0[i], f1[i]) + r[i] * reach;
        }
        // the hind legs: thigh, shin and the tarsus kept at its slope (the foot level), blended in by w
        this.setLeg(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, hind, w);
        this.setLeg(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, hind, w);
        this.setLeg(this.m.leftUpperArm, this.m.leftForearm, this.m.leftHand, fore, w);
        this.setLeg(this.m.rightUpperArm, this.m.rightForearm, this.m.rightHand, fore, w);
        // the feet flat on the ground (the crawl's toe-off undone); in the air the foot's own angle (the toes trailing
        // straight back in the kick)
        float foot = footAbs - (hind[0] + hind[1] + hind[2]);
        this.m.leftFoot.xRot = Mth.lerp(w, this.m.leftFoot.xRot, foot);
        this.m.rightFoot.xRot = Mth.lerp(w, this.m.rightFoot.xRot, foot);
        // the trunk rigid on the hips while the feet are down (the crawl's bob, roll and crouch taken out), pitched in the air
        this.m.hips.y = Mth.lerp(w, this.m.hips.y, this.hipsY0 - lift);
        this.m.hips.xRot *= 1.0F - w;
        this.m.hips.yRot *= 1.0F - w;
        this.m.hips.zRot *= 1.0F - w;
        this.m.body.xRot = Mth.lerp(w, this.m.body.xRot, this.body0 + pitch);
        this.m.body.zRot *= 1.0F - w;
        this.m.neck1.xRot -= 0.4F * pitch * w;
    }

    /** Sets a leg's three segments to {upper, lower, end} by w (the end given as its full angle, not a turn). */
    private void setLeg(ModelPart a, ModelPart b, ModelPart c, float[] v, float w) {
        // (both written within half a turn of the rest pose - the shared rig's at the start of pose() - so the blend
        //  between them is continuous)
        a.xRot = Mth.lerp(w, a.xRot, v[0]);
        b.xRot = Mth.lerp(w, b.xRot, v[1]);
        c.xRot = Mth.lerp(w, c.xRot, v[2]);
    }

    /** The hind leg with its ankle moved (back, up) from rest (model units): {thigh, shin, tarsus}. */
    private void hindIK(float back, float up, float[] out) {
        ik(this.h1, this.h2, this.thigh0, this.shin0, back, up, true, out);
        out[2] = this.meta0 - ((out[0] + out[1]) - (this.thigh0 + this.shin0));
    }

    /** The fore leg with its wrist moved (back, up) from rest in the ground's frame: {upper arm, forearm, hand}. */
    private void foreIK(float back, float up, float[] out) {
        float c = Mth.cos(this.forePitch), s = Mth.sin(this.forePitch);
        ik(this.f1, this.f2, this.upper0, this.fore0, s * up + c * back, c * up - s * back, false, out);
        out[2] = this.hand0 - ((out[0] + out[1]) - (this.upper0 + this.fore0));
    }

    /** Two-bone IK in the leg's plane (as the shared rig's): the angles that put the end (dz back, dy up) off its rest. */
    private static void ik(float l1, float l2, float ra, float rb, float dz, float dy, boolean kneeForward, float[] out) {
        float ty = l1 * Mth.cos(ra) + l2 * Mth.cos(ra + rb) - dy;
        float tz = l1 * Mth.sin(ra) + l2 * Mth.sin(ra + rb) + dz;
        float d = (float) Math.sqrt(ty * ty + tz * tz);
        d = Mth.clamp(d, Math.abs(l1 - l2) + 0.05F, (l1 + l2) * 0.999F);
        float phi = (float) Math.atan2(tz, ty);
        float cosA = Mth.clamp((l1 * l1 + d * d - l2 * l2) / (2.0F * l1 * d), -1.0F, 1.0F);
        float alpha = (float) Math.acos(cosA);
        float t1 = kneeForward ? phi - alpha : phi + alpha;
        float ey = l1 * Mth.cos(t1), ez = l1 * Mth.sin(t1);
        float t2 = (float) Math.atan2(tz - ez, ty - ey) - t1;
        out[0] = t1;
        out[1] = t2;
    }

    /** Lowers the body by d (model units) with every foot kept on the ground (the legs fold; d < 0 rises). */
    private void lowerAll(float d) {
        this.m.hips.y += d;
        this.lower(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.h1, this.h2, d, true, 0.0F);
        this.lower(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.h1, this.h2, d, true, 0.0F);
        this.lower(this.m.leftUpperArm, this.m.leftForearm, this.m.leftHand, this.f1, this.f2, d, false, this.forePitch);
        this.lower(this.m.rightUpperArm, this.m.rightForearm, this.m.rightHand, this.f1, this.f2, d, false, this.forePitch);
    }

    /** Folds a leg so its end comes up by d toward its root (the body sank by d, the foot stays), the end segment level. */
    private void lower(ModelPart a, ModelPart b, ModelPart end, float l1, float l2, float d, boolean kneeForward, float framePitch) {
        float c = Mth.cos(framePitch), s = Mth.sin(framePitch);
        float[] o = new float[2];
        ik(l1, l2, a.xRot, b.xRot, s * d, c * d, kneeForward, o);
        float turn = (o[0] + o[1]) - (a.xRot + b.xRot);
        a.xRot = o[0];
        b.xRot = o[1];
        end.xRot -= turn;
    }

    // =============================================================================================== the water

    private void swim(IndominusAnimState a, float pt, float age, float sw, float tad) {
        float drive = Mth.clamp(a.swimDrive.get(pt), 0.0F, 1.0F);
        float ph = a.swimPhase(pt);
        // the shared crocodile stroke folds the legs back: the frog's own kick instead - both hind legs together, a fast
        // drive straight back and a slower recovery, the arms laid back along the flanks
        float u = ph / (2.0F * Mth.PI);
        u -= Mth.floor(u);
        float kick = u < 0.35F ? IndominusAnimState.smooth(u / 0.35F) : 1.0F - IndominusAnimState.smooth((u - 0.35F) / 0.65F);
        float k = kick * (0.35F + 0.65F * drive) * sw;
        float[] rest = {this.thigh0, this.shin0, this.meta0};
        this.setLeg(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, rest, sw);
        this.setLeg(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, rest, sw);
        this.m.leftFoot.xRot = Mth.lerp(sw, this.m.leftFoot.xRot, this.foot0);
        this.m.rightFoot.xRot = Mth.lerp(sw, this.m.rightFoot.xRot, this.foot0);
        for (ModelPart th : new ModelPart[] {this.m.leftThigh, this.m.rightThigh}) th.xRot += 1.35F * k;
        for (ModelPart sh : new ModelPart[] {this.m.leftShin, this.m.rightShin}) sh.xRot -= 1.9F * k;
        for (ModelPart mt : new ModelPart[] {this.m.leftMeta, this.m.rightMeta}) mt.xRot += 2.2F * k;
        for (ModelPart ft : new ModelPart[] {this.m.leftFoot, this.m.rightFoot}) ft.xRot += 0.9F * k;
        float[] arms = {this.upper0 + 0.9F, this.fore0 - 0.4F, this.hand0 + 0.6F};
        this.setLeg(this.m.leftUpperArm, this.m.leftForearm, this.m.leftHand, arms, sw);
        this.setLeg(this.m.rightUpperArm, this.m.rightForearm, this.m.rightHand, arms, sw);
        this.m.hips.y -= 0.6F * k;                                          // each kick drives it on and up a little
        this.m.head.xRot -= 0.1F * sw;                                       // the eyes and nostrils kept above the surface
        // the tadpole sculls with its tail
        float wave = (0.6F + 0.4F * drive) * Math.max(tad, 0.3F) * sw;
        this.m.tail1.yRot += 0.3F * Mth.sin(age * 0.9F) * wave;
        this.m.tail2.yRot += 0.5F * Mth.sin(age * 0.9F - 1.2F) * wave;
        this.m.hips.yRot -= 0.06F * Mth.sin(age * 0.9F) * wave * tad;
    }

    // =============================================================================================== buried, the lure

    private void buried(float b, float lure, float age) {
        // (sunk deeper than the legs fold: they are under the mud - the body simply goes down)
        this.m.hips.y += BURY * b;
        this.m.body.xRot += 0.05F * b;
        this.m.neck1.xRot -= 0.12F * b;                                      // the head tipped up: the eyes clear of the mud
        this.m.head.xRot -= 0.05F * b;
        this.m.jaw.xRot = Mth.lerp(b, this.m.jaw.xRot, 0.0F);
        if (lure > 0.001F) {
            // the pedal lure: a hind foot raised to the surface beside it, its long toes wriggling like a worm
            // (the thigh forward and up, the shin and the tarsus straightened upward: the long toes held up at the surface)
            this.m.leftThigh.xRot -= 0.5F * lure;
            this.m.leftThigh.zRot -= 0.35F * lure;
            this.m.leftShin.xRot -= 2.4F * lure;
            this.m.leftMeta.xRot += 1.5F * lure;
            for (int i = 0; i < this.toesL.length; i++) {
                float wr = Mth.sin(age * 1.6F + i * 1.3F);
                this.toesL[i].xRot += 0.45F * wr * lure;
                this.toesL[i].yRot += 0.2F * Mth.sin(age * 1.1F + i) * lure;
            }
        }
    }

    // =============================================================================================== the threat

    private void inflate(float i, float age) {
        float sx = 1.0F + 0.18F * i, sy = sx, sz = sx;                     // (uniform: the children keep their shape exactly)
        this.m.body.xScale *= sx;
        this.m.body.yScale *= sy;
        this.m.body.zScale *= sz;
        // (the head and the arms keep their size and their place: only the trunk swells)
        for (ModelPart c : new ModelPart[] {this.m.neck1, this.m.leftUpperArm, this.m.rightUpperArm}) {
            c.x /= sx;
            c.y /= sy;
            c.z /= sz;
            c.xScale /= sx;
            c.yScale /= sy;
            c.zScale /= sz;
        }
        this.m.ribcage.xScale += 0.1F * i;
        this.m.ribcage.yScale += 0.18F * i;
        // up tall on its legs: the hind legs straighten (the fore legs are near straight already: the trunk tips
        // forward over them instead, the shoulders staying where they were)
        float rise = 2.5F * i;
        this.m.hips.y -= rise;
        this.lower(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.h1, this.h2, -rise, true, 0.0F);
        this.lower(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.h1, this.h2, -rise, true, 0.0F);
        float tip = (float) Math.asin(Mth.clamp(rise / this.shoulderLever, -0.9F, 0.9F));
        this.m.body.xRot += tip;
        this.m.leftUpperArm.xRot -= tip;
        this.m.rightUpperArm.xRot -= tip;
        this.m.neck1.xRot -= 0.12F * i;
        this.m.head.xRot -= 0.08F * i;
        this.m.jaw.xRot += (0.5F + 0.05F * Mth.sin(age * 1.7F)) * i;          // the gape
        this.m.throat.yScale += 0.3F * i;
        this.m.eyelidL.y -= 0.4F * i;
        this.m.eyelidR.y -= 0.4F * i;
    }

    // =============================================================================================== the actions

    /** GRAB: the tongue shoots out and is reeled back in; then the gulp (the eyes pushed down). */
    private void tongue(float t, float life) {
        float open = env(t, 0.12F, 0.35F) * life;
        float ext = (t < 0.42F ? IndominusAnimState.smooth((t - 0.16F) / 0.2F) : 1.0F - IndominusAnimState.smooth((t - 0.42F) / 0.2F)) * life;
        float gulp = bell(t, 0.82F, 0.14F) * life;
        this.m.jaw.xRot += 0.55F * open;
        this.m.head.xRot += 0.06F * ext;
        this.m.tongue.z -= 12.0F * ext;
        this.m.tongue.y -= 1.75F * ext;
        this.m.tongue.zScale += 0.75F * ext;
        this.m.tongue.xRot -= 0.12F * ext;
        this.m.tongueTip.xScale += 0.2F * ext;
        this.m.eyelidL.y += 1.5F * gulp;
        this.m.eyelidR.y += 1.5F * gulp;
        this.m.head.xRot += 0.06F * gulp;
        this.m.throat.yScale += 0.3F * gulp;
    }

    /** BITE: the whole head gapes, the body thrown forward, the jaws slammed shut. */
    private void gulpBite(float t, float life) {
        float open = bell(t, 0.3F, 0.26F) * life;
        float lunge = bell(t, 0.48F, 0.2F) * life;
        this.m.jaw.xRot += 0.6F * open;
        this.m.head.xRot -= 0.12F * open;
        this.m.neck1.xRot += 0.05F * lunge;
        this.m.hips.z -= 2.5F * lunge;
        this.m.body.xRot -= 0.06F * open;
    }

    /** POUNCE: the leap strike - the hind legs kicked out straight behind, the arms forward, the mouth wide open. */
    private void leapStrike(float t, float life) {
        float load = bell(t, 0.15F, 0.15F) * life;
        float fly = bell(t, 0.48F, 0.3F) * life;
        float land = bell(t, 0.85F, 0.15F) * life;
        this.m.hips.y += 1.2F * load;
        float[] ext = {1.25F, 0.25F, -0.5F};
        float w = IndominusAnimState.smooth(fly * 1.6F);
        this.setLeg(this.m.leftThigh, this.m.leftShin, this.m.leftMeta, ext, w);
        this.setLeg(this.m.rightThigh, this.m.rightShin, this.m.rightMeta, ext, w);
        this.m.leftUpperArm.xRot -= 0.6F * fly;
        this.m.rightUpperArm.xRot -= 0.6F * fly;
        this.m.body.xRot -= 0.12F * fly - 0.08F * land;
        this.m.jaw.xRot += 0.9F * Math.max(fly, land * 0.8F);
    }

    /** HISS: the defensive scream - mouth wide, the head raised (with the puffing up: inflateBlend). */
    private void scream(float t, float life) {
        float e = env(t, 0.15F, 0.3F) * life;
        this.m.jaw.xRot += 0.45F * e;
        this.m.head.xRot -= 0.1F * e;
        this.m.throat.yScale += 0.15F * e;
    }

    /** SNARL: a snap at a rival (a quick gape and bite). */
    private void snap(float t, float life) {
        float open = bell(t, 0.35F, 0.2F) * life;
        this.m.jaw.xRot += 0.5F * open;
        this.m.neck1.xRot += 0.08F * open;
    }

    /** ROAR: the long-distance call - the throat ballooning out in pulses, the flanks pumping, the mouth shut. */
    private void call(float t, float age, float life) {
        float e = env(t, 0.12F, 0.2F) * life;
        float pulse = 0.5F + 0.5F * Mth.sin(age * 1.4F);
        this.m.throat.xScale += 0.45F * e;
        this.m.throat.yScale += (0.55F + 0.3F * pulse) * e;
        this.m.throat.zScale += 0.3F * e;
        this.m.throat.y += 1.0F * e;
        this.m.ribcage.xScale -= 0.04F * pulse * e;                         // the flanks pump the air into it
        this.m.ribcage.yScale -= 0.06F * pulse * e;
        this.m.neck1.xRot -= 0.08F * e;                                      // the head up a little
        this.m.head.xRot -= 0.04F * e;
    }

    /** CHIRP: a croak - one pulse of the throat. */
    private void croak(float t, float life) {
        float e = Mth.sin(t * Mth.PI) * life;
        this.m.jaw.xRot -= 0.2F * e;                                        // (the shared chirp opens the mouth: kept shut)
        this.m.throat.yScale += 0.45F * e;
        this.m.throat.xScale += 0.2F * e;
        this.m.throat.y += 0.6F * e;
    }

    /** SWALLOW: the eyes pulled down into the head to push the food down. */
    private void swallow(float t, float life) {
        float e = Mth.sin(t * Mth.PI) * life;
        this.m.eyelidL.y += 1.5F * e;
        this.m.eyelidR.y += 1.5F * e;
        this.m.throat.yScale += 0.2F * e;
    }

    // =============================================================================================== the tadpole

    private void tadpole(float tad, float tail, float age, float swim) {
        // the legs: grown out of the body through the froglet stage (folded away inside it on a tadpole)
        float legs = 1.0F - tad;
        float s = 0.2F + 0.8F * legs;
        for (ModelPart l : new ModelPart[] {this.m.leftThigh, this.m.rightThigh, this.m.leftUpperArm, this.m.rightUpperArm}) {
            l.xScale *= s;
            l.yScale *= s;
            l.zScale *= s;
            l.x *= 0.45F + 0.55F * legs;
        }
        this.m.leftThigh.y -= 3.0F * tad;
        this.m.rightThigh.y -= 3.0F * tad;
        this.m.leftUpperArm.y -= 3.0F * tad;
        this.m.rightUpperArm.y -= 3.0F * tad;
        // the tail: full on a tadpole, shrinking away into the rump (an adult's is folded away inside it)
        float ts = 0.2F + 0.8F * tail;
        this.m.tail1.xScale *= ts;
        this.m.tail1.yScale *= ts;
        this.m.tail1.zScale *= ts;
        this.m.tail1.z = this.tail1z0 + (this.m.tail1.z - this.tail1z0) - 7.0F * (1.0F - tail);
        this.m.tail1.xRot = Mth.lerp(1.0F - tail, this.m.tail1.xRot, 0.0F);
        this.m.tail1.yRot *= tail;
        if (tail > 0.0F && swim < 0.5F) {
            // out of the water a tadpole's tail flaps (it flops)
            this.m.tail1.yRot += 0.25F * Mth.sin(age * 1.3F) * tail * tad * (1.0F - swim * 2.0F);
        }
    }

    // =============================================================================================== helpers

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float k = 1.0F - d * d;
        return k * k;
    }

    private static float env(float t, float in, float out) {
        return IndominusAnimState.smooth(t / in) * (1.0F - IndominusAnimState.smooth((t - (1.0F - out)) / out));
    }
}
