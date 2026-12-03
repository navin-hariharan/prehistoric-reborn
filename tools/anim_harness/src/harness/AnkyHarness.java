package harness;

import com.prehistoricreborn.client.model.AnkylosaurusModel;
import com.prehistoricreborn.client.model.AnkylosaurusPoser;
import com.prehistoricreborn.entity.AnkylosaurusClub;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

/**
 * The Ankylosaurus model (the shared quadruped rig + AnkylosaurusPoser): every gait, state and action, then its own
 * poses - hunkering down (and walking hunkered), the tail-club swing to the left and to the right, standing and
 * hunkered, a calf's wag, lying flipped on its back - and the four-foot slide test.
 * <p>
 * Through every swing frame it also checks that (1) the planted feet stay where the shared animation put them (the
 * poser's leg IK: at most {@link #MAX_PLANT} model units off) and (2) the club the server strikes with
 * (AnkylosaurusClub#clubPoint) is where the posed model draws it (at most {@link #MAX_CLUB} units apart).
 */
public class AnkyHarness {
    static final float MAX_PLANT = 0.35F, MAX_CLUB = 3.0F;   // (the shared rig's idle sway and weight shifts: ~2 units)
    // the animal's own state, as Ankylosaurus syncs it to the renderer
    static float hunker, flip;
    static int clubAge = -1, side = 1;
    static boolean wag;
    static float worstPlant, worstClub, worstSink = -1000.0F;
    static String worstPlantWhere = "", worstClubWhere = "", worstSinkWhere = "";
    /** How far (model units) a part other than the legs may dip below the ground. */
    static final float MAX_SINK = 0.3F;
    static int failures;

