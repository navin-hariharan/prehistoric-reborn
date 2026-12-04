package harness;

import com.prehistoricreborn.client.model.ElasmotheriumModel;
import com.prehistoricreborn.client.model.ElasmotheriumPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The Elasmotherium model (the shared quadruped rig + ElasmotheriumPoser): every gait, state and action, then its own
 * poses - the head-pumping gallop, squaring up for the charge (head down and swung, snorting, pawing) into the long
 * charge and the overshoot skid, sweeping snow aside while grazing, a horn duel, a bull's long horn and a cow's short
 * one - RIDDEN (saddled: the walk, the gallop, the rider's horn charge - the short snort, the rush, the gore, the
 * skid) - and the four-foot slide test. The poser must never move the hips, the body, the legs (the planted feet) or
 * the saddle (it rides on the body): checked every frame; while ridden the saddle's seat must stay within
 * RideCheck.MAX_OFF blocks of where the rider is put (the profile's seat height sunk by SeatDrop at its speed).
 */
public class ElasmoHarness {
    /** The eased weights the entity keeps on the client (Elasmotherium#windAnim / digAnim / duelAnim), wanted and eased. */
    static float windTarget, wind, digTarget, dig, duelTarget, duel;
    static float lastAge = -1;
    static float hornLen = 1.3F;
    static float worstLeg;
    static String worstLegWhere = "";
    /** The seat's top in the saddle's frame (geometry_elasmotherium.py: the seat it prints), the model scale. */
    static final float[] SEAT = {0.0F, -2.5F, -0.25F};
    static final RideCheck RIDE = new RideCheck(0.75F, com.prehistoricreborn.entity.mount.SeatDrop.ELASMOTHERIUM);

    /** The generated model with the Elasmotherium's poser on top, as ElasmotheriumRenderer draws it. */
    public static final class Posed extends ElasmotheriumModel<IndominusRex> {
        final ElasmotheriumPoser poser;
        private final ModelPart[] fixed;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new ElasmotheriumPoser(this);
            this.fixed = new ModelPart[] {this.hips, this.body, this.leftThigh, this.leftShin, this.leftMeta, this.leftFoot, this.rightThigh,
                    this.rightShin, this.rightMeta, this.rightFoot, this.leftUpperArm, this.leftForearm, this.leftHand, this.rightUpperArm,
                    this.rightForearm, this.rightHand, this.saddle};
            RIDE.link(root);
        }

        private static float ease(float v, float to, float step) {
            return v < to ? Math.min(to, v + step) : Math.max(to, v - step);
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
                wind = ease(wind, windTarget, 0.12F * dt);
                dig = ease(dig, digTarget, 0.08F * dt);
                duel = ease(duel, duelTarget, 0.06F * dt);
            }
            lastAge = ageInTicks;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), hornLen, wind, dig, duel);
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

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            // the gallop: building up from a trot, a long gallop, slowing again
            for (int i = 1; i <= 10; i++) { QuadHarness.speed = 0.22F + 0.16F * i / 10F; QuadHarness.run("gallop_start", 1, -1); }
            QuadHarness.speed = 0.38F; QuadHarness.run("gallop", 60, 50);
            for (int i = 9; i >= 0; i--) { QuadHarness.speed = 0.38F * i / 10F; QuadHarness.run("gallop_stop", 1, -1); }
            QuadHarness.speed = 0;
            QuadHarness.run("gallop_settle", 30, -1);
            // the charge: squaring up (pawing, the snort), the rush, the overshoot and the skid
            windTarget = 1;
            QuadHarness.state(IndominusState.THREAT);
            QuadHarness.action(IndominusAction.STOMP, "squareup_paw");
            QuadHarness.run("squareup", 20, 10);
            QuadHarness.action(IndominusAction.STOMP, "squareup_paw2");
            QuadHarness.action(IndominusAction.SNARL, "squareup_snort");
            windTarget = 0;
            QuadHarness.state(IndominusState.IDLE);
            r.charging = true;
            for (int i = 1; i <= 14; i++) { QuadHarness.speed = 0.5F * i / 14F; QuadHarness.run("charge_build", 1, -1); }
            QuadHarness.run("charge_full", 30, 20);
            QuadHarness.action(IndominusAction.HEADBUTT, "charge_gore");
            r.charging = false;
            for (int i = 11; i >= 0; i--) { QuadHarness.speed = 0.5F * i / 12F; QuadHarness.run("charge_skid", 1, -1); }
            QuadHarness.speed = 0;
            QuadHarness.run("charge_recover", 40, -1);
            // sweeping snow aside to graze
            digTarget = 1;
            QuadHarness.state(IndominusState.FEED);
            QuadHarness.action(IndominusAction.STOMP, "snow_paw");
            QuadHarness.run("snow_sweep", 80, 40);
            digTarget = 0;
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("snow_off", 40, -1);
            // a horn duel: squaring up, then the fencing and a shove
            QuadHarness.state(IndominusState.THREAT);
            duelTarget = 1;
            QuadHarness.run("duel", 80, 60);
            QuadHarness.action(IndominusAction.HEADBUTT, "duel_shove");
            QuadHarness.run("duel_fence", 40, 20);
            duelTarget = 0;
            QuadHarness.state(IndominusState.IDLE);
            QuadHarness.run("duel_off", 50, -1);
            // the horn: a cow's short one, a bull's long one
            hornLen = 0.65F; QuadHarness.run("horn_cow", 10, 5);
            hornLen = 1.45F; QuadHarness.run("horn_bull", 10, 5);
            hornLen = 1.3F; QuadHarness.run("horn_mid", 4, -1);
            // RIDDEN (saddled; the saddle is drawn): standing, the walk, the gallop (the sprint key), the rider's HORN
            // CHARGE (the jump key: the short wind-up - a snort, no pawing -, the rush, the gore, the skid)
            QuadHarness.run("ridden_idle", 40, 30);
            // (the ridden speeds in game: the walk ~0.22 b/t, the gallop ~0.45, the horn charge up to ~0.65)
            QuadHarness.speed = 0.22F; QuadHarness.run("ridden_walk", 60, 50);
            for (int i = 1; i <= 8; i++) { QuadHarness.speed = 0.22F + 0.23F * i / 8F; QuadHarness.run("ridden_gallop_start", 1, -1); }
            QuadHarness.speed = 0.45F; QuadHarness.run("ridden_gallop", 60, 50);
            for (int i = 9; i >= 0; i--) { QuadHarness.speed = 0.45F * i / 10F; QuadHarness.run("ridden_gallop_stop", 1, -1); }
            QuadHarness.speed = 0;
            windTarget = 1;
            QuadHarness.action(IndominusAction.SNARL, "ridden_squareup_snort");
            windTarget = 0;
            r.charging = true;
            for (int i = 1; i <= 14; i++) { QuadHarness.speed = 0.65F * i / 14F; QuadHarness.run("ridden_charge_build", 1, -1); }
            QuadHarness.run("ridden_charge", 30, 20);
            QuadHarness.action(IndominusAction.HEADBUTT, "ridden_charge_gore");
            r.charging = false;
            for (int i = 11; i >= 0; i--) { QuadHarness.speed = 0.65F * i / 12F; QuadHarness.run("ridden_charge_skid", 1, -1); }
            QuadHarness.speed = 0;
            QuadHarness.run("ridden_settle", 40, -1);
        };
        QuadHarness.run(() -> new Posed(ElasmotheriumModel.createBodyLayer().bakeRoot()), "poses_elasmo.json");
        System.out.printf("poser: hips / body / legs / saddle moved by at most %.4f (%s)%n", worstLeg, worstLegWhere);
        if (worstLeg > 1.0E-5F) {
            System.out.println("ELASMOTHERIUM POSES: the poser moved the legs - FEET NOT PLANTED");
            System.exit(1);
        }
        if (!RIDE.report("ELASMOTHERIUM")) System.exit(1);
        System.out.println("ELASMOTHERIUM POSES OK - FEET STAY PLANTED");
    }
}
