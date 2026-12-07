package harness;

import com.prehistoricreborn.client.model.LystrosaurusModel;
import com.prehistoricreborn.client.model.LystrosaurusPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Lystrosaurus model (the shared quadruped rig, laid out sprawling on the Dimetrodon's frame) with LystrosaurusPoser on
 * top (the sprawl's extra fore-leg swing, the waddle, lying flat, the den, digging, the tusk gape, being petted): every
 * gait, state and action of QuadHarness - including its four-foot slide test, so the sprawl's swing gain keeps the feet
 * planted - then into the den and out, digging, the tusk gape and being petted.
 */
public class LystroHarness {
    static float den = 0.0F, dig = 0.0F, petted = 0.0F;

    /** The generated model + the poser, as LystrosaurusRenderer.Posed draws it. */
    static final class Posed extends LystrosaurusModel<IndominusRex> {
        final LystrosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new LystrosaurusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dying = e.deathTime > 0 ? Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS) : 0.0F;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, dying, den, dig, petted);
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            for (int i = 1; i <= 20; i++) { dig = i / 20F; QuadHarness.run("dig_in", 1, -1); }
            QuadHarness.run("dig", 60, 40);
            for (int i = 1; i <= 20; i++) { den = i / 20F; dig = 1.0F - i / 20F; QuadHarness.run("into_den", 1, -1); }
            QuadHarness.state(IndominusState.SLEEP); QuadHarness.run("den_sleep", 80, 60);
            QuadHarness.state(IndominusState.IDLE);
            for (int i = 19; i >= 0; i--) { den = i / 20F; QuadHarness.run("out_of_den", 1, -1); }
            QuadHarness.run("den_settle", 30, -1);
            QuadHarness.action(IndominusAction.SCRATCH, "act_SCRATCH_dig");
            QuadHarness.rex.frill = true; QuadHarness.run("tusk_gape", 60, 40); QuadHarness.rex.frill = false;
            QuadHarness.run("gape_end", 30, -1);
            for (int i = 1; i <= 20; i++) { petted = i / 20F; QuadHarness.run("petted_in", 1, -1); }
            QuadHarness.run("petted", 60, 40);
            for (int i = 19; i >= 0; i--) { petted = i / 20F; QuadHarness.run("petted_out", 1, -1); }
            QuadHarness.speed = 0.13F; QuadHarness.run("waddle", 60, 40); QuadHarness.speed = 0;
            QuadHarness.run("waddle_end", 30, -1);
        };
        QuadHarness.run(() -> new Posed(LystrosaurusModel.createBodyLayer().bakeRoot()), "poses_lystro.json");
    }
}
