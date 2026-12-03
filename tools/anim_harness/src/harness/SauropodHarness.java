package harness;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.sauropod.SauropodPose;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Harness for the SAUROPOD layer (client/model/SauropodAnimator) on top of the quadruped rig: everything QuadHarness
 * runs, then the neck's reach (down to the ground, up to the tree tops), rearing up and coming down, the sneeze and the
 * call - and checks the head really gets to the ground / the tree tops and the hind feet stay on the ground when it
 * rears. A new sauropod needs a two-line main (see BrachioHarness), with its model scale for the head-height report.
 */
public final class SauropodHarness {
    private SauropodHarness() {
    }

    /** A stand-in sauropod: the pose values are set directly. */
    public static final class Stub extends IndominusRex implements SauropodPose {
        public float rear, reach;
        public float sneeze = -1F, song = -1F;
        public float maxRear = SauropodHarness.maxRear;
        @Override public float rearAmount(float pt) { return rear; }
        @Override public float neckReach(float pt) { return reach; }
        @Override public float sneezeProgress(float pt) { return sneeze; }
        @Override public float songProgress(float pt) { return song; }
        @Override public float maxRearAngle() { return maxRear; }
        @Override public float neckDownBend() { return SauropodHarness.downBend; }
    }

    /** How far the species rears (SauropodBody.maxRear, radians): set it before run() (the Diplodocus' tripod goes higher). */
    public static float maxRear = 0.62F;
    /** SauropodPose#neckDownBend of the species (a level neck needs less bend to reach the ground). */
    public static float downBend = 2.2F;

    static boolean ok = true;
    /** A species that scales its downward neck reach (Apatosaurus.neckReach: 0.8): the feeding test does the same. */
    public static float downScale = 1F;
    /** A species' own sequences, run after the sauropod layer's (e.g. the Ankylodocus' club swings: AnkydocHarness). */
    public static Runnable more = () -> {
    };

    public static void run(Supplier<? extends HierarchicalModel<IndominusRex>> factory, String posesFile, float modelScale) throws Exception {
        QuadHarness.make = Stub::new;
        FeedTest.settle = 50;
        // feeding: the neck's reach follows the plant's height the way the entity sets it (down to the ground, up to the
        // tree tops; -1 = the meal is over: back to its carriage), eased 10 % a tick; the feeding layer does the rest
        QuadHarness.feedPrep = (r, up) -> {
            Stub s = (Stub) r;
            float want = 0F;
            if (up >= 0F) {
                float rest = FeedTest.lastRestUp;
                want = up < rest ? -1F + Math.max(0F, up) / rest : Math.min(1F, (up - rest) / (0.55F * rest));
            }
            if (want < 0F) want *= downScale;                                   // (the species' own neckReach scaling)
            s.reach += (want - s.reach) * 0.1F;
        };
        QuadHarness.extra = () -> {
            Stub s = (Stub) QuadHarness.rex;
            // the neck's reach: browsing at the ground, the normal carriage, the tree tops
            QuadHarness.state(IndominusState.FEED);
            for (float r : new float[] {-1.0F, -0.5F, 0.0F, 0.5F, 1.0F}) {
                ramp(s, r, "reach_" + (r < 0 ? "m" : "") + Math.round(Math.abs(r) * 10));
                report(s, "reach " + r, modelScale);
            }
            ramp(s, -1.0F, "to_ground");
            QuadHarness.run("feed_ground", 30, 20);
            ramp(s, 1.0F, "to_high");
            QuadHarness.run("feed_high", 30, 20);
            QuadHarness.state(IndominusState.DRINK);
            QuadHarness.run("drink_low", 30, 20);
            QuadHarness.state(IndominusState.IDLE);
            ramp(s, 0.0F, "settle_reach");
            // rearing up (the browse), held, then down again
            for (int i = 0; i <= 25; i++) {
                s.rear = Math.min(1.0F, i / 25.0F);
                s.reach = s.rear;
                QuadHarness.run("rear_up", 1, -1);
            }
            QuadHarness.run("rear", 20, 10);
            report(s, "reared up", modelScale);
            checkFeet(s, "reared up");
            for (int i = 12; i >= 0; i--) {
                s.rear = i / 12.0F;
                s.reach = s.rear;
                QuadHarness.run("rear_down", 1, -1);
            }
            QuadHarness.run("rear_settle", 20, -1);
            // the sneeze and the call
            for (int t = 0; t <= 30; t++) {
                s.sneeze = t / 30.0F;
                QuadHarness.run("sneeze", 1, -1);
                if (t == 9) QuadHarness.snap("sneeze_in");
                if (t == 17) QuadHarness.snap("sneeze");
            }
            s.sneeze = -1F;
            for (int t = 0; t <= 70; t++) {
                s.song = t / 70.0F;
                QuadHarness.run("call", 1, -1);
                if (t == 35) QuadHarness.snap("call");
            }
            s.song = -1F;
            QuadHarness.run("call_settle", 20, -1);
            // lying down: the neck comes down too
            QuadHarness.state(IndominusState.REST);
            ramp(s, -0.55F, "rest_neck_down");
            QuadHarness.run("rest_neck", 60, 50);
            QuadHarness.state(IndominusState.IDLE);
            ramp(s, 0.0F, "rest_neck_up");
            // the tail swing on a long tail
            QuadHarness.action(IndominusAction.TAIL_WHIP, "act_TAIL_WHIP_sauropod");
            more.run();
        };
        QuadHarness.run(factory, posesFile);       // (exits 1 on bad values / sliding feet)
        if (!ok) System.exit(1);
    }

    /** Moves the neck's reach to a new value the way the entity does (smoothed, 10 % a tick), then holds it. */
    static void ramp(Stub s, float target, String name) {
        for (int t = 0; t < 40; t++) {
            s.reach += (target - s.reach) * 0.1F;
            QuadHarness.run(name, 1, -1);
        }
        s.reach = target;
        QuadHarness.run(name, 6, 5);
    }

    /** Head height and reach in blocks (rest pose of the root at the ground, y = 24 model units). */
    static void report(Stub s, String what, float modelScale) {
        Map<String, ModelPart> byName = names();
        float[] h = QuadHarness.world(byName.get("head"));
        float up = (24.0F - h[1]) / 16.0F * modelScale;
        float fwd = -h[2] / 16.0F * modelScale;
        System.out.printf("  %-12s head at %.1f blocks up, %.1f forward%n", what, up, fwd);
        if (up < -0.5F) {
            System.out.println("  HEAD UNDER THE GROUND (" + what + ")");
            ok = false;
        }
    }

    static void checkFeet(Stub s, String what) {
        Map<String, ModelPart> byName = names();
        for (String foot : new String[] {"leftFoot", "rightFoot"}) {
            float[] f = QuadHarness.world(byName.get(foot));
            if (Math.abs(f[1] - 24.0F) > 6.0F) {
                System.out.printf("  %s off the ground by %.1f units (%s)%n", foot, 24.0F - f[1], what);
                ok = false;
            }
        }
    }

    static Map<String, ModelPart> names() {
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
        Map<String, ModelPart> byName = new HashMap<>();
        QuadHarness.model.root().getAllParts().forEach(p -> byName.put(p.name, p));
        QuadHarness.model.setupAnim(QuadHarness.rex, 0, 0, QuadHarness.rex.tickCount + 0.5F, 0, 0);
        return byName;
    }
}
