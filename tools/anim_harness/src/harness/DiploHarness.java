package harness;

import com.prehistoricreborn.client.model.DiplodocusModel;

/** The Diplodocus model (the quadruped rig + the sauropod layer): every gait, state and action, the neck's reach,
 *  rearing up onto the tail (the tripod), the sneeze and the call, then the four-foot slide test. */
public class DiploHarness {
    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.95F;                 // the tripod: it rears much further up than a Brachiosaurus
        SauropodHarness.downBend = 1.0F;                 // its level neck needs far less bend to reach the ground
        SauropodHarness.run(() -> new DiplodocusModel<>(DiplodocusModel.createBodyLayer().bakeRoot()), "poses_diplo.json", 1.7F);
    }
}
