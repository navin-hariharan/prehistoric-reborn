package harness;

import com.prehistoricreborn.client.model.DunkleosteusModel;
import com.prehistoricreborn.client.model.DunkleosteusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;

/**
 * The REAL DunkleosteusModel (the swimmer rig, generated from MarineModel.java.tpl) with DunkleosteusPoser on top (the
 * placoderm's swimming style - the thrust from the tail alone, the armoured front rigid -, the skull lifting with the
 * jaw, the lightning gape-and-snap, gill breathing) through SwimmerHarness: every way it swims, every state and action,
 * the lunge (the charge phase), the strike, the boat bite, stranding, death. Writes poses_dunkle.json.
 */
public class DunkleHarness {
    /** The model with the Dunkleosteus' poser layered on, as DunkleosteusRenderer.Posed does in the game. */
    static final class Posed extends DunkleosteusModel<IndominusRex> {
        final DunkleosteusPoser poser = new DunkleosteusPoser(this);

        Posed(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(IndominusRex e, float ls, float lsa, float age, float yaw, float pitch) {
            super.setupAnim(e, ls, lsa, age, yaw, pitch);
            IndominusAnimState st = e.getAnimState();
            if (st == null) return;
            float pt = Math.max(0.0F, Math.min(1.0F, age - e.tickCount));
            this.poser.pose(st, pt, age, e.water || e.deathTime > 0 ? 1.0F : 0.0F);
        }
    }

    public static void main(String[] a) throws Exception {
        // in-game scale 1.2; the renderer pitches the model about the middle of its 21-unit-deep body (10.5 units up)
        new SwimmerHarness(new Posed(DunkleosteusModel.createBodyLayer().bakeRoot()), "poses_dunkle.json", 1.2F, 10.5F, false).run();
    }
}
