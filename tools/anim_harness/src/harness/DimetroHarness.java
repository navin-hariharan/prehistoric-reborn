package harness;

import com.prehistoricreborn.client.model.DimetrodonModel;
import com.prehistoricreborn.client.model.DimetrodonPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Dimetrodon model (the shared quadruped rig) with DimetrodonPoser on top (the sprawling gait's extra leg swing, the
 * swinging spine, warmth, basking, the sail display): every gait, state and action of QuadHarness - including its
 * four-foot slide test, so the sprawl's swing gain keeps the feet planted - then basking, a cold sluggish walk and the
 * sail display.
 */
public class DimetroHarness {
    static float warmth = 1.0F, bask = 0.0F;

    /** The generated model + the poser, as DimetrodonRenderer.Posed draws it. */
    static final class Posed extends DimetrodonModel<IndominusRex> {
        final DimetrodonPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new DimetrodonPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dying = e.deathTime > 0 ? Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS) : 0.0F;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, e.isBaby(), dying, warmth, bask);
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            QuadHarness.state(IndominusState.REST);            // basking: lying in the sun
            for (int i = 1; i <= 20; i++) { bask = i / 20F; QuadHarness.run("bask_in", 1, -1); }
            QuadHarness.run("bask", 60, 40);
            for (int i = 19; i >= 0; i--) { bask = i / 20F; QuadHarness.run("bask_out", 1, -1); }
            QuadHarness.state(IndominusState.IDLE); QuadHarness.run("bask_up", 40, -1);
            warmth = 0.0F; QuadHarness.speed = 0.08F; QuadHarness.run("cold_walk", 60, 50); QuadHarness.speed = 0;
            for (int i = 1; i <= 20; i++) { warmth = i / 20F; QuadHarness.run("warm_up", 1, -1); }
            QuadHarness.rex.frill = true; QuadHarness.run("sail_display", 60, 40); QuadHarness.rex.frill = false;
            // the stalk (head and tail low) and the break into the chase when it is spotted: a blend, no pop
            QuadHarness.speed = 0.07F; QuadHarness.rex.stalking = true; QuadHarness.run("stalk", 70, 60);
            QuadHarness.rex.stalking = false; QuadHarness.speed = 0.33F; QuadHarness.run("spotted_chase", 40, 30);
            QuadHarness.speed = 0; QuadHarness.run("stalk_settle", 30, -1);
            QuadHarness.run("display_end", 30, -1);
        };
        QuadHarness.feeds = false;                       // (a meat-eater: no grazing)
        QuadHarness.run(() -> new Posed(DimetrodonModel.createBodyLayer().bakeRoot()), "poses_dimetro.json");
    }
}
