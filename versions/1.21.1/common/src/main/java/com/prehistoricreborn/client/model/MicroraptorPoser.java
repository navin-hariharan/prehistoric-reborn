package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Microraptor's four wings, layered over the shared rig's animation (MicroraptorModel is generated from the
 * shared template; this runs after its setupAnim - see MicroraptorRenderer.Posed, and the anim harness).
 * <ul>
 *   <li><b>On the ground</b> the wings fold: the upper arm swings back, the forearm folds up against it and the long
 *       flight feathers lie back along the flank, held level however the arm and the trunk move (running, biting,
 *       lying down). The leg feathers trail behind the shins like a second, smaller pair of wings.</li>
 *   <li><b>Gliding</b> (the template already spreads the arms and stretches the forearms for flight): the primaries
 *       fan out, the legs splay out sideways - the hind wings, as in Xu et al.'s four-winged glider - and the tail
 *       frond spreads into a diamond.</li>
 *   <li><b>Perched</b> on its owner's shoulder it sits like a parrot: legs folded under it, wings tight.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class MicroraptorPoser {
    /** The folded wing: the extra x-rotations of the upper arm, forearm and hand, and the upper arm's outward z-tuck. */
    private static final float FOLD_UPPER = 1.0F, FOLD_FORE = -1.1F, FOLD_HAND = 0.45F, FOLD_OUT = 0.15F;
    /** The folded feathers' pitch against the trunk (+ = tips up), and their splay away from the flank (yaw). */
    private static final float SEC_PITCH = 0.05F, PRI_PITCH = 0.0F, SEC_SPLAY = 0.10F, PRI_SPLAY = 0.12F;
    /** The glide: legs out sideways (z), the knee and ankle straightened; the primaries' fan; the tail frond's spread. */
    private static final float GLIDE_THIGH_OUT = 1.55F, GLIDE_THIGH = -0.2F, GLIDE_SHIN = -0.6F, GLIDE_META = 0.3F, GLIDE_FOOT = 0.2F;
    private static final float GLIDE_FAN = -0.3F, GLIDE_TAIL_FAN = 0.4F;

    private final MicroraptorModel<?> m;
    private final ModelPart[][] secondaries = new ModelPart[2][];
    private final ModelPart[][] primaries = new ModelPart[2][];
    private final ModelPart[] tailFan;

    public MicroraptorPoser(MicroraptorModel<?> m) {
        this.m = m;
        this.secondaries[0] = new ModelPart[]{m.leftSecondary0, m.leftSecondary1, m.leftSecondary2, m.leftSecondary3, m.leftSecondary4, m.leftSecondary5};
        this.secondaries[1] = new ModelPart[]{m.rightSecondary0, m.rightSecondary1, m.rightSecondary2, m.rightSecondary3, m.rightSecondary4, m.rightSecondary5};
        this.primaries[0] = new ModelPart[]{m.leftPrimary0, m.leftPrimary1, m.leftPrimary2, m.leftPrimary3, m.leftPrimary4, m.leftPrimary5};
        this.primaries[1] = new ModelPart[]{m.rightPrimary0, m.rightPrimary1, m.rightPrimary2, m.rightPrimary3, m.rightPrimary4, m.rightPrimary5};
        this.tailFan = new ModelPart[]{m.tailFan0, m.tailFan1, m.tailFan2, m.tailFan3, m.tailFan4, m.tailFan5, m.tailFan6, m.tailFan7,
                m.tailFan8, m.tailFan9, m.tailFan10, m.tailFan11, m.tailFan12, m.tailFan13, m.tailFan14, m.tailFan15, m.tailFan16,
                m.tailFan17, m.tailFan18};
    }

    /**
     * @param a      the animal's animation state
     * @param pt     partial tick
     * @param perch  0..1: sitting on its owner's shoulder
     */
    public void pose(IndominusAnimState a, float pt, float perch) {
        float spread = IndominusAnimState.smooth(Mth.clamp(a.wingSpread.get(pt), 0.0F, 1.0F));
        float fly = IndominusAnimState.smooth(Mth.clamp(a.fly.get(pt), 0.0F, 1.0F));
        float glide = fly * Mth.clamp(a.glide.get(pt), 0.0F, 1.0F);
        float folded = 1.0F - spread;
        this.fold(folded);
        if (glide > 0.0F) this.glide(glide);
        if (perch > 0.0F) this.perch(IndominusAnimState.smooth(Mth.clamp(perch, 0.0F, 1.0F)));
    }

    private void fold(float f) {
        if (f <= 0.0F) return;
        float trunk = this.m.hips.xRot + this.m.body.xRot;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            ModelPart ua = i == 0 ? this.m.leftUpperArm : this.m.rightUpperArm;
            ModelPart fa = i == 0 ? this.m.leftForearm : this.m.rightForearm;
            ModelPart hd = i == 0 ? this.m.leftHand : this.m.rightHand;
            ua.xRot += FOLD_UPPER * f;
            ua.zRot -= side * FOLD_OUT * f;
            fa.xRot += FOLD_FORE * f;
            hd.xRot += FOLD_HAND * f;
            float armF = trunk + ua.xRot + fa.xRot;
            float armH = armF + hd.xRot;
            ModelPart[] sec = this.secondaries[i];
            for (int k = 0; k < sec.length; k++) {
                ModelPart v = sec[k];
                v.xRot += (SEC_PITCH - 0.03F * k - armF - v.xRot) * f;
                v.yRot += side * SEC_SPLAY * f;
            }
            ModelPart[] pri = this.primaries[i];
            for (int k = 0; k < pri.length; k++) {
                ModelPart v = pri[k];
                v.xRot += (PRI_PITCH - 0.025F * k - armH - v.xRot) * f;
                v.yRot += side * PRI_SPLAY * f;
            }
        }
    }

    private void glide(float g) {
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            ModelPart th = i == 0 ? this.m.leftThigh : this.m.rightThigh;
            ModelPart sh = i == 0 ? this.m.leftShin : this.m.rightShin;
            ModelPart mt = i == 0 ? this.m.leftMeta : this.m.rightMeta;
            ModelPart ft = i == 0 ? this.m.leftFoot : this.m.rightFoot;
            th.xRot += GLIDE_THIGH * g;
            th.zRot -= side * GLIDE_THIGH_OUT * g;
            sh.xRot += GLIDE_SHIN * g;
            mt.xRot += GLIDE_META * g;
            ft.xRot += GLIDE_FOOT * g;
            ModelPart[] pri = this.primaries[i];
            for (int k = 0; k < pri.length; k++) pri[k].xRot += GLIDE_FAN * (k / (float) (pri.length - 1)) * g;
        }
        for (ModelPart t : this.tailFan) t.yRot *= 1.0F + GLIDE_TAIL_FAN * g;
    }

    /** On the shoulder: crouched low on folded legs, the tail held out level for balance, the head up and alert. */
    private void perch(float p) {
        for (int i = 0; i < 2; i++) {
            ModelPart th = i == 0 ? this.m.leftThigh : this.m.rightThigh;
            ModelPart sh = i == 0 ? this.m.leftShin : this.m.rightShin;
            ModelPart mt = i == 0 ? this.m.leftMeta : this.m.rightMeta;
            th.xRot -= 0.35F * p;
            sh.xRot += 0.55F * p;
            mt.xRot -= 0.3F * p;
        }
        this.m.hips.y += 3.5F * p;
        this.m.tail1.xRot -= 0.06F * p;
        this.m.neck1.xRot -= 0.1F * p;
    }
}
