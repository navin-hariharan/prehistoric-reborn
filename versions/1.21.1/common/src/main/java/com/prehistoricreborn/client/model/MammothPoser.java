package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The woolly mammoth's own poses, layered over the shared QUADRUPED rig's animation (MammothModel is generated from
 * QuadrupedModel.java.tpl; this runs after its setupAnim - see MammothRenderer.Posed and the anim harness's
 * MammothHarness). Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it on the real model.
 * Only the head, the trunk, the ears and the tusks move: the hips, the body and the legs (the planted feet) are left
 * exactly as the shared animation put them.
 * <ul>
 *   <li><b>The trunk</b> (six segments): it sways, idly and with the stride; it is RAISED in an S-curve to TRUMPET (ROAR),
 *       held up and forward to SNIFF the air (SNIFF, the alert listen), reached down to touch (NUZZLE - the mourning
 *       touch too), CURLED back under the chin to carry an item for its owner, thrown up and back over the head to SPRAY,
 *       and curled out of the way of the tusks in the charge.</li>
 *   <li><b>The tusk swing</b> (HEADBUTT): the head drops and swings hard to one side and back, the tusks sweeping
 *       through; <b>the snow sweep</b>: the head low, swung slowly from side to side, the tusks scraping the snow.</li>
 *   <li><b>The ears</b>: spread out in the threat display, the trumpet and the charge; a flick now and then.</li>
 *   <li><b>The tusks</b>: each animal's own size (Mammoth#tuskScale: a bull's long and heavy, a cow's short and
 *       slender; a calf's milk tusks barely show).</li>
 * </ul>
 */
public final class MammothPoser {
    private static final float TWO_PI = (float) (Math.PI * 2.0D);
    private final MammothModel<?> m;
    private final ModelPart[] trunk;

    public MammothPoser(MammothModel<?> m) {
        this.m = m;
        this.trunk = new ModelPart[] {m.trunk1, m.trunk2, m.trunk3, m.trunk4, m.trunk5, m.trunk6};
    }

    /**
     * @param a      the animal's animation state
     * @param pt     partial tick
     * @param age    ageInTicks
     * @param life   1 alive .. 0 dead (the death collapse owns the body)
     * @param tusks  this animal's tusk size (x the model's: Mammoth#tuskScale)
     * @param baby   a calf (its milk tusks)
     * @param hold   0..1 carrying an item curled in its trunk (eased on the client)
     * @param spray  0..1 spraying from its trunk (eased)
     * @param sweep  0..1 sweeping snow with its tusks (eased)
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float tusks, boolean baby, float hold, float spray, float sweep) {
        float ts = Mth.clamp(tusks, 0.3F, 1.3F) * (baby ? 0.6F : 1.0F);
        for (ModelPart t : new ModelPart[] {this.m.tuskL, this.m.tuskR}) {
            t.xScale *= ts;
            t.yScale *= ts;
            t.zScale *= ts;
        }
        if (life <= 0.0F) return;
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float k = life;
        float move = Mth.clamp(a.speed.get(pt) * 4.0F, 0.0F, 1.0F);
        float charge = Mth.clamp(a.charge.get(pt), 0.0F, 1.0F);
        float threat = a.stateWeight(IndominusState.THREAT, pt);
        float alert = a.stateWeight(IndominusState.ALERT, pt);
        float feed = Math.max(a.stateWeight(IndominusState.FEED, pt), a.stateWeight(IndominusState.DRINK, pt));

        // ---- the trunk: always alive - an idle sway, swinging with the stride (more of it toward the tip)
        float sway = Mth.sin(age * 0.045F) * (1.0F - 0.6F * move);
        float stride = Mth.sin(a.phase(pt) * 1.7F) * move;
        for (int i = 0; i < this.trunk.length; i++) {
            float w = (i + 1) / 6.0F;
            this.trunk[i].zRot += (0.035F * sway + 0.03F * Mth.sin(age * 0.07F + i * 0.6F)) * w * k * (1.0F - down * 0.7F);
            this.trunk[i].xRot += 0.05F * stride * w * k;
        }
        // lying down: the trunk laid forward on the ground, curled a little at the tip
        if (down > 0.0F) this.curl(down * k, new float[] {-0.35F, -0.25F, -0.15F, -0.05F, 0.1F, 0.25F});
        // swimming: the trunk held up out of the water as a snorkel
        if (swim > 0.0F) this.curl(swim * k, new float[] {-0.55F, -0.45F, -0.35F, -0.25F, -0.15F, -0.1F});
        // the charge: the trunk tucked back and curled under, out of the way of the tusks
        if (charge > 0.0F) this.curl(charge * k, new float[] {0.15F, 0.3F, 0.35F, 0.35F, 0.3F, 0.2F});
        // the threat display and alarm: the trunk half raised, the head high
        float display = Math.max(threat, 0.5F * alert) * (1.0F - charge);
        if (display > 0.0F) {
            this.curl(display * k, new float[] {-0.25F, -0.25F, -0.2F, -0.15F, -0.1F, -0.05F});
            this.m.head.xRot -= 0.12F * display * k;
        }
        // carrying an item for its owner: curled back under the chin
        if (hold > 0.0F) this.curl(hold * k * (1.0F - charge), new float[] {0.05F, 0.35F, 0.55F, 0.6F, 0.55F, 0.4F});
        // the spray: thrown up over the head and back
        if (spray > 0.0F) {
            this.curl(spray * k, new float[] {-0.7F, -0.6F, -0.55F, -0.5F, -0.35F, -0.2F});
            this.m.head.xRot -= 0.25F * spray * k;
        }
        // grazing: between bites the tip curls in toward the mouth with the mouthful
        if (feed > 0.0F) {
            float chew = 0.5F + 0.5F * Mth.sin(age * 0.18F);
            this.curl(feed * k * chew * 0.4F, new float[] {0.0F, 0.0F, 0.15F, 0.35F, 0.5F, 0.5F});
        }
        // the snow sweep: head low, swung from side to side, the tusks scraping
        if (sweep > 0.0F) {
            float sw = Mth.sin(age * 0.35F);
            this.m.head.xRot += 0.3F * sweep * k;
            this.m.neck1.xRot += 0.12F * sweep * k;
            this.m.head.yRot += 0.35F * sw * sweep * k;
            this.m.head.zRot -= 0.12F * sw * sweep * k;
            this.curl(sweep * k, new float[] {-0.3F, -0.1F, 0.1F, 0.2F, 0.2F, 0.1F});
        }

        // ---- the actions
        float t = a.action(IndominusAction.ROAR, pt);
        if (t >= 0.0F) this.trumpet(t, k);
        t = a.action(IndominusAction.SNIFF, pt);
        if (t >= 0.0F) this.sniff(t, k, age);
        t = a.action(IndominusAction.NUZZLE, pt);
        if (t >= 0.0F) this.touch(t, k);
        t = a.action(IndominusAction.HEADBUTT, pt);
        if (t >= 0.0F) this.tuskSwing(t, k);
        t = a.action(IndominusAction.RUMBLE, pt);
        if (t >= 0.0F) {
            float e = bell(t, 0.5F, 0.45F) * k;
            this.m.earL.yRot += 0.25F * e;
            this.m.earR.yRot -= 0.25F * e;
            this.curl(e, new float[] {-0.08F, -0.06F, -0.04F, 0.0F, 0.05F, 0.1F});
        }
        t = a.action(IndominusAction.FRILL_DISPLAY, pt);
        if (t >= 0.0F) {
            float e = bell(t, 0.45F, 0.42F) * k;
            this.m.head.xRot -= 0.2F * e;
            this.m.head.yRot += 0.18F * Mth.sin(t * TWO_PI) * e;
            this.curl(e, new float[] {-0.4F, -0.4F, -0.35F, -0.3F, -0.2F, -0.1F});
        }

        // ---- the ears: spread in the display, the trumpet and the charge; a flick now and then
        float roar = a.action(IndominusAction.ROAR, pt);
        float spread = Mth.clamp(Math.max(display, Math.max(charge, roar >= 0.0F ? bell(roar, 0.45F, 0.5F) : 0.0F)), 0.0F, 1.0F);
        float flick = Math.max(0.0F, Mth.sin(age * 0.11F) - 0.92F) * 6.0F;
        this.m.earL.yRot += (0.6F * spread + 0.25F * flick) * k;
        this.m.earR.yRot -= (0.6F * spread + 0.25F * flick) * k;
        this.m.earL.zRot += 0.15F * spread * k;
        this.m.earR.zRot -= 0.15F * spread * k;
    }

    /** Adds a curl to the trunk, segment by segment (+ = back under the chin, - = up and forward). */
    private void curl(float w, float[] by) {
        for (int i = 0; i < this.trunk.length; i++) this.trunk[i].xRot += by[i] * w;
    }

