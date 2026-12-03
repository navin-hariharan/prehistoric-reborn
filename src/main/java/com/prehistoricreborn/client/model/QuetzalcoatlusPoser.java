package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.flight.SnatchPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Quetzalcoatlus' own touches, layered over the shared rig's animation (QuetzalcoatlusModel is generated from the
 * shared template, as the Pteranodon's is; this runs after its setupAnim - see QuetzalcoatlusRenderer.Posed, and the
 * anim harness).
 * <ul>
 *   <li><b>In the air</b> the huge head comes up into line with the outstretched neck, the beak pointing ahead (on the
 *       ground it is carried pointing down at the ground, the way the stalker looks for prey).</li>
 *   <li><b>The crest display</b> (a male facing a rival or showing off to a female): it draws itself up - the neck
 *       straight up, the beak raised to the sky to show off the crest, the folded wings mantled out from the body -
 *       and sways.</li>
 *   <li><b>The snatch</b> ({@link SnatchAnimator}, tuned for the giant): everything it carries - a player, a sheep, a
 *       calf - hangs from the enormous dagger <b>beak</b>, the long stiff neck lowered and swaying with the weight
 *       under slow, deep wingbeats; at a kill it braces on its folded wings and stabs, pulls and gulps chunks down
 *       with its beak raised like a stork.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class QuetzalcoatlusPoser {
    /** In flight: how far the head and the top of the neck come up (radians, at full flight). */
    private static final float FLY_HEAD = -0.8F, FLY_NECK3 = -0.12F;
    /** The display: the neck drawn up, the beak raised, the arms lifted out sideways and forward. */
    private static final float SHOW_NECK1 = -0.22F, SHOW_NECK3 = -0.1F, SHOW_HEAD = -0.85F;
    private static final float SHOW_ARM_OUT = 0.32F, SHOW_ARM_FWD = 0.0F, SHOW_FOREARM = 0.0F;

    private static final SnatchAnimator.Style STYLE =
            new SnatchAnimator.Style(0.7F, 0.9F, 0.85F, 0.8F, 0.0F, SnatchAnimator.Feeding.BRACE, 1.0F, -0.35F, 1.6F, 0.0F, -0.3F);

    private final QuetzalcoatlusModel<?> m;
    private final SnatchAnimator snatch;

    public QuetzalcoatlusPoser(QuetzalcoatlusModel<?> m) {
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
     * @param age     age in ticks (for the sway)
     * @param sp      its snatch animation state (null: none)
     */
    public void pose(IndominusAnimState a, float pt, float display, float age, SnatchPose sp) {
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        if (fly > 0.0F) {
            this.m.head.xRot += FLY_HEAD * fly;
            this.m.neck3.xRot += FLY_NECK3 * fly;
        }
        float d = IndominusAnimState.smooth(Mth.clamp(display, 0.0F, 1.0F)) * (1.0F - fly);
        if (d > 0.0F) {
            float sway = Mth.sin(age * 0.18F) * 0.08F * d;
            this.m.body.xRot -= 0.06F * d;                             // drawn up tall
            this.m.neck1.xRot += SHOW_NECK1 * d;
            this.m.neck3.xRot += SHOW_NECK3 * d;
            this.m.head.xRot += SHOW_HEAD * d;
            this.m.neck1.zRot += sway;
            this.m.head.zRot -= sway * 0.5F;
            this.m.jaw.xRot += 0.12F * d;                              // the beak a little open
            this.m.leftUpperArm.zRot -= SHOW_ARM_OUT * d;
            this.m.rightUpperArm.zRot += SHOW_ARM_OUT * d;
            this.m.leftUpperArm.xRot += SHOW_ARM_FWD * d;
            this.m.rightUpperArm.xRot += SHOW_ARM_FWD * d;
            this.m.leftForearm.xRot += SHOW_FOREARM * d;
            this.m.rightForearm.xRot += SHOW_FOREARM * d;
        }
        this.snatch.pose(a, sp, pt, age);
        if (sp != null) {
            // a heavy load in the beak swings the long neck like a pendulum, a beat behind the wings
            float carry = IndominusAnimState.smooth(Mth.clamp(sp.carry.get(pt), 0.0F, 1.0F)) * fly;
            float load = Mth.clamp(sp.load.get(pt), 0.0F, 1.0F);
            if (carry > 0.0F) {
                float swing = Mth.sin(a.flapPhase(pt) - 1.6F) * (0.03F + 0.06F * load) * carry;
                this.m.neck1.xRot += swing;
                this.m.neck2.xRot += swing * 0.6F;
                this.m.head.xRot -= swing * 0.8F;
            }
        }
    }
}
