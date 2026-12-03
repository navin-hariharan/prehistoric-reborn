package harness;

import com.prehistoricreborn.client.model.ApatosaurusModel;

/** The Apatosaurus model (the quadruped rig + the sauropod layer; a long whip tail): every gait, state and action, the
 *  neck's reach, rearing, the call, then the four-foot slide test. */
public class ApatoHarness {
    public static void main(String[] a) throws Exception {
        SauropodHarness.downScale = 0.8F;                // (Apatosaurus.neckReach bends 0.8 of the way down)
        SauropodHarness.run(() -> new ApatosaurusModel<>(ApatosaurusModel.createBodyLayer().bakeRoot()), "poses_apato.json", 1.85F);
    }
}
