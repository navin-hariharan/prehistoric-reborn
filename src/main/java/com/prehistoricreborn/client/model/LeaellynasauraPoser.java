package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Leaellynasaura's own touches, layered over the shared rig's animation (LeaellynasauraModel is generated from the
 * shared template; this runs after its setupAnim - see LeaellynasauraRenderer.Posed, and the anim harness):
 * <ul>
 *   <li><b>The tail-wrap</b>: lying down to sleep it wraps its enormously long, supple tail right round itself - out to
 *       one side, forward along the flank, round in front of its chest (under its chin) and back along the other side,
 *       on the ground (how a polar animal with a tail three times its length keeps warm: the scarf); resting crouched
 *       (a pet told to sit, on its nest) the tail is lowered to the ground and curled half round.</li>
 *   <li><b>The big eyelids</b>: its eyes are too big for the shared rig's sliding lid, so each lid is a cover the size of
 *       the eye tucked inside the skull, slid out over the eye as the shared rig closes the eyes (blinks, sleep, death).</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model.
 */
public final class LeaellynasauraPoser {
    /** Its mouth {y, z} and chin {y, z} in the head's frame, for BipedFeedPoser (from its geometry, as emit_java computes MOUTH). */
    public static final BipedFeedPoser.Spec FEED = new BipedFeedPoser.Spec(-0.75F, -15.25F, 2.0F, -15.25F, true, 0.0F);
    /** How far a lid slides out over the eye (geometry_leaellynasaura.py LID_OUT). */
    static final float LID_OUT = 1.25F;
    /** The shared rig's lid slide when the eyes are fully closed (IndominusRexModel.face). */
    private static final float RIG_LID_CLOSE = 2.25F;
    /**
     * The wrap (asleep, lying flat): how much each tail segment turns and pitches. The first segment swings out to the side
     * and down to the ground, the second lies level (it cancels the first one's pitch, so every later turn is a flat turn
     * on the ground), then the tail curves forward along the flank, round in front of the chest - under the chin - and
     * back along the other side.
     */
    private static final float[] WRAP_YAW = {2.4F, 0.0F, 0.3F, 0.15F, 0.55F, 0.85F, 0.7F, 0.45F, 0.35F, 0.25F};
    private static final float[] WRAP_PITCH = {-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F};
    /** Resting crouched (a pet sitting, a nest): the tail lowered to the ground and curled half round. */
    private static final float[] REST_YAW = {0.6F, 0.0F, 0.2F, 0.25F, 0.3F, 0.35F, 0.35F, 0.3F, 0.25F, 0.2F};
    private static final float[] REST_PITCH = {-0.7F, 0.7F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F};
    /** What the shared sleep pose already does to each segment (IndominusRexModel: taken back out under the wrap). */
    private static final float[] RIG_SLEEP_YAW = {0.10F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F, 0.2F};
    private static final float[] RIG_SLEEP_PITCH = {-0.10F, 0.05F, 0.04F, 0.02F, 0.0F, -0.02F, -0.05F, -0.1F, -0.16F, -0.2F};
    /** ...and the shared rest pose. */
    private static final float[] RIG_REST_PITCH = {-0.14F, 0.04F, 0.04F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F};

    private final LeaellynasauraModel<?> m;
    private final ModelPart[] tail;
    /** The lids' rest positions (read when the model is made, before any animation). */
    private final float lidLx, lidLy, lidRx, lidRy;

    public LeaellynasauraPoser(LeaellynasauraModel<?> m) {
        this.m = m;
        this.lidLx = m.eyelidL.x;
        this.lidLy = m.eyelidL.y;
        this.lidRx = m.eyelidR.x;
        this.lidRy = m.eyelidR.y;
        this.tail = new ModelPart[]{m.tail1, m.tail2, m.tail3, m.tail4, m.tail5, m.tail6, m.tail7, m.tail8, m.tail9, m.tail10};
    }

    /**
     * @param rest  0..1, the rest / nest state's weight (lying down, crouched)
     * @param sleep 0..1, the sleep state's weight
     * @param life  1 alive .. 0 dead (the wrap loosens as it dies)
     */
    public void pose(float rest, float sleep, float life) {
        this.lids();
        float l = Mth.clamp(life, 0.0F, 1.0F);
        float s = IndominusAnimState.smooth(Mth.clamp(sleep, 0.0F, 1.0F)) * l;
        float r = IndominusAnimState.smooth(Mth.clamp(rest, 0.0F, 1.0F)) * l * (1.0F - s);
        if (s <= 0.0F && r <= 0.0F) return;
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].yRot += (WRAP_YAW[i] - RIG_SLEEP_YAW[i]) * s + REST_YAW[i] * r;
            this.tail[i].xRot += (WRAP_PITCH[i] - RIG_SLEEP_PITCH[i]) * s + (REST_PITCH[i] - RIG_REST_PITCH[i]) * r;
        }
        this.m.hips.zRot += 0.06F * s;                              // it settles a little onto the side the tail wraps round
    }

    /** The big lids: the shared rig's slide (eyelid.y) read as "how closed", turned into the cover sliding out over the eye. */
    private void lids() {
        ModelPart l = this.m.eyelidL, r = this.m.eyelidR;
        float close = Mth.clamp((l.y - this.lidLy) / RIG_LID_CLOSE, 0.0F, 1.0F);
        l.y = this.lidLy;
        r.y = this.lidRy;
        l.x = this.lidLx + LID_OUT * close;
        r.x = this.lidRx - LID_OUT * close;
    }
}
