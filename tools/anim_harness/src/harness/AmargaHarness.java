package harness;

import com.prehistoricreborn.client.model.AmargasaurusModel;
import com.prehistoricreborn.client.model.AmargasaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

/**
 * The Amargasaurus model (the quadruped rig + the sauropod layer + AmargasaurusPoser; its cousin the Diplodocus' rig with
 * a short neck carrying two rows of tall spines): every gait, state and action, the neck's reach, rearing up onto the
 * tail (the tripod), the sneeze and the call (SauropodHarness), then its own poses frame by frame - the SPINE RATTLE (the
 * spines raised and shivering), standing and walking, and the SPINE THRUST - and the four-foot slide test.
 * <p>
 * Through every frame of its own poses it checks that (1) the four planted feet stay exactly where the shared animation
 * put them (the poser moves only the neck, the head, the spines and the tail: at most {@link #MAX_PLANT} model units),
 * (2) no part but the legs goes into the ground, and (3) the head stays above it.
 */
public class AmargaHarness {
    static final float MAX_PLANT = 0.01F;
    static float raise, thrust = -1.0F;
    static boolean rattling;
    static float worstPlant, lowestHead = 1000.0F;
    static String worstPlantWhere = "";
    static int failures;

    /** The generated model with the Amargasaurus' poses on top, as AmargasaurusRenderer draws it. */
    public static final class Posed extends AmargasaurusModel<IndominusRex> {
        final AmargasaurusPoser poser;
        boolean on = true;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new AmargasaurusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (this.on) this.poser.pose(-1.0F, 1, 0.0F, raise, rattling, thrust, ageInTicks);
        }
    }

    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.9F;                  // the tripod, as its cousin the Diplodocus
        SauropodHarness.downBend = Float.parseFloat(System.getProperty("downBend", "0.9"));
        SauropodHarness.more = () -> {
            QuadHarness.speed = 0;
            QuadHarness.run("rattle_ready", 20, -1);
            seq("rattle", 50, false);
            QuadHarness.run("rattle_settle", 20, -1);
            QuadHarness.speed = 0.08F;
            QuadHarness.run("rattle_walk_ready", 30, -1);
            seq("rattle_walk", 50, false);
            QuadHarness.speed = 0;
            QuadHarness.run("thrust_ready", 20, -1);
            seq("thrust", 22, true);
            QuadHarness.run("thrust_settle", 20, -1);
        };
        SauropodHarness.run(() -> new Posed(AmargasaurusModel.createBodyLayer().bakeRoot()), "poses_amarga.json", 0.9F);
        System.out.printf("spine rattle / thrust: planted feet moved by the poses at most %.3f units (%s); lowest non-leg point %.2f units %s "
                + "the ground (%s); head at least %.1f units up%n", worstPlant, worstPlantWhere, Math.abs(PatagoHarness.worstSink),
                PatagoHarness.worstSink > 0 ? "below" : "above", PatagoHarness.worstSinkWhere, lowestHead);
        if (failures > 0 || PatagoHarness.failures > 0 || QuadHarness.problems > 0) {
            System.out.println("AMARGASAURUS POSES: " + (failures + PatagoHarness.failures) + " FAILURES");
            System.exit(1);
        }
        System.out.println("AMARGASAURUS POSES OK");
    }

    /** One whole rattle or thrust, frame by frame: each frame drawn with and without the poses - the feet must not differ. */
    static void seq(String name, int ticks, boolean isThrust) {
        QuadHarness.phase = name;
        Map<String, ModelPart> by = new HashMap<>();
        QuadHarness.model.root().getAllParts().forEach(p -> by.put(p.name, p));
        Posed posed = (Posed) QuadHarness.model;
        String[] feet = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
        for (int t = 0; t <= ticks; t++) {
            float u = (float) t / ticks;
            if (isThrust) {
                thrust = u;
                raise = Math.min(1.0F, u * 4.0F);
                rattling = false;
            } else {
                thrust = -1.0F;
                raise = u < 0.2F ? u / 0.2F : u > 0.85F ? (1.0F - u) / 0.15F : 1.0F;
                rattling = true;
            }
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
        raise = 0.0F;
        thrust = -1.0F;
        rattling = false;
    }
}
