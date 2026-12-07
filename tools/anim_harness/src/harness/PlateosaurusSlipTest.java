package harness;

import com.prehistoricreborn.client.model.BipedFeedPoser;
import com.prehistoricreborn.client.model.PlateosaurusModel;
import com.prehistoricreborn.client.model.PlateosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.geom.ModelPart;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Foot-slide check for the Plateosaurus (the real model + animation state + BipedFeedPoser + PlateosaurusPoser, as
 * PlateosaurusRenderer.Posed applies them), in both of its gaits:
 * <ul>
 *   <li>the two-legged adult at each gait speed: how far the planted (lowest) foot moves over the ground in world space
 *       (0 % = perfectly planted; > 100 % = skating forward, negative = moonwalking);</li>
 *   <li>the HATCHLING on all fours (PlateosaurusPoser: the hands step with the diagonally opposite feet): the planted foot
 *       as above, and each HAND while it is planted (its diagonal foot planted) - its drift over the ground, and how
 *       far its lowest point (palm, fingers, claws) is from the ground: never sunk into it, never hovering.</li>
 * </ul>
 */
public class PlateosaurusSlipTest {
    static final Map<ModelPart, ModelPart> parent = new IdentityHashMap<>();

    public static void main(String[] args) {
        boolean ok = true;
        System.out.println("adult, on two legs:");
        for (float speed : new float[] {0.07F, 0.13F, 0.22F, 0.30F, 0.36F}) ok &= run(false, speed);
        System.out.println("hatchling, on all fours:");
        for (float speed : new float[] {0.03F, 0.06F, 0.10F, 0.16F, 0.24F, 0.32F}) ok &= run(true, speed);
        System.out.println(ok ? "FEET STAY PLANTED" : "FOOT SLIDING TOO HIGH");
        if (!ok) System.exit(1);
    }

    static boolean run(boolean hatchling, float speed) {
        IndominusRex rex = new IndominusRex();
        rex.baby = hatchling;
        if (!hatchling && speed == 0.07F) rex.stalking = true;
        if (!hatchling && speed == 0.36F) rex.charging = true;
        PlateosaurusModel<IndominusRex> model = new PlateosaurusModel<>(PlateosaurusModel.createBodyLayer().bakeRoot());
        PlateosaurusPoser poser = new PlateosaurusPoser(model);
        BipedFeedPoser feeding = new BipedFeedPoser(PlateosaurusPoser.FEED_SPEC, model.root(), model.hips, model.body, model.neck1, model.neck2,
                model.neck3, model.head, model.jaw, model.throat, model.tail1, model.leftUpperArm, model.rightUpperArm, model.leftForearm,
                model.rightForearm);
        parent.clear();
        link(model.root());
        float quad = hatchling ? 1.0F : 0.0F;
        float sc = rex.sizeScale();
        double slip = 0, handSlip = 0;
        int n = 0, hn = 0;
        double prevFoot = Double.NaN;
        double[] prevHand = {Double.NaN, Double.NaN};
        boolean[] prevPlanted = {false, false};
        boolean prevLeft = true;
        int steps = 0;
        float lowest = Float.MAX_VALUE, highest = -Float.MAX_VALUE;
        for (int t = 0; t < 260; t++) {
            rex.xo = rex.x; rex.zo = rex.z; rex.yo = rex.y; rex.yBodyRotO = rex.yBodyRot;
            rex.z += speed;
            rex.tickCount++;
            rex.updateAnimations();
            rex.getAnimState().tick();
            model.setupAnim(rex, 0, 0, rex.tickCount, 0, 0);
            poser.pre(quad, rex.getAnimState().frillFlare.get(0.0F), 0.0F, 24.0F, rex.tickCount);
            feeding.pose(rex, rex.getAnimState(), 0.0F, rex.tickCount, false);
            poser.post(quad);
            float[] l = world(model.leftFoot);
            float[] r = world(model.rightFoot);
            boolean left = l[1] > r[1];                       // model y grows downwards: lower foot = planted
            double foot = rex.z + (left ? -l[2] : -r[2]) / 16.0 * sc;
            if (t > 140) {
                if (left == prevLeft && !Double.isNaN(prevFoot)) {
                    slip += foot - prevFoot;
                    n++;
                } else {
                    steps++;
                }
            }
            prevFoot = foot;
            prevLeft = left;
            if (hatchling) {
                // a hand is planted while its diagonal foot is (left hand - right foot)
                ModelPart[] handParts = {model.leftHand, model.rightHand};
                boolean[] planted = {!left, left};
                for (int k = 0; k < 2; k++) {
                    double hz = rex.z + -world(handParts[k])[2] / 16.0 * sc;
                    if (System.getProperty("dbg") != null && t > 200 && t < 230 && k == 0) {
                        float[] w = world(handParts[k]); float[] tg = poser.lastTargetL;
                        System.out.printf("t%d planted=%b wrist y%.2f z%.2f target y%.2f z%.2f%n", t, planted[k], w[1], w[2], tg[1], tg[2]);
                        float[] sh = world(model.leftUpperArm); System.out.printf("    shoulder y%.2f z%.2f%n", sh[1], sh[2]);
                    }
                    if (t > 140) {
                        if (planted[k] && prevPlanted[k] && !Double.isNaN(prevHand[k])) {
                            handSlip += hz - prevHand[k];
                            hn++;
                            float low = lowestPoint(handParts[k]);
                            lowest = Math.min(lowest, low);
                            highest = Math.max(highest, low);
                        }
                    }
                    prevHand[k] = hz;
                    prevPlanted[k] = planted[k];
                }
            }
        }
        double perTick = slip / Math.max(1, n);
        double pct = perTick / speed * 100.0;
        double cadence = steps / (119.0 / 20.0);
        System.out.printf("  speed %.2f b/t: planted foot drifts %+.3f b/t (%+.0f %% of ground speed), %.1f steps/s%n",
                speed, perTick, pct, cadence);
        boolean ok = Math.abs(pct) <= 25.0;
        if (hatchling) {
            double hPer = handSlip / Math.max(1, hn);
            double hPct = hPer / speed * 100.0;
            // ground = 24 (model y, down); the planted hand's lowest point: above it is hovering, below it sunk in
            System.out.printf("    planted hand drifts %+.3f b/t (%+.0f %%), its lowest point %.2f..%.2f px from the ground (+ = above)%n",
                    hPer, hPct, 24.0F - highest, 24.0F - lowest);
            ok &= Math.abs(hPct) <= 25.0 && 24.0F - highest >= -1.0F && 24.0F - lowest <= 2.0F;
        }
        return ok;
    }

