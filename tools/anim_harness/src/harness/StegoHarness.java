package harness;

import com.prehistoricreborn.client.model.StegosaurusModel;

/** The Stegosaurus model (the shared quadruped rig): every gait, state and action, then the four-foot slide test. */
public class StegoHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new StegosaurusModel<>(StegosaurusModel.createBodyLayer().bakeRoot()), "poses_stego.json");
    }
}
