package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Majungasaurus' own touches, layered over the shared rig's animation (MajungasaurusModel is generated from the
 * shared template; this runs after its setupAnim - see MajungasaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The horn display</b> (the shared flare value: its display, and the threat display): the neck drops, the head
 *       tucks down so the rounded horn on its forehead points at the rival, and it nods it slowly, rumbling through
 *       barely parted jaws; the tail lifts.</li>
 *   <li><b>Bite and hold</b> (the shared hold value: its jaws clamped on): the neck braces low and it worries the prey,
 *       the head and neck wrenching side to side.</li>
 *   <li><b>The vestigial arms</b>: mobile at the shoulder but with fused, immobile fingers, they waggle when it is
 *       roused (alert, hunting, displaying) - and hang still when it is calm or asleep.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class MajungasaurusPoser {
    private final MajungasaurusModel<?> m;

    public MajungasaurusPoser(MajungasaurusModel<?> m) {
        this.m = m;
    }

    /**
     * @param display 0..1, the horn display (IndominusAnimState#frillFlare)
     * @param hold    0..1, its jaws clamped on its prey (IndominusAnimState#hold)
     * @param roused  0..1, alert / hunting (the arms waggle)
     * @param asleep  0..1, asleep (everything still)
     * @param age     ticks
     */
    public void pose(float display, float hold, float roused, float asleep, float age) {
        float d = IndominusAnimState.smooth(Mth.clamp(display, 0.0F, 1.0F));
        float h = IndominusAnimState.smooth(Mth.clamp(hold, 0.0F, 1.0F));
        float awake = 1.0F - Mth.clamp(asleep, 0.0F, 1.0F);
        float r = Mth.clamp(roused, 0.0F, 1.0F) * awake;
        if (d > 0.0F) {
            float nod = Mth.sin(age * 0.45F) * 0.07F * d;                  // the slow nod of the horn at the rival
            this.m.neck1.xRot += 0.14F * d;                                  // the neck dropped toward the rival
            this.m.neck2.xRot += 0.06F * d;
            this.m.neck3.xRot -= 0.04F * d;
            this.m.head.xRot += 0.34F * d + nod;                             // the head tucked: the horn points forward
            this.m.jaw.xRot += 0.10F * d + Mth.sin(age * 1.9F) * 0.02F * d;  // a rumble through barely parted jaws
            this.m.tail1.xRot += 0.08F * d;                                  // the tail lifts (+ = up on this rig)
            this.m.tail2.xRot += 0.03F * d;
        }
        if (h > 0.0F) {
            float worry = Mth.sin(age * 0.55F) * 0.10F * h;                  // it worries the prey side to side
            this.m.neck1.xRot += 0.22F * h;                                  // braced low, holding on (the prey is on the ground)
            this.m.neck2.xRot += 0.08F * h;
            this.m.head.xRot += 0.10F * h;
            this.m.neck2.yRot += worry * 0.5F;
            this.m.neck3.yRot += worry * 0.6F;
            this.m.head.yRot += worry;
            this.m.head.zRot += worry * 0.6F;
        }
        // the vestigial arms: they waggle at the shoulder when roused (the fused fingers never move)
        float wag = Math.max(r * 0.6F, d) * awake;
        if (wag > 0.0F) {
            float w = Mth.sin(age * 0.9F) * 0.22F * wag;
            this.m.leftUpperArm.xRot += w;
            this.m.rightUpperArm.xRot -= w;
            this.m.leftUpperArm.zRot -= 0.12F * wag;
            this.m.rightUpperArm.zRot += 0.12F * wag;
            this.m.leftForearm.xRot -= 0.10F * wag;
            this.m.rightForearm.xRot -= 0.10F * wag;
        }
    }
}
