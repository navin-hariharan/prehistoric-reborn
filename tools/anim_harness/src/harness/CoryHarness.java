package harness;

import com.prehistoricreborn.client.model.CorythosaurusModel;

/** The Corythosaurus model (the shared hadrosaur rig): every gait - on four legs and on two - state and action, the
 *  booming crest call, the crest display, browsing high, then the foot-slide test. */
public class CoryHarness {
    public static void main(String[] a) throws Exception {
        HadrosaurHarness.run(() -> new CorythosaurusModel<>(CorythosaurusModel.createBodyLayer().bakeRoot()), "poses_cory.json");
    }
}
