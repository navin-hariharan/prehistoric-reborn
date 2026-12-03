package harness;

import com.prehistoricreborn.client.model.ProtoceratopsModel;

/** The Protoceratops model (the shared quadruped rig, small): every gait, state and action, then the four-foot slide test. */
public class ProtoHarness {
    public static void main(String[] a) throws Exception {
        QuadHarness.run(() -> new ProtoceratopsModel<>(ProtoceratopsModel.createBodyLayer().bakeRoot()), "poses_proto.json");
    }
}
