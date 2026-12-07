package harness;

import com.prehistoricreborn.client.model.LiopleurodonModel;
import com.prehistoricreborn.entity.IndominusRex;

/**
 * The REAL LiopleurodonModel (the swimmer rig, generated from MarineModel.java.tpl; the Mosasaurus' animation on a
 * pliosaur's body: the huge head, the short neck, four big flippers, the short tail) through SwimmerHarness: every way it
 * swims, every state and action, and the whole hunt it shares with the Mosasaurus - the dive, the charge from below, the
 * seize and the drag under with the roll (twist-feeding), the boat ram, the leap, the beach lunge and the slide back.
 * Writes poses_liopleurodon.json (the documentation renders).
 */
public class LiopleurodonHarness {
    public static void main(String[] a) throws Exception {
        LiopleurodonModel<IndominusRex> model = new LiopleurodonModel<>(LiopleurodonModel.createBodyLayer().bakeRoot());
        // in-game scale 0.8 (its real size); the renderer pitches the model about the middle of its body (12 units up)
        new SwimmerHarness(model, "poses_liopleurodon.json", 0.8F, 12.0F, true).run();
    }
}
