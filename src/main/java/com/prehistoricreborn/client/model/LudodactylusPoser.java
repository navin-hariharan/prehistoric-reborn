package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Ludodactylus' own touches, layered over the shared rig's animation (LudodactylusModel is generated from the shared
 * template, as the Pteranodon's is; this runs after its setupAnim - see LudodactylusRenderer.Model, and the anim
 * harness).
 * <ul>
 *   <li><b>In the air</b> the long toothed snout comes up in line with the neck, pointing ahead.</li>
 *   <li><b>The crest display</b> (the "toy" show): drawn up tall on its folded wings, the head tipped back to show the
 *       crest against the sky, the toothy jaws agape and the chin keel turned out, and a jerky, clockwork head-bob from
 *       side to side - like a wind-up toy.</li>
 *   <li><b>The leaf cough</b> (the holotype's leaf, stuck in its jaw): the jaws wide, the neck stretched and jerked
 *       forward in hacking coughs, the head shaken hard from side to side until the leaf flies out (the renderer shows
 *       the leaf in its jaws meanwhile).</li>
 *   <li><b>The snatch</b> ({@link SnatchAnimator}): small prey is seized in the toothed jaws (an ornithocheiroid's fish
 *       trap) - the neck lowered, the catch held out in front under the wingbeats; at a kill it braces on its folded
 *       wings and tears with the teeth, then throws its head back to gulp.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class LudodactylusPoser {
    /** In flight: the head and the top of the neck come up (radians, at full flight). */
    private static final float FLY_HEAD = -0.32F, FLY_NECK3 = -0.06F;
    /** The display: drawn up, head back, jaws open. */
    private static final float SHOW_BODY = -0.08F, SHOW_NECK1 = -0.18F, SHOW_NECK3 = 0.1F, SHOW_HEAD = -0.55F, SHOW_JAW = 0.42F;

    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(0.85F, 0.95F, 0.9F, 0.9F, 0.0F, SnatchAnimator.Feeding.BRACE, 1.0F, -0.2F, 1.2F, 0.05F, -0.32F);

    private final LudodactylusModel<?> m;
    private final SnatchAnimator snatch;

    public LudodactylusPoser(LudodactylusModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new ModelPart[]{m.tail1, m.tail2, m.tail3},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    /**
     * @param a       the animal's animation state
     * @param pt      partial tick
     * @param display 0..1: the crest display
     * @param cough   0..1 through the leaf cough (0: not coughing)
     * @param age     age in ticks (for the bob, the shakes)
     * @param sp      its snatch animation state (null: none)
     */
    public void pose(IndominusAnimState a, float pt, float display, float cough, float age, SnatchPose sp) {
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        if (fly > 0.0F) {
            this.m.head.xRot += FLY_HEAD * fly;
            this.m.neck3.xRot += FLY_NECK3 * fly;
        }
        float ground = 1.0F - fly;
        // ---- the crest display: drawn up, head back, jaws agape, the clockwork bob
        float d = IndominusAnimState.smooth(Mth.clamp(display, 0.0F, 1.0F)) * ground;
        if (d > 0.0F) {
            // a jerky side-to-side bob: the sine squared into steps (a wind-up toy's tick-tock)
            float s = Mth.sin(age * 0.33F);
            float tick = Math.signum(s) * (float) Math.sqrt(Math.abs(s));
            float nod = Mth.sin(age * 0.66F) * 0.06F;
            this.m.body.xRot += SHOW_BODY * d;
            this.m.neck1.xRot += SHOW_NECK1 * d;
            this.m.neck3.xRot += SHOW_NECK3 * d;
            this.m.head.xRot += (SHOW_HEAD + nod) * d;
            this.m.neck1.zRot += tick * 0.1F * d;
            this.m.head.zRot -= tick * 0.18F * d;
            this.m.head.yRot += tick * 0.12F * d;
            this.m.jaw.xRot += (SHOW_JAW + 0.08F * Mth.sin(age * 0.9F)) * d;
            this.m.chinKeel.xRot -= 0.12F * d;                         // (the keel turned out)
            this.m.leftUpperArm.zRot -= 0.18F * d;                      // the folded wings mantled out a little
            this.m.rightUpperArm.zRot += 0.18F * d;
        }
        // ---- the leaf cough: three hacking coughs, then a hard head-shake that throws the leaf out
        float c = Mth.clamp(cough, 0.0F, 1.0F) * ground;
        if (c > 0.0F) {
            float env = envelope(c, 0.08F, 0.12F);
            float hack = c < 0.62F ? Math.max(0.0F, Mth.sin(c / 0.62F * 3.0F * 6.2831855F)) : 0.0F;   // three coughs
            float shake = c > 0.55F ? Mth.sin(age * 1.6F) * envelope((c - 0.55F) / 0.45F, 0.15F, 0.3F) : 0.0F;
            this.m.neck1.xRot += (0.18F + 0.12F * hack) * env;          // the neck down and out...
            this.m.neck2.xRot += 0.1F * hack * env;
            this.m.neck3.xRot -= 0.12F * env;
            this.m.head.xRot += (0.1F + 0.25F * hack) * env;           // ...jerked forward with each cough
            this.m.jaw.xRot += (0.25F + 0.35F * hack) * env;           // jaws wide
            this.m.throat.yScale += 0.25F * hack * env;                // (the throat heaves)
            this.m.body.xRot += 0.05F * hack * env;
            this.m.head.zRot += shake * 0.4F;                         // the shake
            this.m.head.yRot += shake * 0.3F;
            this.m.neck3.yRot += shake * 0.15F;
        }
        this.snatch.pose(a, sp, pt, age);
        if (sp != null) {
            // laden: glances down at its catch, then ahead again
            float carry = IndominusAnimState.smooth(Mth.clamp(sp.carry.get(pt), 0.0F, 1.0F)) * fly;
            if (carry > 0.0F) {
                float look = IndominusAnimState.sstep(-0.3F, 0.6F, Mth.sin(age * 0.05F));
                this.m.head.xRot += 0.12F * look * carry;
                this.m.head.yRot += Mth.sin(age * 0.035F) * 0.1F * carry;
            }
        }
    }

    /** 0 at both ends of 0..1, eased in over {@code in} and out over the last {@code out}. */
    private static float envelope(float t, float in, float out) {
        return IndominusAnimState.smooth(Mth.clamp(t / in, 0.0F, 1.0F)) * (1.0F - IndominusAnimState.smooth(Mth.clamp((t - (1.0F - out)) / out, 0.0F, 1.0F)));
    }
}