    /** The lowest point (largest model y) of a part's cubes and everything below it. */
    static float lowestPoint(ModelPart p) {
        float low = -Float.MAX_VALUE;
        List<ModelPart> all = new ArrayList<>();
        collect(p, all);
        for (ModelPart q : all) {
            double[][] m = matrix(q);
            for (float[] c : q.cubes) {
                for (int i = 0; i < 8; i++) {
                    double x = c[0] + ((i & 1) != 0 ? c[3] : 0), y = c[1] + ((i & 2) != 0 ? c[4] : 0), z = c[2] + ((i & 4) != 0 ? c[5] : 0);
                    double wy = m[1][0] * x + m[1][1] * y + m[1][2] * z + m[1][3];
                    low = (float) Math.max(low, wy);
                }
            }
        }
        return low;
    }

    static void collect(ModelPart p, List<ModelPart> out) {
        out.add(p);
        for (ModelPart c : p.children.values()) collect(c, out);
    }

    static void link(ModelPart p) {
        for (ModelPart c : p.children.values()) {
            parent.put(c, p);
            link(c);
        }
    }

    /** Pivot of the part in model space (pixels), composing every ancestor's translate + ZYX rotation + scale. */
    static float[] world(ModelPart part) {
        double[][] m = matrix(part);
        return new float[] {(float) m[0][3], (float) m[1][3], (float) m[2][3]};
    }

    static double[][] matrix(ModelPart part) {
        List<ModelPart> chain = new ArrayList<>();
        for (ModelPart p = part; p != null; p = parent.get(p)) chain.add(0, p);
        double[][] m = identity();
        for (ModelPart p : chain) {
            m = mul(m, translate(p.x, p.y, p.z));
            m = mul(m, rotZ(p.zRot));
            m = mul(m, rotY(p.yRot));
            m = mul(m, rotX(p.xRot));
            m = mul(m, scale(p.xScale, p.yScale, p.zScale));
        }
        return m;
    }

    static double[][] identity() { return new double[][] {{1, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}}; }
    static double[][] translate(double x, double y, double z) { double[][] m = identity(); m[0][3] = x; m[1][3] = y; m[2][3] = z; return m; }
    static double[][] scale(double x, double y, double z) { double[][] m = identity(); m[0][0] = x; m[1][1] = y; m[2][2] = z; return m; }
    static double[][] rotX(double a) { double c = Math.cos(a), s = Math.sin(a); return new double[][] {{1, 0, 0, 0}, {0, c, -s, 0}, {0, s, c, 0}, {0, 0, 0, 1}}; }
    static double[][] rotY(double a) { double c = Math.cos(a), s = Math.sin(a); return new double[][] {{c, 0, s, 0}, {0, 1, 0, 0}, {-s, 0, c, 0}, {0, 0, 0, 1}}; }
    static double[][] rotZ(double a) { double c = Math.cos(a), s = Math.sin(a); return new double[][] {{c, -s, 0, 0}, {s, c, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}}; }
    static double[][] mul(double[][] a, double[][] b) {
        double[][] r = new double[4][4];
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) for (int k = 0; k < 4; k++) r[i][j] += a[i][k] * b[k][j];
        return r;
    }
}
