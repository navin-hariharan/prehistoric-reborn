package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.swim.SwimStyle;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The SWIMMING layer of every land animal's rig (applied by the generated models in place of their old one-size
 * paddle: IndominusRexModel.java.tpl -> {@link Biped}, QuadrupedModel.java.tpl -> {@link Quad}, HadrosaurModel.java.tpl
 * -> {@link Hadro}). One stroke pattern per body plan ({@link SwimStyle}, from the entity):
 * <ul>
 *   <li><b>Theropods</b> (Biped, THEROPOD): the hind legs paddle in long alternating strokes - the foot reaches forward
 *       with the knee folded and the toes closed, then sweeps back on a straight leg with the toes fanned - the body
 *       rides up on each stroke and rolls a little toward the stroking leg, the tail sculls in a travelling wave, the
 *       arms are folded to the chest, the neck raised and the head held level with the nostrils out.</li>
 *   <li><b>The Spinosaurus</b> (Biped, SPINOSAUR): tail-propelled - a big travelling wave runs from the hips to the
 *       tip of the finned tail, the hips recoiling against it while the head stays on course; the legs trail
 *       streamlined behind (light steering strokes when turning; treading water when it stops), the arms tucked, the
 *       neck stretched out low with the snout skimming. Under the water it glides in bursts, pitched to its dive.</li>
 *   <li><b>Duck-bills</b> (Hadro): the deep tail sculls, the hind legs paddle and the fore limbs dog-paddle between
 *       them, the neck held high (the crest above the water).</li>
 *   <li><b>Sauropods</b> (Quad, SAUROPOD): floating high and slow - the fore limbs punt and paddle in long slow strokes
 *       (the "manus-only" swim tracks), the hind legs trail with lazy kicks, the neck up and forward like a snorkel,
 *       the tail floating out behind and waving.</li>
 *   <li><b>Four-legged dog-paddle</b> (Quad, QUADRUPED / CAT): the fore paws reach forward and up, then pull down and
 *       back, the hind legs kick diagonally; the head held up (a cat's high, chin up, its fore paws doing the work).</li>
 *   <li><b>Crocodile style</b> (Quad, CROCODILIAN: Dimetrodon): the legs folded back against the flanks at speed (spread
 *       out for balance when it idles), the body and tail sweep from side to side in an S, the head low, steady.</li>
 * </ul>
 * Common to all: treading water when it stops (short slow strokes, a gentle bob), strokes that lengthen and quicken
 * with speed (IndominusAnimState#swimDrive / swimPhase), a bank into turns, the dive / surface pitch, the WADING
 * posture in water on its feet (head up, tail lifted clear, arms tucked - over the walk), and HAULING out up a bank
 * (the body pitched up, the fore limbs reaching over the edge, the hind legs driving). Every input is a smoothed
 * weight, so the swim blends in and out (wading -> swimming -> climbing out) without a pop.
 * <p>
 * Pure ModelPart arithmetic (no Minecraft client classes): the animation harness runs it on the real models.
 */
public final class SwimAnimator {
    private static final float PI = Mth.PI;

    private SwimAnimator() {
    }

    /** The smoothed inputs of one frame. */
    static final class In {
        /** swimming, wading (only off the swim), under water, hauling out - all 0..1, eased; life-scaled. */
        float sw, we, u, hl;
        /** stroke effort 0..1+, stroke phase, turn -1..1 (+ = turning right), dive pitch (rad, + = nose down) */
        float d, ph, turn, pitch;
        /** model pixels the body sinks into the water (the hitbox floats higher to keep its eyes out) */
        float sink;
        SwimStyle style;

        boolean read(IndominusAnimState a, float pt, float life) {
            this.sw = IndominusAnimState.smooth(a.swim.get(pt)) * life;
            this.we = IndominusAnimState.smooth(a.wade.get(pt)) * life * (1.0F - this.sw);
            this.hl = IndominusAnimState.smooth(a.haul.get(pt)) * life;
            if (this.sw <= 0.001F && this.we <= 0.001F && this.hl <= 0.001F) return false;
            this.u = IndominusAnimState.smooth(a.under.get(pt)) * this.sw;
            this.d = Mth.clamp(a.swimDrive.get(pt), 0.0F, 1.25F);
            this.ph = a.swimPhase(pt);
            this.turn = Mth.clamp(a.turn.get(pt) / 6.0F, -1.0F, 1.0F) * this.sw;
            this.pitch = a.swimPitch.get(pt) * this.sw;
            this.style = a.swimStyle();
            this.sink = a.swimSink() * this.sw;
            return true;
        }
    }

    // =========================================================================================== shared strokes

    /** Mid power stroke (the limb sweeping back) 0..1, eased. */
    static float power(float ph) {
        float c = 0.5F + 0.5F * Mth.cos(ph);
        return c * c;
    }

    /** Mid recovery (the limb coming forward again) 0..1, eased. */
    static float recovery(float ph) {
        float c = 0.5F - 0.5F * Mth.cos(ph);
        return c * c;
    }

    /** The sweep of a stroke: -1 reached fully forward, +1 swept fully back (a little quicker back than forward). */
    static float sweep(float ph) {
        return Mth.sin(ph - 0.3F * Mth.sin(ph));
    }

    /**
     * A travelling wave down a chain (each segment turned a little more than the one before it, later in phase: the
     * sweep runs from the base to the tip). {@code grow} shapes the amplitude along it (0 even, 1+ mostly the tip).
     */
    static void wave(ModelPart[] chain, float amp, float ph, float lag, float base, float grow) {
        int n = chain.length;
        for (int i = 0; i < n; i++) {
            float t = n > 1 ? (float) i / (n - 1) : 1.0F;
            float w = base + (1.0F - base) * (float) Math.pow(t, grow);
            chain[i].yRot += amp * w * Mth.sin(ph - lag * i);
        }
    }

    /** A hind leg's paddling stroke (thigh, shin, metatarsus, foot; side +1 left / -1 right): amp = sweep (rad). */
    static void hindPaddle(ModelPart thigh, ModelPart shin, ModelPart meta, ModelPart foot, ModelPart[] toes, float side,
                           float ph, float amp, float k) {
        float sw = sweep(ph), pw = power(ph), rc = recovery(ph);
        thigh.xRot += (-0.22F + amp * sw) * k;                       // + = the leg sweeps back
        thigh.zRot -= side * (0.05F + 0.08F * pw) * k;               // a little out from the body on the power stroke
        shin.xRot += (0.10F + 1.00F * rc) * k;                       // the knee folds to bring the foot forward...
        meta.xRot -= (0.10F + 0.65F * rc) * k;
        foot.xRot += (0.22F + 0.30F * pw - 0.55F * rc) * k;          // ...the foot pointed and the toes closed (less drag),
        for (int i = 0; i < toes.length; i++) {                       // then pushed back flat with the toes fanned
            float spread = toes.length > 1 ? (i - (toes.length - 1) * 0.5F) / ((toes.length - 1) * 0.5F) : 0.0F;
            toes[i].yRot += side * spread * (0.28F * pw - 0.08F * rc) * k;
            toes[i].xRot += 0.35F * rc * k;
        }
    }

    /** A fore limb's dog-paddle (upper arm, forearm, hand): reach forward with the elbow bent and the paw curled, then
     *  pull down and back on a straight limb with the paw flat. */
    static void forePaddle(ModelPart upper, ModelPart fore, ModelPart hand, float ph, float amp, float flex, float curl, float k) {
        float sw = sweep(ph), pw = power(ph), rc = recovery(ph);
        upper.xRot += (-0.22F + amp * sw) * k;
        fore.xRot -= (0.12F + flex * rc) * k;                         // the elbow bends up and forward on the recovery
        hand.xRot += (curl * rc - 0.12F * pw) * k;                    // the paw curls back, then pushes flat
    }

    // =========================================================================================== two legs

    /** The bipeds' rig (IndominusRexModel.java.tpl): theropods, the Spinosaurus, the small two-legged animals. */
    public static final class Biped {
        private final ModelPart hips, body, neck1, neck2, neck3, head, jaw;
        private final ModelPart[] tail;
        private final ModelPart leftThigh, leftShin, leftMeta, leftFoot, rightThigh, rightShin, rightMeta, rightFoot;
        private final ModelPart leftUpperArm, leftForearm, leftHand, rightUpperArm, rightForearm, rightHand;
        private final ModelPart[] leftToes, rightToes, leftFingers, rightFingers;
        private final In in = new In();

        public Biped(ModelPart hips, ModelPart body, ModelPart neck1, ModelPart neck2, ModelPart neck3, ModelPart head, ModelPart jaw,
                     ModelPart[] tail, ModelPart leftThigh, ModelPart leftShin, ModelPart leftMeta, ModelPart leftFoot,
                     ModelPart rightThigh, ModelPart rightShin, ModelPart rightMeta, ModelPart rightFoot,
                     ModelPart leftUpperArm, ModelPart leftForearm, ModelPart leftHand,
                     ModelPart rightUpperArm, ModelPart rightForearm, ModelPart rightHand,
                     ModelPart[] leftFingers, ModelPart[] rightFingers) {
            this.hips = hips;
            this.body = body;
            this.neck1 = neck1;
            this.neck2 = neck2;
            this.neck3 = neck3;
            this.head = head;
            this.jaw = jaw;
            this.tail = tail;
            this.leftThigh = leftThigh;
            this.leftShin = leftShin;
            this.leftMeta = leftMeta;
            this.leftFoot = leftFoot;
            this.rightThigh = rightThigh;
            this.rightShin = rightShin;
            this.rightMeta = rightMeta;
            this.rightFoot = rightFoot;
            this.leftUpperArm = leftUpperArm;
            this.leftForearm = leftForearm;
            this.leftHand = leftHand;
            this.rightUpperArm = rightUpperArm;
            this.rightForearm = rightForearm;
            this.rightHand = rightHand;
            this.leftFingers = leftFingers;
            this.rightFingers = rightFingers;
            this.leftToes = toes(leftFoot, "leftToe");
            this.rightToes = toes(rightFoot, "rightToe");
        }

        /** The toes on a foot (named <side>Toe0a, 1a, 2a ... by the model generator). */
        private static ModelPart[] toes(ModelPart foot, String prefix) {
            java.util.List<ModelPart> list = new java.util.ArrayList<>();
            for (int i = 0; i < 6; i++) {
                if (foot.hasChild(prefix + i + "a")) list.add(foot.getChild(prefix + i + "a"));
            }
            return list.toArray(new ModelPart[0]);
        }

        /** Applies the layer (right after the walk cycle, which the template fades out while swimming). */
        public void apply(IndominusAnimState a, float pt, float life) {
            // (the leap pose rides on this layer too: every two-legged model runs it right after its walk cycle)
            LeapAnimator.biped(a, pt, life, this.hips, this.neck1, this.head, this.tail, this.leftThigh, this.leftShin, this.leftMeta,
                    this.leftFoot, this.rightThigh, this.rightShin, this.rightMeta, this.rightFoot, this.leftUpperArm, this.leftForearm,
                    this.rightUpperArm, this.rightForearm);
            if (a.swimStyle() == SwimStyle.FLIER) {
                this.flier(a, pt, life);
                return;
            }
            In in = this.in;
            if (!in.read(a, pt, life)) return;
            if (in.sw > 0.001F) {
                if (in.style == SwimStyle.SPINOSAUR) this.spinosaur(in);
                else this.theropod(in);
                this.hips.y += in.sink;
            }
            if (in.we > 0.001F) this.wading(in.we);
            if (in.hl > 0.001F) this.hauling(in.hl);
        }

        /** The fliers' plain paddle (unchanged from before: they float and take off rather than swim). */
        private void flier(IndominusAnimState a, float pt, float life) {
            float sw = a.swim.get(pt) * life;
            if (sw <= 0.001F) return;
            float sp = a.swimPhase(pt);
            oldPaddle(this.leftThigh, this.leftShin, this.leftMeta, this.leftFoot, Mth.sin(sp), sw);
            oldPaddle(this.rightThigh, this.rightShin, this.rightMeta, this.rightFoot, Mth.sin(sp + PI), sw);
            this.hips.xRot -= 0.10F * sw;
            this.hips.y -= (1.2F + 0.8F * Mth.sin(2.0F * sp - 0.6F)) * sw;
            this.hips.zRot += Mth.sin(sp) * 0.03F * sw;
            this.neck1.xRot -= 0.28F * sw;
            this.neck2.xRot -= 0.06F * sw;
            this.head.xRot += 0.26F * sw + Mth.sin(2.0F * sp) * 0.015F * sw;
            this.leftUpperArm.xRot += (-0.45F + 0.25F * Mth.sin(sp + 0.8F)) * sw;
            this.rightUpperArm.xRot += (-0.45F + 0.25F * Mth.sin(sp + PI + 0.8F)) * sw;
            this.leftForearm.xRot -= 0.4F * sw;
            this.rightForearm.xRot -= 0.4F * sw;
            this.tail[0].xRot -= 0.06F * sw;
            com.prehistoricreborn.lib.citadel.client.model.CitadelAnimationUtil.chainSwing(this.tail, 1.0F, 0.045F * sw, -2.4D, sp, 1.0F);
        }

        private static void oldPaddle(ModelPart thigh, ModelPart shin, ModelPart meta, ModelPart foot, float stroke, float sw) {
            float back = Math.max(0.0F, stroke);
            float fwd = Math.max(0.0F, -stroke);
            thigh.xRot += (-0.15F + 0.55F * stroke) * sw;
            shin.xRot += (0.25F + 0.85F * fwd) * sw;
            meta.xRot -= (0.15F + 0.5F * fwd) * sw;
            foot.xRot += (0.55F * back - 0.35F * fwd) * sw;
        }

        /** Hind-leg paddling, tail sculling, arms tucked, head up. */
        private void theropod(In in) {
            float sw = in.sw, d = in.d, ph = in.ph, u = in.u;
            float trail = 0.6F * u;                                         // diving: the legs stream back a little
            float amp = (0.50F + 0.30F * Math.min(1.0F, d)) * (1.0F - 0.4F * trail);
            hindPaddle(this.leftThigh, this.leftShin, this.leftMeta, this.leftFoot, this.leftToes, 1.0F, ph, amp, sw);
            hindPaddle(this.rightThigh, this.rightShin, this.rightMeta, this.rightFoot, this.rightToes, -1.0F, ph + PI, amp, sw);
            this.trailLegs(trail * sw);
            // the body: level (nose a touch up), riding up on each stroke, rolling toward the stroking leg, banking into turns
            float effort = 0.4F + 0.6F * Math.min(1.0F, d);
            this.hips.xRot += -0.05F * sw + in.pitch;
            this.hips.y -= (0.55F * effort * Mth.sin(2.0F * ph - 0.5F)) * sw * (1.0F - u);
            this.hips.zRot += 0.035F * effort * Mth.sin(ph) * sw - 0.08F * in.turn;
            this.hips.yRot += 0.022F * effort * Mth.cos(ph) * sw;
            this.body.yRot += 0.05F * in.turn;
            // the neck raised, the head level: the nostrils out of the water (in line with the neck under it)
            float up = 1.0F - u;
            this.neck1.xRot += (-0.30F * up + 0.06F * u) * sw;
            this.neck2.xRot -= 0.04F * up * sw;
            this.neck3.xRot += 0.05F * up * sw;
            float bob = 0.55F * effort * Mth.cos(2.0F * ph - 0.5F) * 0.03F;     // the head held steady against the bob
            this.head.xRot += (0.27F * up + bob) * sw;
            this.neck1.yRot += 0.10F * in.turn;
            this.jaw.xRot += 0.03F * Math.min(1.0F, d) * sw;
            // arms folded to the chest, light paddling strokes; fingers curled
            this.tuckArms(0.42F, 0.78F, 0.22F, sw);
            this.leftUpperArm.xRot += 0.09F * Mth.sin(ph + 0.8F) * effort * sw;
            this.rightUpperArm.xRot += 0.09F * Mth.sin(ph + PI + 0.8F) * effort * sw;
            // the tail lifted toward the surface, sculling side to side
            this.tail[0].xRot += 0.07F * sw;
            wave(this.tail, (0.035F + 0.055F * Math.min(1.0F, d)) * sw, ph, 0.55F, 0.35F, 1.0F);
        }

        /** The Spinosaurus: tail-propelled. */
        private void spinosaur(In in) {
            float sw = in.sw, d = in.d, ph = in.ph, u = in.u;
            // trailing: under way or under the water the legs stream back; stopped at the surface it treads water
            float trail = IndominusAnimState.smooth(Math.min(1.0F, d * 1.6F + u));
            float tread = 1.0F - trail;
            // ---- the tail: a travelling wave from the hips to the tip; under water it beats in bursts and glides
            float glide = 1.0F - 0.35F * u * (0.5F + 0.5F * Mth.sin(ph * 0.23F));
            float tailAmp = (0.07F + 0.15F * Math.min(1.0F, d)) * (1.0F - 0.15F * u) * glide * sw;
            wave(this.tail, tailAmp, ph, 0.46F, 0.16F, 1.3F);
            this.tail[0].xRot += 0.05F * sw;                               // the tail held out level along the surface
            // the hips recoil against the beat, the trunk follows a little; the neck cancels it - the head stays on course
            float hy = -0.55F * tailAmp * Mth.sin(ph + 0.9F);
            float by = 0.30F * tailAmp * Mth.sin(ph + 0.2F);
            this.hips.yRot += hy;
            this.body.yRot += by + 0.04F * in.turn;
            this.neck1.yRot -= 0.85F * (hy + by) - 0.10F * in.turn;
            this.hips.zRot += (0.12F * tailAmp * Mth.sin(ph + 1.2F)) - 0.06F * in.turn;
            // ---- the body low and level, pitched to the dive; a slight bob at the surface
            this.hips.xRot += in.pitch;
            this.hips.y -= 0.35F * Mth.sin(2.0F * ph) * (0.3F + 0.7F * tread) * (1.0F - u) * sw;
            // ---- the legs: streamlined behind, light steering strokes on a turn; treading water when it stops
            float tamp = 0.38F + 0.1F * Math.min(1.0F, d);
            hindPaddle(this.leftThigh, this.leftShin, this.leftMeta, this.leftFoot, this.leftToes, 1.0F, ph * 0.8F, tamp, tread * sw);
            hindPaddle(this.rightThigh, this.rightShin, this.rightMeta, this.rightFoot, this.rightToes, -1.0F, ph * 0.8F + PI, tamp, tread * sw);
            this.trailLegs(trail * sw);
            float steerL = Math.max(0.0F, in.turn), steerR = Math.max(0.0F, -in.turn);   // the outer leg sweeps
            this.leftThigh.xRot -= 0.25F * steerL * trail * (0.5F + 0.5F * Mth.sin(ph));
            this.rightThigh.xRot -= 0.25F * steerR * trail * (0.5F + 0.5F * Mth.sin(ph));
            // ---- the neck stretched out low, the snout skimming the water (raised a little treading water)
            float out = trail;
            this.neck1.xRot += (0.28F * out - 0.12F * tread) * sw + 0.25F * in.pitch;
            this.neck2.xRot += 0.04F * out * sw;
            this.neck3.xRot -= 0.06F * out * sw;
            this.head.xRot += (-0.22F * out + 0.10F * tread) * sw;
            // ---- the big clawed arms tucked tight
            this.tuckArms(0.55F, 0.95F, 0.35F, sw);
        }

        /** The hind legs streamlined: swept back along the tail, knees straightened, the feet pointed back. */
        private void trailLegs(float k) {
            if (k <= 0.0F) return;
            for (int s = 0; s < 2; s++) {
                ModelPart thigh = s == 0 ? this.leftThigh : this.rightThigh;
                ModelPart shin = s == 0 ? this.leftShin : this.rightShin;
                ModelPart meta = s == 0 ? this.leftMeta : this.rightMeta;
                ModelPart foot = s == 0 ? this.leftFoot : this.rightFoot;
                thigh.xRot += 1.30F * k;                                   // swept back along the belly
                thigh.zRot += (s == 0 ? 0.06F : -0.06F) * k;                // in against the body
                shin.xRot -= 0.80F * k;                                    // the knee straightened
                meta.xRot += 0.70F * k;
                foot.xRot += 1.00F * k;                                    // the toes pointed back
            }
        }

        /** The arms folded against the chest, the fingers curled. */
        private void tuckArms(float upper, float fore, float hand, float k) {
            this.leftUpperArm.xRot += upper * k;
            this.rightUpperArm.xRot += upper * k;
            this.leftUpperArm.zRot += 0.08F * k;
            this.rightUpperArm.zRot -= 0.08F * k;
            this.leftForearm.xRot -= fore * k;
            this.rightForearm.xRot -= fore * k;
            this.leftHand.xRot -= hand * k;
            this.rightHand.xRot -= hand * k;
            for (ModelPart f : this.leftFingers) f.xRot += 0.3F * k;
            for (ModelPart f : this.rightFingers) f.xRot += 0.3F * k;
        }

        /** Wading (on its feet, over the walk): head up, the tail lifted clear of the water, the arms drawn in. */
        private void wading(float we) {
            this.neck1.xRot -= 0.12F * we;
            this.head.xRot += 0.08F * we;
            this.tail[0].xRot += 0.10F * we;
            this.leftUpperArm.xRot += 0.18F * we;
            this.rightUpperArm.xRot += 0.18F * we;
            this.leftForearm.xRot -= 0.28F * we;
            this.rightForearm.xRot -= 0.28F * we;
        }

        /** Heaving itself up a bank: the body pitched up, the neck reaching over the edge, the legs driving. */
        private void hauling(float hl) {
            this.hips.xRot -= 0.20F * hl;
            this.neck1.xRot += 0.14F * hl;
            this.head.xRot += 0.06F * hl;
            this.leftThigh.xRot += 0.32F * hl;
            this.rightThigh.xRot += 0.18F * hl;
            this.leftShin.xRot += 0.25F * hl;
            this.rightShin.xRot += 0.35F * hl;
            this.leftUpperArm.xRot -= 0.45F * hl;
            this.rightUpperArm.xRot -= 0.45F * hl;
            this.leftForearm.xRot += 0.25F * hl;
            this.rightForearm.xRot += 0.25F * hl;
            this.tail[0].xRot -= 0.06F * hl;
        }
    }

    // =========================================================================================== four legs

    /** The quadruped rig (QuadrupedModel.java.tpl): sauropods, ceratopsians, stegosaurs, the ankylosaur, the cat, the
     *  Dimetrodon. */
    public static final class Quad {
        private final ModelPart hips, body, head, jaw;
        private final ModelPart[] neck, tail;
        private final ModelPart leftThigh, leftShin, leftMeta, leftFoot, rightThigh, rightShin, rightMeta, rightFoot;
        private final ModelPart leftUpperArm, leftForearm, leftHand, rightUpperArm, rightForearm, rightHand;
        private final ModelPart[] noToes = new ModelPart[0];
        /** How the neck's raise is shared out along it (more at the base). */
        private final float[] neckShare;
        /** Extra raise for a neck carried low at rest (the Nigersaurus mows the ground): its head must come up too. */
        private final float lowNeck;
        private final In in = new In();

        public Quad(ModelPart hips, ModelPart body, ModelPart[] neck, ModelPart head, ModelPart jaw, ModelPart[] tail,
                    ModelPart leftThigh, ModelPart leftShin, ModelPart leftMeta, ModelPart leftFoot,
                    ModelPart rightThigh, ModelPart rightShin, ModelPart rightMeta, ModelPart rightFoot,
                    ModelPart leftUpperArm, ModelPart leftForearm, ModelPart leftHand,
                    ModelPart rightUpperArm, ModelPart rightForearm, ModelPart rightHand) {
            this.hips = hips;
            this.body = body;
            this.neck = neck;
            this.head = head;
            this.jaw = jaw;
            this.tail = tail;
            this.leftThigh = leftThigh;
            this.leftShin = leftShin;
            this.leftMeta = leftMeta;
            this.leftFoot = leftFoot;
            this.rightThigh = rightThigh;
            this.rightShin = rightShin;
            this.rightMeta = rightMeta;
            this.rightFoot = rightFoot;
            this.leftUpperArm = leftUpperArm;
            this.leftForearm = leftForearm;
            this.leftHand = leftHand;
            this.rightUpperArm = rightUpperArm;
            this.rightForearm = rightForearm;
            this.rightHand = rightHand;
            this.neckShare = share(neck.length);
            // (built with the freshly baked model: the rest pose) the neck's rest pitch, - = pointing up
            float pitch = hips.xRot + body.xRot;
            for (ModelPart n : neck) pitch += n.xRot;
            this.lowNeck = Math.max(0.0F, pitch + 0.15F) * 0.9F;
        }

        public void apply(IndominusAnimState a, float pt, float life) {
            // (the leap pose rides on this layer: the Smilodon's pounce over a gap)
            LeapAnimator.quad(a, pt, life, this.hips, this.neck, this.head, this.tail, this.leftThigh, this.leftShin, this.rightThigh,
                    this.rightShin, this.leftUpperArm, this.leftForearm, this.rightUpperArm, this.rightForearm);
            In in = this.in;
            if (!in.read(a, pt, life)) return;
            if (in.sw > 0.001F) {
                switch (in.style) {
                    case SAUROPOD -> this.sauropod(in);
                    case CROCODILIAN -> this.crocodilian(in);
                    case CAT -> this.dogPaddle(in, true);
                    default -> this.dogPaddle(in, false);
                }
                this.hips.y += in.sink;
            }
            if (in.we > 0.001F) this.wading(in.we, in.style == SwimStyle.SAUROPOD);
            if (in.hl > 0.001F) this.hauling(in.hl);
        }

        /** Raise (-) / lower (+) the neck, shared out along the chain. */
        private void bendNeck(float bend) {
            for (int i = 0; i < this.neck.length; i++) this.neck[i].xRot += bend * this.neckShare[i];
        }

        /** The heavy four-legged dog-paddle (and the cat's: high head, the fore paws doing the work). */
        private void dogPaddle(In in, boolean cat) {
            float sw = in.sw, d = Math.min(1.0F, in.d), ph = in.ph;
            float effort = 0.45F + 0.55F * d;
            // fore paws: reach and pull, left and right half a cycle apart; the hind legs kick on the diagonal
            float fAmp = (cat ? 0.58F : 0.44F) * effort;
            forePaddle(this.leftUpperArm, this.leftForearm, this.leftHand, ph, fAmp, cat ? 1.05F : 0.75F, cat ? 0.75F : 0.45F, sw);
            forePaddle(this.rightUpperArm, this.rightForearm, this.rightHand, ph + PI, fAmp, cat ? 1.05F : 0.75F, cat ? 0.75F : 0.45F, sw);
            float hAmp = (cat ? 0.26F : 0.34F) * effort;
            hindPaddle(this.leftThigh, this.leftShin, this.leftMeta, this.leftFoot, this.noToes, 1.0F, ph + PI, hAmp, sw);
            hindPaddle(this.rightThigh, this.rightShin, this.rightMeta, this.rightFoot, this.noToes, -1.0F, ph, hAmp, sw);
            // the body: tail-low, nose up (the heavy front held up by the paddling), bobbing with each pull
            this.hips.xRot += (cat ? -0.13F : -0.09F) * sw + in.pitch;
            this.hips.y -= 0.6F * effort * Mth.sin(2.0F * ph - 0.4F) * sw;
            this.hips.zRot += 0.03F * effort * Mth.sin(ph) * sw - 0.07F * in.turn;
            this.body.zRot -= 0.02F * effort * Mth.sin(ph) * sw;
            // the head held up, the snout clear of the water (a cat's chin up); steady against the bob
            this.bendNeck((cat ? -0.42F : -0.30F - this.lowNeck) * sw);
            this.head.xRot += ((cat ? 0.28F : 0.18F + 0.4F * this.lowNeck) + 0.02F * Mth.cos(2.0F * ph - 0.4F)) * sw;
            this.neck[0].yRot += 0.08F * in.turn;
            this.jaw.xRot += (cat ? 0.0F : 0.02F) * d * sw;
            // the tail floats out behind and sculls a little
            this.tail[0].xRot += 0.10F * sw;
            wave(this.tail, (0.03F + 0.04F * d) * sw, ph, 0.5F, 0.4F, 1.0F);
        }

        /** Sauropods: floating high; the fore limbs punt in long slow strokes, the neck up like a snorkel. */
        private void sauropod(In in) {
            float sw = in.sw, d = Math.min(1.0F, in.d), ph = in.ph;
            float effort = 0.5F + 0.5F * d;
            // fore limbs: long slow punting strokes (reach well forward, sweep back on a straight limb)
            forePaddle(this.leftUpperArm, this.leftForearm, this.leftHand, ph, 0.36F * effort, 0.45F, 0.30F, sw);
            forePaddle(this.rightUpperArm, this.rightForearm, this.rightHand, ph + PI, 0.36F * effort, 0.45F, 0.30F, sw);
            // hind legs trailing out behind, a lazy kick
            for (int s = 0; s < 2; s++) {
                float side = s == 0 ? 1.0F : -1.0F;
                float kick = 0.09F * effort * Mth.sin(ph + (s == 0 ? PI * 0.5F : PI * 1.5F));
                (s == 0 ? this.leftThigh : this.rightThigh).xRot += (0.34F + kick) * sw;
                (s == 0 ? this.leftThigh : this.rightThigh).zRot -= side * 0.04F * sw;
                (s == 0 ? this.leftShin : this.rightShin).xRot += (0.05F + 0.12F * Math.max(0.0F, -kick * 8.0F)) * sw;
                (s == 0 ? this.leftMeta : this.rightMeta).xRot += 0.08F * sw;
                (s == 0 ? this.leftFoot : this.rightFoot).xRot += 0.45F * sw;
            }
            // the body floating level, a slow roll with the strokes
            this.hips.xRot += in.pitch;
            this.hips.y -= 0.45F * Mth.sin(2.0F * ph - 0.4F) * sw;
            this.hips.zRot += 0.018F * Mth.sin(ph) * sw - 0.05F * in.turn;
            // the neck up and forward like a snorkel, the head level; it leads into turns
            this.bendNeck(-(0.26F + this.lowNeck) * sw);
            this.head.xRot += (0.16F + 0.5F * this.lowNeck) * sw;
            for (int i = 0; i < this.neck.length; i++) this.neck[i].yRot += 0.05F * in.turn * this.neckShare[i] * this.neck.length * 0.5F;
            // the tail floats up level behind and waves slowly
            this.tail[0].xRot += 0.22F * sw;
            wave(this.tail, (0.02F + 0.025F * d) * sw, ph * 0.7F, 0.45F, 0.3F, 1.2F);
        }

        /** The Dimetrodon: legs folded back at speed, the body and tail sweeping in an S, the head low and steady. */
        private void crocodilian(In in) {
            float sw = in.sw, d = Math.min(1.0F, in.d), ph = in.ph;
            float fold = IndominusAnimState.smooth(Math.min(1.0F, in.d * 1.5F)) * sw;   // at speed: folded back
            float spread = sw - fold;                                                     // idling: spread for balance
            float amp = (0.05F + 0.09F * d) * sw;
            // the S: hips, trunk and tail swing against each other; the neck cancels it so the head runs true
            float hy = 0.45F * amp * Mth.sin(ph);
            float by = -0.8F * amp * Mth.sin(ph - 0.7F);
            this.hips.yRot += hy;
            this.body.yRot += by + 0.04F * in.turn;
            this.neck[0].yRot -= 0.9F * (hy + by) - 0.08F * in.turn;
            wave(this.tail, amp * 1.6F, ph - 1.2F, 0.6F, 0.3F, 1.1F);
            this.hips.zRot -= 0.05F * in.turn;
            this.hips.xRot += in.pitch;
            this.hips.y -= 0.25F * Mth.sin(2.0F * ph) * sw;
            // limbs: folded back flat against the flanks (fore and hind), or spread out sculling slowly
            this.leftUpperArm.xRot += 0.95F * fold;
            this.rightUpperArm.xRot += 0.95F * fold;
            this.leftUpperArm.zRot += 0.55F * fold;
            this.rightUpperArm.zRot -= 0.55F * fold;
            this.leftForearm.zRot -= 0.5F * fold;
            this.rightForearm.zRot += 0.5F * fold;
            this.leftHand.xRot += 0.6F * fold;
            this.rightHand.xRot += 0.6F * fold;
            this.leftThigh.xRot += 1.0F * fold;
            this.rightThigh.xRot += 1.0F * fold;
            this.leftThigh.zRot += 0.5F * fold;
            this.rightThigh.zRot -= 0.5F * fold;
            this.leftShin.zRot -= 0.45F * fold;
            this.rightShin.zRot += 0.45F * fold;
            this.leftFoot.xRot += 0.7F * fold;
            this.rightFoot.xRot += 0.7F * fold;
            float scull = 0.18F * Mth.sin(ph) * spread;
            this.leftUpperArm.xRot += scull;
            this.rightUpperArm.xRot -= scull;
            this.leftThigh.xRot -= scull;
            this.rightThigh.xRot += scull;
            this.leftUpperArm.zRot -= 0.15F * spread;                    // out to the sides
            this.rightUpperArm.zRot += 0.15F * spread;
            // the head low: the snout along the surface
            this.neck[0].xRot -= 0.06F * sw;
            this.head.xRot += 0.02F * sw;
        }

        /** Wading: head up, the tail lifted clear. */
        private void wading(float we, boolean sauropod) {
            this.bendNeck((sauropod ? -0.10F : -0.12F) * we);
            this.head.xRot += 0.06F * we;
            this.tail[0].xRot += 0.08F * we;
        }

        /** Heaving up a bank: the fore limbs reach up over the edge, the body pitched up, the hind legs drive. */
        private void hauling(float hl) {
            this.hips.xRot -= 0.18F * hl;
            this.leftUpperArm.xRot -= 0.55F * hl;
            this.rightUpperArm.xRot -= 0.40F * hl;
            this.leftForearm.xRot -= 0.25F * hl;
            this.rightForearm.xRot -= 0.35F * hl;
            this.leftThigh.xRot += 0.30F * hl;
            this.rightThigh.xRot += 0.22F * hl;
            this.bendNeck(0.10F * hl);
            this.tail[0].xRot -= 0.05F * hl;
        }
    }

    // =========================================================================================== duck-bills

    /** The hadrosaur rig (HadrosaurModel.java.tpl). */
    public static final class Hadro {
        private final ModelPart hips, body, head, jaw;
        private final ModelPart[] neck, tail;
        private final ModelPart leftThigh, leftShin, leftMeta, leftFoot, rightThigh, rightShin, rightMeta, rightFoot;
        private final ModelPart leftUpperArm, leftForearm, leftHand, rightUpperArm, rightForearm, rightHand;
        private final ModelPart[] noToes = new ModelPart[0];
        private final float[] neckShare;
        private final In in = new In();

        public Hadro(ModelPart hips, ModelPart body, ModelPart[] neck, ModelPart head, ModelPart jaw, ModelPart[] tail,
                     ModelPart leftThigh, ModelPart leftShin, ModelPart leftMeta, ModelPart leftFoot,
                     ModelPart rightThigh, ModelPart rightShin, ModelPart rightMeta, ModelPart rightFoot,
                     ModelPart leftUpperArm, ModelPart leftForearm, ModelPart leftHand,
                     ModelPart rightUpperArm, ModelPart rightForearm, ModelPart rightHand) {
            this.hips = hips;
            this.body = body;
            this.neck = neck;
            this.head = head;
            this.jaw = jaw;
            this.tail = tail;
            this.leftThigh = leftThigh;
            this.leftShin = leftShin;
            this.leftMeta = leftMeta;
            this.leftFoot = leftFoot;
            this.rightThigh = rightThigh;
            this.rightShin = rightShin;
            this.rightMeta = rightMeta;
            this.rightFoot = rightFoot;
            this.leftUpperArm = leftUpperArm;
            this.leftForearm = leftForearm;
            this.leftHand = leftHand;
            this.rightUpperArm = rightUpperArm;
            this.rightForearm = rightForearm;
            this.rightHand = rightHand;
            this.neckShare = share(neck.length);
        }

        public void apply(IndominusAnimState a, float pt, float life) {
            In in = this.in;
            if (!in.read(a, pt, life)) return;
            if (in.sw > 0.001F) {
                this.swim(in);
                this.hips.y += in.sink;
            }
            if (in.we > 0.001F) {
                for (int i = 0; i < this.neck.length; i++) this.neck[i].xRot -= 0.12F * in.we * this.neckShare[i];
                this.head.xRot += 0.07F * in.we;
                this.tail[0].xRot += 0.08F * in.we;
            }
            if (in.hl > 0.001F) {
                float hl = in.hl;
                this.hips.xRot -= 0.18F * hl;
                this.leftUpperArm.xRot -= 0.5F * hl;
                this.rightUpperArm.xRot -= 0.38F * hl;
                this.leftForearm.xRot -= 0.25F * hl;
                this.rightForearm.xRot -= 0.3F * hl;
                this.leftThigh.xRot += 0.3F * hl;
                this.rightThigh.xRot += 0.2F * hl;
                for (int i = 0; i < this.neck.length; i++) this.neck[i].xRot += 0.1F * hl * this.neckShare[i];
            }
        }

        /** The deep tail sculls, the hind legs paddle, the fore limbs dog-paddle between them, the neck held high. */
        private void swim(In in) {
            float sw = in.sw, d = Math.min(1.0F, in.d), ph = in.ph;
            float effort = 0.45F + 0.55F * d;
            float hAmp = (0.40F + 0.25F * d);
            hindPaddle(this.leftThigh, this.leftShin, this.leftMeta, this.leftFoot, this.noToes, 1.0F, ph, hAmp, sw);
            hindPaddle(this.rightThigh, this.rightShin, this.rightMeta, this.rightFoot, this.noToes, -1.0F, ph + PI, hAmp, sw);
            // the fore limbs a quarter cycle behind the hind leg of their side
            forePaddle(this.leftUpperArm, this.leftForearm, this.leftHand, ph + PI * 0.5F, 0.26F * effort, 0.7F, 0.4F, sw);
            forePaddle(this.rightUpperArm, this.rightForearm, this.rightHand, ph + PI * 1.5F, 0.26F * effort, 0.7F, 0.4F, sw);
            // the body: level, a little nose-up, rising on the strokes; banking into turns
            this.hips.xRot += -0.06F * sw + in.pitch;
            this.hips.y -= 0.55F * effort * Mth.sin(2.0F * ph - 0.5F) * sw;
            this.hips.zRot += 0.03F * effort * Mth.sin(ph) * sw - 0.07F * in.turn;
            this.hips.yRot += 0.02F * effort * Mth.cos(ph) * sw;
            // the neck high, the head level: crest and nostrils clear of the water
            for (int i = 0; i < this.neck.length; i++) this.neck[i].xRot -= 0.40F * sw * this.neckShare[i];
            this.head.xRot += (0.14F + 0.02F * Mth.cos(2.0F * ph - 0.5F)) * sw;
            this.neck[0].yRot += 0.09F * in.turn;
            // the deep tail: the main propeller - a strong travelling wave
            this.tail[0].xRot += 0.06F * sw;
            wave(this.tail, (0.04F + 0.06F * d) * sw, ph, 0.55F, 0.3F, 1.1F);
        }
    }

    /** Weights sharing a bend along a chain, more at the base (sum 1). */
    static float[] share(int n) {
        float[] w = new float[n];
        float sum = 0.0F;
        for (int i = 0; i < n; i++) {
            w[i] = (float) (n - i) * (n - i) + 0.5F * n;
            sum += w[i];
        }
        for (int i = 0; i < n; i++) w[i] /= sum;
        return w;
    }
}
