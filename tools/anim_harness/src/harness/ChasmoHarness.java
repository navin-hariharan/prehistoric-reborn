package harness;

import com.prehistoricreborn.client.model.ChasmosaurusModel;
import com.prehistoricreborn.client.model.ChasmosaurusPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Chasmosaurus model (the shared quadruped rig + ChasmosaurusPoser): every gait, state and action, then its own
 * poses - the frill tilt (the display: standing, then waved for a while), the frill flashed (FRILL_DISPLAY), the bluff
 * charge pulling up short into the display, a frill contest, courting, short and long brow horns - and the four-foot
 * slide test. The poser must never move the hips, the body or the legs (the planted feet): checked every frame.
 */
public class ChasmoHarness {
    /** The courting display wanted (1) or not (0), and its eased weight (Chasmosaurus#courtAnim: 0.08 a tick). */
    static float courtTarget, court;
    static float lastAge = -1;
    static float horns = 1.0F;
    static float worstLeg;
    static String worstLegWhere = "";

    /** The generated model with the Chasmosaurus' poser on top, as ChasmosaurusRenderer draws it. */
    public static final class Posed extends ChasmosaurusModel<IndominusRex> {
        final ChasmosaurusPoser poser;
        private final ModelPart[] fixed;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new ChasmosaurusPoser(this);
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
                court = courtTarget > court ? Math.min(courtTarget, court + step) : Math.max(courtTarget, court - step);
            }
            lastAge = ageInTicks;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), court, horns);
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
            // the display: the frill flushed, tilted broadside and waved
            courtTarget = 0;
            QuadHarness.state(IndominusState.THREAT);
            r.frill = true;
            QuadHarness.run("frill_tilt", 60, 20);
            QuadHarness.run("frill_wave", 80, 70);
            QuadHarness.action(IndominusAction.FRILL_DISPLAY, "frill_flash");
            r.frill = false;
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("display_off", 40, -1);
            // the bluff charge: squares up, rushes, pulls up short into the display
            courtTarget = 0;
            r.frill = true;
            QuadHarness.state(IndominusState.THREAT);
            QuadHarness.action(IndominusAction.STOMP, "bluff_squareup");
            QuadHarness.state(IndominusState.IDLE);
            r.charging = true;
            for (int i = 1; i <= 8; i++) { QuadHarness.speed = 0.42F * i / 8F; QuadHarness.run("bluff_rush_start", 1, -1); }
            QuadHarness.run("bluff_rush", 24, 16); r.charging = false;
            for (int i = 9; i >= 0; i--) { QuadHarness.speed = 0.42F * i / 10F; QuadHarness.run("bluff_skid", 1, -1); }
            QuadHarness.speed = 0;
            QuadHarness.state(IndominusState.THREAT);
            QuadHarness.action(IndominusAction.FRILL_DISPLAY, "bluff_pullup");
            QuadHarness.run("bluff_hold", 40, 30);
            // a frill contest, then courting
            courtTarget = 0;
            QuadHarness.run("contest", 60, 40);
            QuadHarness.action(IndominusAction.HEADBUTT, "contest_shove");
            QuadHarness.state(IndominusState.IDLE);
            r.frill = false;
            QuadHarness.run("contest_off", 40, -1);
            courtTarget = 1;
            r.frill = true;
            QuadHarness.run("court", 80, 60);
            QuadHarness.speed = 0.13F; QuadHarness.run("court_walk", 40, 30); QuadHarness.speed = 0;
            r.frill = false;
            
            QuadHarness.run("court_off", 40, -1);
            // the brow horns: stubs and long ones
            horns = 0.55F; QuadHarness.run("horns_short", 10, 5);
            horns = 1.7F; QuadHarness.run("horns_long", 10, 5);
            horns = 1.0F; QuadHarness.run("horns_mid", 4, -1);
        };
        QuadHarness.run(() -> new Posed(ChasmosaurusModel.createBodyLayer().bakeRoot()), "poses_chasmo.json");
        System.out.printf("poser: hips / body / legs moved by at most %.4f (%s)%n", worstLeg, worstLegWhere);
        if (worstLeg > 1.0E-5F) {
            System.out.println("CHASMOSAURUS POSES: the poser moved the legs - FEET NOT PLANTED");
            System.exit(1);
        }
        System.out.println("CHASMOSAURUS POSES OK - FEET STAY PLANTED");
    }
}
