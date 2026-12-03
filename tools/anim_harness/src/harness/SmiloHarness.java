package harness;

import com.prehistoricreborn.client.model.SmilodonModel;
import com.prehistoricreborn.client.model.SmilodonPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Smilodon model (the shared quadruped rig + SmilodonPoser: the stalking crouch, the pounce, the pin and the sabre
 * gape): every gait, state and action, then its own poses - lying in wait, the low stalk, pinning its prey - and the
 * four-foot slide test (with the poser applied, so the crouched legs must keep the feet planted too).
 */
public class SmiloHarness {
    /** The generated model with the cat's poses on top, as SmilodonRenderer draws it. */
    public static final class Posed extends SmilodonModel<IndominusRex> {
        private final SmilodonPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new SmilodonPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            r.low = true; QuadHarness.speed = 0; QuadHarness.run("crouch_wait", 60, 50);
            r.low = false; QuadHarness.run("crouch_off", 30, -1);
            r.stalking = true; QuadHarness.speed = 0.07F; QuadHarness.run("low_stalk", 70, 60);
            r.stalking = false; QuadHarness.speed = 0; QuadHarness.run("low_stalk_off", 30, -1);
            r.holding = true; QuadHarness.run("pin", 60, 40); r.holding = false; QuadHarness.run("pin_off", 30, -1);
            r.low = true; QuadHarness.run("crouch_again", 40, -1);
            QuadHarness.action(IndominusAction.POUNCE, "pounce_from_cover");
            r.low = false; QuadHarness.run("after_pounce", 30, -1);
        };
        QuadHarness.feeds = false;                       // (a meat-eater: no grazing)
        QuadHarness.run(() -> new Posed(SmilodonModel.createBodyLayer().bakeRoot()), "poses_smilo.json");
    }
}
