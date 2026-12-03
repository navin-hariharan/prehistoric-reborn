package harness;

import com.prehistoricreborn.client.model.MosasaurusModel;
import com.prehistoricreborn.entity.IndominusRex;

/**
 * The REAL MosasaurusModel (the swimmer rig, generated from MarineModel.java.tpl) through SwimmerHarness: every way it
 * swims (hover, cruise, sprint, glide, banked turns, the turn on the spot, the climb and the dive, the blow at the
 * surface), every state and action, and the whole hunt - the stalk, the dive, the charge up from below, the seize,
 * the drag under with the death roll, the boat ram, the leap, the lunge onto the bank and the slide back.
 * Writes poses_mosa.json (the documentation renders).
 */
public class MosaHarness {
    public static void main(String[] a) throws Exception {
        MosasaurusModel<IndominusRex> model = new MosasaurusModel<>(MosasaurusModel.createBodyLayer().bakeRoot());
        // in-game scale 1.6; the renderer pitches the model about the middle of its 24-unit-deep body (12 units up)
        new SwimmerHarness(model, "poses_mosa.json", 1.6F, 12.0F, true).run();
    }
}
