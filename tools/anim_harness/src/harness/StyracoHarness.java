package harness;

import com.prehistoricreborn.client.model.StyracosaurusModel;

/** The Styracosaurus model (the shared quadruped rig): every gait, state and action, then the four-foot slide test. */
public class StyracoHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new StyracosaurusModel<>(StyracosaurusModel.createBodyLayer().bakeRoot()), "poses_styraco.json");
    }
}
