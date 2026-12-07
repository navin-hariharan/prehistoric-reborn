package harness;

import com.prehistoricreborn.client.model.IchthyosaurusModel;
import com.prehistoricreborn.client.model.IchthyosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.marine.SwimAnim;

/**
 * The REAL IchthyosaurusModel (the swimmer rig, generated from MarineModel.java.tpl) with IchthyosaurusPoser on top (the
 * tuna's stroke of the tail alone, the flippers pressed back in a leap) through SwimmerHarness: every way it swims, every
 * state and action, the hunt, the leap out of the water, stranding, death, a hatchling - with the saddle on.
 * Writes poses_ichthyosaurus.json.
 */
public class IchthyosaurusHarness {
    /** The model with the Ichthyosaurus' poser layered on, as IchthyosaurusRenderer.Posed does in the game. */
    static final class Posed extends IchthyosaurusModel<IndominusRex> {
        final IchthyosaurusPoser poser = new IchthyosaurusPoser(this);

        Posed(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(IndominusRex e, float ls, float lsa, float age, float yaw, float pitch) {
            super.setupAnim(e, ls, lsa, age, yaw, pitch);
            this.saddle.visible = true;
            IndominusAnimState st = e.getAnimState();
            if (st == null || !(e instanceof SwimAnim.Holder h)) return;
            float pt = Math.max(0.0F, Math.min(1.0F, age - e.tickCount));
            this.poser.pose(st, h.swimAnim(), pt, age, e.deathTime);
        }
    }

    public static void main(String[] a) throws Exception {
        // in-game scale 0.62; the renderer pitches the model about the middle of its body (13.5 units up)
        new SwimmerHarness(new Posed(IchthyosaurusModel.createBodyLayer().bakeRoot()), "poses_ichthyosaurus.json", 0.62F, 13.5F, false).run();
    }
}
