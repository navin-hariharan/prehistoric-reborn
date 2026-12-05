package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * The Raphus rex's own touches, layered over the shared rig's animation (RaphusRexModel is generated from the shared
 * template; this runs after its setupAnim - see RaphusRexRenderer.Posed, and the anim harness):
 * <ul>
 *   <li>the <b>dodo's strut</b> at a walk: the pigeon-like head-bob (the head thrust forward on every step, then held
 *       while the body catches up) and a waddling roll of the hips, the tail swinging with it; it fades out at a trot
 *       and a run, where the coat is pressed flat by the wind</li>
 *   <li>the <b>feather display</b> (the display flag, which the template's arm fan also reads: the stubby wings spread):
 *       the whole coat puffed up, the crest raised, the chest swelling</li>
 *   <li>the <b>dust bath</b>: the body-shake while lying down becomes a wriggle, the coat fluffed up</li>
 *   <li>a bird's <b>head-cock</b>: alert, it tilts its head to look with one eye, then the other</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class RaphusRexPoser {
    /** The parts the coat's plumes grow from (the generated model's feather0..N, children of these). */
    private static final String[] COAT_ROOTS = {"neck1", "neck2", "neck3", "body", "hips", "tail1", "tail2", "leftThigh", "rightThigh",
            "leftUpperArm", "rightUpperArm"};

    /** How far the head is lifted / the beak tipped up over the shared feeding and sleeping poses (radians). */
    static final float FEED_NECK = 0.22F, FEED_HEAD = 0.62F, SLEEP_HEAD = 0.2F, SLEEP_NECK = 0.06F;

    private final RaphusRexModel<?> m;
    private final ModelPart[] coat;
    private final ModelPart[] tailTuft;
    private final ModelPart[] trousers;
    private final ModelPart[] lowFlank;

    public RaphusRexPoser(RaphusRexModel<?> m) {
        this.m = m;
        ModelPart[] roots = {m.neck1, m.neck2, m.neck3, m.body, m.hips, m.tail1, m.tail2, m.leftThigh, m.rightThigh, m.leftUpperArm,
                m.rightUpperArm};
        List<ModelPart> all = new ArrayList<>();
        List<ModelPart> tuft = new ArrayList<>();
        List<ModelPart> thighs = new ArrayList<>();
        List<ModelPart> flank = new ArrayList<>();
        for (int r = 0; r < roots.length; r++) {
            for (int i = 0; i < 1000; i++) {
                String name = "feather" + i;
                if (!roots[r].hasChild(name)) continue;
                ModelPart f = roots[r].getChild(name);
                all.add(f);
                if (COAT_ROOTS[r].startsWith("tail")) tuft.add(f);
                if (COAT_ROOTS[r].endsWith("Thigh")) thighs.add(f);
                // (read at construction, while every part is still at its rest pose: the plumes low on the flanks)
                if ((COAT_ROOTS[r].equals("body") || COAT_ROOTS[r].equals("hips")) && f.y > 3.0F && Math.abs(f.x) > 8.0F) flank.add(f);
            }
        }
        this.coat = all.toArray(ModelPart[]::new);
        this.tailTuft = tuft.toArray(ModelPart[]::new);
        this.trousers = thighs.toArray(ModelPart[]::new);
        this.lowFlank = flank.toArray(ModelPart[]::new);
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
        float walk = move * Mth.clamp(1.0F - 1.6F * trot - 2.0F * run, 0.0F, 1.0F) * (1.0F - a.stalk.get(pt));
        float ph = a.phase(pt);

        // ---- the strut: the head thrust forward on each step and held still, the hips rolling
        if (walk > 0.0F) {
            float b = 0.5F + 0.5F * Mth.sin(2.0F * ph);
            float shaped = b * b * (3.0F - 2.0F * b);
            float thrust = shaped - 0.5F;
            this.m.head.z -= 2.0F * thrust * walk;
            this.m.neck3.xRot += 0.04F * thrust * walk;
            this.m.head.xRot -= 0.04F * thrust * walk;
            this.m.hips.zRot += Mth.cos(ph) * 0.03F * walk;
            this.m.body.zRot -= Mth.cos(ph) * 0.015F * walk;
            this.m.tail1.yRot += Mth.sin(ph) * 0.05F * walk;
            this.m.tail2.yRot += Mth.sin(ph - 0.5F) * 0.03F * walk;
        }

        // ---- the feather display: the coat puffed up, the crest raised, the chest swelling
        float disp = IndominusAnimState.smooth(a.frillFlare.get(pt)) * life;
        // the dust bath: a wriggle while it lies down (the body-shake), the coat fluffed up
        float bath = 0.0F;
        float t = a.action(IndominusAction.SHAKE, pt);
        if (t >= 0.0F && down > 0.0F) {
            bath = Mth.sin(t * Mth.PI) * down * life;
            float f = t * Mth.PI * 10.0F;
            this.m.body.zRot += Mth.sin(f) * 0.1F * bath;
            this.m.hips.zRot -= Mth.sin(f + 0.8F) * 0.06F * bath;
            this.m.neck1.yRot += Mth.sin(f - 0.6F) * 0.12F * bath;
            this.m.leftUpperArm.zRot -= 0.5F * bath;
            this.m.rightUpperArm.zRot += 0.5F * bath;
        }
        float puff = Math.max(disp, 0.6F * bath);
        float flat = (0.12F * run + 0.06F * trot) * move + 0.2F * swim;           // the wind / the water presses the coat flat
        if (puff > 0.0F || flat > 0.0F) {
            for (int i = 0; i < this.coat.length; i++) {
                float ripple = 0.85F + 0.15F * Mth.sin(i * 0.9F + age * 0.6F);
                this.coat[i].xRot += 0.5F * puff * ripple - flat;
            }
            for (ModelPart f : this.tailTuft) f.xRot += 0.35F * puff;              // the tail tuft fans up
        }
        if (disp > 0.0F) {
            float quiver = Mth.sin(age * 2.2F) * 0.05F * disp;
            this.m.crestL.xRot += 0.45F * disp + quiver;
            this.m.crestR.xRot += 0.45F * disp - quiver;
            this.m.ribcage.xScale += 0.05F * disp;
            this.m.ribcage.yScale += 0.04F * disp;
            this.m.throat.yScale += 0.15F * disp;
        }

        // ---- the long, hooked beak: feeding, drinking and lying down, the shared poses (made for a T. rex's snout) would
        // drive its tip into the ground - the head is held a little higher, the beak tipped up (and nudging its eggs)
        float nudgeT = a.action(IndominusAction.EGG_NUDGE, pt);
        float nudge = nudgeT >= 0.0F ? Mth.sin(nudgeT * Mth.PI) : 0.0F;
        float feed = Math.max(Math.max(a.stateWeight(IndominusState.FEED, pt), a.stateWeight(IndominusState.DRINK, pt)), nudge) * life;
        float sleep = Math.max(a.stateWeight(IndominusState.SLEEP, pt), 0.6F * a.stateWeight(IndominusState.REST, pt)) * life;
        if (feed > 0.0F || sleep > 0.0F) {
            this.m.neck1.xRot -= FEED_NECK * feed;
            this.m.head.xRot -= FEED_HEAD * feed + SLEEP_HEAD * sleep;
            this.m.neck3.xRot -= SLEEP_NECK * sleep;
        }
        // lying down, the stubby wings are tucked up against the flanks (off the ground)
        if (down > 0.0F) {
            float tuck = down * life;
            this.m.leftForearm.xRot -= 0.7F * tuck;
            this.m.rightForearm.xRot -= 0.7F * tuck;
            this.m.leftUpperArm.zRot -= 0.25F * tuck;
            this.m.rightUpperArm.zRot += 0.25F * tuck;
            for (ModelPart f : this.trousers) f.xRot -= 0.6F * tuck;              // the thigh plumes swept back, off the ground
            for (ModelPart f : this.lowFlank) {                                   // and the low flank plumes splayed out
                f.zRot += (f.x > 0.0F ? 0.55F : -0.55F) * tuck;
                f.xRot -= 0.3F * tuck;
            }
        }

        // ---- a bird's head-cock: alert, it tilts its head to look with one eye, then the other
        float alert = a.alert.get(pt) * life * (1.0F - down);
        if (alert > 0.0F) {
            float tilt = Mth.sin(age * 0.045F) * Mth.clamp(Mth.sin(age * 0.045F) * 3.0F, -1.0F, 1.0F);
            this.m.head.zRot += 0.22F * tilt * alert;
        }
    }
}
