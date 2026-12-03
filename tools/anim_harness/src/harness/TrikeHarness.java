package harness;

import com.prehistoricreborn.client.model.TriceratopsModel;

/** The Triceratops model (the shared quadruped rig): every gait, state and action, then the four-foot slide test. */
public class TrikeHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new TriceratopsModel<>(TriceratopsModel.createBodyLayer().bakeRoot()), "poses_trike.json");
    }
}
