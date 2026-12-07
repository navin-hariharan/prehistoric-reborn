package harness;

import com.prehistoricreborn.client.model.TorosaurusModel;
import com.prehistoricreborn.client.model.TorosaurusPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Torosaurus model (the shared quadruped rig + TorosaurusPoser): every gait, state and action, then its own poses -
 * the great frill display (stood up broadside and swung for a while), the frill flash (FRILL_DISPLAY), the charge with the
 * frill up, the display while walking - and the four-foot slide test. The poser must never move the hips, the body or the
 * legs (the planted feet): checked every frame.
 */
public class ToroHarness {
    static float worstLeg;
    static String worstLegWhere = "";

    /** The generated model with the Torosaurus' poser on top, as TorosaurusRenderer draws it. */
    public static final class Posed extends TorosaurusModel<IndominusRex> {
        final TorosaurusPoser poser;
        private final ModelPart[] fixed;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new TorosaurusPoser(this);
            this.fixed = new ModelPart[] {this.hips, this.body, this.leftThigh, this.leftShin, this.leftMeta, this.leftFoot, this.rightThigh,
                    this.rightShin, this.rightMeta, this.rightFoot, this.leftUpperArm, this.leftForearm, this.leftHand, this.rightUpperArm,
                    this.rightForearm, this.rightHand};
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float[][] before = new float[this.fixed.length][];
            for (int i = 0; i < this.fixed.length; i++) before[i] = state(this.fixed[i]);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
            for (int i = 0; i < this.fixed.length; i++) {
                float[] now = state(this.fixed[i]);
                for (int j = 0; j < now.length; j++) {
                    float d = Math.abs(now[j] - before[i][j]);
                    if (d > worstLeg) {
                        worstLeg = d;
                        worstLegWhere = this.fixed[i].name + " in " + QuadHarness.phase;
                    }
                }
            }
        }

        private static float[] state(ModelPart p) {
            return new float[] {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            QuadHarness.speed = 0;
            // the great frill display: stood up broadside, flushed, swung
            QuadHarness.state(IndominusState.THREAT);
            r.frill = true;
            QuadHarness.run("frill_display", 60, 20);
            QuadHarness.run("frill_swing", 100, 80);
            QuadHarness.action(IndominusAction.FRILL_DISPLAY, "frill_flash");
            // walking up to a hunter in the display
            QuadHarness.speed = 0.12F; QuadHarness.run("display_walk", 40, 30); QuadHarness.speed = 0;
            // the charge, the frill up
            r.charging = true;
            for (int i = 1; i <= 8; i++) { QuadHarness.speed = 0.42F * i / 8F; QuadHarness.run("charge_start", 1, -1); }
            QuadHarness.run("charge_frill", 24, 16);
            r.charging = false;
            for (int i = 9; i >= 0; i--) { QuadHarness.speed = 0.42F * i / 10F; QuadHarness.run("charge_stop", 1, -1); }
            QuadHarness.speed = 0;
            r.frill = false;
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("display_off", 40, -1);
            // the flash from rest (the first sight of a hunter)
            QuadHarness.action(IndominusAction.FRILL_DISPLAY, "flash_from_idle");
        };
        QuadHarness.run(() -> new Posed(TorosaurusModel.createBodyLayer().bakeRoot()), "poses_toro.json");
        System.out.printf("poser: hips / body / legs moved by at most %.4f (%s)%n", worstLeg, worstLegWhere);
        if (worstLeg > 1.0E-5F) {
            System.out.println("TOROSAURUS POSES: the poser moved the legs - FEET NOT PLANTED");
            System.exit(1);
        }
        System.out.println("TOROSAURUS POSES OK - FEET STAY PLANTED");
    }
}
