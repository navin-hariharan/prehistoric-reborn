package harness;

import com.prehistoricreborn.client.model.LambeosaurusModel;

/** The Lambeosaurus model (the shared hadrosaur rig): every gait - on four legs and on two - state and action, the
 *  crest call, browsing high, standing sentinel for the herd, then the foot-slide test. */
public class LambeoHarness {
    public static void main(String[] a) throws Exception {
        HadrosaurHarness.run(() -> new LambeosaurusModel<>(LambeosaurusModel.createBodyLayer().bakeRoot()), "poses_lambeo.json");
    }
}
