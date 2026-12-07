package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.marine.SwimAnim;
import net.minecraft.util.Mth;

/**
 * The Ichthyosaurus' own touches, layered over the swimmer rig's animation (IchthyosaurusModel is generated from the
 * shared MarineModel.java.tpl; this runs after its setupAnim - see IchthyosaurusRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>A tuna's stroke</b> (thunniform, like the dolphin's double it was): the trunk and the head held stiff, the
 *       wave only in the narrow tail stock and the big crescent fin; the flippers small rudders (its SwimStyle).</li>
 *   <li><b>The leap</b> (porpoising, and the ridden leap): out of the water the flippers press back against the body
 *       and the tail flicks once - the rig's airborne pose, tightened.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class IchthyosaurusPoser {
    private final IchthyosaurusModel<?> m;

    public IchthyosaurusPoser(IchthyosaurusModel<?> m) {
        this.m = m;
        IchthyosaurusModel.SwimStyle st = new IchthyosaurusModel.SwimStyle();
        st.tailAmp = new float[]{0.004F, 0.008F, 0.016F, 0.035F, 0.06F, 0.09F, 0.12F, 0.15F};
        st.waveLag = 0.45F;
        st.flukeAmp = 0.24F;
        st.bodyAmp = 0.004F;
        st.headSteady = 1.0F;
        st.neckAmp = 0.0F;
        st.flipStroke = 0.06F;
        st.flipTuck = 0.55F;
        st.hindStroke = 0.04F;
        st.bankRoll = 1.15F;
        st.rollAmp = 0.6F;
        st.cBendTail = 0.04F;
        st.snapBite = true;
        m.style = st;
    }

    /**
     * @param a         the animal's animation state
     * @param sw        its swimming animation state
     * @param pt        partial tick
     * @param age       age in ticks (+ partial tick)
     * @param deathTime the entity's death time (0 alive)
     */
    public void pose(IndominusAnimState a, SwimAnim sw, float pt, float age, int deathTime) {
        float dead = deathTime > 0 ? Mth.clamp((deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
        float life = 1.0F - IndominusAnimState.sstep(0.1F, 0.8F, dead);
        float air = a.fly.get(pt) * life;
        if (air <= 0.0F) return;
        // the leap: flippers pressed back, one flick of the tail
        this.m.leftFlipper.yRot = Mth.lerp(air * 0.6F, this.m.leftFlipper.yRot, -0.9F);
        this.m.rightFlipper.yRot = Mth.lerp(air * 0.6F, this.m.rightFlipper.yRot, 0.9F);
        float flick = air * 0.12F * Mth.sin(age * 0.6F);
        this.m.tail6.yRot += flick;
        this.m.tail7.yRot += flick * 1.2F;
        this.m.tail8.yRot += flick * 1.4F;
    }
}
