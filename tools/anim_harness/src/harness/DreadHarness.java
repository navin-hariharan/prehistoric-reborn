package harness;

import com.prehistoricreborn.client.model.DreadnoughtusModel;

/** The Dreadnoughtus model (the quadruped rig + the sauropod layer; a giant titanosaur: a thick neck held out nearly
 *  level, a wide, massive body): every gait, state and action, the neck's reach, rearing, the call, then the four-foot
 *  slide test. */
public class DreadHarness {
    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.36F;                 // far too heavy to rear high: a short lift of the fore quarters
        SauropodHarness.downBend = Float.parseFloat(System.getProperty("downBend", "1.1"));   // a near-level neck: little bend to the ground
        SauropodHarness.run(() -> new DreadnoughtusModel<>(DreadnoughtusModel.createBodyLayer().bakeRoot()), "poses_dread.json", 1.8F);
    }
}
