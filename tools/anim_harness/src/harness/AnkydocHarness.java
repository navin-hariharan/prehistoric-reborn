package harness;

import com.prehistoricreborn.client.model.AnkylodocusModel;
import com.prehistoricreborn.client.model.AnkylodocusPoser;
import com.prehistoricreborn.entity.AnkylodocusClub;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

/**
 * The Ankylodocus model (the quadruped rig + the sauropod layer + AnkylodocusPoser): every gait, state and action, the
 * neck's reach, the half-rear, the sneeze and the call (SauropodHarness), then its own pose - the tail-club swing to
 * the left and to the right - and the four-foot slide test.
 * <p>
 * Through every swing frame it also checks that (1) the planted feet stay where the shared animation put them (the
 * poser's leg IK: at most {@link #MAX_PLANT} model units off), (2) the club the server strikes with
 * (AnkylodocusClub#clubPoint) is where the posed model draws it, and every joint of the tail the server sweeps with
 * (AnkylodocusClub#tailPoints) is where the model draws that joint, through the hit window (at most {@link #MAX_CLUB}
 * units apart), and (3) nothing but the legs goes into the ground.
 */
public class AnkydocHarness {
    static final float MAX_PLANT = 0.35F, MAX_CLUB = 3.0F, MAX_SINK = 0.3F;
    // the animal's own state, as Ankylodocus syncs it to the renderer
    static int clubAge = -1, side = 1;
    static float worstPlant, worstClub, worstJoint, worstSink = -1000.0F;
    static String worstPlantWhere = "", worstClubWhere = "", worstJointWhere = "", worstSinkWhere = "";
    static int failures;

    /** The generated model with the Ankylodocus' club swing on top, as AnkylodocusRenderer draws it. */
    public static final class Posed extends AnkylodocusModel<IndominusRex> {
        final AnkylodocusPoser poser;

        public Posed(ModelPart root) {
            super(root);
            this.poser = new AnkylodocusPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            float club = clubAge < 0 ? -1.0F : Math.min(1.0F, (clubAge + pt) / AnkylodocusClub.DURATION);
            this.poser.pose(e.getAnimState(), pt, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), club, side);
        }
    }

    public static void main(String[] a) throws Exception {
        SauropodHarness.maxRear = 0.5F;                  // the armour is heavy: a half-rear, no Diplodocus tripod
        SauropodHarness.downBend = 1.0F;                 // its level neck needs little bend to reach the ground
        SauropodHarness.more = () -> {
            QuadHarness.speed = 0;
            QuadHarness.run("club_ready", 20, -1);
            swing("club_L", 1);
            QuadHarness.run("club_gap", 12, -1);
            swing("club_R", -1);
            QuadHarness.run("club_gap2", 20, -1);
        };
        SauropodHarness.run(() -> new Posed(AnkylodocusModel.createBodyLayer().bakeRoot()), "poses_ankydoc.json", 1.7F);
        System.out.printf("tail club: planted feet off by at most %.2f units (%s); club vs server at most %.2f units (%s); "
                + "tail joints vs server at most %.2f units (%s)%n", worstPlant, worstPlantWhere, worstClub, worstClubWhere, worstJoint, worstJointWhere);
        System.out.printf("lowest head / body / tail point in the swings: %.2f units %s the ground (%s)%n", Math.abs(worstSink),
                worstSink > 0 ? "below" : "above", worstSinkWhere);
        if (failures > 0 || QuadHarness.problems > 0) {
            System.out.println("ANKYLODOCUS POSES: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("ANKYLODOCUS POSES OK");
    }

    /** One whole swing, frame by frame: the checks, and poses for the pictures (wind-up, strike, overshoot, recovery). */
    static void swing(String name, int s) {
        side = s;
        QuadHarness.phase = name;
        Map<String, ModelPart> by = new HashMap<>();
        QuadHarness.model.root().getAllParts().forEach(p -> by.put(p.name, p));
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        Posed posed = (Posed) QuadHarness.model;
        float[][] server = AnkylodocusClub.newPoints();
        ModelPart[] tail = new ModelPart[AnkylodocusClub.JOINTS];
        for (int j = 0; j < tail.length; j++) tail[j] = by.get("tail" + (j + 1));
        for (clubAge = 0; clubAge <= AnkylodocusClub.DURATION; clubAge++) {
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
                float t = Math.min(1.0F, (clubAge + pt) / AnkylodocusClub.DURATION);
                AnkylodocusClub.tailPoints(t, s, server);
                // the club drawn: the last tail joint's frame, then the club's centre in it
                float[] c = pointIn(tail[tail.length - 1], AnkylodocusClub.CLUB_CENTRE);
                float d = dist(c, server[AnkylodocusClub.JOINTS]);
                boolean window = t >= AnkylodocusClub.HIT_FROM - 0.05F && t <= AnkylodocusClub.HIT_TO + 0.05F;
                if (d > worstClub) {
                    worstClub = d;
                    worstClubWhere = name + " tick " + clubAge;
                }
                if (window && d > MAX_CLUB && failures++ < 10) {
                    System.out.printf("CLUB MISMATCH %.2f units in %s tick %d: model %.1f %.1f %.1f server %.1f %.1f %.1f%n", d, name, clubAge,
                            c[0], c[1], c[2], server[AnkylodocusClub.JOINTS][0], server[AnkylodocusClub.JOINTS][1], server[AnkylodocusClub.JOINTS][2]);
                }
                if (window) {
                    for (int j = 0; j < tail.length; j++) {
                        float dj = dist(QuadHarness.world(tail[j]), server[j]);
                        if (dj > worstJoint) {
                            worstJoint = dj;
                            worstJointWhere = name + " tick " + clubAge + " tail" + (j + 1);
                        }
                        if (dj > MAX_CLUB && failures++ < 10) System.out.printf("TAIL JOINT MISMATCH %.2f units: tail%d in %s tick %d%n", dj, j + 1, name, clubAge);
                    }
                }
            }
            if (clubAge == 15) QuadHarness.snap(name + "_windup");
            if (clubAge == 21) QuadHarness.snap(name + "_strike");
            if (clubAge == 23) QuadHarness.snap(name + "_follow");
            if (clubAge == 30) QuadHarness.snap(name + "_recover");
            if (QuadHarness.SEQ.contains(name)) QuadHarness.snap(name + "_f" + clubAge);
            if (clubAge % 4 == 0) {
                float t = (float) clubAge / AnkylodocusClub.DURATION;
                float[] c = AnkylodocusClub.clubPoint(t, s, new float[3]);
                System.out.printf("  %-8s t %.2f  club at x %+6.1f  height %5.1f  back %5.1f (model units)%n", name, t, c[0],
                        AnkylodocusClub.GROUND_Y - c[1], c[2]);
            }
        }
        clubAge = -1;
    }

    /** World position of a point in a part's frame. */
    static float[] pointIn(ModelPart part, float[] local) {
        ModelPart probe = new ModelPart("probe", net.minecraft.client.model.geom.PartPose.offsetAndRotation(local[0], local[1], local[2], 0, 0, 0),
                new HashMap<>(), new java.util.ArrayList<>());
        QuadHarness.parent.put(probe, part);
        float[] w = QuadHarness.world(probe);
        QuadHarness.parent.remove(probe);
        return w;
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

    static float dist(float[] a, float[] b) {
        return (float) Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }
}
