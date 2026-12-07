package harness;

import com.prehistoricreborn.client.model.PachyrhinosaurusModel;

/**
 * The Pachyrhinosaurus model (the shared quadruped rig, the Styracosaurus' frame with the nasal boss): every gait, state
 * and action - the ram (HEADBUTT, the charge), the snow scrape (SCRATCH) - then the four-foot slide test.
 */
public class PachyRhinoHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new PachyrhinosaurusModel<>(PachyrhinosaurusModel.createBodyLayer().bakeRoot()), "poses_pachyrhino.json");
    }
}
