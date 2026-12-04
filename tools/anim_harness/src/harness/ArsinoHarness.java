package harness;

import com.prehistoricreborn.client.model.ArsinoitheriumModel;
import com.prehistoricreborn.client.model.ArsinoitheriumPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Arsinoitherium model (the shared quadruped rig + ArsinoitheriumPoser): every gait, state and action, then its own
 * poses - presenting the horns (the threat), the horn toss (FRILL_DISPLAY), the short rush and the horn butt with the
 * shove, a horn contest coming to clashing horns, the territorial bellow, the foot-drum alarm, a female's smaller,
 * upright horns and a big male's, wading and wallowing (lying in the mud), the shake - and the four-foot slide test.
 * The poser must never move the hips, the body or the legs (the planted feet): checked every frame.
 */
public class ArsinoHarness {
    /** The clash / bellow poses wanted (1) or not (0), and their eased weights (Arsinoitherium#clashAnim / bellowAnim). */
    static float clashTarget, clash, bellowTarget, bellow;
    static float lastAge = -1;
    static float horns = 1.0F;
    static boolean female;
    static float worstLeg;
    static String worstLegWhere = "";

    /** The generated model with the Arsinoitherium's poser on top, as ArsinoitheriumRenderer draws it. */
    public static final class Posed extends ArsinoitheriumModel<IndominusRex> {
        final ArsinoitheriumPoser poser;
        private final ModelPart[] fixed;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new ArsinoitheriumPoser(this);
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
                float dt = ageInTicks - lastAge;
                clash = clashTarget > clash ? Math.min(clashTarget, clash + 0.1F * dt) : Math.max(clashTarget, clash - 0.1F * dt);
                bellow = bellowTarget > bellow ? Math.min(bellowTarget, bellow + 0.1F * dt) : Math.max(bellowTarget, bellow - 0.07F * dt);
            }
            lastAge = ageInTicks;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), clash, bellow, horns, female, 17);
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
            // presenting the horns at an intruder, then the horn toss
            QuadHarness.state(IndominusState.THREAT);
            r.frill = true;
            QuadHarness.run("horns_present", 60, 20);
            QuadHarness.run("horns_sway", 80, 70);
            QuadHarness.action(IndominusAction.FRILL_DISPLAY, "horn_toss");
            // the short rush, the butt and the shove
            QuadHarness.action(IndominusAction.STOMP, "rush_squareup");
            QuadHarness.state(IndominusState.IDLE);
            r.charging = true;
            for (int i = 1; i <= 8; i++) { QuadHarness.speed = 0.36F * i / 8F; QuadHarness.run("rush_start", 1, -1); }
            QuadHarness.run("rush", 16, 10); r.charging = false;
            for (int i = 7; i >= 0; i--) { QuadHarness.speed = 0.36F * i / 8F; QuadHarness.run("rush_stop", 1, -1); }
            QuadHarness.speed = 0;
            QuadHarness.action(IndominusAction.HEADBUTT, "butt_shove");
            r.frill = false;
            QuadHarness.run("display_off", 40, -1);
            // a horn contest: the display, then clashing horns
            r.frill = true;
            QuadHarness.state(IndominusState.THREAT);
            QuadHarness.run("contest", 40, 30);
            QuadHarness.action(IndominusAction.FRILL_DISPLAY, "contest_toss");
            clashTarget = 1;
            QuadHarness.run("clash", 70, 40);
            QuadHarness.action(IndominusAction.HEADBUTT, "clash_shove");
            clashTarget = 0;
            QuadHarness.run("clash_off", 30, -1);
            QuadHarness.state(IndominusState.IDLE);
            r.frill = false;
            QuadHarness.run("contest_off", 40, -1);
            // the territorial bellow
            bellowTarget = 1;
            r.frill = true;
            QuadHarness.action(IndominusAction.ROAR, "bellow");
            QuadHarness.run("bellow_hold", 30, 20);
            bellowTarget = 0;
            r.frill = false;
            QuadHarness.run("bellow_off", 40, -1);
            // the foot-drum alarm
            r.alert = 0.9F;
            QuadHarness.state(IndominusState.ALERT);
            QuadHarness.action(IndominusAction.STOMP, "foot_drum");
            r.alert = 0F;
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("drum_off", 30, -1);
            // wading: walking into the water, standing in it, browsing; then wallowing (lying in the mud) and the shake
            r.water = true; r.depth = 0.4F;
            QuadHarness.speed = 0.1F; QuadHarness.run("wade_in", 30, 25); QuadHarness.speed = 0;
            QuadHarness.run("wading", 60, 50);
            QuadHarness.action(IndominusAction.CHEW, "wading_browse");
            r.water = false; r.depth = 0F;
            QuadHarness.state(IndominusState.REST);
            QuadHarness.run("wallow", 80, 70);
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("wallow_up", 50, -1);
            QuadHarness.action(IndominusAction.SHAKE, "shake_off");
            // the horns: a female's (smaller, upright), a big bull's
            female = true; horns = 0.75F; QuadHarness.run("horns_female", 10, 5);
            female = false; horns = 1.15F; QuadHarness.run("horns_big_male", 10, 5);
            horns = 1.0F; QuadHarness.run("horns_mid", 4, -1);
        };
        QuadHarness.run(() -> new Posed(ArsinoitheriumModel.createBodyLayer().bakeRoot()), "poses_arsino.json");
        System.out.printf("poser: hips / body / legs moved by at most %.4f (%s)%n", worstLeg, worstLegWhere);
        if (worstLeg > 1.0E-5F) {
            System.out.println("ARSINOITHERIUM POSES: the poser moved the legs - FEET NOT PLANTED");
            System.exit(1);
        }
        System.out.println("ARSINOITHERIUM POSES OK - FEET STAY PLANTED");
    }
}
