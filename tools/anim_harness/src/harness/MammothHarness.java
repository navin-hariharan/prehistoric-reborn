package harness;

import com.prehistoricreborn.client.model.MammothModel;
import com.prehistoricreborn.client.model.MammothPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The woolly mammoth model (the shared quadruped rig + MammothPoser): every gait, state and action, the feeding layer
 * (the TRUNK'S TIP is its "mouth": the effector the feeding layer puts on the plant), then its own poses - the trumpet,
 * the sniff, the touch (mourning), carrying an item curled in the trunk, the spray, the snow sweep, the tusk swing, the
 * threat display with the ears out, RIDDEN (saddled: standing, the walk, the sprint charge, the rider's trumpet and
 * stomp), a bull's, a cow's and a calf's tusks - and the four-foot slide test. The poser must never move the hips, the
 * body, the legs (the planted feet) or the saddle (it rides on the body): checked every frame; while ridden the front
 * seat must stay within RideCheck.MAX_OFF blocks of where the rider is put (the profile's seat height sunk by
 * SeatDrop.MAMMOTH at its speed).
 */
public class MammothHarness {
    static float tusks = 1.0F, hold, spray, sweep;
    static float worstLeg;
    static String worstLegWhere = "";
    /** The front (steering) seat's top in the saddle's frame (geometry_mammoth.py: the seats it prints), the bull's scale. */
    static final float[] SEAT = {0.0F, -2.25F, -5.0F};
    static final RideCheck RIDE = new RideCheck(1.15F, com.prehistoricreborn.entity.mount.SeatDrop.MAMMOTH);

    /** The generated model with the mammoth's poser on top, as MammothRenderer draws it. */
    public static final class Posed extends MammothModel<IndominusRex> {
        final MammothPoser poser;
        private final ModelPart[] fixed;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new MammothPoser(this);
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
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), tusks, e.isBaby(),
                    hold, spray, sweep);
            RIDE.sample(this.saddle, SEAT, QuadHarness.phase);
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

    /** Eases one of the trunk's poses in (as Mammoth#holdAnim etc. do on the client: 0.1 a tick) and holds it. */
    interface Setter {
        void set(float v);
    }

    static void ease(Setter s, String name, int hold, int snapAt, boolean in) {
        for (int i = 1; i <= 10; i++) {
            s.set(in ? i / 10F : 1F - i / 10F);
            QuadHarness.run(name + (in ? "_in" : "_out"), 1, -1);
        }
        if (in) QuadHarness.run(name, hold, snapAt);
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            QuadHarness.speed = 0;
            // the trunk: the trumpet, the sniff, the touch
            QuadHarness.run("trunk_idle", 60, 40);
            QuadHarness.action(IndominusAction.ROAR, "trumpet");
            QuadHarness.action(IndominusAction.SNIFF, "sniff");
            QuadHarness.action(IndominusAction.NUZZLE, "touch");
            QuadHarness.action(IndominusAction.RUMBLE, "rumble");
            // carrying an item for its owner, standing and walking
            ease(v -> hold = v, "carry", 40, 30, true);
            QuadHarness.speed = 0.13F; QuadHarness.run("carry_walk", 40, 30); QuadHarness.speed = 0;
            ease(v -> hold = v, "carry", 0, -1, false);
            // the spray, the snow sweep
            ease(v -> spray = v, "spray", 30, 20, true);
            ease(v -> spray = v, "spray", 0, -1, false);
            ease(v -> sweep = v, "snow_sweep", 50, 30, true);
            ease(v -> sweep = v, "snow_sweep", 0, -1, false);
            // the tusk swing, the threat display (ears out), the stomp
            QuadHarness.action(IndominusAction.HEADBUTT, "tusk_swing");
            QuadHarness.state(IndominusState.THREAT);
            QuadHarness.run("threat_display", 50, 40);
            QuadHarness.action(IndominusAction.FRILL_DISPLAY, "display_trumpet");
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("display_off", 30, -1);
            QuadHarness.action(IndominusAction.STOMP, "rider_stomp");
            // RIDDEN (saddled; the saddle is drawn): standing, the walk, the sprint CHARGE (the rig's charge, the trunk
            // tucked, the ears out), the rider's trumpet (a tap of the jump key) and rearing stomp (held)
            // (the ridden speeds in game, a bull: the walk ~0.24 b/t, the charge ~0.43; in the heat x0.75)
            QuadHarness.run("ridden_idle", 40, 30);
            QuadHarness.speed = 0.24F; QuadHarness.run("ridden_walk", 60, 50);
            r.charging = true;
            for (int i = 1; i <= 8; i++) { QuadHarness.speed = 0.24F + 0.19F * i / 8F; QuadHarness.run("ridden_charge_start", 1, -1); }
            QuadHarness.speed = 0.43F; QuadHarness.run("ridden_charge", 60, 50);
            r.charging = false;
            for (int i = 9; i >= 0; i--) { QuadHarness.speed = 0.43F * i / 10F; QuadHarness.run("ridden_charge_stop", 1, -1); }
            QuadHarness.speed = 0;
            QuadHarness.run("ridden_settle", 30, -1);
            QuadHarness.action(IndominusAction.ROAR, "rear_ridden_trumpet");
            QuadHarness.action(IndominusAction.STOMP, "rear_ridden_stomp");
            QuadHarness.speed = 0.18F; QuadHarness.run("ridden_walk_heat", 40, -1); QuadHarness.speed = 0;
            // tusk sizes: a cow's, a bull's biggest
            tusks = 0.55F; QuadHarness.run("tusks_cow", 10, 5);
            tusks = 1.1F; QuadHarness.run("tusks_bull", 10, 5);
            tusks = 1.0F; QuadHarness.run("tusks_mid", 4, -1);
            // lying down (told to stay)
            QuadHarness.state(IndominusState.REST); QuadHarness.run("staying", 60, 50);
            QuadHarness.state(IndominusState.IDLE); QuadHarness.run("staying_off", 50, -1);
        };
        QuadHarness.run(() -> new Posed(MammothModel.createBodyLayer().bakeRoot()), "poses_mammoth.json");
        System.out.printf("poser: hips / body / legs / saddle moved by at most %.4f (%s)%n", worstLeg, worstLegWhere);
        if (worstLeg > 1.0E-5F) {
            System.out.println("MAMMOTH POSES: the poser moved the legs - FEET NOT PLANTED");
            System.exit(1);
        }
        if (!RIDE.report("MAMMOTH")) System.exit(1);
        System.out.println("MAMMOTH POSES OK - FEET STAY PLANTED");
    }
}
