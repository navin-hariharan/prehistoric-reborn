package harness;

import com.prehistoricreborn.client.model.EdmontosaurusModel;

/** The Edmontosaurus model (the shared hadrosaur rig): every gait - on four legs and on two - state and action, the
 *  bellow, the comb display, browsing high, then the foot-slide test. */
public class EdmontoHarness {
    public static void main(String[] a) throws Exception {
        HadrosaurHarness.run(() -> new EdmontosaurusModel<>(EdmontosaurusModel.createBodyLayer().bakeRoot()), "poses_edmonto.json");
    }
}
