package harness;

import com.prehistoricreborn.client.model.LivyatanModel;
import com.prehistoricreborn.client.model.LivyatanPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.marine.SwimAnim;

/**
 * The REAL LivyatanModel (the swimmer rig, generated from MarineModel.java.tpl) with LivyatanPoser on top (a whale's
 * stroke: the rig's wave run up and down the tail stock to horizontal flukes; the ram with the jaws clamped; the tail
 * slap; stranded heaving) through SwimmerHarness: every way it swims, every state and action, the whole hunt (the
 * seize and the drag under, the boat ram, the breach), stranding, death, a calf. Writes poses_livyatan.json.
 */
public class LivyatanHarness {
    /** The model with the Livyatan's poser layered on, as LivyatanRenderer.Posed does in the game. */
    static final class Posed extends LivyatanModel<IndominusRex> {
        final LivyatanPoser poser = new LivyatanPoser(this);

        Posed(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(IndominusRex e, float ls, float lsa, float age, float yaw, float pitch) {
            super.setupAnim(e, ls, lsa, age, yaw, pitch);
            IndominusAnimState st = e.getAnimState();
            if (st == null || !(e instanceof SwimAnim.Holder h)) return;
            float pt = Math.max(0.0F, Math.min(1.0F, age - e.tickCount));
            this.poser.pose(st, h.swimAnim(), pt, age, e.deathTime);
        }
    }

    public static void main(String[] a) throws Exception {
        // in-game scale 1.6; the renderer pitches the model about the middle of its 32-unit-deep body (16 units up)
        new SwimmerHarness(new Posed(LivyatanModel.createBodyLayer().bakeRoot()), "poses_livyatan.json", 1.6F, 16.0F, true).run();
    }
}
