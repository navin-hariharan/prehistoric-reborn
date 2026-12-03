package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The leap, layered over the walk cycle (applied from the shared swim layer, which every two- and four-legged model
 * already runs right after its walk cycle - so no model needs re-generating):
 * <ul>
 *   <li><b>anticipation</b> and <b>landing</b>: the crouch the stalk weight already drives (knees flex, the feet stay
 *       planted - see IndominusAnimState: the leap feeds it); on landing the tail dips and the head comes down a
 *       touch with the impact;</li>
 *   <li><b>airborne</b>: two legs - the legs tucked up under the body, the arms thrown forward (a raptor reaching for
 *       its prey), the neck stretched out, the tail held out stiff as a counterbalance; four legs - the hind legs
 *       driving back, the fore legs reaching forward, paws spread; the whole body pitching along the arc (nose up as it
 *       rises, down as it comes in to land).</li>
 * </ul>
 * Pure ModelPart arithmetic (the anim harness runs it: LeapHarness - no pops, feet planted in the crouch and landing).
 */
public final class LeapAnimator {
    private LeapAnimator() {}

    /** Two legs (IndominusRexModel.java.tpl rig). */
    public static void biped(IndominusAnimState a, float pt, float life, ModelPart hips, ModelPart neck1, ModelPart head, ModelPart[] tail,
                             ModelPart leftThigh, ModelPart leftShin, ModelPart leftMeta, ModelPart leftFoot,
                             ModelPart rightThigh, ModelPart rightShin, ModelPart rightMeta, ModelPart rightFoot,
                             ModelPart leftUpperArm, ModelPart leftForearm, ModelPart rightUpperArm, ModelPart rightForearm) {
        float air = IndominusAnimState.smooth(a.leapAir.get(pt)) * life;
        float land = IndominusAnimState.smooth(a.leapLand.get(pt)) * life;
        if (air <= 0.001F && land <= 0.001F) return;
        float pitch = a.leapPitch.get(pt) * air;
        if (air > 0.001F) {
            // coming down (nose down) the legs swing forward to meet the ground; going up they're tucked tight
            float reach = Math.max(Math.min(1.0F, Math.max(0.0F, pitch) / 0.3F), land);
            tuckLeg(leftThigh, leftShin, leftMeta, leftFoot, air, reach);
            tuckLeg(rightThigh, rightShin, rightMeta, rightFoot, air * 0.92F, reach);
            // the body pitches along the arc; the legs hang from it plumb (they don't swing with it)
            float body = pitch * 0.7F * (1.0F - land);
            hips.xRot += body;
            leftThigh.xRot -= body;
            rightThigh.xRot -= body;
            hips.y -= 0.6F * air;                                      // (lifted: the legs no longer carry it)
            neck1.xRot += 0.12F * air - pitch * 0.3F;                   // stretched out toward where it's going
            head.xRot -= 0.08F * air;
            if (tail.length > 0) tail[0].xRot += 0.12F * air - pitch * 0.45F;   // held out against the body's pitch
            for (int i = 1; i < tail.length; i++) tail[i].xRot -= 0.025F * air;  // straight and stiff
            leftUpperArm.xRot -= 0.75F * air;                          // arms thrown forward
            rightUpperArm.xRot -= 0.75F * air;
            leftForearm.xRot += 0.35F * air;
            rightForearm.xRot += 0.35F * air;
        }
        if (land > 0.001F) {
            if (tail.length > 0) tail[0].xRot -= 0.16F * land;           // the tail dips with the impact
            neck1.xRot += 0.08F * land;
            leftUpperArm.xRot -= 0.2F * land;
            rightUpperArm.xRot -= 0.2F * land;
        }
    }

    private static void tuckLeg(ModelPart thigh, ModelPart shin, ModelPart meta, ModelPart foot, float k, float reach) {
        // tucked tight on the way up; coming down, the legs unfold and reach for the ground (planted at touch-down)
        float tuck = 1.0F - 0.85F * reach;
        thigh.xRot -= (0.55F * tuck + 0.12F * reach) * k;               // knee up (forward); a little forward to land
        shin.xRot += 0.85F * tuck * k;                                  // folded
        meta.xRot -= 0.55F * tuck * k;
        foot.xRot += 0.35F * tuck * k;                                  // toes curled under
    }

    /** Four legs (QuadrupedModel.java.tpl rig: the Smilodon). */
    public static void quad(IndominusAnimState a, float pt, float life, ModelPart hips, ModelPart[] neck, ModelPart head, ModelPart[] tail,
                            ModelPart leftThigh, ModelPart leftShin, ModelPart rightThigh, ModelPart rightShin,
                            ModelPart leftUpperArm, ModelPart leftForearm, ModelPart rightUpperArm, ModelPart rightForearm) {
        float air = IndominusAnimState.smooth(a.leapAir.get(pt)) * life;
        float land = IndominusAnimState.smooth(a.leapLand.get(pt)) * life;
        if (air <= 0.001F && land <= 0.001F) return;
        float pitch = a.leapPitch.get(pt) * air;
        if (air > 0.001F) {
            float reach = Math.max(Math.min(1.0F, Math.max(0.0F, pitch) / 0.3F), land);
            float out = 1.0F - 0.85F * reach;                          // (coming down: the legs come under it to land)
            // hind legs drive back and stretch out; fore legs reach forward for the landing
            leftThigh.xRot += 0.5F * out * air;
            rightThigh.xRot += 0.45F * out * air;
            leftShin.xRot -= 0.25F * out * air;
            rightShin.xRot -= 0.25F * out * air;
            leftUpperArm.xRot -= 0.32F * out * air;
            rightUpperArm.xRot -= 0.28F * out * air;
            // (a cat stays level in the air - the arc shows in the neck and tail)
            if (neck.length > 0) neck[0].xRot += 0.1F * air - pitch * 0.3F;
            head.xRot -= 0.06F * air;
            if (tail.length > 0) tail[0].xRot += 0.1F * air - pitch * 0.4F;
        }
        if (land > 0.001F) {
            if (tail.length > 0) tail[0].xRot -= 0.12F * land;
            if (neck.length > 0) neck[0].xRot += 0.06F * land;
        }
    }
}
