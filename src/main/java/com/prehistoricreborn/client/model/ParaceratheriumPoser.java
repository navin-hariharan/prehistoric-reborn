package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Paraceratherium's own poses, layered over the shared QUADRUPED rig's animation (ParaceratheriumModel is generated
 * from QuadrupedModel.java.tpl; this runs after its setupAnim and the feeding layer - see ParaceratheriumRenderer.Posed
 * and the anim harness's ParacerHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests
 * it on the real model. Walking, trotting and running it never touches the legs (the planted feet): only the rearing
 * stomp, the kick and the dust bath move them.
 * <ul>
 *   <li><b>The prehensile upper lip</b>: it twitches as it breathes and sniffs; browsing (the feeding layer has the mouth
 *       on a plant) it reaches out and CURLS round the twigs, pulls, and lets go, over and over.</li>
 *   <li><b>The ears</b>: big and mobile - they flick now and then, turn to sounds when it is alert, are pinned back in
 *       its threat (a mother over her calf) and FAN slowly to shed heat in a hot biome.</li>
 *   <li><b>Necking</b> (rival males): the neck held up and bowed toward the rival; every HEADBUTT is a great sideways
 *       swing of the neck, the head clubbed into the other's neck and shoulder. In a fight the HEADBUTT is the same
 *       swing, to one side.</li>
 *   <li><b>The rearing stomp</b> (a STOMP that is a blow, not the pawing of a warning): it rears up on its hind legs,
 *       the fore legs folded, the neck flung back - and comes down on whatever is in front of it.</li>
 *   <li><b>The kick</b> (TAIL_WHIP): one hind leg lashed out backward.</li>
 *   <li><b>The dust bath</b> (lying down): it rolls onto its side and back, the legs pawing the air.</li>
 *   <li><b>Guarding</b>: a mother over her calf holds her head high, ears back; a calf sheltering under her ducks its
 *       head low.</li>
 *   <li><b>Tusks</b>: each animal's own size (Paraceratherium#tuskScale).</li>
 * </ul>
 */
public final class ParaceratheriumPoser {
    private final ParaceratheriumModel<?> m;
    private final ModelPart[] tusks;

    public ParaceratheriumPoser(ParaceratheriumModel<?> m) {
        this.m = m;
        this.tusks = new ModelPart[] {m.head.getChild("tuskL"), m.head.getChild("tuskR"), m.jaw.getChild("lowerTuskL"), m.jaw.getChild("lowerTuskR")};
    }

    /** The animal's state for the poser (filled in by the renderer each frame, or by the harness). */
    public static final class Inputs {
        /** 0..1: the feeding layer has the mouth on a plant (FeedingPose#feedAim). */
        public float feed;
        /** 0..1 necking a rival (eased), and the side the rival stands on (1 its left .. -1 its right, eased). */
        public float neck;
        public float neckSide = 1.0F;
        /** 0..1 rolling in a dust bath (eased). */
        public float dust;
        /** 0..1 a mother standing over her calf / a calf sheltering under her (eased). */
        public float guard;
        /** 0..1 the STOMP playing is the rearing stomp (eased). */
        public float rear;
        /** 0..1 how hot the biome is (ear fanning). */
        public float heat;
        /** This animal's tusk size (x the model's). */
        public float tusk = 1.0F;
        public boolean baby;
    }

    /**
     * @param a    the animal's animation state
     * @param pt   partial tick
     * @param age  ageInTicks
     * @param life 1 alive .. 0 dead (the death collapse owns the body)
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, Inputs in) {
        // the tusks: this animal's own size (the template already shrank a calf's)
        float ts = Mth.clamp(in.tusk, 0.6F, 1.6F);
        for (ModelPart t : this.tusks) {
            t.yScale *= ts;
            t.xScale *= (float) Math.sqrt(ts);
            t.zScale *= (float) Math.sqrt(ts);
        }
        if (life <= 0.0F) return;
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float k = life * (1.0F - swim);
        this.lip(a, pt, age, k, in);
        this.ears(a, pt, age, k, down, in);
        float up = k * (1.0F - down);
        if (up > 0.0F) {
            this.neckSwing(a, pt, age, up, in);
            this.guard(up, in);
            this.rear(a, pt, up, in);
            this.kick(a, pt, up);
        }
        float dust = IndominusAnimState.smooth(Mth.clamp(in.dust, 0.0F, 1.0F)) * k * down;
        if (dust > 0.0F) this.dustBath(age, dust);
    }

    /** The prehensile upper lip: a twitch as it breathes and sniffs; browsing, it reaches, curls round a twig, pulls. */
    private void lip(IndominusAnimState a, float pt, float age, float k, Inputs in) {
        ModelPart lip = this.m.upperLip;
        lip.xRot += 0.04F * Mth.sin(age * 0.23F) * k;
        lip.yRot += 0.03F * Mth.sin(age * 0.17F + 1.3F) * k;
        float sniff = a.action(IndominusAction.SNIFF, pt);
        if (sniff >= 0.0F) {
            float e = bell(sniff, 0.5F, 0.45F) * k;
            lip.xRot += 0.08F * Mth.sin(age * 2.1F) * e;
            lip.z -= 0.3F * e;
        }
        float feed = Mth.clamp(in.feed, 0.0F, 1.0F) * k;
        float chew = Math.max(a.action(IndominusAction.CHEW, pt), a.action(IndominusAction.TEAR, pt));
        if (chew >= 0.0F) feed = Math.max(feed, bell(chew, 0.5F, 0.5F) * k);
        if (feed <= 0.0F) return;
        // reach out (the tip lifted forward), curl down and back round the twig, pull - about once a second
        float cyc = age * 0.33F;
        float grasp = 0.5F + 0.5F * Mth.sin(cyc);
        lip.z -= (0.5F + 0.4F * (1.0F - grasp)) * feed;
        lip.xRot += (-0.22F + 0.5F * grasp) * feed;
        lip.yRot += 0.08F * Mth.sin(cyc * 0.5F) * feed;
        lip.xScale *= 1.0F - 0.08F * grasp * feed;            // (the lip bunches as it curls)
    }

    /** Ears: flicks, turned to a sound when alert, pinned back in a threat, fanning in the heat. */
    private void ears(IndominusAnimState a, float pt, float age, float k, float down, Inputs in) {
        float alert = Mth.clamp(a.alert.get(pt), 0.0F, 1.0F);
        float threat = Math.max(a.stateWeight(IndominusState.THREAT, pt), Mth.clamp(in.guard, 0.0F, 1.0F) * (in.baby ? 0.0F : 1.0F));
        float heat = Mth.clamp(in.heat, 0.0F, 1.0F) * (1.0F - threat);
        for (int i = 0; i < 2; i++) {
            ModelPart ear = i == 0 ? this.m.earL : this.m.earR;
            float s = i == 0 ? 1.0F : -1.0F;
            // a flick every few seconds (each ear on its own beat)
            float beat = Mth.sin(age * 0.11F + i * 2.4F);
            float flick = beat > 0.93F ? (beat - 0.93F) / 0.07F : 0.0F;
            ear.xRot += -0.25F * flick * k;
            // alert: pricked up and turned forward
            ear.xRot -= 0.15F * alert * k;
            ear.zRot -= s * 0.2F * alert * k;
            // the threat: pinned back flat along the head
            ear.xRot += 0.75F * threat * k;
            ear.zRot += s * 0.25F * threat * k;
            // heat: slow fanning, forward and back (the blood vessels of the big ears shed heat)
            ear.yRot += s * 0.35F * Mth.sin(age * 0.32F + i * 0.8F) * heat * k;
            // asleep: drooped
            ear.zRot += s * 0.3F * down * k;
        }
    }

    /** Necking: the neck held up and bowed toward the rival; a HEADBUTT is a great sideways swing of the neck. */
    private void neckSwing(IndominusAnimState a, float pt, float age, float k, Inputs in) {
        float neck = IndominusAnimState.smooth(Mth.clamp(in.neck, 0.0F, 1.0F)) * k;
        float side = Mth.clamp(in.neckSide, -1.0F, 1.0F);
        ModelPart[] chain = {this.m.neck1, this.m.neck2, this.m.neck3};
        if (neck > 0.0F) {
            this.m.neck1.xRot -= 0.18F * neck;                                  // up and bowed toward the rival
            for (ModelPart n : chain) n.yRot += side * 0.06F * neck;
            this.m.head.xRot += 0.12F * neck;
            this.m.head.yRot += side * 0.1F * neck;
            this.m.head.zRot += side * 0.06F * Mth.sin(age * 0.07F) * neck;
        }
        float t = a.action(IndominusAction.HEADBUTT, pt);
        if (t < 0.0F) return;
        float s = neck > 0.0F ? (side >= 0.0F ? 1.0F : -1.0F) : (a.actionSide(IndominusAction.HEADBUTT) >= 0 ? 1.0F : -1.0F);
        float wind = bell(t, 0.22F, 0.2F) * k;                // swung away first
        float swing = bell(t, 0.5F, 0.2F) * k;                // then hard into the other side
        float w = -0.22F * wind + 0.42F * swing;
        this.m.neck1.yRot += s * w * 0.8F;
        this.m.neck2.yRot += s * w;
        this.m.neck3.yRot += s * w * 0.9F;
        this.m.neck1.zRot -= s * w * 0.25F;
        this.m.head.zRot += s * 0.35F * swing;
        this.m.head.yRot += s * 0.2F * swing;
        this.m.neck1.xRot += 0.08F * swing;                    // (dropped a little into the blow)
    }

    /** A mother over her calf: head high, neck up; a calf under its mother: head ducked low. */
    private void guard(float k, Inputs in) {
        float g = IndominusAnimState.smooth(Mth.clamp(in.guard, 0.0F, 1.0F)) * k;
        if (g <= 0.0F) return;
        if (in.baby) {
            this.m.neck1.xRot += 0.25F * g;
            this.m.head.xRot += 0.15F * g;
        } else {
            this.m.neck1.xRot -= 0.16F * g;
            this.m.neck2.xRot -= 0.06F * g;
            this.m.head.xRot += 0.1F * g;
        }
    }

    /**
     * The REARING STOMP (on top of the template's STOMP, which only lifts one fore foot): the fore quarters reared high
     * on the hind legs, both fore legs folded, the neck flung back - then the slam (hit ~0.6).
     */
    private void rear(IndominusAnimState a, float pt, float k, Inputs in) {
        float r = Mth.clamp(in.rear, 0.0F, 1.0F) * k;
        float t = a.action(IndominusAction.STOMP, pt);
        if (r <= 0.0F || t < 0.0F) return;
        float up = bell(t, 0.36F, 0.3F) * r;
        float slam = bell(t, 0.62F, 0.1F) * r;
        this.m.body.xRot -= 0.55F * up;                        // the fore quarters up (about the hips)
        this.m.hips.xRot -= 0.08F * up;
        this.m.leftUpperArm.xRot -= 0.55F * up;                 // both fore legs folded up
        this.m.rightUpperArm.xRot -= 0.5F * up;
        this.m.leftForearm.xRot += 0.9F * up;
        this.m.rightForearm.xRot += 0.85F * up;
        this.m.leftThigh.xRot += 0.12F * up;                    // the hind legs take the weight, crouched a little
        this.m.rightThigh.xRot += 0.12F * up;
        this.m.leftShin.xRot -= 0.1F * up;
        this.m.rightShin.xRot -= 0.1F * up;
        this.m.neck1.xRot += 0.3F * up - 0.1F * slam;           // (the neck counterbalances, flung back as it rears)
        this.m.head.xRot += 0.15F * up + 0.12F * slam;
        this.m.ribcage.yScale *= 1.0F + 0.04F * slam;
    }

    /** The kick: one hind leg lashed out backward (TAIL_WHIP; the template turns the hindquarters toward it). */
    private void kick(IndominusAnimState a, float pt, float k) {
        float t = a.action(IndominusAction.TAIL_WHIP, pt);
        if (t < 0.0F) return;
        int s = a.actionSide(IndominusAction.TAIL_WHIP);
        float load = bell(t, 0.25F, 0.18F) * k;
        float lash = bell(t, 0.48F, 0.14F) * k;
        ModelPart thigh = s >= 0 ? this.m.leftThigh : this.m.rightThigh;
        ModelPart shin = s >= 0 ? this.m.leftShin : this.m.rightShin;
        ModelPart meta = s >= 0 ? this.m.leftMeta : this.m.rightMeta;
        thigh.xRot += -0.25F * load + 0.75F * lash;            // drawn forward, then lashed back
        shin.xRot += 0.3F * load - 0.45F * lash;
        meta.xRot += -0.15F * load + 0.3F * lash;
        this.m.body.xRot += 0.05F * lash;                      // the weight thrown onto the fore legs
        this.m.neck1.xRot += 0.06F * lash;
    }

    /** The dust bath (lying down): it rolls onto its side and back, the legs pawing at the air. */
    private void dustBath(float age, float d) {
        float roll = (0.32F + 0.18F * Mth.sin(age * 0.09F)) * d;
        this.m.hips.zRot += roll;
        this.m.body.zRot += 0.1F * roll;
        float paw = Mth.sin(age * 0.45F) * d;
        this.m.leftUpperArm.xRot += 0.25F * paw;
        this.m.rightUpperArm.xRot -= 0.2F * paw;
        this.m.leftThigh.xRot -= 0.18F * paw;
        this.m.rightThigh.xRot += 0.15F * paw;
        this.m.neck1.zRot -= 0.25F * roll;                     // the head kept up out of the dust
        this.m.neck1.xRot -= 0.12F * d;
        this.m.head.zRot -= 0.3F * roll;
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float q = 1.0F - d * d;
        return q * q;
    }
}
