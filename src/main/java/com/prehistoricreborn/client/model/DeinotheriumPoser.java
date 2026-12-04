package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.herbivore.FeedingPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Deinotherium's own poses, layered over the shared QUADRUPED rig's animation (DeinotheriumModel is generated from
 * QuadrupedModel.java.tpl, which was made for the ceratopsians; this runs after its setupAnim - see
 * DeinotheriumRenderer.Posed and the anim harness's DeinoHarness). A proboscidean moves its head, ears and trunk like
 * no dinosaur. Only the neck, the head, the trunk, the ears, the jaw and the tail move here: the hips, the body and the
 * legs (so the planted feet) are left exactly as the shared animation put them.
 * <ul>
 *   <li><b>The trunk</b> is alive all the time: it swings and curls a little at rest and on the move, dips and curls up
 *       to the mouth when it drinks - and it FEEDS WITH IT: its mouth on a short neck reaches little, so while it eats a
 *       plant (FeedingPose) the trunk is held out in its reaching pose ({@link #REACH}) and the shared feeding layer
 *       puts the trunk's TIP on the plant (the model's MOUTH point is that tip), on the ground or up in the leaves; between
 *       bites the tip curls the mouthful back to the mouth.</li>
 *   <li><b>The ears</b> fan slowly to cool it; in its warning display (the threat, IndominusAnimState#frillFlare) they
 *       are SPREAD wide, the head is raised high, the trunk curled up between the tusks - and the FRILL_DISPLAY action
 *       is the HEAD-SHAKE: the head tossed from side to side, the ears slapping.</li>
 *   <li><b>The trumpet</b> (ROAR): the head thrown up, the trunk raised and curled, the ears out.</li>
 *   <li><b>The tusk strike</b> (HEADBUTT): not a ceratopsian's upward hook - the head comes up, then drives DOWN and
 *       pulls BACK, raking the hooked lower tusks down through whatever is in front of it.</li>
 *   <li><b>Stripping bark</b> (strip): the head lowered against a trunk and turned a little aside, the tusks raked
 *       down it again and again, the trunk holding the bark aside.</li>
 *   <li><b>Pulling down a branch</b> (pull): the head and neck stretched up, the trunk reaching high, hooking the
 *       branch and hauling it down.</li>
 *   <li><b>Bathing</b> (bathe): mud or dust sprayed over its back - the trunk swung up and back over the head and
 *       down again.</li>
 *   <li><b>Musth</b> (musth): a bull in musth carries its head high, the ears half out, the trunk draped over a tusk.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness tests it against the real model.
 */
public final class DeinotheriumPoser {
    /**
     * The trunk held out to feed (trunk1..3 xRot): the model's MOUTH point - where the feeding layer puts the plant - is
     * this pose's tip (tools/model_generator/geometry_deinotherium.py TRUNK_REACH: keep the two in step).
     */
    public static final float[] REACH = {-1.3F, -0.15F, -0.1F};

    private final DeinotheriumModel<?> m;
    private final ModelPart tuskL, tuskR;

    public DeinotheriumPoser(DeinotheriumModel<?> m) {
        this.m = m;
        this.tuskL = m.jaw.getChild("tuskL");
        this.tuskR = m.jaw.getChild("tuskR");
    }

    /**
     * @param a     the animal's animation state
     * @param pt    partial tick
     * @param age   ageInTicks (the rhythms)
     * @param life  1 alive .. 0 dead (the death collapse owns the body)
     * @param strip 0..1 stripping bark (eased on the client)
     * @param pull  0..1 pulling down a branch
     * @param bathe 0..1 spraying mud or dust over its back
     * @param musth 0..1 a bull in musth
     * @param fp    the animal as a plant-eater (where the plant it is eating is), or null
     */
    public void pose(IndominusAnimState a, float pt, float age, float life, float strip, float pull, float bathe, float musth,
                     FeedingPose fp) {
        if (life <= 0.0F) {
            this.m.jaw.xRot = Mth.clamp(this.m.jaw.xRot, -0.05F, 0.45F);
            return;
        }
        float down = Math.max(a.stateWeight(IndominusState.REST, pt), Math.max(a.stateWeight(IndominusState.SLEEP, pt),
                a.stateWeight(IndominusState.NEST, pt)));
        float swim = Mth.clamp(a.swim.get(pt), 0.0F, 1.0F);
        float k = life * (1.0F - swim);
        float up = k * (1.0F - down);
        float move = a.move.get(pt);
        float threat = a.stateWeight(IndominusState.THREAT, pt) * up;
        float flare = IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(pt), 0.0F, 1.0F)) * up;
        float feed = a.stateWeight(IndominusState.FEED, pt) * up;
        float drink = a.stateWeight(IndominusState.DRINK, pt) * up;
        strip = IndominusAnimState.smooth(Mth.clamp(strip, 0.0F, 1.0F)) * up;
        pull = IndominusAnimState.smooth(Mth.clamp(pull, 0.0F, 1.0F)) * up;
        bathe = IndominusAnimState.smooth(Mth.clamp(bathe, 0.0F, 1.0F)) * up;
        musth = IndominusAnimState.smooth(Mth.clamp(musth, 0.0F, 1.0F)) * up;
        float rest = 1.0F - Math.max(Math.max(strip, pull), Math.max(bathe, Math.max(feed, drink)));

        // ---- the trunk: always a little alive - a slow swing and curl (more on the move: it swings with the stride)
        float sway = Mth.sin(age * 0.07F) * (0.06F + 0.05F * move) * k * rest;
        float curl = (0.5F + 0.5F * Mth.sin(age * 0.045F + 1.3F)) * 0.12F * k * rest;
        this.m.trunk1.yRot += sway;
        this.m.trunk2.yRot += sway * 0.8F;
        this.m.trunk2.xRot += curl * 0.6F;
        this.m.trunk3.xRot += curl;
        // ---- the ears: fanned slowly to cool it (a little more often in the heat of the day: any idle moment)
        float fan = (0.5F + 0.5F * Mth.sin(age * 0.11F)) * 0.14F * k * (1.0F - flare);
        this.ears(fan, 0.0F);

        // ---- the warning display: ears spread, head up, the trunk curled up between the tusks (counters the
        //      template's ceratopsian threat: head down, horns levelled)
        if (threat > 0.0F || flare > 0.0F) {
            float e = Math.max(threat, flare);
            this.m.neck1.xRot -= 0.12F * threat + 0.2F * e;
            this.m.head.xRot -= 0.22F * threat + 0.18F * e;
            this.ears(0.95F * flare, 0.18F * flare);
            this.trunkUp(0.55F * e);
        }
        float t;
        // ---- the HEAD-SHAKE (FRILL_DISPLAY): the head tossed from side to side, the ears slapping against it
        if ((t = a.action(IndominusAction.FRILL_DISPLAY, pt)) >= 0.0F) {
            float e = env(t, 0.15F, 0.25F) * k;
            float shake = Mth.sin(t * Mth.PI * 6.0F);
            this.m.head.yRot += 0.32F * shake * e;
            this.m.head.zRot += 0.14F * shake * e;
            this.m.neck1.yRot += 0.08F * shake * e;
            // (the template lowers the head for a frill: raised instead)
            this.m.head.xRot -= 0.45F * e;
            this.m.neck1.xRot -= 0.15F * e;
            this.ears(0.9F * e * (0.7F + 0.3F * Math.abs(shake)), 0.15F * e);
            this.m.trunk1.yRot -= 0.35F * shake * e;
            this.m.trunk2.yRot -= 0.25F * shake * e;
        }
        // ---- the TRUMPET (ROAR): head thrown up, the trunk raised and curled, the ears out
        if ((t = a.action(IndominusAction.ROAR, pt)) >= 0.0F) {
            float hold = env(t, 0.2F, 0.25F) * k;
            this.trunkUp(1.0F * hold);
            this.m.head.xRot -= 0.15F * hold;
            this.ears(0.8F * hold, 0.1F * hold);
            this.m.jaw.xRot -= 0.35F * hold;                     // (the mouth only a little open: the trunk calls)
        }
        // ---- the TUSK STRIKE (HEADBUTT, hit ~ 0.45): up, then down and back - the hooks raked through the target
        //      (the template's upward horn hook is cancelled: hook * 0.5 back down)
        if ((t = a.action(IndominusAction.HEADBUTT, pt)) >= 0.0F) {
            float raise = bell(t, 0.25F, 0.18F) * k;
            float rake = bell(t, 0.5F, 0.16F) * k;
            float haul = bell(t, 0.72F, 0.18F) * k;
            this.m.head.xRot += -0.35F * raise + 0.5F * bell(t, 0.5F, 0.18F) * life + 0.3F * rake - 0.1F * haul;
            this.m.neck1.xRot += -0.18F * raise + 0.22F * rake - 0.22F * haul;
            this.tuskL.xRot -= 0.5F * rake;                      // (the hooks brought forward to rake, clear of the fore legs)
            this.tuskR.xRot -= 0.5F * rake;
            this.trunkUp(0.6F * raise + 0.3F * rake);
            this.ears(0.6F * (raise + rake), 0.0F);
        }
        // ---- the feeding trunk: held out in the reaching pose, its tip on the plant (the feeding layer placed the head
        //      for exactly that); between the bites it curls the mouthful back toward the mouth
        float aim = fp != null ? Mth.clamp(fp.feedAim(pt), 0.0F, 1.0F) * up : 0.0F;
        if (aim > 0.0F) {
            float bring = this.bring(fp.mealTime(pt));
            ModelPart[] tr = {this.m.trunk1, this.m.trunk2, this.m.trunk3};
            for (int i = 0; i < 3; i++) {
                tr[i].xRot = Mth.lerp(aim, tr[i].xRot, REACH[i] + (i == 0 ? 0.25F : 0.75F) * bring);
                tr[i].yRot = Mth.lerp(aim, tr[i].yRot, 0.0F);
                tr[i].zRot = Mth.lerp(aim, tr[i].zRot, 0.0F);
            }
            feed *= 1.0F - aim;
            // head right down to the ground: the hooked tusks are swung clear of the chest and the fore legs
            float low = IndominusAnimState.sstep(0.2F, 0.8F, this.m.head.xRot + this.m.neck1.xRot) * aim;
            this.tuskL.xRot -= 0.95F * low;
            this.tuskR.xRot -= 0.95F * low;
        }
        // ---- the charge: head carried up, the tusks levelled forward over the fore legs (not tucked into them)
        float charge = a.charge.get(pt) * up;
        if (charge > 0.0F) {
            this.m.neck1.xRot -= 0.12F * charge;
            this.m.head.xRot -= 0.3F * charge;
            this.ears(0.7F * charge, 0.1F * charge);
        }
        if (feed > 0.0F) {
            float cyc = 0.5F + 0.5F * Mth.sin(age * 0.35F);
            this.m.trunk1.xRot -= (0.35F + 0.25F * (1.0F - cyc)) * feed;
            this.m.trunk2.xRot += 0.35F * cyc * feed;
            this.m.trunk3.xRot += 0.55F * cyc * feed;
        }
        // ---- drinking: the trunk dips and then curls up to the mouth
        if (drink > 0.0F) {
            float cyc = 0.5F + 0.5F * Mth.sin(age * 0.12F);
            float sip = IndominusAnimState.sstep(0.55F, 0.9F, cyc);
            this.m.trunk1.xRot -= 0.25F * drink * (1.0F - sip);
            this.m.trunk2.xRot += 0.9F * sip * drink;
            this.m.trunk3.xRot += 1.1F * sip * drink;
            this.m.head.xRot -= 0.25F * sip * drink;
        }
        // ---- stripping bark: the head down against the trunk, turned aside, the tusks raked down it
        if (strip > 0.0F) {
            float rk = Mth.sin(age * 0.42F);
            float stroke = 0.5F + 0.5F * rk;
            this.m.neck1.xRot += 0.12F * strip;
            this.m.head.xRot += (0.1F + 0.28F * stroke) * strip;
            this.m.head.yRot += 0.2F * strip;
            this.m.neck1.yRot += 0.06F * strip;
            this.m.jaw.xRot += 0.12F * stroke * strip;
            this.m.trunk1.yRot -= 0.5F * strip;                   // the trunk holds the bark aside
            this.m.trunk2.xRot += 0.4F * strip;
            this.m.trunk3.xRot += 0.6F * strip;
            this.ears(0.2F * strip * stroke, 0.0F);
        }
        // ---- pulling down a branch: stretched up, the trunk reaching high, then hauled down
        if (pull > 0.0F) {
            float cyc = 0.5F + 0.5F * Mth.sin(age * 0.16F);
            float reach = IndominusAnimState.smooth(1.0F - cyc);
            this.m.neck1.xRot -= (0.35F + 0.15F * reach) * pull;
            this.m.head.xRot -= (0.35F + 0.25F * reach) * pull;
            this.m.trunk1.xRot -= (1.1F + 0.7F * reach) * pull;
            this.m.trunk2.xRot -= (0.2F * reach - 0.5F * cyc) * pull;
            this.m.trunk3.xRot += (0.8F * cyc + 0.2F) * pull;   // the tip hooked round the branch
            this.m.jaw.xRot += 0.15F * cyc * pull;
        }
        // ---- bathing: the trunk swung up and back over the head (mud / dust thrown over the back), and down again
        if (bathe > 0.0F) {
            float cyc = 0.5F + 0.5F * Mth.sin(age * 0.2F);
            float throwUp = IndominusAnimState.smooth(cyc);
            this.m.head.xRot -= 0.25F * throwUp * bathe;
            this.m.trunk1.xRot -= (0.3F + 1.9F * throwUp) * bathe;
            this.m.trunk2.xRot -= 0.5F * throwUp * bathe;
            this.m.trunk3.xRot -= 0.4F * throwUp * bathe;
            this.m.trunk1.yRot += Mth.sin(age * 0.1F) * 0.25F * bathe;
            this.ears(0.25F * bathe * throwUp, 0.0F);
        }
        // ---- musth: head held high, the ears half out, the trunk draped over a tusk; the tail stiff
        if (musth > 0.0F) {
            float e = musth * rest;
            this.m.neck1.xRot -= 0.1F * e;
            this.m.head.xRot -= 0.12F * e;
            this.ears(0.4F * e, 0.05F * e);
            this.m.trunk1.yRot += 0.25F * e;
            this.m.trunk2.xRot += 0.35F * e;
            this.m.tail1.xRot += 0.15F * e;
        }
        // (a proboscidean opens its mouth only a little: the tusks would swing out with a wider gape)
        this.m.jaw.xRot = Mth.clamp(this.m.jaw.xRot, -0.05F, 0.5F);
    }

    /** 0..1 the trunk curled back to the mouth with a mouthful: between the meal's bites, never at a bite. */
    private float bring(float meal) {
        int[] bites = com.prehistoricreborn.entity.herbivore.FeedingCycle.BITES;
        float b = 0.0F;
        for (int bite : bites) b = Math.max(b, bell(meal, bite + 11.0F, 6.0F));
        return b;
    }

    /** The ears spread out (0 lying back .. 1 fanned wide) and tilted forward. */
    private void ears(float spread, float forward) {
        this.m.earL.yRot += 0.95F * spread;
        this.m.earR.yRot -= 0.95F * spread;
        this.m.earL.xRot -= forward;
        this.m.earR.xRot -= forward;
        this.m.earL.zRot -= 0.12F * spread;
        this.m.earR.zRot += 0.12F * spread;
    }

    /** The trunk raised and curled up (0 hanging .. 1 thrown up and curled). */
    private void trunkUp(float u) {
        this.m.trunk1.xRot -= 1.35F * u;
        this.m.trunk2.xRot -= 0.55F * u;
        this.m.trunk3.xRot -= 0.45F * u;
    }

    private static float bell(float t, float c, float hw) {
        float d = (t - c) / hw;
        if (d <= -1.0F || d >= 1.0F) return 0.0F;
        float q = 1.0F - d * d;
        return q * q;
    }

    private static float env(float t, float in, float out) {
        return IndominusAnimState.smooth(t / in) * (1.0F - IndominusAnimState.smooth((t - (1.0F - out)) / out));
    }
}
