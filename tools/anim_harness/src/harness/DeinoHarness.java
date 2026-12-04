package harness;

import com.prehistoricreborn.client.model.DeinotheriumModel;
import com.prehistoricreborn.client.model.DeinotheriumPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Deinotherium model (the shared quadruped rig + DeinotheriumPoser): every gait, state and action (the trunk and
 * the ears alive throughout, the tusk strike, the trumpet, the head-shake), the feeding meals, then its own poses - the
 * ear-spread warning, stripping bark, pulling down a branch, the mud / dust bath, a bull in musth - and the four-foot
 * slide test. The poser must never move the hips, the body or the legs (the planted feet): checked every frame.
 */
public class DeinoHarness {
    /** The poser's inputs wanted (0 / 1) and their eased values (Deinotherium eases them 0.08 a tick on the client). */
    static float stripT, strip, pullT, pull, batheT, bathe, musthT, musth;
    static float lastAge = -1;
    static float worstLeg;
    static String worstLegWhere = "";

    /** The generated model with the Deinotherium's poser on top, as DeinotheriumRenderer draws it. */
    public static final class Posed extends DeinotheriumModel<IndominusRex> {
        final DeinotheriumPoser poser;
        private final ModelPart[] fixed;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new DeinotheriumPoser(this);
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
            if (lastAge >= 0 && ageInTicks > lastAge) {
                float step = 0.08F * (ageInTicks - lastAge);
                strip = ease(strip, stripT, step);
                pull = ease(pull, pullT, step);
                bathe = ease(bathe, batheT, step);
                musth = ease(musth, musthT, step);
            }
            lastAge = ageInTicks;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), strip, pull, bathe, musth, e);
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

        private static float ease(float v, float target, float step) {
            return target > v ? Math.min(target, v + step) : Math.max(target, v - step);
        }

        private static float[] state(ModelPart p) {
            return new float[] {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            QuadHarness.speed = 0;
            // the warning display: ears spread, head up, trunk curled - then the head-shake and the trumpet
            QuadHarness.state(IndominusState.THREAT);
            r.frill = true;
            QuadHarness.run("ear_spread", 60, 40);
            QuadHarness.action(IndominusAction.FRILL_DISPLAY, "head_shake");
            QuadHarness.action(IndominusAction.ROAR, "trumpet_warning");
            r.frill = false;
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("display_off", 40, -1);
            // the tusk strike, the charge into it
            QuadHarness.action(IndominusAction.HEADBUTT, "tusk_strike");
            r.charging = true;
            for (int i = 1; i <= 8; i++) { QuadHarness.speed = 0.42F * i / 8F; QuadHarness.run("charge_start", 1, -1); }
            QuadHarness.run("tusk_charge", 24, 16); r.charging = false;
            for (int i = 9; i >= 0; i--) { QuadHarness.speed = 0.42F * i / 10F; QuadHarness.run("charge_skid", 1, -1); }
            QuadHarness.speed = 0;
            QuadHarness.action(IndominusAction.HEADBUTT, "tusk_hook_pull");
            QuadHarness.run("strike_off", 30, -1);
            // stripping bark, pulling down a branch
            stripT = 1; QuadHarness.run("strip_bark", 90, 60); stripT = 0; QuadHarness.run("strip_off", 30, -1);
            pullT = 1; QuadHarness.run("pull_branch", 100, 70); pullT = 0; QuadHarness.run("pull_off", 30, -1);
            // the mud / dust bath
            batheT = 1; QuadHarness.run("mud_spray", 80, 60);
            QuadHarness.speed = 0.06F; QuadHarness.run("mud_spray_walk", 40, -1); QuadHarness.speed = 0;
            batheT = 0; QuadHarness.run("bathe_off", 30, -1);
            // a bull in musth: walking, then warning
            musthT = 1; QuadHarness.run("musth", 60, 40);
            QuadHarness.speed = 0.13F; QuadHarness.run("musth_walk", 60, 40); QuadHarness.speed = 0;
            QuadHarness.state(IndominusState.THREAT); r.frill = true; QuadHarness.run("musth_threat", 40, 30);
            r.frill = false; QuadHarness.state(IndominusState.IDLE);
            musthT = 0; QuadHarness.run("musth_off", 40, -1);
            // drinking with the trunk
            QuadHarness.state(IndominusState.DRINK); QuadHarness.run("trunk_drink", 80, 50);
            QuadHarness.state(IndominusState.IDLE); QuadHarness.run("drink_off", 30, -1);
        };
        QuadHarness.run(() -> new Posed(DeinotheriumModel.createBodyLayer().bakeRoot()), "poses_deino.json");
        System.out.printf("poser: hips / body / legs moved by at most %.4f (%s)%n", worstLeg, worstLegWhere);
        if (worstLeg > 1.0E-5F) {
            System.out.println("DEINOTHERIUM POSES: the poser moved the legs - FEET NOT PLANTED");
            System.exit(1);
        }
        System.out.println("DEINOTHERIUM POSES OK - FEET STAY PLANTED");
    }
}