    /** The generated model with the Ankylosaurus' poses on top, as AnkylosaurusRenderer draws it. */
    public static final class Posed extends AnkylosaurusModel<IndominusRex> {
        final AnkylosaurusPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new AnkylosaurusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            float club = clubAge < 0 ? -1.0F : Math.min(1.0F, (clubAge + pt) / AnkylosaurusClub.DURATION);
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), hunker, flip, club, side, wag);
        }
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            QuadHarness.speed = 0;
            ease("hunker_down", 1.0F, 40);
            held("hunkered", 30, 20);
            QuadHarness.speed = 0.06F; held("hunker_walk", 60, 50); QuadHarness.speed = 0;
            held("hunker_settle", 20, -1);
            swing("club_hunker_L", 1, false);
            swing("club_hunker_R", -1, false);
            ease("hunker_up", 0.0F, 40);
            swing("club_L", 1, false);
            QuadHarness.run("club_gap", 10, -1);
            swing("club_R", -1, false);
            QuadHarness.run("club_gap2", 10, -1);
            // flipped onto its back and heaving itself over again
            for (int t = 0; t < 30; t++) { flip = Math.min(1.0F, flip + 0.12F); QuadHarness.phase = "flip"; QuadHarness.tick(); }
            QuadHarness.run("flipped", 40, 30);
            for (int t = 0; t < 30; t++) { flip = Math.max(0.0F, flip - 0.06F); QuadHarness.phase = "unflip"; QuadHarness.tick(); }
            flip = 0;
            QuadHarness.run("after_flip", 20, -1);
            // a calf wagging its little club at play
            IndominusRex adult = QuadHarness.rex;
            QuadHarness.rex = new IndominusRex();
            QuadHarness.rex.baby = true;
            QuadHarness.last.clear();
            QuadHarness.run("calf", 20, -1);
            swing("calf_wag", 1, true);
            QuadHarness.rex = adult;
            QuadHarness.last.clear();
        };
        QuadHarness.run(() -> new Posed(AnkylosaurusModel.createBodyLayer().bakeRoot()), "poses_anky.json");
        System.out.printf("tail club: planted feet off by at most %.2f units (%s), club vs server at most %.2f units (%s)%n",
                worstPlant, worstPlantWhere, worstClub, worstClubWhere);
        System.out.printf("lowest head / body / tail point: %.2f units %s the ground (%s)%n", Math.abs(worstSink),
                worstSink > 0 ? "below" : "above", worstSinkWhere);
        if (failures > 0 || QuadHarness.problems > 0) {
            System.out.println("ANKYLOSAURUS POSES: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("ANKYLOSAURUS POSES OK");
    }

    /** Eases the hunker toward a value at the entity's rate (0.08 per tick). */
    static void ease(String name, float to, int ticks) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            hunker = to > hunker ? Math.min(to, hunker + 0.08F) : Math.max(to, hunker - 0.08F);
            QuadHarness.tick();
            sink(name + " tick " + t);
        }
    }

    /** Runs a phase like QuadHarness.run, checking every tick that the head, body and tail stay above the ground. */
    static void held(String name, int ticks, int snapAt) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            QuadHarness.tick();
            sink(name + " tick " + t);
            if (t == snapAt) QuadHarness.snap(name);
        }
    }

    /**
     * The lowest corner of every cube that is not part of a leg (the head, the neck, the body, the tail, the club),
     * in the last rendered frame: none may go into the ground (y 24).
     */
    static void sink(String where) {
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        float low = -1000.0F;
        String part = "";
        for (ModelPart p : QuadHarness.parts) {
            if (p.cubes.isEmpty() || isLeg(p)) continue;
            double[][] m = matrix(p);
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

    static boolean isLeg(ModelPart p) {
        for (ModelPart q = p; q != null; q = QuadHarness.parent.get(q)) {
            if (q.name.endsWith("Thigh") || q.name.endsWith("UpperArm")) return true;
        }
        return false;
    }

    static double[][] matrix(ModelPart part) {
        java.util.List<ModelPart> chain = new java.util.ArrayList<>();
        for (ModelPart p = part; p != null; p = QuadHarness.parent.get(p)) chain.add(0, p);
        double[][] m = QuadHarness.identity();
        for (ModelPart p : chain) {
            m = QuadHarness.mul(m, QuadHarness.translate(p.x, p.y, p.z));
            m = QuadHarness.mul(m, QuadHarness.rotZ(p.zRot));
            m = QuadHarness.mul(m, QuadHarness.rotY(p.yRot));
            m = QuadHarness.mul(m, QuadHarness.rotX(p.xRot));
            m = QuadHarness.mul(m, QuadHarness.scale(p.xScale, p.yScale, p.zScale));
        }
        return m;
    }

    /** One whole swing, frame by frame: the checks, and poses for the pictures (wind-up, strike, overshoot, recovery). */
    static void swing(String name, int s, boolean isWag) {
        side = s;
        wag = isWag;
        QuadHarness.phase = name;
        Map<String, ModelPart> by = new HashMap<>();
        QuadHarness.model.root().getAllParts().forEach(p -> by.put(p.name, p));
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        Posed posed = (Posed) QuadHarness.model;
        float[] server = new float[3];
        for (clubAge = 0; clubAge <= AnkylosaurusClub.DURATION; clubAge++) {
            QuadHarness.tick();
            for (int f = 0; f < 3; f++) {
                float pt = f / 3.0F;
                QuadHarness.model.setupAnim(QuadHarness.rex, 0, 0, QuadHarness.rex.tickCount + pt, 0, 0);
                if (posed.poser.plantError > worstPlant) {
                    worstPlant = posed.poser.plantError;
                    worstPlantWhere = name + " tick " + clubAge;
                }
                if (posed.poser.plantError > MAX_PLANT && failures++ < 10) {
                    System.out.printf("FEET SLIDE: %.2f units in %s tick %d%n", posed.poser.plantError, name, clubAge);
                }
                sink(name + " tick " + clubAge);
                if (isWag || QuadHarness.rex.baby) continue;
                // the club drawn: tail8's frame, then the club's centre in it
                float t = Math.min(1.0F, (clubAge + pt) / AnkylosaurusClub.DURATION);
                float[] c = clubCentre(by.get("tail8"));
                float h = IndominusAnimState.smooth(hunker);
                AnkylosaurusClub.clubPoint(t, s, h, server);
                float d = (float) Math.sqrt(sq(c[0] - server[0]) + sq(c[1] - server[1]) + sq(c[2] - server[2]));
                if (d > worstClub) {
                    worstClub = d;
                    worstClubWhere = name + " tick " + clubAge;
                }
                if (d > MAX_CLUB && failures++ < 10) {
                    System.out.printf("CLUB MISMATCH %.2f units in %s tick %d: model %.1f %.1f %.1f server %.1f %.1f %.1f%n", d, name, clubAge,
                            c[0], c[1], c[2], server[0], server[1], server[2]);
                }
            }
            float t = (float) clubAge / AnkylosaurusClub.DURATION;
            if (clubAge == 11) QuadHarness.snap(name + "_windup");
            if (clubAge == 15) QuadHarness.snap(name + "_strike");
            if (clubAge == 17) QuadHarness.snap(name + "_follow");
            if (clubAge == 23) QuadHarness.snap(name + "_recover");
            if (QuadHarness.SEQ.contains(name)) QuadHarness.snap(name + "_f" + clubAge);
            if (!isWag && !QuadHarness.rex.baby && clubAge % 3 == 0) {
                AnkylosaurusClub.clubPoint(t, s, IndominusAnimState.smooth(hunker), server);
                System.out.printf("  %-14s t %.2f  club at x %+6.1f  height %5.1f  back %5.1f (model units)%n", name, t, server[0],
                        AnkylosaurusClub.GROUND_Y - server[1], server[2]);
            }
        }
        clubAge = -1;
        wag = false;
    }

    /** World position of the club's centre (tail8's frame + AnkylosaurusClub.CLUB_CENTRE). */
    static float[] clubCentre(ModelPart tail8) {
        ModelPart probe = new ModelPart("probe", net.minecraft.client.model.geom.PartPose.offsetAndRotation(AnkylosaurusClub.CLUB_CENTRE[0],
                AnkylosaurusClub.CLUB_CENTRE[1], AnkylosaurusClub.CLUB_CENTRE[2], 0, 0, 0), new HashMap<>(), new java.util.ArrayList<>());
        QuadHarness.parent.put(probe, tail8);
        float[] w = QuadHarness.world(probe);
        QuadHarness.parent.remove(probe);
        return w;
    }

    static float sq(float v) {
        return v * v;
    }
}
