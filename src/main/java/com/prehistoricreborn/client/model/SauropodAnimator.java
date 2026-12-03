package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.sauropod.SauropodPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The SAUROPOD animation layer of the quadruped rig: every QuadrupedModel (QuadrupedModel.java.tpl) applies it on top
 * of its own layers when the entity is a {@link SauropodPose} (the long-necked giants, entity/sauropod). It adds:
 * <ul>
 *   <li><b>The long neck's reach</b> ({@link SauropodPose#neckReach}): bent down the whole chain to graze and drink at
 *       the ground, stretched up to browse the tree tops or take food from a player's hand - in place of the quadruped
 *       FEED / DRINK head-dip (which is cancelled). The head keeps a natural angle: level when high, nose down at the
 *       grass. Lying down, the neck comes down too; dying, it falls.</li>
 *   <li><b>Rearing up</b> ({@link SauropodPose#rearAmount}): the whole body pitches up about the hip joint, the hind
 *       legs stay planted, the fore legs fold up in front of the chest, the tail comes down onto the ground as a prop,
 *       the head stretches for the leaves.</li>
 *   <li><b>The sneeze</b>: a slow breath in, head up and back, then a sharp jerk forward, jaws parting.</li>
 *   <li><b>The call</b> (the herd song): neck up, head raised, mouth open with a vibrato, the chest swelling.</li>
 * </ul>
 * Rig requirements: the parts every quadruped has (hips, body, ribcage, neck1..N, head, jaw, legs, tail1..N, nostrils).
 * The sizes come from the geometry: a long neck needs no constants here (the bend is shared out along the chain).
 */
public final class SauropodAnimator {
    /** Total bend of the neck chain (radians) taking the head up to full stretch (down: SauropodPose#neckDownBend). */
    private static final float UP_BEND = 0.42F;

    private final ModelPart hips, body, ribcage, head, jaw, nostrilL, nostrilR;
    private final ModelPart leftThigh, rightThigh, leftShin, rightShin;
    private final ModelPart leftUpperArm, rightUpperArm, leftForearm, rightForearm, leftHand, rightHand;
    private final ModelPart[] neck;
    private final ModelPart[] tail;
    private final float[] downWeights;
    private final float[] upWeights;

    public SauropodAnimator(ModelPart hips, ModelPart body, ModelPart ribcage, ModelPart[] neck, ModelPart head, ModelPart jaw,
                            ModelPart nostrilL, ModelPart nostrilR, ModelPart[] tail,
                            ModelPart leftThigh, ModelPart rightThigh, ModelPart leftShin, ModelPart rightShin,
                            ModelPart leftUpperArm, ModelPart rightUpperArm, ModelPart leftForearm, ModelPart rightForearm,
                            ModelPart leftHand, ModelPart rightHand) {
        this.hips = hips;
        this.body = body;
        this.ribcage = ribcage;
        this.neck = neck;
        this.head = head;
        this.jaw = jaw;
        this.nostrilL = nostrilL;
        this.nostrilR = nostrilR;
        this.tail = tail;
        this.leftThigh = leftThigh;
        this.rightThigh = rightThigh;
        this.leftShin = leftShin;
        this.rightShin = rightShin;
        this.leftUpperArm = leftUpperArm;
        this.rightUpperArm = rightUpperArm;
        this.leftForearm = leftForearm;
        this.rightForearm = rightForearm;
        this.leftHand = leftHand;
        this.rightHand = rightHand;
        // lowering, the whole neck bends (a little more at the base); raising, mostly the base lifts it
        int n = neck.length;
        this.downWeights = new float[n];
        this.upWeights = new float[n];
        float sd = 0.0F, su = 0.0F;
        for (int i = 0; i < n; i++) {
            this.downWeights[i] = 0.35F + (float) (n - i) * (n - i) / (n * n);
            this.upWeights[i] = (float) (n - i) * (n - i);
            sd += this.downWeights[i];
            su += this.upWeights[i];
        }
        for (int i = 0; i < n; i++) {
            this.downWeights[i] /= sd;
            this.upWeights[i] /= su;
        }
    }

    /**
     * Applies the layer (after the quadruped's own layers, before the hatchling proportions). feed / drink / down /
     * sleep / collapse are the template's state weights; life fades everything out as it dies.
     */
    public void apply(SauropodPose s, float pt, float age, float life, float feed, float drink, float down, float collapse) {
        // ---- cancel the quadruped's short-necked FEED / DRINK head dip (the reach below replaces it)
        float low = Math.max(feed, drink) * life;
        this.neck[0].xRot -= (0.14F * feed + 0.18F * drink) * life;
        if (this.neck.length > 1) this.neck[1].xRot -= 0.06F * low;
        this.head.xRot -= (0.21F * feed + 0.29F * drink) * life;
        this.body.xRot -= 0.05F * low;

        // ---- the neck's reach: bent down along the chain, or stretched up from its base
        float reach = Mth.clamp(s.neckReach(pt), -1.0F, 1.0F) * life;
        float bend = reach < 0.0F ? -reach * s.neckDownBend() : -reach * UP_BEND;            // + = down
        bend += 1.1F * collapse;                                                        // dying: the neck falls
        this.bendNeck(bend);
        this.head.xRot -= bend * (bend > 0.0F ? 0.45F : 0.8F);
        // cropping leaves high up: the head works from side to side, tugging at the branches
        float hi = Math.max(0.0F, reach) * feed;
        this.head.zRot += Mth.sin(age * 0.21F) * 0.06F * hi;

        // ---- rearing up on the hind legs
        float rear = Mth.clamp(s.rearAmount(pt), 0.0F, 1.0F) * life;
        if (rear > 0.0F) {
            float e = rear * rear * (3.0F - 2.0F * rear);
            float a = e * s.maxRearAngle();
            this.hips.xRot -= a;                                       // the whole animal pitches up about the hips
            this.leftThigh.xRot += a * 0.92F;                          // the hind legs stay planted, a little flexed
            this.rightThigh.xRot += a * 0.92F;
            this.leftShin.xRot += 0.06F * e;
            this.rightShin.xRot += 0.06F * e;
            this.hips.y += 1.0F * e;
            this.leftUpperArm.xRot -= 0.55F * e;                       // the fore legs fold up in front of the chest
            this.rightUpperArm.xRot -= 0.62F * e;
            this.leftForearm.xRot += 0.95F * e;
            this.rightForearm.xRot += 1.05F * e;
            this.leftHand.xRot += 0.35F * e;
            this.rightHand.xRot += 0.35F * e;
            this.tail[0].xRot += a * 0.55F;                             // the tail comes down onto the ground as a prop
            for (int i = 1; i < this.tail.length; i++) this.tail[i].xRot += 0.03F * e;
            this.bendNeck(a * 0.35F);                                   // the neck leans forward over the chest
            this.head.xRot -= 0.25F * e;                                // the head stretches up for the leaves
        }

        // ---- the sneeze
        float t = s.sneezeProgress(pt);
        if (t >= 0.0F) {
            float in = bell(t, 0.3F, 0.28F) * life;
            float jerk = bell(t, 0.55F, 0.12F) * life;
            this.head.xRot += -0.32F * in + 0.5F * jerk;
            this.neck[this.neck.length - 1].xRot += -0.08F * in + 0.2F * jerk;
            this.bendNeck(-0.12F * in + 0.12F * jerk);
            this.jaw.xRot += 0.1F * in + 0.28F * bell(t, 0.58F, 0.16F) * life;
            float flare = 1.0F + 0.45F * in;
            this.nostrilL.xScale *= flare;
            this.nostrilR.xScale *= flare;
            this.ribcage.yScale += 0.05F * in;
            this.body.xRot += 0.03F * jerk;
        }

        // ---- the call (the herd song)
        float c = s.songProgress(pt);
        if (c >= 0.0F) {
            float e = env(c, 0.18F, 0.25F) * life;
            this.bendNeck(-0.3F * e);
            this.head.xRot -= 0.35F * e;
            this.jaw.xRot += (0.42F + 0.05F * Mth.sin(age * 2.1F)) * e;
            this.ribcage.yScale += 0.05F * e;
            this.ribcage.xScale += 0.03F * e;
            for (int i = 0; i < Math.min(3, this.neck.length); i++) this.neck[i].xScale += 0.04F * e * (3 - i) / 3.0F;   // the throat swells
        }
        this.jaw.xRot = Mth.clamp(this.jaw.xRot, -0.1F, 0.9F);
    }

    /** Shares a bend (radians, + = down) out along the neck chain. */
    private void bendNeck(float bend) {
        float[] w = bend >= 0.0F ? this.downWeights : this.upWeights;
        for (int i = 0; i < this.neck.length; i++) this.neck[i].xRot += bend * w[i];
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float k = 1.0F - d * d;
        return k * k;
    }

    private static float env(float t, float in, float out) {
        return smooth(t / in) * (1.0F - smooth((t - (1.0F - out)) / out));
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }
}
