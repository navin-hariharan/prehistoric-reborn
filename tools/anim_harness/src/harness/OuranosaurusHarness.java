package harness;

import com.prehistoricreborn.client.model.OuranosaurusModel;

/** The Ouranosaurus model (the shared hadrosaur rig on the Iguanodon's frame: the tall sail over the back, hips and tail
 *  - its columns ride on the body, the hips and tail1..tail4 - the broad flat bill, the small thumb spikes): every gait -
 *  on four legs and on two - state and action (the sail display is FRILL_DISPLAY, the stab the rearing strike), browsing
 *  high, then the foot-slide test. */
public class OuranosaurusHarness {
    public static void main(String[] a) throws Exception {
        HadrosaurHarness.run(() -> new OuranosaurusModel<>(OuranosaurusModel.createBodyLayer().bakeRoot()), "poses_ourano.json");
    }
}
