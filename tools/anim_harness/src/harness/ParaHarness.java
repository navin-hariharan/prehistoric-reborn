package harness;

import com.prehistoricreborn.client.model.ParasaurolophusModel;

/** The Parasaurolophus model (the shared hadrosaur rig): every gait - on four legs and on two - state and action, the
 *  crest call, browsing high, then the foot-slide test. */
public class ParaHarness {
    public static void main(String[] a) throws Exception {
        HadrosaurHarness.run(() -> new ParasaurolophusModel<>(ParasaurolophusModel.createBodyLayer().bakeRoot()), "poses_para.json");
    }
}
