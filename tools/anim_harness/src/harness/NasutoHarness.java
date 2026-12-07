package harness;

import com.prehistoricreborn.client.model.NasutoceratopsModel;

/**
 * The Nasutoceratops model (the shared quadruped rig, the Styracosaurus' frame with the big nose and the long brow
 * horns): every gait, state and action - the longhorn hook (HEADBUTT), the charge, sniffing the air (SNIFF) - then the
 * four-foot slide test.
 */
public class NasutoHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new NasutoceratopsModel<>(NasutoceratopsModel.createBodyLayer().bakeRoot()), "poses_nasuto.json");
    }
}
