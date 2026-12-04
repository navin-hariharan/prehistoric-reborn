package harness;

import com.prehistoricreborn.client.model.ParaceratheriumModel;
import com.prehistoricreborn.client.model.ParaceratheriumPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Paraceratherium model (the shared quadruped rig + ParaceratheriumPoser): every gait, state and action and the
 * feeding envelope (FeedTest: the treetop browser), then its own poses - the prehensile lip browsing, the ears
 * (alert, pinned back, fanning in the heat), necking a rival on either side (the neck swing), the rearing stomp, the
 * hind kick on either side, the dust bath, a mother guarding her calf and a calf sheltering under her, small and big
 * tusks, RIDDEN (saddled: the walk, the heavy trot, the rider's rearing stomp, kick and neck swing) - and the four-foot
 * slide test with the poser on. While ridden the saddle's seat must stay within RideCheck.MAX_OFF blocks of where the
 * rider is put (the profile's seat height sunk by SeatDrop at its speed), outside the strikes that rear or kick. The poser may move the hips, the body and the legs ONLY in
 * the rearing stomp, the kick and the dust bath: everywhere else (walking, trotting, running, necking, browsing...)
 * they must be exactly what the shared animation made them - checked every frame.
 */
public class ParacerHarness {
    static final ParaceratheriumPoser.Inputs IN = new ParaceratheriumPoser.Inputs();
    /** Eased weights, as Paraceratherium's client tick eases them (per tick). */
    static float neckT, dustT, guardT, rearT, heatT, sideT = 1;
    static float lastAge = -1;
    static float worstLeg;
    static String worstLegWhere = "";
    /** The front (rider's) seat's top in the saddle's frame (geometry_paraceratherium.py: the seats it prints). */
    static final float[] SEAT = {0.0F, -2.5F, -2.0F};
    static final RideCheck RIDE = new RideCheck(1.65F, com.prehistoricreborn.entity.mount.SeatDrop.PARACERATHERIUM);

    /** The generated model with the Paraceratherium's poser on top, as ParaceratheriumRenderer draws it. */
    public static final class Posed extends ParaceratheriumModel<IndominusRex> {
        final ParaceratheriumPoser poser;
        private final ModelPart[] fixed;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new ParaceratheriumPoser(this);
            this.fixed = new ModelPart[] {this.hips, this.body, this.leftThigh, this.leftShin, this.leftMeta, this.leftFoot, this.rightThigh,
                    this.rightShin, this.rightMeta, this.rightFoot, this.leftUpperArm, this.leftForearm, this.leftHand, this.rightUpperArm,
                    this.rightForearm, this.rightHand, this.saddle};
            RIDE.link(root);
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
                IN.neck = ease(IN.neck, neckT, 0.06F * dt);
                IN.dust = ease(IN.dust, dustT, 0.04F * dt);
                IN.guard = ease(IN.guard, guardT, 0.07F * dt);
                IN.rear = ease(IN.rear, rearT, 0.25F * dt);
                IN.heat = ease(IN.heat, heatT, 0.02F * dt);
                IN.neckSide = ease(IN.neckSide, sideT, 0.1F * dt);
            }
            lastAge = ageInTicks;
            IN.feed = e.feedAim(pt);
            IN.baby = e.isBaby();
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), IN);
            String ph = QuadHarness.phase;
            RIDE.sample(this.saddle, SEAT, ph);
            boolean legsMayMove = ph.startsWith("rear") || ph.startsWith("kick") || ph.startsWith("dust") || ph.equals("act_TAIL_WHIP")
                    || ph.startsWith("death") || ph.startsWith("gap");
            if (legsMayMove) return;
            for (int i = 0; i < this.fixed.length; i++) {
                float[] now = state(this.fixed[i]);
                for (int j = 0; j < now.length; j++) {
                    float d = Math.abs(now[j] - before[i][j]);
                    if (d > worstLeg) {
                        worstLeg = d;
                        worstLegWhere = this.fixed[i].name + " in " + ph;
                    }
                }
            }
        }

        private static float ease(float v, float to, float step) {
            return to > v ? Math.min(to, v + step) : Math.max(to, v - step);
        }

        private static float[] state(ModelPart p) {
            return new float[] {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            QuadHarness.speed = 0;
            QuadHarness.state(IndominusState.IDLE);
            // the long neck: down to the ground (grazing / drinking, a giraffe's reach), its carriage, up into the tree tops
            SauropodHarness.Stub st = (SauropodHarness.Stub) r;
            QuadHarness.state(IndominusState.FEED);
            for (float to : new float[] {-1.0F, 0.0F, 1.0F, 0.0F}) {
                for (int i = 0; i < 40; i++) { st.reach += (to - st.reach) * 0.1F; QuadHarness.run("reach_ramp", 1, -1); }
                QuadHarness.run(to < 0 ? "reach_ground" : to > 0 ? "reach_high" : "reach_rest", 10, 5);
            }
            QuadHarness.state(IndominusState.DRINK);
            for (int i = 0; i < 40; i++) { st.reach += (-1F - st.reach) * 0.1F; QuadHarness.run("drink_reach", 1, -1); }
            QuadHarness.run("drink_low", 20, 10);
            QuadHarness.state(IndominusState.IDLE);
            for (int i = 0; i < 50; i++) { st.reach += (0F - st.reach) * 0.1F; QuadHarness.run("reach_off", 1, -1); }
            // the browsing lip and the ears
            r.feedAim = 1.0F;
            r.feedAt = new float[] {0F, -40F, -46F};           // (a twig above and ahead of the mouth: the lip at work)
            QuadHarness.run("browse_lip", 80, 40);
            r.feedAim = 0F;
            QuadHarness.run("browse_off", 30, -1);
            QuadHarness.action(IndominusAction.SNIFF, "lip_sniff");
            r.alert = 1.0F; QuadHarness.state(IndominusState.ALERT); QuadHarness.run("ears_alert", 40, 30);
            r.alert = 0F; QuadHarness.state(IndominusState.IDLE);
            heatT = 1.0F; QuadHarness.run("ears_heat", 100, 80);
            QuadHarness.speed = 0.13F; QuadHarness.run("walk_heat", 60, 40); QuadHarness.speed = 0;
            heatT = 0F; QuadHarness.run("heat_off", 60, -1);
            // necking a rival on its left, then its right: held up, then the swings
            neckT = 1; sideT = 1;
            QuadHarness.run("neck_hold_L", 40, 30);
            QuadHarness.action(IndominusAction.HEADBUTT, "neck_swing_L");
            QuadHarness.action(IndominusAction.HEADBUTT, "neck_swing_L2");
            sideT = -1;
            QuadHarness.run("neck_hold_R", 30, -1);
            QuadHarness.action(IndominusAction.HEADBUTT, "neck_swing_R");
            neckT = 0; QuadHarness.run("neck_off", 40, -1);
            // the rearing stomp (and the plain pawing STOMP of a warning, which must not rear)
            rearT = 1; QuadHarness.run("rear_ready", 6, -1);
            QuadHarness.action(IndominusAction.STOMP, "rear_stomp");
            rearT = 0; QuadHarness.run("rear_off", 10, -1);
            QuadHarness.action(IndominusAction.STOMP, "paw_warning");
            // the hind kick (the side the animation state picked)
            QuadHarness.action(IndominusAction.TAIL_WHIP, "kick");
            QuadHarness.action(IndominusAction.TAIL_WHIP, "kick_again");
            // the dust bath: lying down, rolling
            QuadHarness.state(IndominusState.REST); dustT = 1;
            QuadHarness.run("dust_bath", 160, 90);
            dustT = 0; QuadHarness.run("dust_end", 60, -1);
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("dust_getup", 60, -1);
            QuadHarness.action(IndominusAction.SHAKE, "dust_shake");
            // a mother over her calf: head high, ears back
            guardT = 1; QuadHarness.state(IndominusState.THREAT); QuadHarness.run("guard", 60, 50);
            guardT = 0; QuadHarness.state(IndominusState.IDLE); QuadHarness.run("guard_off", 40, -1);
            // tusks: small and big
            IN.tusk = 0.75F; QuadHarness.run("tusks_small", 6, 3);
            IN.tusk = 1.45F; QuadHarness.run("tusks_big", 6, 3);
            IN.tusk = 1.0F; QuadHarness.run("tusks_mid", 4, -1);
            // RIDDEN (saddled; the saddle is drawn): standing, the slow walk, the heavy trot (the sprint key), and the
            // jump key's strikes - a tap: the rearing stomp; held: the hind kick (or the neck swing with nothing behind)
            QuadHarness.run("ridden_idle", 40, 30);
            // (the ridden speeds in game: the walk ~0.17 b/t, the heavy trot ~0.29)
            QuadHarness.speed = 0.17F; QuadHarness.run("ridden_walk", 60, 50);
            for (int i = 1; i <= 8; i++) { QuadHarness.speed = 0.17F + 0.12F * i / 8F; QuadHarness.run("ridden_trot_start", 1, -1); }
            QuadHarness.speed = 0.29F; QuadHarness.run("ridden_trot", 60, 50);
            for (int i = 9; i >= 0; i--) { QuadHarness.speed = 0.29F * i / 10F; QuadHarness.run("ridden_trot_stop", 1, -1); }
            QuadHarness.speed = 0;
            rearT = 1; QuadHarness.run("rear_ridden_ready", 6, -1);
            QuadHarness.action(IndominusAction.STOMP, "rear_ridden_stomp");
            rearT = 0; QuadHarness.run("rear_ridden_off", 10, -1);
            QuadHarness.action(IndominusAction.TAIL_WHIP, "kick_ridden");
            QuadHarness.action(IndominusAction.HEADBUTT, "ridden_neck_swing");
            QuadHarness.run("ridden_settle", 30, -1);
        };
        // the long neck uses the shared sauropod layer (Paraceratherium implements SauropodPose): its reach follows the
        // plant's height the way the entity sets it (Paraceratherium#wantedReach), eased 10 % a tick
        SauropodHarness.downBend = 2.4F;                       // (Paraceratherium.NECK_DOWN_BEND)
        QuadHarness.make = SauropodHarness.Stub::new;
        FeedTest.settle = 50;
        QuadHarness.feedPrep = (r, up) -> {
            SauropodHarness.Stub s = (SauropodHarness.Stub) r;
            float want = 0F;
            if (up >= 0F) {
                float rest = FeedTest.lastRestUp;
                want = up < rest ? -1F + Math.max(0F, up) / rest : Math.min(1F, (up - rest) / (0.2F * rest));
            }
            s.reach += (want - s.reach) * 0.1F;
        };
        QuadHarness.run(() -> new Posed(ParaceratheriumModel.createBodyLayer().bakeRoot()), "poses_paracer.json");
        // a calf sheltering under its mother (the baby model, head ducked)
        System.out.printf("poser: hips / body / legs moved (outside the stomp, the kick, the dust bath) by at most %.4f (%s)%n", worstLeg, worstLegWhere);
        if (worstLeg > 1.0E-5F) {
            System.out.println("PARACERATHERIUM POSES: the poser moved the legs - FEET NOT PLANTED");
            System.exit(1);
        }
        if (!RIDE.report("PARACERATHERIUM")) System.exit(1);
        System.out.println("PARACERATHERIUM POSES OK - FEET STAY PLANTED");
    }
}
