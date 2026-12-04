package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.marine.MarinePhase;
import com.prehistoricreborn.entity.marine.SwimAnim;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Livyatan's own touches, layered over the swimmer rig's animation (LivyatanModel is generated from the shared
 * MarineModel.java.tpl; this runs after its setupAnim - see LivyatanRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>A whale's stroke</b>: the rig swims like a fish or a mosasaur, its tail swinging side to side. A whale beats
 *       its tail UP AND DOWN: the rig's sideways wave is switched off (its SwimStyle: no side-to-side amplitude) and the
 *       same travelling wave - the rig's own phase and amplitude, so it speeds up, bursts and glides exactly as the
 *       animal does - runs vertically down the tail stock to the horizontal flukes instead, the trunk heaving a
 *       little against it and the head held steady. Turning still bends the body sideways (the rig's follow-through
 *       and C-turn are kept).</li>
 *   <li><b>The flukes</b>: a pair of horizontal blades on the rig's two tail-fin parts; the rig's lobe "cupping" (for
 *       an upright fin) is taken out again, and the flukes pitch with the stroke as the last link of the wave.</li>
 *   <li><b>Rudder flippers</b>: the small pectoral flippers barely scull (SwimStyle) - a whale steers with them.</li>
 *   <li><b>Stranded</b>: the thrashing is the heave of the tail stock up and down, the flukes slapping the ground.</li>
 *   <li><b>The head-butt</b> (the ram, MarinePhase.RAM / HEADBUTT): the jaws clamp shut and the head drops to lead
 *       with the great forehead - the spermaceti "battering ram".</li>
 *   <li><b>Lobtailing</b> (TAIL_WHIP): the tail slap is a whale's - the flukes lifted and brought down hard.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class LivyatanPoser {
    /** The vertical stroke's amplitude per tail segment (radians at full thrust), growing toward the flukes. */
    private static final float[] STROKE = {0.025F, 0.035F, 0.05F, 0.065F, 0.08F, 0.095F, 0.11F, 0.13F};
    private static final float WAVE_LAG = 0.5F;
    private static final float FLUKE_AMP = 0.2F;

    private final LivyatanModel<?> m;
    private final ModelPart[] tail;

    public LivyatanPoser(LivyatanModel<?> m) {
        this.m = m;
        this.tail = new ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8};
        LivyatanModel.SwimStyle st = new LivyatanModel.SwimStyle();
        st.tailAmp = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F};   // no side-to-side wave: see pose()
        st.flukeAmp = 0.0F;
        st.bodyAmp = 0.0F;
        st.neckAmp = 0.0F;
        st.flipStroke = 0.06F;
        st.flipTuck = 0.45F;
        st.hindStroke = 0.0F;
        st.bankRoll = 0.85F;
        st.rollAmp = 0.55F;
        st.cBendTail = 0.045F;
        st.snapBite = false;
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
        float water = a.swim.get(pt);
        float air = a.fly.get(pt);
        float inWater = water * life;
        float down = Math.max(a.stateWeight(IndominusState.SLEEP, pt), a.stateWeight(IndominusState.REST, pt));
        float hold = a.hold.get(pt) * life;
        ModelPart fu = this.m.flukeUpper, fl = this.m.flukeLower;
        // the rig's lobe cupping (opposite pitches on an upright fin's two lobes) would twist horizontal flukes: undone
        float avg = 0.5F * (fu.xRot + fl.xRot);
        fu.xRot = avg;
        fl.xRot = avg;

        // ---- the vertical stroke: the rig's own wave phase and amplitude, run up and down the tail stock
        float amp = sw.amp.get(pt) * inWater * (1.0F - 0.6F * down) * (1.0F - 0.45F * hold);
        float p = sw.wave(pt);
        int n = this.tail.length;
        for (int i = 0; i < n; i++) this.tail[i].xRot += amp * STROKE[i] * Mth.sin(p - (i + 1) * WAVE_LAG);
        float flk = amp * FLUKE_AMP * Mth.sin(p - (n + 1.4F) * WAVE_LAG);
        fu.xRot += flk;
        fl.xRot += flk;
        // the trunk heaves a touch against the stroke; the neck takes it out so the great head stays level
        float heave = amp * 0.012F * Mth.sin(p + 0.9F);
        this.m.body.xRot += heave;
        this.m.neck.xRot -= heave * 0.9F;

        // ---- stranded: the tail stock heaves up and down, the flukes slap the ground (and the sideways thrash is halved)
        float stranded = (1.0F - water) * (1.0F - air) * life;
        stranded *= 1.0F - Math.max(sw.phase(MarinePhase.LUNGE, pt), sw.phase(MarinePhase.SLIDE, pt));
        if (stranded > 0.0F) {
            float heaveS = 0.5F + 0.5F * Mth.sin(age * 0.3F);
            for (int i = 0; i < n; i++) {
                this.tail[i].yRot *= 1.0F - 0.5F * stranded;
                this.tail[i].xRot -= stranded * (0.015F + 0.01F * i) * heaveS;
            }
            fu.xRot -= stranded * 0.25F * heaveS;
            fl.xRot -= stranded * 0.25F * heaveS;
        }

        // ---- the ram: the jaws clamp shut, the head drops to lead with the forehead
        float hb = a.action(IndominusAction.HEADBUTT, pt);
        float ram = Math.max(sw.phase(MarinePhase.RAM, pt), hb >= 0.0F ? Mth.sin(hb * Mth.PI) : 0.0F) * life;
        if (ram > 0.0F) {
            this.m.jaw.xRot *= 1.0F - 0.85F * ram;
            this.m.neck.xRot += 0.05F * ram;
        }

        // ---- lobtailing: the tail slap lifts the flukes and brings them down hard
        float t = a.action(IndominusAction.TAIL_WHIP, pt);
        if (t >= 0.0F) {
            float lift = Mth.sin(Mth.clamp(t * 1.4F, 0.0F, 1.0F) * Mth.PI);
            for (int i = 3; i < n; i++) this.tail[i].xRot -= 0.06F * lift * life;
            fu.xRot -= 0.25F * lift * life;
            fl.xRot -= 0.25F * lift * life;
        }
    }
}
