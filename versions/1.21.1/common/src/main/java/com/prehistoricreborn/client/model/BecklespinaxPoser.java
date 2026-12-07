package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.util.Mth;

/**
 * The Becklespinax' own touches, layered over the shared rig's animation (BecklespinaxModel is generated from the
 * shared template; this runs after its setupAnim - see BecklespinaxRenderer.Posed, and the anim harness). The
 * Metriacanthosaurus' poser, for the taller sail:
 * <ul>
 *   <li>the <b>sail display</b> (the display flag, read through the "frill" channel): the tall sail over the back stands
 *       up - stretched up from its root, which stays buried in the back - the back arches a little, the tail lifts
 *       and the neck is drawn up; the renderer flushes it with blood (the flush texture) at the same time. A little of
 *       it shows in the threat state too</li>
 *   <li>at rest and asleep the ridge settles a touch lower (the skin over the spines relaxes)</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class BecklespinaxPoser {
    /** How much taller the raised ridge stands (fraction of its height), and how much it settles at rest. */
    public static final float RAISE = 0.22F, SETTLE = 0.06F;
    /** The arch of the back / the lift of the tail and neck in display (radians). */
    static final float ARCH = 0.05F, TAIL_LIFT = 0.06F, NECK_LIFT = 0.08F;

    private final BecklespinaxModel<?> m;

    public BecklespinaxPoser(BecklespinaxModel<?> m) {
        this.m = m;
    }

    /** How the ridge stands now (1 = at rest height): what the harness checks. */
    public float ridgeScale() {
        return this.m.ridgeFront.yScale;
    }

    public void pose(IndominusAnimState a, float pt, boolean dying) {
        if (a == null) return;
        float life = dying ? 0.0F : 1.0F;
        float flare = IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(pt), 0.0F, 1.0F));
        float threat = a.stateWeight(IndominusState.THREAT, pt);
        float display = Math.max(flare, 0.4F * threat) * life;
        float down = Math.max(a.stateWeight(IndominusState.SLEEP, pt), a.stateWeight(IndominusState.REST, pt));
        float s = 1.0F + RAISE * display - SETTLE * down * (1.0F - display);
        this.m.ridgeFront.yScale = s;
        this.m.ridgeRear.yScale = s;
        // the ridge a touch thicker when raised (the skin over the spines swelling with blood)
        this.m.ridgeFront.xScale = 1.0F + 0.15F * display;
        this.m.ridgeRear.xScale = 1.0F + 0.15F * display;
        if (display <= 0.001F) return;
        this.m.body.xRot -= ARCH * display;              // the back arched up under the ridge
        this.m.neck1.xRot -= NECK_LIFT * display * 0.5F; // (the template's display already lifts the head)
        this.m.tail1.xRot -= TAIL_LIFT * display;
        this.m.tail2.xRot -= TAIL_LIFT * 0.5F * display;
    }
}
