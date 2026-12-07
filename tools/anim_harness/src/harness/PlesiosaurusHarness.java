package harness;

import com.prehistoricreborn.client.model.PlesiosaurusModel;
import com.prehistoricreborn.client.model.PlesiosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.marine.SwimAnim;

/**
 * The REAL PlesiosaurusModel (the swimmer rig, generated from MarineModel.java.tpl) with PlesiosaurusPoser on top (the
 * four-flipper underwater flight, the long neck's turn and sway spread down its four segments) through SwimmerHarness:
 * every way it swims, every state and action, the hunt (the neck strike), stranding, death, a hatchling - with the saddle
 * on. Then the whole repertoire again with the Loch Ness pose (the neck raised out of the water) slowly coming and going
 * on top: no pops. Writes poses_plesiosaurus.json.
 */
public class PlesiosaurusHarness {
    /** The model with the Plesiosaurus' poser layered on, as PlesiosaurusRenderer.Posed does in the game. */
    static final class Posed extends PlesiosaurusModel<IndominusRex> {
        final PlesiosaurusPoser poser = new PlesiosaurusPoser(this);
        final boolean nessie;

        Posed(net.minecraft.client.model.geom.ModelPart root, boolean nessie) {
            super(root);
            this.nessie = nessie;
        }

        @Override
        public void setupAnim(IndominusRex e, float ls, float lsa, float age, float yaw, float pitch) {
            super.setupAnim(e, ls, lsa, age, yaw, pitch);
            this.saddle.visible = true;
            IndominusAnimState st = e.getAnimState();
            if (st == null || !(e instanceof SwimAnim.Holder h)) return;
            float pt = Math.max(0.0F, Math.min(1.0F, age - e.tickCount));
            // the Loch Ness pose fades in and out over ~6 s (as the entity's periscopeAnim eases at 0.04 a tick)
            float per = this.nessie ? Math.max(0.0F, Math.min(1.0F, 0.5F + 0.9F * (float) Math.sin(age * 0.008F))) : 0.0F;
            this.poser.pose(st, h.swimAnim(), pt, age, e.deathTime, per);
        }
    }

    public static void main(String[] a) throws Exception {
        // in-game scale 0.62; the renderer pitches the model about the middle of its body (13 units up)
        new SwimmerHarness(new Posed(PlesiosaurusModel.createBodyLayer().bakeRoot(), false), "poses_plesiosaurus.json", 0.62F, 13.0F, false).run();
        System.out.println("--- Plesiosaurus: the same with the Loch Ness pose coming and going ---");
        new SwimmerHarness(new Posed(PlesiosaurusModel.createBodyLayer().bakeRoot(), true), "poses_plesiosaurus_nessie.json", 0.62F, 13.0F, false).run();
    }
}
