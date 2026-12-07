package harness;

import com.prehistoricreborn.client.model.IguanodonModel;

/** The Iguanodon model (the shared hadrosaur rig: the narrow beak, no crest, the thumb spikes on the hands): every gait -
 *  on four legs and on two - state and action (its rearing strike is the thumb-spike stab), browsing high, then the
 *  foot-slide test. */
public class IguanoHarness {
    public static void main(String[] a) throws Exception {
        HadrosaurHarness.run(() -> new IguanodonModel<>(IguanodonModel.createBodyLayer().bakeRoot()), "poses_iguano.json");
    }
}
