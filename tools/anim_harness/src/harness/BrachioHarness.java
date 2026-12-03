package harness;

import com.prehistoricreborn.client.model.BrachiosaurusModel;

/** The Brachiosaurus model (the quadruped rig + the sauropod layer): every gait, state and action, the neck's reach,
 *  rearing, the sneeze and the call, then the four-foot slide test. */
public class BrachioHarness {
    public static void main(String[] a) throws Exception {
        SauropodHarness.run(() -> new BrachiosaurusModel<>(BrachiosaurusModel.createBodyLayer().bakeRoot()), "poses_brachio.json", 1.85F);
    }
}
