package harness;

import com.prehistoricreborn.client.model.AquilopsModel;

/**
 * The Aquilops model (the shared quadruped rig, raven-sized: the Protoceratops' frame made slender, the eagle's beak):
 * every gait, state and action - the beak nip (BITE), digging into its burrow (SCRATCH, then lying low: REST), the alarm
 * squawk (ALERT_SNAP) - then the four-foot slide test.
 */
public class AquilopsHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new AquilopsModel<>(AquilopsModel.createBodyLayer().bakeRoot()), "poses_aquilops.json");
    }
}
