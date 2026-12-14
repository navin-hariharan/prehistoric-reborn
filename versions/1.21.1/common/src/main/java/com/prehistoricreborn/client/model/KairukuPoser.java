package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Kairuku's own touches, layered over the shared rig's animation (KairukuModel is generated from the shared biped
 * template with an upright penguin's body on it; this runs after its setupAnim - see KairukuRenderer.Posed, and the anim
 * harness):
 * <ul>
 *   <li><b>The waddle</b>: on land the upright body rocks from side to side over each planted foot, the flippers held a
 *       little out from the sides for balance, the head steady; the feet are planted exactly as in the shared gait.</li>
 *   <li><b>Flying under water</b> (swimming): the whole body tips forward to the horizontal - head first, the legs and
 *       feet trailing behind as a rudder - the long flippers spread out to the sides and beat up and down like wings
 *       (faster the harder it drives), the body pitching with its climbs and dives; at the surface the head and bill are
 *       held up out of the water.</li>
 *   <li><b>Porpoising</b>: the leap out of the water - the body arched along its flight, the flippers swept back, the
 *       feet together.</li>
 *   <li><b>Tobogganing</b>: down on its belly on snow and ice (and down slopes when it flees) - the body flat on the
 *       ground, the flippers out and rowing, the feet kicking behind.</li>
 *   <li><b>The ecstatic display</b> (FRILL_DISPLAY): the bray - head and bill thrown straight up to the sky, the bill
 *       gaping, the chest swelled, the flippers spread out and back and quivering.</li>
 *   <li><b>Preening</b> (GROOM, NUZZLE: its own feathers, or its mate's): the bill working down the breast and under a
 *       flipper, the head turning from side to side.</li>
 *   <li><b>The huddle</b>: flippers pressed tight to the sides, the head drawn down into the shoulders, a slow shiver.</li>
 *   <li><b>Dancing</b> to a jukebox: the reference dance, as data (KairukuDance) - each flipper in turn sends a wave out
 *       along itself, the shoulder leading and the tip following through: up from the side, then the shoulder dropping
 *       as the tip flicks out level, the tip swinging back in to lie along the body as the shoulder rises again; the
 *       other flipper half a figure behind. The body leans a little away from the rising flipper and sinks slowly
 *       through three figures, standing tall again; the bill held open. Every bird in step: the world's clock.</li>
 *   <li><b>Brooding</b>: the egg on its feet - standing tall over it with the belly fold let down over the feet, the head
 *       bowed to look at it.</li>
 *   <li><b>At rest, asleep, dying</b>: the shared rig drops the hips for a crouching dinosaur - a penguin sits back on
 *       its tarsi (rest), lies on its belly with the bill tucked (sleep) and topples forward onto its belly (death).</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class KairukuPoser {
    private final KairukuModel<?> m;
    private final float[] leg0;
    private final float hipsY0;

    /** How far below the hips' pivot the belly lies once the body is tipped flat (model px; measured from the geometry:
     *  the front of the belly is ~23 px ahead of the pivot), and how high the pivot stands above the ground at rest. */
    private static final float BELLY = 23.0F, HIP = 45.75F;

    public KairukuPoser(KairukuModel<?> m) {
        this.m = m;
        this.hipsY0 = m.hips.y;
        this.leg0 = new float[] {m.leftThigh.xRot, m.leftShin.xRot, m.leftMeta.xRot, m.leftFoot.xRot};
    }

    /**
     * @param a      the animation state (the gait, the swim blends - swim, under, swimDrive, swimPitch, swimPhase)
     * @param pt     partial tick
     * @param slide  0..1 tobogganing on its belly (Kairuku#slideBlend)
     * @param huddle 0..1 huddled with the colony (Kairuku#huddleBlend)
     * @param brood  0..1 standing over its egg (Kairuku#broodBlend)
     * @param leap   0..1 in the air on a porpoising leap (Kairuku#leapBlend)
     * @param pitch  its flight pitch through the air on a leap (radians, + = nose down: Kairuku#leapPitch)
     * @param dead   0..1 the death topple
     * @param age    ticks
     * @param dance  0..1 dancing to a jukebox (Kairuku#danceBlend)
     * @param danceClock the dance's loop phase, 0..1 (KairukuDance#loopPhase of the world's time: every dancer in step)
     */
    public void pose(IndominusAnimState a, float pt, float slide, float huddle, float brood, float leap, float pitch, float dead,
                     float age, float dance, float danceClock) {
        float sl = IndominusAnimState.smooth(Mth.clamp(slide, 0.0F, 1.0F));
        float hu = IndominusAnimState.smooth(Mth.clamp(huddle, 0.0F, 1.0F));
        float br = IndominusAnimState.smooth(Mth.clamp(brood, 0.0F, 1.0F));
        float lp = IndominusAnimState.smooth(Mth.clamp(leap, 0.0F, 1.0F));
        float dd = IndominusAnimState.smooth(Mth.clamp(dead, 0.0F, 1.0F));
        float sw = IndominusAnimState.smooth(a.swim.get(pt)) * (1.0F - dd);
        float under = IndominusAnimState.smooth(a.under.get(pt)) * sw;
        float drive = Mth.clamp(a.swimDrive.get(pt), 0.0F, 1.25F);
        float flat = Math.max(sw, Math.max(lp, sl)) * (1.0F - dd);                 // the body tipped to the horizontal
        float move = Mth.clamp(a.move.get(pt), 0.0F, 1.0F) * (1.0F - flat) * (1.0F - dd);
        float ph = a.phase(pt);
        float rest = Math.max(a.stateWeight(IndominusState.REST, pt), a.stateWeight(IndominusState.NEST, pt)) * (1.0F - dd);
        float sleep = a.stateWeight(IndominusState.SLEEP, pt) * (1.0F - dd) * (1.0F - flat);

        // ---- the waddle: the upright body rocks over the planted foot, the flippers out a little for balance
        if (move > 0.0F) {
            float rock = Mth.sin(ph);
            this.m.hips.zRot += 0.09F * rock * move;
            this.m.body.zRot += 0.04F * rock * move;
            this.m.neck1.zRot -= 0.08F * rock * move;                          // (the head stays level)
            this.m.head.zRot -= 0.04F * rock * move;
            this.m.body.xRot += 0.06F * move;                                  // leaning into the walk
            this.m.neck1.xRot -= 0.05F * move;
            this.m.leftUpperArm.zRot -= (0.30F + 0.06F * rock) * move;
            this.m.rightUpperArm.zRot += (0.30F - 0.06F * rock) * move;
            this.m.leftUpperArm.xRot -= 0.12F * move;
            this.m.rightUpperArm.xRot -= 0.12F * move;
        }

        // ---- the body tipped flat: swimming (flying under water), porpoising, tobogganing; dying (forward onto the belly)
        float tip = Math.max(flat, dd);
        if (tip > 0.0F) {
            float swPitch = a.swimPitch.get(pt) * 1.6F;
            float bodyPitch = 1.45F + sw * swPitch * (1.0F - lp) + lp * pitch - sl * 0.03F;
            this.m.hips.xRot += bodyPitch * tip;
            this.m.hips.zRot *= 1.0F - tip;
            // (on the ground - the slide, the death - the belly down on it; in the water / the air the body just rides)
            float ground = sl * (1.0F - sw) * (1.0F - dd);
            this.m.hips.y += (HIP - BELLY) * ground;
            // the neck and head: looking ahead along the body (raised a little at the surface: the bill out of the water)
            float surface = sw * (1.0F - under);
            // (the head is set upright on the column: tipped flat it must turn up by the same to look ahead)
            this.m.neck1.xRot -= (0.25F * tip + 0.35F * surface + 0.15F * sl * (1.0F - sw)) * (1.0F - dd * 0.6F);
            this.m.neck2.xRot -= 0.15F * tip * (1.0F - dd * 0.6F);
            this.m.head.xRot -= 1.0F * tip + (0.2F * surface + 0.10F * sl) * (1.0F - dd);
            this.m.head.zRot += 0.55F * dd;                                        // (dead: the cheek on the ground)
            this.m.neck1.xRot -= 0.35F * dd;                                       // (the shared collapse drops a dinosaur's head:
            this.m.head.xRot -= 0.55F * dd;                                        //  here it lies forward along the ground)
            this.m.body.xRot *= 1.0F - tip * 0.8F;
            this.m.jaw.xRot *= 1.0F - 0.8F * tip;                              // (the bill shut: no panting under water)
            // the legs: trailing behind as a rudder (straightened back), the feet together; kicking while it slides
            float kick = sl * (1.0F - sw) * (1.0F - dd);
            ModelPart[] L = {this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.m.leftFoot};
            ModelPart[] R = {this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.m.rightFoot};
            float[] trail = {0.55F, -0.75F, 0.55F, 0.55F};
            float sp = a.swimPhase(pt);
            for (int i = 0; i < 4; i++) {
                float kl = i == 0 ? 0.25F * Mth.sin(age * 0.5F) * kick + 0.06F * Mth.sin(sp * 0.5F) * sw : 0.0F;
                float kr = i == 0 ? 0.25F * Mth.sin(age * 0.5F + Mth.PI) * kick + 0.06F * Mth.sin(sp * 0.5F + Mth.PI) * sw : 0.0F;
                L[i].xRot = Mth.lerp(tip, L[i].xRot, this.leg0[i] + trail[i] * (1.0F - dd * 0.5F) + kl);
                R[i].xRot = Mth.lerp(tip, R[i].xRot, this.leg0[i] + trail[i] * (1.0F - dd * 0.5F) + kr);
                L[i].yRot *= 1.0F - tip;
                R[i].yRot *= 1.0F - tip;
                L[i].zRot *= 1.0F - tip;
                R[i].zRot *= 1.0F - tip;
            }
            this.m.leftThigh.zRot += 0.06F * tip;
            this.m.rightThigh.zRot -= 0.06F * tip;
            // the flippers: spread out to the sides and swept back; beating up and down like wings under water (the
            // stroke faster and deeper the harder it drives), held back along the body in a leap, rowing on a slide
            float spread = 1.05F * sw * (1.0F - lp) + 0.45F * lp + 0.85F * sl * (1.0F - sw) + 0.25F * dd;
            float fl = Mth.lerp(drive / 1.25F, 0.3F, 0.7F);
            float beat = Mth.sin(sp) * fl * sw * (0.35F + 0.65F * under) * (1.0F - lp)
                    + Mth.sin(age * 0.5F) * 0.35F * kick;
            float tipBeat = Mth.sin(sp - 0.9F) * 0.25F * fl * sw * (1.0F - lp);
            for (int s = 0; s < 2; s++) {
                float sx = s == 0 ? 1.0F : -1.0F;
                ModelPart ua = s == 0 ? this.m.leftUpperArm : this.m.rightUpperArm;
                ModelPart fa = s == 0 ? this.m.leftForearm : this.m.rightForearm;
                ModelPart hd = s == 0 ? this.m.leftHand : this.m.rightHand;
                ua.xRot = Mth.lerp(tip, ua.xRot, 0.06F + beat);
                ua.yRot = Mth.lerp(tip, ua.yRot, 0.0F);
                ua.zRot = Mth.lerp(tip, ua.zRot, -sx * (0.10F + spread));
                fa.xRot = Mth.lerp(tip, fa.xRot, 0.04F + tipBeat);
                hd.xRot = Mth.lerp(tip, hd.xRot, 0.05F + tipBeat * 1.3F);
            }
            this.m.tail1.xRot = Mth.lerp(tip, this.m.tail1.xRot, -0.95F);
        }

        // ---- the ecstatic display: the bray - head and bill thrown to the sky, chest out, flippers spread and quivering
        float disp = env(a.action(IndominusAction.FRILL_DISPLAY, pt), 0.25F, 0.8F) * (1.0F - flat);
        if (disp > 0.0F) {
            float e = disp;
            float q = Mth.sin(age * 2.2F) * 0.06F;
            this.m.neck1.xRot -= 0.25F * e;
            this.m.neck2.xRot -= 0.25F * e;
            this.m.neck3.xRot -= 0.25F * e;
            this.m.head.xRot -= 0.55F * e;
            this.m.jaw.xRot += (0.30F + 0.08F * Mth.sin(age * 1.4F)) * e;
            this.m.body.xRot -= 0.10F * e;
            this.m.ribcage.zScale = 1.0F + 0.12F * e;
            this.m.leftUpperArm.zRot -= (0.55F + q) * e;
            this.m.rightUpperArm.zRot += (0.55F + q) * e;
            this.m.leftUpperArm.xRot += 0.35F * e;
            this.m.rightUpperArm.xRot += 0.35F * e;
        }

        // ---- preening: the bill working down the breast and under a flipper (its own feathers, or its mate's neck)
        float pr = Math.max(env(a.action(IndominusAction.GROOM, pt), 0.2F, 0.8F), env(a.action(IndominusAction.NUZZLE, pt), 0.2F, 0.8F))
                * (1.0F - flat);
        if (pr > 0.0F) {
            float e = pr;
            float side = Mth.sin(age * 0.18F);
            this.m.neck1.xRot += 0.30F * e;
            this.m.neck2.xRot += 0.25F * e;
            this.m.head.xRot += 0.35F * e;
            this.m.neck1.yRot += 0.45F * side * e;
            this.m.neck2.yRot += 0.30F * side * e;
            this.m.head.yRot += (0.30F * side + 0.10F * Mth.sin(age * 1.9F)) * e;
            this.m.jaw.xRot += 0.08F * Math.max(0.0F, Mth.sin(age * 2.4F)) * e;
            (side > 0 ? this.m.leftUpperArm : this.m.rightUpperArm).zRot += (side > 0 ? -0.35F : 0.35F) * Math.abs(side) * e;
        }

        // ---- the huddle: flippers tight, head drawn in, a slow shiver
        if (hu > 0.0F) {
            float sh = Mth.sin(age * 3.1F) * 0.012F;
            this.m.leftUpperArm.zRot += 0.08F * hu;
            this.m.rightUpperArm.zRot -= 0.08F * hu;
            this.m.neck1.xRot += 0.12F * hu;
            this.m.head.xRot -= 0.08F * hu;
            this.m.neck2.y += 1.2F * hu;
            this.m.neck3.y += 1.0F * hu;
            this.m.body.zRot += sh * hu;
        }

        // ---- brooding: the egg on its feet - the belly fold let down over it, the head bowed to look at it
        if (br > 0.0F) {
            this.m.hips.y += 2.5F * br;
            this.m.ribcage.yScale = 1.0F + 0.06F * br;
            this.m.neck1.xRot += 0.28F * br;
            this.m.neck2.xRot += 0.15F * br;
            this.m.head.xRot += 0.35F * br + 0.05F * Mth.sin(age * 0.07F) * br;
            this.m.leftUpperArm.zRot -= 0.12F * br;
            this.m.rightUpperArm.zRot += 0.12F * br;
        }

        // ---- dancing to a jukebox
        float dn = IndominusAnimState.smooth(Mth.clamp(dance, 0.0F, 1.0F)) * (1.0F - flat) * (1.0F - dd) * (1.0F - sleep) * (1.0F - rest);
        if (dn > 0.0F) this.dance(dn, danceClock);

        // ---- rest and sleep: the shared rig sinks a crouching dinosaur's hips - a penguin sits back on its tarsi, and
        //      sleeps lying on its belly, the bill tucked down on its breast
        if (rest > 0.0F) {
            float r = rest * (1.0F - flat);
            this.m.hips.y = Mth.lerp(r, this.m.hips.y, this.hipsY0 + 7.0F);
            this.m.body.xRot -= 0.06F * rest;
            // (the shared crouch folds a dinosaur's legs knees-forward - out through a penguin's belly: its own fold instead,
            //  the thighs and knees kept inside the body, the tarsi laid flat under it)
            float[] sit = {-0.20F, 0.55F, -0.55F, 0.20F};
            ModelPart[] L = {this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.m.leftFoot};
            ModelPart[] R = {this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.m.rightFoot};
            for (int i = 0; i < 4; i++) {
                L[i].xRot = Mth.lerp(r, L[i].xRot, this.leg0[i] + sit[i]);
                R[i].xRot = Mth.lerp(r, R[i].xRot, this.leg0[i] + sit[i]);
            }
        }
        if (sleep > 0.0F) {
            this.m.hips.y = Mth.lerp(sleep, this.m.hips.y, this.hipsY0 + HIP - BELLY);
            this.m.hips.xRot += 1.42F * sleep;
            this.m.neck1.xRot -= 0.35F * sleep;
            this.m.neck2.xRot -= 0.20F * sleep;
            this.m.head.xRot -= 0.95F * sleep;                                     // (the bill laid forward on the ground)
            this.m.head.zRot += 0.25F * sleep;
            this.m.neck1.yRot *= 1.0F - sleep;
            this.m.neck2.yRot *= 1.0F - sleep;
            this.m.leftUpperArm.zRot = Mth.lerp(sleep, this.m.leftUpperArm.zRot, -0.35F);
            this.m.rightUpperArm.zRot = Mth.lerp(sleep, this.m.rightUpperArm.zRot, 0.35F);
            this.m.leftUpperArm.xRot = Mth.lerp(sleep, this.m.leftUpperArm.xRot, 0.1F);
            this.m.rightUpperArm.xRot = Mth.lerp(sleep, this.m.rightUpperArm.xRot, 0.1F);
            ModelPart[] L = {this.m.leftThigh, this.m.leftShin, this.m.leftMeta, this.m.leftFoot};
            ModelPart[] R = {this.m.rightThigh, this.m.rightShin, this.m.rightMeta, this.m.rightFoot};
            float[] trail = {0.55F, -0.75F, 0.55F, 0.55F};
            for (int i = 0; i < 4; i++) {
                L[i].xRot = Mth.lerp(sleep, L[i].xRot, this.leg0[i] + trail[i]);
                R[i].xRot = Mth.lerp(sleep, R[i].xRot, this.leg0[i] + trail[i]);
            }
        }
        // (the death: the shared collapse sinks a dinosaur's hips; the topple above lays the penguin on its belly instead)
        if (dd > 0.0F) this.m.hips.y = Mth.lerp(dd, this.m.hips.y, this.hipsY0 + HIP - BELLY);
    }

    /** How far each flipper turns on its long axis while dancing (radians): its flat face to the front, as the reference. */
    private static final float TWIST = 1.1F;
    /** The bill's opening while dancing (radians): held open, as the reference. */
    private static final float BILL = 0.14F;

    /**
     * The dance, weighted by dn: KairukuDance's measured poses, set (blended in by dn) rather than added - the shared
     * rig's idle sway would otherwise fight them. Nothing else moves: the head, the feet and the bill hold still.
     */
    private void dance(float dn, float loop) {
        float fig = KairukuDance.figure(loop);
        // the slow squash, the volume kept (it bulges a little as it sinks), and the lean away from the rising flipper
        float sq = KairukuDance.SQUASH * KairukuDance.squash(loop) * dn;
        this.m.body.yScale *= 1.0F - sq;
        this.m.body.xScale *= 1.0F + 0.5F * sq;
        this.m.body.zScale *= 1.0F + 0.5F * sq;
        this.m.body.zRot += KairukuDance.lean(fig) * dn;
        this.m.jaw.xRot = Mth.lerp(dn, this.m.jaw.xRot, BILL);
        for (int s = 0; s < 2; s++) {
            float sx = s == 0 ? 1.0F : -1.0F;                               // +1 the left flipper (+x), -1 the right
            float u = s == 0 ? fig + 0.5F : fig;                            // (the left half a figure behind)
            ModelPart ua = s == 0 ? this.m.leftUpperArm : this.m.rightUpperArm;
            ModelPart fa = s == 0 ? this.m.leftForearm : this.m.rightForearm;
            ModelPart hd = s == 0 ? this.m.leftHand : this.m.rightHand;
            float tw = TWIST * sx;                                          // (out from the side: -sx * angle)
            ua.zRot = Mth.lerp(dn, ua.zRot, -sx * KairukuDance.upper(u));
            ua.yRot = Mth.lerp(dn, ua.yRot, tw);
            ua.xRot = Mth.lerp(dn, ua.xRot, 0.0F);
            bendInPlane(fa, -sx * KairukuDance.forearm(u), tw, dn);
            bendInPlane(hd, -sx * KairukuDance.hand(u), tw, dn);
        }
    }

    /**
     * A joint below a flipper turned twist on its long axis, bent by bend in the plane of the flipper's swing (the
     * front's): the rotation twist^-1 * bend * twist, as the rig's Euler angles (Rz * Ry * Rx) - so the bend stays the
     * swing the reference shows and the twist carries on down the flipper unchanged. Blended in by w.
     */
    private static void bendInPlane(ModelPart p, float bend, float twist, float w) {
        float c = Mth.cos(twist), s = Mth.sin(twist), cb = Mth.cos(bend), sb = Mth.sin(bend);
        float y = (float) Math.asin(Mth.clamp(s * c * (1.0F - cb), -1.0F, 1.0F));
        float x = (float) Math.atan2(-s * sb, s * s * cb + c * c);
        float z = (float) Math.atan2(sb * c, c * c * cb + s * s);
        p.xRot = Mth.lerp(w, p.xRot, x);
        p.yRot = Mth.lerp(w, p.yRot, y);
        p.zRot = Mth.lerp(w, p.zRot, z);
    }

    /** An action's envelope: 0 before / after, easing in over the first `in` of its progress and out after `out`. */
    private static float env(float progress, float in, float out) {
        if (progress < 0.0F) return 0.0F;
        return IndominusAnimState.smooth(Mth.clamp(progress / in, 0.0F, 1.0F)) * (1.0F - IndominusAnimState.smooth(Mth.clamp((progress - out) / (1.0F - out), 0.0F, 1.0F)));
    }
}
