package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.marine.SwimAnim;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Plesiosaurus' own touches, layered over the swimmer rig's animation (PlesiosaurusModel is generated from the shared
 * MarineModel.java.tpl; this runs after its setupAnim - see PlesiosaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>Underwater flight</b>: a plesiosaur swam with its four flippers, not its tail - the rig's flipper stroke is
 *       made big (fore and hind pair alike) and its tail wave small (a rudder), the trunk stiff (its SwimStyle).</li>
 *   <li><b>The long neck</b>: the rig turns one "neck" part; here the turn (the look, the swim's follow-through, the
 *       strikes) is spread down the four neck segments, and a slow S-shaped sway runs along the neck as it swims - the
 *       small head held steady at the end of it.</li>
 *   <li><b>The Loch Ness pose</b> (periscope): the neck raised in a swan's curve high out of the water, the head level,
 *       turning slowly to look about.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class PlesiosaurusPoser {
    /** How the rig's single neck turn is shared out over the four segments (sums to 1). */
    private static final float[] SHARE = {0.34F, 0.28F, 0.22F, 0.16F};
    /** The Loch Ness pose: each segment's extra pitch (radians; negative = up), the head's to level it again. */
    private static final float[] RAISE = {-0.7F, -0.45F, -0.1F, 0.4F};
    private static final float RAISE_HEAD = 0.85F;

    private final PlesiosaurusModel<?> m;
    private final ModelPart[] neck;
    private final float[] restX;

    public PlesiosaurusPoser(PlesiosaurusModel<?> m) {
        this.m = m;
        this.neck = new ModelPart[]{m.neck, m.neck2, m.neck3, m.neck4};
        this.restX = new float[4];
        for (int i = 0; i < 4; i++) this.restX[i] = this.neck[i].xRot;   // (built with the freshly baked model: rest pose)
        PlesiosaurusModel.SwimStyle st = new PlesiosaurusModel.SwimStyle();
        st.tailAmp = new float[]{0.01F, 0.015F, 0.02F, 0.03F, 0.04F, 0.05F, 0.06F, 0.07F};   // the tail: a rudder
        st.waveLag = 0.5F;
        st.flukeAmp = 0.06F;
        st.bodyAmp = 0.006F;
        st.headSteady = 1.0F;
        st.neckAmp = 0.0F;
        st.flipStroke = 0.38F;                                               // the four-flipper underwater flight
        st.flipTuck = 0.2F;
        st.hindStroke = 0.34F;
        st.bankRoll = 1.1F;
        st.rollAmp = 0.5F;
        st.cBendTail = 0.03F;
        st.snapBite = true;                                                  // the neck strike: a quick snap
        m.style = st;
    }

    /**
     * @param a          the animal's animation state
     * @param sw         its swimming animation state
     * @param pt         partial tick
     * @param age        age in ticks (+ partial tick)
     * @param deathTime  the entity's death time (0 alive)
     * @param periscope  0..1 the Loch Ness pose
     */
    public void pose(IndominusAnimState a, SwimAnim sw, float pt, float age, int deathTime, float periscope) {
        float dead = deathTime > 0 ? Mth.clamp((deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
        float life = 1.0F - IndominusAnimState.sstep(0.1F, 0.8F, dead);
        float down = Math.max(a.stateWeight(IndominusState.SLEEP, pt), a.stateWeight(IndominusState.REST, pt));
        // ---- the long neck: the rig's one neck turn shared out down the chain (the rest pose kept)
        float ny = this.neck[0].yRot, nx = this.neck[0].xRot - this.restX[0];
        for (int i = 0; i < 4; i++) {
            if (i == 0) {
                this.neck[0].yRot = ny * SHARE[0];
                this.neck[0].xRot = this.restX[0] + nx * SHARE[0];
            } else {
                this.neck[i].yRot += ny * SHARE[i];
                this.neck[i].xRot += nx * SHARE[i];
            }
        }
        // ---- the S-shaped sway along the neck as it swims, the head held steady at the end
        float amp = sw.amp.get(pt) * a.swim.get(pt) * life * (1.0F - 0.7F * down);
        float p = sw.wave(pt);
        float sum = 0.0F;
        for (int i = 0; i < 4; i++) {
            float s = amp * 0.045F * Mth.sin(p * 0.5F - i * 0.9F);
            this.neck[i].yRot += s;
            sum += s;
        }
        this.m.head.yRot -= sum * 0.8F;
        // ---- the Loch Ness pose: the neck raised in a swan's curve, the head level, looking slowly about
        float per = IndominusAnimState.smooth(Mth.clamp(periscope, 0.0F, 1.0F)) * life;
        if (per > 0.0F) {
            for (int i = 0; i < 4; i++) {
                this.neck[i].xRot = Mth.lerp(per, this.neck[i].xRot, this.restX[i] + RAISE[i]);
                this.neck[i].yRot *= 1.0F - 0.8F * per;
            }
            this.m.head.xRot = Mth.lerp(per, this.m.head.xRot, RAISE_HEAD + 0.05F * Mth.sin(age * 0.05F));
            this.m.head.yRot = Mth.lerp(per, this.m.head.yRot, 0.6F * Mth.sin(age * 0.025F));
            this.neck[3].yRot += 0.15F * per * Mth.sin(age * 0.025F - 0.6F);
            this.m.jaw.xRot *= 1.0F - 0.7F * per;
        }
    }
}
