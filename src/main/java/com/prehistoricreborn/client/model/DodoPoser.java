package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * The dodo's own touches, layered over the shared rig's animation and the feeding layer (DodoModel is generated from the
 * shared biped template; this runs after its setupAnim - see DodoRenderer.Posed, and the anim harness):
 * <ul>
 *   <li>the <b>waddle</b>: a fat bird on short legs - at a walk the whole ball rolls from foot to foot, the head bobs
 *       like a pigeon's (thrust forward on each step, held while the body catches up) and the curly tail tuft wags;
 *       at a run the waddle turns into a comic, wobbling scurry, the stubby wings held out for balance</li>
 *   <li>the <b>wing-flap display</b> (the display flag, which the template's arm fan also reads: the stubby wings swing
 *       up and out): the wings flap fast and clumsily, the plumage is puffed up, the hood's tuft raised, the beak
 *       opened, the breast swelling - its greeting, its squabble over a melon and its bluff at a rival</li>
 *   <li>the <b>clumsy stumble</b> (the STAGGER action): it trips over its own feet - pitches forward onto its breast,
 *       wings flailing, and rights itself (Ice Age's dodos)</li>
 *   <li>the <b>big beak</b>: asleep (and resting) the bill is tucked down into the breast feathers; feeding, the
 *       feeding layer (BipedFeedPoser) puts the beak on the food</li>
 *   <li>a bird's <b>head-cock</b>: alert, it looks with one eye, then the other</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model. The legs
 * are never touched (the feet stay planted).
 */
public final class DodoPoser {
    private static final String[] COAT_ROOTS = {"neck1", "neck2", "neck3", "body", "hips", "tail1", "tail2", "leftThigh", "rightThigh",
            "leftUpperArm", "rightUpperArm"};

    /** The feeding layer's spec: the mouth {y, z} and chin {y, z} in the head's frame (geometry_dodo: the Raphus rex's head
     *  at 0.72x); a dodo swallows its fruit and seeds whole (no chewing). */
    public static final BipedFeedPoser.Spec FEED_SPEC = new BipedFeedPoser.Spec(2.05F, -29.75F, 6.25F, -29.75F, false, 0.0F);

    static final float SLEEP_HEAD = 0.45F, SLEEP_NECK = 0.25F;

    private final DodoModel<?> m;
    private final ModelPart[] coat;
    private final ModelPart[] tailTuft;
    private final ModelPart[] trousers;

    public DodoPoser(DodoModel<?> m) {
        this.m = m;
        ModelPart[] roots = {m.neck1, m.neck2, m.neck3, m.body, m.hips, m.tail1, m.tail2, m.leftThigh, m.rightThigh, m.leftUpperArm,
                m.rightUpperArm};
        List<ModelPart> all = new ArrayList<>();
        List<ModelPart> tuft = new ArrayList<>();
        List<ModelPart> thighs = new ArrayList<>();
        for (int r = 0; r < roots.length; r++) {
            for (int i = 0; i < 1000; i++) {
                String name = "feather" + i;
                if (!roots[r].hasChild(name)) continue;
                ModelPart f = roots[r].getChild(name);
                all.add(f);
                if (COAT_ROOTS[r].startsWith("tail")) tuft.add(f);
                if (COAT_ROOTS[r].endsWith("Thigh")) thighs.add(f);
            }
        }
        this.coat = all.toArray(ModelPart[]::new);
        this.tailTuft = tuft.toArray(ModelPart[]::new);
        this.trousers = thighs.toArray(ModelPart[]::new);
    }

    /** How many plumes it found (the harness checks the coat is all there). */
    public int coatSize() {
        return this.coat.length;
    }

    public void pose(IndominusAnimState a, float pt, float age, boolean dying) {
        if (a == null) return;
        float life = dying ? 0.0F : 1.0F;
        float down = Math.max(a.stateWeight(IndominusState.SLEEP, pt), Math.max(a.stateWeight(IndominusState.REST, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = a.swim.get(pt);
        float move = a.move.get(pt) * life * (1.0F - down) * (1.0F - swim);
        float trot = a.trot.get(pt);
        float run = a.run.get(pt);
        float walk = move * Mth.clamp(1.0F - 1.6F * trot - 2.0F * run, 0.0F, 1.0F);
        float scurry = move * Mth.clamp(trot + run, 0.0F, 1.0F);
        float ph = a.phase(pt);

        // ---- the waddle: the ball rolls from foot to foot, the head bobs, the tuft wags
        if (walk > 0.0F) {
            float b = 0.5F + 0.5F * Mth.sin(2.0F * ph);
            float shaped = b * b * (3.0F - 2.0F * b);
            float thrust = shaped - 0.5F;
            this.m.head.z -= 1.6F * thrust * walk;
            this.m.neck3.xRot += 0.05F * thrust * walk;
            this.m.head.xRot -= 0.05F * thrust * walk;
            this.m.hips.zRot += Mth.cos(ph) * 0.07F * walk;
            this.m.body.zRot += Mth.cos(ph) * 0.04F * walk;
            this.m.neck1.zRot -= Mth.cos(ph) * 0.05F * walk;
            this.m.tail1.yRot += Mth.sin(ph) * 0.12F * walk;
            this.m.tail2.yRot += Mth.sin(ph - 0.5F) * 0.06F * walk;
        }
        if (scurry > 0.0F) {                                                      // the wobbling scurry, wings out
            this.m.hips.zRot += Mth.cos(ph) * 0.06F * scurry;
            this.m.body.zRot += Mth.cos(ph + 0.4F) * 0.05F * scurry;
            this.m.leftUpperArm.zRot -= (0.45F + 0.12F * Mth.sin(ph * 2.0F)) * scurry;
            this.m.rightUpperArm.zRot += (0.45F + 0.12F * Mth.sin(ph * 2.0F + 1.3F)) * scurry;
            this.m.neck1.xRot += 0.12F * scurry;                                    // the head thrust forward
            this.m.tail1.yRot += Mth.sin(ph * 2.0F) * 0.08F * scurry;
        }

        // ---- the wing-flap display: the wings (spread by the template's arm fan) beat fast and clumsily
        float disp = IndominusAnimState.smooth(a.frillFlare.get(pt)) * life * (1.0F - down);
        if (disp > 0.0F) {
            float beat = Mth.sin(age * 1.9F);
            float beat2 = Mth.sin(age * 1.9F + 0.7F);                             // (not quite together: clumsy)
            this.m.leftUpperArm.zRot -= 0.35F * beat * disp;
            this.m.rightUpperArm.zRot += 0.35F * beat2 * disp;
            this.m.leftForearm.zRot -= 0.2F * beat * disp;
            this.m.rightForearm.zRot += 0.2F * beat2 * disp;
            this.m.leftUpperArm.zRot -= 0.3F * disp;                                // held well out, clear of the flank plumes,
            this.m.rightUpperArm.zRot += 0.3F * disp;
            float big = 1.0F + 0.3F * disp;                                         // the quills fanned (the wing looks bigger)
            this.m.leftUpperArm.xScale = this.m.leftUpperArm.yScale = this.m.leftUpperArm.zScale = big;
            this.m.rightUpperArm.xScale = this.m.rightUpperArm.yScale = this.m.rightUpperArm.zScale = big;
            this.m.crestL.xRot += 0.5F * disp;
            this.m.crestR.xRot += 0.5F * disp;
            this.m.ribcage.xScale += 0.05F * disp;
            this.m.ribcage.yScale += 0.04F * disp;
            this.m.throat.yScale += 0.12F * disp;
            this.m.neck1.xRot -= 0.12F * disp;                                      // chest out, head up ...
            this.m.head.xRot -= 0.1F * disp;
            this.m.jaw.xRot += (0.18F + 0.06F * Mth.sin(age * 0.9F)) * disp;       // ... beak open, honking
        }
        float puff = Math.max(disp, 0.0F);
        float flat = 0.08F * scurry + 0.2F * swim;
        if (puff > 0.0F || flat > 0.0F) {
            for (int i = 0; i < this.coat.length; i++) {
                float ripple = 0.85F + 0.15F * Mth.sin(i * 0.9F + age * 0.6F);
                this.coat[i].xRot += 0.4F * puff * ripple - flat;
            }
            for (ModelPart f : this.tailTuft) f.xRot += 0.3F * puff;
        }

        // ---- the clumsy stumble: pitches forward onto its breast, wings flailing, then rights itself
        float st = a.action(IndominusAction.STAGGER, pt);
        if (st >= 0.0F) {
            float fall = Mth.sin(Mth.clamp(st * 1.6F, 0.0F, 1.0F) * Mth.PI) * life;
            float flail = Mth.sin(st * Mth.PI) * life;
            this.m.body.xRot += 0.35F * fall;
            this.m.neck1.xRot += 0.25F * fall;
            this.m.head.xRot -= 0.3F * fall;                                       // the beak kept off the ground
            this.m.leftUpperArm.zRot -= (0.9F + 0.3F * Mth.sin(age * 2.4F)) * flail;
            this.m.rightUpperArm.zRot += (0.9F + 0.3F * Mth.sin(age * 2.4F + 1.1F)) * flail;
            this.m.tail1.xRot += 0.3F * flail;
            this.m.jaw.xRot += 0.25F * flail;
        }

        // ---- the long, hooked beak asleep (feeding: the feeding layer puts the beak on the food - left alone here)
        float sleep = Math.max(a.stateWeight(IndominusState.SLEEP, pt), 0.6F * a.stateWeight(IndominusState.REST, pt)) * life;
        if (sleep > 0.0F) {                                                        // the bill tucked into the breast
            this.m.neck1.xRot += SLEEP_NECK * sleep;
            this.m.neck3.xRot += 0.15F * sleep;
            this.m.head.xRot += SLEEP_HEAD * sleep;
        }
        if (down > 0.0F) {                                                         // sitting: wings and trousers tucked up
            float tuck = down * life;
            this.m.leftUpperArm.zRot += 0.1F * tuck;
            this.m.rightUpperArm.zRot -= 0.1F * tuck;
            for (ModelPart f : this.trousers) f.xRot -= 0.6F * tuck;
        }

        // ---- a bird's head-cock: alert, it looks with one eye, then the other
        float alert = a.alert.get(pt) * life * (1.0F - down);
        if (alert > 0.0F) {
            float tilt = Mth.sin(age * 0.05F) * Mth.clamp(Mth.sin(age * 0.05F) * 3.0F, -1.0F, 1.0F);
            this.m.head.zRot += 0.25F * tilt * alert;
        }
    }
}
