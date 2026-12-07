package harness;

import com.prehistoricreborn.client.model.ShunosaurusModel;
import com.prehistoricreborn.client.model.ShunosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

/**
 * The Shunosaurus model (the quadruped rig + the sauropod layer + ShunosaurusPoser; its cousin the Camarasaurus' rig with
 * a small low head and a spiked tail club): every gait, state and action, the neck's reach, rearing for the stomp, the
 * call (SauropodHarness), then the CLUB SWING frame by frame to both sides, standing and walking, and the four-foot slide
 * test.
 * <p>
 * Through every frame of the swing it checks that (1) the four planted feet stay exactly where the shared animation put
 * them (the poser moves only the tail and a little of the hips' turn above the legs: at most {@link #MAX_PLANT} model
 * units), (2) no part but the legs goes into the ground - the club is swung down to leg height, not into the ground -
 * and (3) the head stays above it.
 */
public class ShunoHarness {
    static final float MAX_PLANT = 0.01F;
    static float swing = -1.0F;
    static int side = 1;
    static float worstPlant, lowestHead = 1000.0F;
    static String worstPlantWhere = "";
    static int failures;

    /** The generated model with the club swing on top, as ShunosaurusRenderer draws it. */
    public static final class Posed extends ShunosaurusModel<IndominusRex> {
        final ShunosaurusPoser poser;
        boolean on = true;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new ShunosaurusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (this.on) this.poser.pose(swing, side, 1.0F);
        }
    }

    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.5F;                  // it rears for the stomp, a little less than the Camarasaurus
        SauropodHarness.downBend = Float.parseFloat(System.getProperty("downBend", "1.8"));
        SauropodHarness.more = () -> {
            QuadHarness.speed = 0;
            QuadHarness.run("club_ready", 20, -1);
            seq("club_left", 24, 1);
            seq("club_right", 24, -1);
            QuadHarness.run("club_settle", 20, -1);
            QuadHarness.speed = 0.08F;
            QuadHarness.run("club_walk_ready", 30, -1);
            seq("club_walk", 24, 1);
            QuadHarness.speed = 0;
        };
        SauropodHarness.run(() -> new Posed(ShunosaurusModel.createBodyLayer().bakeRoot()), "poses_shuno.json", 0.95F);
        System.out.printf("club swing: planted feet moved by the poses at most %.3f units (%s); lowest non-leg point %.2f units %s "
                + "the ground (%s); head at least %.1f units up%n", worstPlant, worstPlantWhere, Math.abs(PatagoHarness.worstSink),
                PatagoHarness.worstSink > 0 ? "below" : "above", PatagoHarness.worstSinkWhere, lowestHead);
        if (failures > 0 || PatagoHarness.failures > 0 || QuadHarness.problems > 0) {
            System.out.println("SHUNOSAURUS POSES: " + (failures + PatagoHarness.failures) + " FAILURES");
            System.exit(1);
        }
        System.out.println("SHUNOSAURUS POSES OK");
    }

    /** One whole club swing, frame by frame: each frame drawn with and without the poses - the feet must not differ. */
    static void seq(String name, int ticks, int sideOf) {
        QuadHarness.phase = name;
        Map<String, ModelPart> by = new HashMap<>();
        QuadHarness.model.root().getAllParts().forEach(p -> by.put(p.name, p));
        Posed posed = (Posed) QuadHarness.model;
        String[] feet = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
        for (int t = 0; t <= ticks; t++) {
            float u = (float) t / ticks;
            swing = u;
            side = sideOf;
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
                PatagoHarness.sink(name + " tick " + t);
            }
            if (t == ticks / 2) QuadHarness.snap(name);
        }
        swing = -1.0F;
    }
}