    /** The TRUMPET: the trunk swung up in an S-curve over the face, the head raised, the mouth open. */
    private void trumpet(float t, float k) {
        float e = bell(t, 0.45F, 0.45F) * k;
        this.curl(e, new float[] {-0.55F, -0.6F, -0.6F, -0.5F, -0.3F, 0.1F});
        this.m.head.xRot -= 0.3F * e;
        this.m.jaw.xRot += 0.12F * e;
    }

    /** SNIFF: the trunk raised forward like a periscope, the tip turning to catch the scent. */
    private void sniff(float t, float k, float age) {
        float e = bell(t, 0.5F, 0.48F) * k;
        this.curl(e, new float[] {-0.45F, -0.35F, -0.25F, -0.2F, -0.3F, -0.35F});
        this.trunk[4].zRot += 0.3F * Mth.sin(age * 0.5F) * e;
        this.trunk[5].yRot += 0.3F * Mth.sin(age * 0.4F) * e;
    }

    /** NUZZLE: the trunk reached down and forward to touch - a calf, a friend, the spot where one of the herd died. */
    private void touch(float t, float k) {
        float e = bell(t, 0.5F, 0.45F) * k;
        this.m.head.xRot += 0.2F * e;
        this.curl(e, new float[] {-0.2F, -0.1F, 0.0F, 0.05F, 0.15F, 0.25F});
    }

    /** The TUSK SWING: the head drops a little and swings hard to one side and back through, the tusks sweeping. */
    private void tuskSwing(float t, float k) {
        float wind = bell(t, 0.25F, 0.25F);
        float hit = bell(t, 0.55F, 0.3F);
        float e = k;
        this.m.head.yRot += (0.35F * wind - 0.6F * hit) * e;
        this.m.head.zRot += (-0.12F * wind + 0.22F * hit) * e;
        this.m.head.xRot += 0.15F * Math.max(wind, hit) * e;
        this.m.neck1.yRot += (0.12F * wind - 0.2F * hit) * e;
        this.curl(Math.max(wind, hit) * e, new float[] {0.1F, 0.2F, 0.25F, 0.25F, 0.2F, 0.1F});
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float q = 1.0F - d * d;
        return q * q;
    }
}
