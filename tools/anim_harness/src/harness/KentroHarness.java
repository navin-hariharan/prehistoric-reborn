package harness;

import com.prehistoricreborn.client.model.KentrosaurusModel;

/**
 * The Kentrosaurus model (the shared quadruped rig, the Stegosaurus' frame at half its size: the plates in front, the
 * spikes behind, the shoulder spikes): every gait, state and action - the tail lash (TAIL_WHIP, twice for the quick second
 * lash), the startle - then the four-foot slide test.
 */
public class KentroHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new KentrosaurusModel<>(KentrosaurusModel.createBodyLayer().bakeRoot()), "poses_kentro.json");
    }
}
