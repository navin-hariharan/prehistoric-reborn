package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Moganopterus' own touches, layered over the shared rig's animation (MoganopterusModel is generated from the
 * shared template, as the Pteranodon's is; this runs after its setupAnim - see MoganopterusRenderer.Model, and the anim
 * harness).
 * <ul>
 *   <li><b>In the air</b> the long needle head comes up into line with the outstretched neck.</li>
 *   <li><b>Skim-fishing</b>: flying low over the water, the neck reaches down and forward, the head tips down and the
 *       long lower jaw drops open, its tip slicing the surface - the needle teeth a trap for whatever it meets.</li>
 *   <li><b>The fishing stance</b> (wading in the shallows, a heron's patience): the neck drawn down into an S over the
 *       water, the head pointing straight down at it, the jaws held a little open - then the strike (the shared BITE
 *       keyframe) and the fish held crosswise in the teeth (the shared jaw-hold).</li>
 *   <li><b>The gape</b> (its threat, defending itself or its nest): the needle-toothed jaws thrown wide, the head
 *       jabbing.</li>
 *   <li><b>The snatch</b> ({@link SnatchAnimator}): small prey hangs from the tips of the long jaws, the slender neck
 *       lowered under the weight; at a kill it braces on its folded wings and picks at it with the jaw tips.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class MoganopterusPoser {
    /** In flight: how far the head and the top of the neck come up (radians, at full flight). */
    private static final float FLY_HEAD = -0.42F, FLY_NECK3 = -0.18F;
    /** Skimming: the neck reaches down and ahead, the head tips down, the lower jaw drops into the water. */
    private static final float SKIM_NECK1 = 0.30F, SKIM_NECK2 = 0.12F, SKIM_NECK3 = 0.10F, SKIM_HEAD = 0.30F, SKIM_JAW = 0.42F;
    /** The fishing stance: the neck down into an S over the water, the head pointing down, the jaws a little open. */
    private static final float FISH_NECK1 = 0.42F, FISH_NECK2 = -0.30F, FISH_NECK3 = 0.30F, FISH_HEAD = 0.5F, FISH_JAW = 0.0F;
    /** The gape. */
    private static final float GAPE_JAW = 0.55F, GAPE_HEAD = -0.18F;

    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(0.8F, 1.0F, 0.9F, 0.9F, 0.0F, SnatchAnimator.Feeding.BRACE, 0.9F, -0.1F, 1.1F, 0.1F, -0.3F);

    private final MoganopterusModel<?> m;
    private final SnatchAnimator snatch;

    public MoganopterusPoser(MoganopterusModel<?> m) {
        this.m = m;
        this.snatch = SnatchAnimator.of(STYLE, m.hips, m.body, m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.throat,
                new ModelPart[]{m.tail1, m.tail2, m.tail3},
                m.leftThigh, m.leftShin, m.leftMeta, m.leftFoot, m.leftToe1a, m.rightThigh, m.rightShin, m.rightMeta, m.rightFoot, m.rightToe1a,
                m.leftUpperArm, m.leftForearm, m.leftHand, m.leftWingFinger1, m.rightUpperArm, m.rightForearm, m.rightHand, m.rightWingFinger1);
    }

    /**
     * @param a     the animal's animation state
     * @param pt    partial tick
     * @param skim  0..1: skim-fishing (in flight)
     * @param fish  0..1: the fishing stance (on the ground, in the shallows)
     * @param gape  0..1: the gaping threat
     * @param age   age in ticks (for the sway)
     * @param sp    its snatch animation state (null: none)
     */
    public void pose(IndominusAnimState a, float pt, float skim, float fish, float gape, float age, SnatchPose sp) {
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        if (fly > 0.0F) {
            this.m.head.xRot += FLY_HEAD * fly;
            this.m.neck3.xRot += FLY_NECK3 * fly;
        }
        float s = IndominusAnimState.smooth(Mth.clamp(skim, 0.0F, 1.0F)) * fly;
        if (s > 0.0F) {
            float wobble = Mth.sin(age * 0.9F) * 0.025F * s;               // the jaw tip ploughing through the water
            this.m.neck1.xRot += SKIM_NECK1 * s;
            this.m.neck2.xRot += SKIM_NECK2 * s;
            this.m.neck3.xRot += SKIM_NECK3 * s;
            this.m.head.xRot += SKIM_HEAD * s + wobble;
            this.m.jaw.xRot += SKIM_JAW * s - wobble;
        }
        float f = IndominusAnimState.smooth(Mth.clamp(fish, 0.0F, 1.0F)) * (1.0F - fly);
        if (f > 0.0F) {
            float sway = Mth.sin(age * 0.07F) * 0.03F * f;                 // tracking the fish under the surface
            this.m.neck1.xRot += FISH_NECK1 * f;
            this.m.neck2.xRot += FISH_NECK2 * f;
            this.m.neck3.xRot += FISH_NECK3 * f;
            this.m.head.xRot += FISH_HEAD * f;
            this.m.head.yRot += sway;
            this.m.neck3.yRot -= sway * 0.5F;
            this.m.jaw.xRot += FISH_JAW * f;
        }
        float g = IndominusAnimState.smooth(Mth.clamp(gape, 0.0F, 1.0F)) * (1.0F - fly);
        if (g > 0.0F) {
            float jab = Mth.sin(age * 0.35F) * 0.06F * g;
            this.m.head.xRot += GAPE_HEAD * g + jab;
            this.m.neck3.xRot -= jab * 0.5F;
            this.m.jaw.xRot += GAPE_JAW * g;
        }
        this.snatch.pose(a, sp, pt, age);
        if (sp != null) {
            // a load hanging from the jaw tips swings the slender neck, a beat behind the wings
            float carry = IndominusAnimState.smooth(Mth.clamp(sp.carry.get(pt), 0.0F, 1.0F)) * fly;
            if (carry > 0.0F) {
                float swing = Mth.sin(a.flapPhase(pt) - 1.6F) * 0.05F * carry;
                this.m.neck1.xRot += swing;
                this.m.neck2.xRot += swing * 0.6F;
                this.m.head.xRot -= swing * 0.8F;
            }
        }
    }
}
