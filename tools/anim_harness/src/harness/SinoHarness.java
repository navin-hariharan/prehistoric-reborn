package harness;

import com.prehistoricreborn.client.model.SinoceratopsModel;

/** The Sinoceratops model (the shared quadruped rig): every gait, state and action, then the four-foot slide test. */
public class SinoHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new SinoceratopsModel<>(SinoceratopsModel.createBodyLayer().bakeRoot()), "poses_sino.json");
    }
}
