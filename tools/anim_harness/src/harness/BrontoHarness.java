package harness;

import com.prehistoricreborn.client.model.BrontosaurusModel;
import com.prehistoricreborn.client.model.BrontosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

/**
 * The Brontosaurus model (the quadruped rig + the sauropod layer + BrontosaurusPoser; the Apatosaurus' cousin with a
 * longer, higher neck): every gait, state and action, the neck's reach, rearing for the thunder stomp, the call
 * (SauropodHarness), then its own pose - the NECK SLAM to either side, standing and while walking (the swing exactly as
 * Brontosaurus#tickSlam drives it) - and the four-foot slide test.
 * <p>
 * Through every frame of the slam it checks that (1) the four planted feet stay exactly where the shared animation put
 * them (the poser moves only the neck and the head), (2) no part but the legs goes into the ground, and (3) the head
 * stays above it.
 */
public class BrontoHarness {
    static final float MAX_PLANT = 0.01F, MAX_SINK = 0.3F;
    /** The neck slam, as Brontosaurus#neckSlam gives it to the renderer (-1 .. 1; 0: none). */
    static float slam = 0.0F;
    static float worstPlant, worstSink = -1000.0F, lowestHead = 1000.0F;
    static String worstPlantWhere = "", worstSinkWhere = "";
    static int failures;

    /** The generated model with the Brontosaurus' neck slam on top, as BrontosaurusRenderer draws it. */
    public static final class Posed extends BrontosaurusModel<IndominusRex> {
        final BrontosaurusPoser poser;
        boolean on = true;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new BrontosaurusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (this.on && e.deathTime <= 0) this.poser.slam(slam);
        }
    }

    public static void main(String[] a) throws Exception {
        SauropodHarness.downScale = 0.8F;                // (Brontosaurus inherits Apatosaurus.neckReach: 0.8 of the way down)
        SauropodHarness.more = () -> {
            QuadHarness.speed = 0;
            QuadHarness.run("slam_ready", 20, -1);
            slamSeq("slam_right", 1);
            slamSeq("slam_left", -1);
            QuadHarness.run("slam_settle", 20, -1);
            QuadHarness.speed = 0.08F;
            QuadHarness.run("slam_walk_ready", 30, -1);
            slamSeq("slam_walk", 1);
            QuadHarness.speed = 0;
            QuadHarness.run("slam_walk_settle", 20, -1);
        };
        SauropodHarness.run(() -> new Posed(BrontosaurusModel.createBodyLayer().bakeRoot()), "poses_bronto.json", 1.85F);
        System.out.printf("neck slam: planted feet moved by the pose at most %.3f units (%s); lowest non-leg point %.2f units %s "
                + "the ground (%s); head at least %.1f units up%n", worstPlant, worstPlantWhere, Math.abs(worstSink),
                worstSink > 0 ? "below" : "above", worstSinkWhere, lowestHead);
        if (failures > 0 || QuadHarness.problems > 0) {
            System.out.println("BRONTOSAURUS POSES: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("BRONTOSAURUS POSES OK");
    }

    /** One whole slam, frame by frame (Brontosaurus#tickSlam's swing, smoothed as the client does): drawn with and without the pose - the feet must not differ. */
    static void slamSeq(String name, int side) {
        QuadHarness.phase = name;
        Map<String, ModelPart> by = new HashMap<>();
        QuadHarness.model.root().getAllParts().forEach(p -> by.put(p.name, p));
        Posed posed = (Posed) QuadHarness.model;
        String[] feet = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
        int ticks = 40;
        float want, anim = 0F;
        for (int t = 0; t <= ticks; t++) {
            float u = Math.min(1F, t / 24F);
            want = t >= 24 ? 0F : u < 0.35F ? -0.35F * (float) Math.sin(u / 0.35F * Math.PI / 2)
                    : u < 0.55F ? -0.35F + (u - 0.35F) / 0.2F * 1.35F : (float) Math.cos((u - 0.55F) / 0.45F * Math.PI / 2);
            anim += (side * want - anim) * 0.45F;
            slam = anim;
            QuadHarness.tick();
            for (int f = 0; f < 3; f++) {
                float age = QuadHarness.rex.tickCount + f / 3.0F;
                posed.on = false;
                QuadHarness.model.setupAnim(QuadHarness.rex, 0, 0, age, 0, 0);
                QuadHarness.parent.clear();
                QuadHarness.link(QuadHarness.model.root());
                float[][] bare = new float[feet.length][];
                for (int i = 0; i < feet.length; i++) bare[i] = QuadHarness.world(by.get(feet[i]));
                posed.on = true;
                QuadHarness.model.setupAnim(QuadHarness.rex, 0, 0, age, 0, 0);
                for (int i = 0; i < feet.length; i++) {
                    float d = AnkydocHarness.dist(bare[i], QuadHarness.world(by.get(feet[i])));
                    if (d > worstPlant) {
                        worstPlant = d;
                        worstPlantWhere = name + " tick " + t + " " + feet[i];
                    }
                    if (d > MAX_PLANT && failures++ < 10) System.out.printf("FOOT MOVED BY THE POSE: %s %.3f units in %s tick %d%n", feet[i], d, name, t);
                }
                float headUp = 24.0F - QuadHarness.world(by.get("head"))[1];
                lowestHead = Math.min(lowestHead, headUp);
                if (headUp < 2.0F && failures++ < 10) System.out.printf("HEAD IN THE GROUND: %.2f units up in %s tick %d%n", headUp, name, t);
                sink(name + " tick " + t);
            }
            if (t == 6) QuadHarness.snap(name + "_windup");
            if (t == 14) QuadHarness.snap(name);
            if (t == 22) QuadHarness.snap(name + "_out");
            if (QuadHarness.SEQ.contains(name)) QuadHarness.snap(name + "_f" + t);
        }
        slam = 0.0F;
    }

    /** The lowest corner of every cube that is not part of a leg, in the last rendered frame: none may go into the ground. */
    static void sink(String where) {
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        float low = -1000.0F;
        String part = "";
        for (ModelPart p : QuadHarness.parts) {
            if (p.cubes.isEmpty() || AnkyHarness.isLeg(p)) continue;
            double[][] m = AnkyHarness.matrix(p);
            for (float[] c : p.cubes) {
                for (int i = 0; i < 8; i++) {
                    double x = c[0] + ((i & 1) == 0 ? 0 : c[3]), y = c[1] + ((i & 2) == 0 ? 0 : c[4]), z = c[2] + ((i & 4) == 0 ? 0 : c[5]);
                    double wy = m[1][0] * x + m[1][1] * y + m[1][2] * z + m[1][3];
                    if (wy > low) {
                        low = (float) wy;
                        part = p.name;
                    }
                }
            }
        }
        float sink = low - 24.0F;
        if (sink > worstSink) {
            worstSink = sink;
            worstSinkWhere = part + " in " + where;
        }
        if (sink > MAX_SINK && failures++ < 10) System.out.printf("INTO THE GROUND: %s %.2f units in %s%n", part, sink, where);
    }
}
