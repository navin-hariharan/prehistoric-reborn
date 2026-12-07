package harness;

import com.prehistoricreborn.client.model.AlamosaurusModel;
import com.prehistoricreborn.client.model.AlamosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

/**
 * The Alamosaurus model (the quadruped rig + the sauropod layer + AlamosaurusPoser; its cousin the Patagotitan's rig: a
 * shorter neck rising from high shoulders, a stocky body on wide-set legs, the osteoderms): every gait, state and action, the
 * neck's reach, the short heave of the titanic stomp (it rears only a little), the call (SauropodHarness), then its own
 * pose - the INFRASOUND rumble, standing and while walking - and the four-foot slide test.
 * <p>
 * Through every frame of the rumble it checks that (1) the four planted feet stay exactly where the shared animation put
 * them (the poser moves only the neck, the head and the belly: at most {@link #MAX_PLANT} model units), (2) no part but
 * the legs goes into the ground, and (3) the head stays above it.
 */
public class AlamoHarness {
    static final float MAX_PLANT = 0.01F, MAX_SINK = 0.3F;
    /** The rumble's progress, as Patagotitan#rumbleProgress (inherited) gives it to the renderer (-1: none). */
    static float rumble = -1.0F;
    static float worstPlant, worstSink = -1000.0F, lowestHead = 1000.0F;
    static String worstPlantWhere = "", worstSinkWhere = "";
    static int failures;

    /** The generated model with the infrasound pose on top, as AlamosaurusRenderer draws it. */
    public static final class Posed extends AlamosaurusModel<IndominusRex> {
        final AlamosaurusPoser poser;
        boolean on = true;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new AlamosaurusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            if (this.on) this.poser.pose(rumble, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
        }
    }

    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.3F;                  // too heavy to rear: the fore quarters heave up for the stomp
        SauropodHarness.downBend = Float.parseFloat(System.getProperty("downBend", "1.35"));   // a low, level neck: little bend to the ground
        SauropodHarness.more = () -> {
            QuadHarness.speed = 0;
            QuadHarness.run("rumble_ready", 20, -1);
            rumbleSeq("rumble");
            QuadHarness.run("rumble_settle", 20, -1);
            // the rumble while walking with the herd (the trek): the legs keep their gait under it
            QuadHarness.speed = 0.08F;
            QuadHarness.run("rumble_walk_ready", 30, -1);
            rumbleSeq("rumble_walk");
            QuadHarness.speed = 0;
            QuadHarness.run("rumble_walk_settle", 20, -1);
        };
        SauropodHarness.run(() -> new Posed(AlamosaurusModel.createBodyLayer().bakeRoot()), "poses_alamo.json", 1.8F);
        System.out.printf("infrasound rumble: planted feet moved by the pose at most %.3f units (%s); lowest non-leg point %.2f units %s "
                + "the ground (%s); head at least %.1f units up%n", worstPlant, worstPlantWhere, Math.abs(worstSink),
                worstSink > 0 ? "below" : "above", worstSinkWhere, lowestHead);
        if (failures > 0 || QuadHarness.problems > 0) {
            System.out.println("ALAMOSAURUS POSES: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("ALAMOSAURUS POSES OK");
    }

    /** One whole rumble, frame by frame: each frame drawn with and without the pose - the feet must not differ. */
    static void rumbleSeq(String name) {
        QuadHarness.phase = name;
        Map<String, ModelPart> by = new HashMap<>();
        QuadHarness.model.root().getAllParts().forEach(p -> by.put(p.name, p));
        Posed posed = (Posed) QuadHarness.model;
        String[] feet = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
        int ticks = 100;   // (Patagotitan.RUMBLE_TICKS)
        for (int t = 0; t <= ticks; t++) {
            rumble = (float) t / ticks;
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
            if (t == 8) QuadHarness.snap(name + "_in");
            if (t == 45) QuadHarness.snap(name);
            if (t == 90) QuadHarness.snap(name + "_out");
            if (QuadHarness.SEQ.contains(name)) QuadHarness.snap(name + "_f" + t);
        }
        rumble = -1.0F;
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
