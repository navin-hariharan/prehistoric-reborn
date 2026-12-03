package harness;

import com.prehistoricreborn.client.model.CamarasaurusModel;

/** The Camarasaurus model (the quadruped rig + the sauropod layer; a short neck carried up at ~45 degrees): every gait,
 *  state and action, the neck's reach, rearing for the stomp, the call, then the four-foot slide test. */
public class CamaraHarness {
    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.58F;                 // it rears a little less far than a Brachiosaurus
        SauropodHarness.downBend = 2.4F;                 // a neck carried at ~45 degrees: a little less bend to the ground
        SauropodHarness.run(() -> new CamarasaurusModel<>(CamarasaurusModel.createBodyLayer().bakeRoot()), "poses_camara.json", 1.85F);
    }
}
