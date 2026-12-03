package harness;

import com.prehistoricreborn.client.model.MamenchisaurusModel;

/** The Mamenchisaurus model (the quadruped rig + the sauropod layer; a 19-segment neck, a short tail with a club):
 *  every gait, state and action, the neck's reach, rearing, the sneeze and the call, then the four-foot slide test. */
public class MamenHarness {
    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.5F;                  // the heavy neck out in front: it rears less than a Brachiosaurus
        SauropodHarness.downBend = Float.parseFloat(System.getProperty("downBend", "1.22"));   // a neck rising at ~35 degrees
        SauropodHarness.run(() -> new MamenchisaurusModel<>(MamenchisaurusModel.createBodyLayer().bakeRoot()), "poses_mamen.json", 1.7F);
    }
}
