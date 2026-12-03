package harness;

import com.prehistoricreborn.client.model.NigersaurusModel;

/** The Nigersaurus model (the quadruped rig + the sauropod layer; the head carried down near the ground on a short
 *  neck): every gait, state and action, the neck's reach, the call, then the four-foot slide test. */
public class NigerHarness {
    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.3F;                  // it barely rears (light fore limbs; it never browses high)
        SauropodHarness.downBend = 0.12F;                // the head is carried low already: a little bend takes the muzzle to the ground
        SauropodHarness.run(() -> new NigersaurusModel<>(NigersaurusModel.createBodyLayer().bakeRoot()), "poses_niger.json", 1.0F);
    }
}
