package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The snatch animations of the flying hunters (Pteranodon, Quetzalcoatlus, Mutadon, Dimorphodon), layered over the
 * shared rig's flight and ground poses by each species' Poser (it runs after the generated model's setupAnim, so the
 * shared template is untouched). Every species shares the rig's bones; each tunes the motion with its own
 * {@link Style} (how far the legs reach, how the neck carries, how it feeds).
 * <ul>
 *   <li><b>The dive</b> (on top of the rig's wings-tucked dive): feet thrown forward with the talons spread - or, for
 *       a beak grip, the neck lowered and the jaws parted - the head locked on the quarry.</li>
 *   <li><b>The grab</b>: the body pitches up hard and the wings swing forward and up to brake, the legs reach, then
 *       the toes (or the jaws) clamp shut.</li>
 *   <li><b>Laden flight</b>: deeper, harder wingbeats (more the heavier the load) with the body heaving up and down
 *       with each stroke, nose up under the weight; the legs hang down-forward clutching the prey with curled toes -
 *       or the neck hangs down holding it in the beak, straining with every beat; jolts when the prey struggles.</li>
 *   <li><b>The drop</b>: the grip springs open (toes splayed / jaws wide), a big upstroke as the weight falls away,
 *       the head tossed up, then turned down to watch it fall.</li>
 *   <li><b>The landing</b> at the carcass: pitched up, wings forward and spread to brake, legs reaching for the
 *       ground.</li>
 *   <li><b>Feeding</b>: the head dips and grips, then yanks back and up with sharp sideways shakes to tear a strip
 *       away; every third mouthful the head goes up and the throat works as it swallows. A Mutadon mantles its half
 *       spread wings over the kill and pins it with a foot; the pterosaurs brace on their folded wings.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the anim harness tests it against the real models.
 */
public final class SnatchAnimator {

    /** How a species feeds on the ground. */
    public enum Feeding { BRACE, MANTLE }

    /**
     * Per-species tuning (multipliers on the shared motions, 1 = the reference Pteranodon).
     *
     * @param legs      leg motion (reach, clutch, release)
     * @param neck      neck / head motion (beak grip, the tear)
     * @param wings     the brake, the heavy wingbeats, the upstroke
     * @param body      body pitch (the brake, the weight)
     * @param tail      a long tail's balancing swing (0 for a stub)
     * @param feeding   how it stands over a kill
     * @param mantle    how far it mantles / braces its wings when feeding
     * @param feedHead  the head's pitch over the kill, added to the rig's feeding pose (+ = beak further down)
     * @param gulp      how far the head goes up to swallow
     * @param dip       how far the neck dips to grip the meat (tuned so the jaws just reach the ground: a long neck
     *                  dips less, a short one more)
     * @param feedNeck  the neck's pitch over the kill, added to the rig's feeding pose (- = raised: keeps a long beak
     *                  out of the ground)
     */
    public record Style(float legs, float neck, float wings, float body, float tail, Feeding feeding, float mantle, float feedHead,
                        float gulp, float dip, float feedNeck) {
    }

    private final Style s;
    private final ModelPart hips, body, neck1, neck2, neck3, head, jaw, throat;
    private final ModelPart[] tail;
    private final ModelPart[] thigh, shin, meta, foot, toe, upperArm, forearm, hand, finger;
    /** The wing membranes of each side (upper arm .. wing finger), to stretch them when the wings mantle. */
    private final ModelPart[][] membranes;

    public SnatchAnimator(Style style, ModelPart hips, ModelPart body, ModelPart neck1, ModelPart neck2, ModelPart neck3, ModelPart head,
                          ModelPart jaw, ModelPart throat, ModelPart[] tail, ModelPart[] thigh, ModelPart[] shin, ModelPart[] meta,
                          ModelPart[] foot, ModelPart[] toe, ModelPart[] upperArm, ModelPart[] forearm, ModelPart[] hand, ModelPart[] finger) {
        this.s = style;
        this.hips = hips;
        this.body = body;
        this.neck1 = neck1;
        this.neck2 = neck2;
        this.neck3 = neck3;
        this.head = head;
        this.jaw = jaw;
        this.throat = throat;
        this.tail = tail;
        this.thigh = thigh;
        this.shin = shin;
        this.meta = meta;
        this.foot = foot;
        this.toe = toe;
        this.upperArm = upperArm;
        this.forearm = forearm;
        this.hand = hand;
        this.finger = finger;
        this.membranes = new ModelPart[2][];
        for (int i = 0; i < 2; i++) {
            String side = i == 0 ? "left" : "right";
            this.membranes[i] = new ModelPart[]{
                    child(upperArm[i], side + "Membrane0"), child(forearm[i], side + "Membrane1"), child(hand[i], side + "Membrane2")};
        }
    }

    /** (Every model on the shared rig has the membranes: the generator lays them out on the arm bones.) */
    private static ModelPart child(ModelPart parent, String name) {
        return parent.getChild(name);
    }

    /** Builds the animator from a model generated from the shared template (they all share these bones). */
    public static SnatchAnimator of(Style style, ModelPart hips, ModelPart body, ModelPart neck1, ModelPart neck2, ModelPart neck3,
                                    ModelPart head, ModelPart jaw, ModelPart throat, ModelPart[] tail,
                                    ModelPart leftThigh, ModelPart leftShin, ModelPart leftMeta, ModelPart leftFoot, ModelPart leftToe,
                                    ModelPart rightThigh, ModelPart rightShin, ModelPart rightMeta, ModelPart rightFoot, ModelPart rightToe,
                                    ModelPart leftUpperArm, ModelPart leftForearm, ModelPart leftHand, ModelPart leftFinger,
                                    ModelPart rightUpperArm, ModelPart rightForearm, ModelPart rightHand, ModelPart rightFinger) {
        return new SnatchAnimator(style, hips, body, neck1, neck2, neck3, head, jaw, throat, tail,
                new ModelPart[]{leftThigh, rightThigh}, new ModelPart[]{leftShin, rightShin}, new ModelPart[]{leftMeta, rightMeta},
                new ModelPart[]{leftFoot, rightFoot}, new ModelPart[]{leftToe, rightToe},
                new ModelPart[]{leftUpperArm, rightUpperArm}, new ModelPart[]{leftForearm, rightForearm},
                new ModelPart[]{leftHand, rightHand}, new ModelPart[]{leftFinger, rightFinger});
    }

    /**
     * Layers the snatch over the pose the model has just set up.
     *
     * @param a   the animal's animation state
     * @param sp  its snatch animation state (null: nothing to add)
     * @param pt  partial tick
     * @param age age in ticks (with the partial tick)
     */
    public void pose(IndominusAnimState a, SnatchPose sp, float pt, float age) {
        if (sp == null) return;
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        float ph = a.flapPhase(pt);
        float beakW = Mth.clamp(sp.beak.get(pt), 0.0F, 1.0F);
        float reach = IndominusAnimState.smooth(sp.reach.get(pt)) * fly;
        float grab = sp.grab(pt) * fly;
        float carry = IndominusAnimState.smooth(Mth.clamp(sp.carry.get(pt), 0.0F, 1.0F)) * fly;
        float load = Mth.clamp(sp.load.get(pt), 0.0F, 1.0F);
        float release = sp.release(pt) * fly;
        float land = IndominusAnimState.smooth(sp.land.get(pt)) * fly;
        float feed = IndominusAnimState.smooth(Mth.clamp(sp.feed.get(pt), 0.0F, 1.0F)) * (1.0F - fly);
        if (reach > 0.0F) this.reach(reach, beakW);
        if (grab > 0.0F) this.grab(grab, beakW);
        if (carry > 0.0F) this.carry(carry, load, beakW, ph, sp.jolt.get(pt));
        if (release > 0.0F) this.release(release, sp.releaseProgress(pt), beakW);
        if (land > 0.0F) this.land(land);
        if (feed > 0.0F) this.feed(feed, sp.tearCycle(pt), sp.swallowing(pt), age);
    }

    // ------------------------------------------------------------------------------------------- the dive

    /** Diving at the quarry: feet forward and open - or the beak lowered, jaws parted - eyes on it. */
    private void reach(float r, float beakW) {
        float feet = r * (1.0F - beakW) * this.s.legs;
        float beak = r * beakW * this.s.neck;
        this.hips.xRot += 0.08F * r * this.s.body;                            // a little steeper
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            this.thigh[i].xRot -= 0.35F * feet;                                // further forward than the plain dive
            this.thigh[i].zRot -= side * 0.12F * feet;                         // a little apart: a wide grip
            this.shin[i].xRot -= 0.25F * feet;                                 // straightened out
            this.foot[i].xRot -= 0.55F * feet;                                 // the talons spread open
            if (this.toe[i] != null) this.toe[i].xRot -= 0.45F * feet;
        }
        // the head locks on the quarry below
        this.neck1.xRot += 0.18F * r * this.s.neck + 0.3F * beak;
        this.neck2.xRot += 0.15F * beak;
        this.head.xRot += 0.2F * r * this.s.neck + 0.3F * beak;
        this.jaw.xRot += 0.5F * beak;
    }

    // ------------------------------------------------------------------------------------------- the grab

    /** Contact: pitch up hard, wings forward and up to brake, the legs thrust at the prey (the grip clamping shut is
     *  the dive's open talons / jaws giving way to the carry's clutch: see SnatchPose). */
    private void grab(float g, float beakW) {
        float feet = (1.0F - beakW) * this.s.legs;
        this.hips.xRot -= 0.55F * g * this.s.body;
        this.neck1.xRot += 0.35F * g * this.s.neck;                           // the head stays down on the prey
        this.head.xRot += 0.2F * g * this.s.neck;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            this.upperArm[i].zRot -= side * 0.45F * g * this.s.wings;          // wings up...
            this.upperArm[i].xRot -= 0.55F * g * this.s.wings;                 // ...and swung forward: the air brake
            this.forearm[i].xRot -= 0.25F * g * this.s.wings;
            this.thigh[i].xRot -= 0.45F * g * feet;                            // legs thrust at the prey
        }
        for (int i = 0; i < Math.min(3, this.tail.length); i++) this.tail[i].xRot += 0.12F * g * this.s.tail;   // fanned down
        this.jaw.xRot += 0.15F * g * beakW;                                    // (the jaws were wide; they bite down as it lifts)
    }

    // ------------------------------------------------------------------------------------------- laden flight

    private void carry(float c, float load, float beakW, float ph, float jolt) {
        float heavy = 0.35F + 0.65F * load;
        float feet = c * (1.0F - beakW) * this.s.legs;
        float beak = c * beakW * this.s.neck;
        float beat = Mth.sin(ph);
        // nose up under the weight; the whole body heaves with each hard downstroke
        float pitch = (0.16F + 0.16F * load) * c * this.s.body;
        this.hips.xRot -= pitch;
        if (this.tail.length > 0) this.tail[0].xRot += pitch * 0.6F * Math.min(1.0F, this.s.tail);   // a long tail held up level
        this.hips.y += Mth.cos(ph) * (0.6F + 1.4F * load) * c;
        this.hips.zRot += jolt * 0.25F * c;                                   // a lurch when the prey struggles
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            // deeper strokes (the hand lags the arm a little more), the arms reaching forward on the downstroke
            this.upperArm[i].zRot -= side * beat * 0.32F * heavy * c * this.s.wings;
            this.upperArm[i].xRot -= Math.max(0.0F, beat) * 0.12F * heavy * c * this.s.wings;
            this.forearm[i].zRot -= side * Mth.sin(ph - 0.8F) * 0.14F * heavy * c * this.s.wings;
            this.hand[i].zRot -= side * Mth.sin(ph - 1.3F) * 0.12F * heavy * c * this.s.wings;
            // the feet: down and a little forward under the body, apart for a wide grip, toes curled round the prey
            this.thigh[i].xRot -= (1.05F + 0.06F * Mth.cos(ph)) * feet - jolt * 0.2F * feet;
            this.thigh[i].zRot -= side * (0.1F + 0.14F * load) * feet;
            this.shin[i].xRot += 0.2F * feet;
            this.meta[i].xRot -= 0.15F * feet;
            this.foot[i].xRot += 0.55F * feet;
            if (this.toe[i] != null) this.toe[i].xRot += 0.5F * feet;
        }
        // feet grip: it looks down at what it holds now and then; beak grip: the neck hangs down, beak pointing at the
        // ground, the jaws closed on the prey - straining with each wingbeat
        this.neck1.xRot += 0.06F * feet + (0.55F + 0.06F * Mth.cos(ph) * load) * beak + jolt * 0.15F * c;
        this.neck2.xRot += 0.04F * feet + 0.25F * beak;
        this.neck3.xRot += 0.18F * beak;
        this.head.xRot += 0.12F * feet + 0.45F * beak;
        this.jaw.xRot += 0.06F * beak;
        // a long tail rides the beat for balance
        for (int i = 0; i < Math.min(4, this.tail.length); i++) {
            this.tail[i].xRot += Mth.sin(ph - 0.6F - 0.4F * i) * 0.05F * c * this.s.tail;
        }
    }

    // ------------------------------------------------------------------------------------------- the drop

    private void release(float r, float progress, float beakW) {
        float feet = r * (1.0F - beakW) * this.s.legs;
        float beak = r * beakW * this.s.neck;
        this.hips.xRot -= 0.25F * r * this.s.body;                            // relieved of the weight it bobs up
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            this.upperArm[i].zRot -= side * 0.55F * r * this.s.wings;          // one big upstroke
            this.forearm[i].zRot += side * 0.2F * r * this.s.wings;
            this.thigh[i].zRot -= side * 0.22F * feet;                         // the legs kick apart...
            this.foot[i].xRot -= 0.75F * feet;                                 // ...toes splayed: let go
            if (this.toe[i] != null) this.toe[i].xRot -= 0.65F * feet;
        }
        this.jaw.xRot += 0.65F * beak;                                         // the jaws spring open
        // the head tosses up as it lets go, then turns down to watch the prey fall
        float watch = IndominusAnimState.sstep(0.35F, 0.8F, progress);
        this.neck1.xRot += (-0.25F * (1.0F - watch) + 0.35F * watch) * r * this.s.neck;
        this.head.xRot += (-0.35F * (1.0F - watch) + 0.3F * watch) * r * this.s.neck;
    }

    // ------------------------------------------------------------------------------------------- landing at the kill

    private void land(float l) {
        this.hips.xRot -= 0.45F * l * this.s.body;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            this.upperArm[i].zRot -= side * 0.3F * l * this.s.wings;
            this.upperArm[i].xRot -= 0.45F * l * this.s.wings;
            this.thigh[i].xRot -= 0.9F * l * this.s.legs;                      // legs reaching for the ground
            this.foot[i].xRot -= 0.3F * l * this.s.legs;
        }
        this.neck1.xRot += 0.2F * l * this.s.neck;                            // eyes on the carcass
    }

    // ------------------------------------------------------------------------------------------- feeding

    private void feed(float f, float t, boolean swallow, float age) {
        if (swallow) {
            // head up, beak to the sky, the throat working the mouthful down
            float up = IndominusAnimState.sstep(0.05F, 0.35F, t) * (1.0F - IndominusAnimState.sstep(0.72F, 1.0F, t));
            float gulp = Mth.sin(Mth.PI * IndominusAnimState.sstep(0.3F, 0.8F, t));
            this.neck1.xRot -= 0.5F * up * f * this.s.neck;
            this.neck2.xRot -= 0.15F * up * f * this.s.neck;
            this.head.xRot -= 0.8F * up * f * this.s.neck * this.s.gulp;
            this.jaw.xRot += 0.08F * gulp * f;
            this.throat.yScale += 0.3F * gulp * f;
            this.throat.zScale += 0.15F * gulp * f;
            this.body.xRot -= 0.06F * up * f * this.s.body;
        } else {
            // dip and grip, then yank back and up with two sharp shakes - a strip torn away - and settle
            float dip = IndominusAnimState.sstep(0.0F, 0.25F, t) * (1.0F - IndominusAnimState.sstep(0.32F, 0.46F, t));
            float pull = IndominusAnimState.sstep(0.32F, 0.46F, t) * (1.0F - IndominusAnimState.sstep(0.72F, 0.97F, t));
            float shake = pull * Mth.sin(IndominusAnimState.sstep(0.36F, 0.72F, t) * Mth.PI * 4.0F);
            float open = IndominusAnimState.sstep(0.02F, 0.18F, t) * (1.0F - IndominusAnimState.sstep(0.24F, 0.32F, t));
            // (the dip lowers the neck but keeps the beak pointing down-forward at the meat; the pull lifts it all)
            float d = dip * this.s.dip;
            this.neck1.xRot += (0.25F * d - 0.4F * pull) * f * this.s.neck;
            this.neck2.xRot += (0.1F * d - 0.1F * pull) * f * this.s.neck;
            this.head.xRot += (-0.33F * d - 0.3F * pull) * f * this.s.neck;
            this.body.xRot += 0.05F * dip * f * this.s.body;
            this.neck1.yRot += 0.16F * shake * f * this.s.neck;
            this.head.yRot += 0.22F * shake * f * this.s.neck;
            this.head.zRot += 0.18F * shake * f * this.s.neck;
            this.jaw.xRot += 0.5F * open * f;
            this.body.xRot -= 0.1F * pull * f * this.s.body;                 // it leans back into the pull
            this.hips.y -= 0.6F * pull * f;
        }
        this.head.xRot += this.s.feedHead * f;
        this.neck1.xRot += this.s.feedNeck * f;
        float breath = Mth.sin(age * 0.15F) * 0.02F * f;
        if (this.s.feeding == Feeding.MANTLE) {
            // wings half spread and drawn forward over the kill (hiding it), one foot pinning it down
            float m = this.s.mantle * f;
            for (int i = 0; i < 2; i++) {
                float side = i == 0 ? 1.0F : -1.0F;
                this.upperArm[i].zRot -= side * (0.75F + breath) * m;
                this.upperArm[i].xRot -= 0.3F * m;
                this.forearm[i].xRot += 0.15F * m;
                if (this.finger[i] != null) this.finger[i].xRot -= 0.5F * m;  // the wing finger swings a little out
                for (ModelPart p : this.membranes[i]) {
                    if (p != null) p.zScale = Math.max(p.zScale, 0.12F + 0.4F * m);   // the membrane half stretched
                }
            }
            this.thigh[0].xRot -= 0.45F * f;
            this.shin[0].xRot += 0.25F * f;
            this.foot[0].xRot += 0.2F * f;
        } else {
            // braced on the folded wings, elbows out a little for leverage
            float m = this.s.mantle * f;
            for (int i = 0; i < 2; i++) {
                float side = i == 0 ? 1.0F : -1.0F;
                this.upperArm[i].zRot -= side * (0.12F + breath) * m;
            }
        }
    }
}
