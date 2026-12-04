package harness;

import com.prehistoricreborn.client.model.CearadactylusModel;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.geom.ModelPart;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Foot-slide check: walks the real model + animation state at each gait speed and measures how far the planted
 * (lowest) foot moves over the ground in world space. 0 % = perfectly planted; > 100 % = the legs are far too slow
 * for the ground speed (the feet skate forward), negative = too fast (they moonwalk).
 */
public class CearaSlipTest {
    static final Map<ModelPart, ModelPart> parent = new IdentityHashMap<>();

    public static void main(String[] args) {
        boolean ok = true;
        for (float speed : new float[] {0.07F, 0.13F, 0.22F, 0.33F, 0.42F}) {
            IndominusRex rex = new IndominusRex(); rex.knuckle = true;
            if (speed == 0.07F) rex.stalking = true;
            if (speed == 0.42F) rex.charging = true;
            CearadactylusModel<IndominusRex> model = new CearadactylusModel<>(CearadactylusModel.createBodyLayer().bakeRoot());
            parent.clear();
            link(model.root());
            float sc = rex.sizeScale();
            double slip = 0;
            int n = 0;
            double prevFoot = Double.NaN;
            boolean prevLeft = true;
            int steps = 0;
            for (int t = 0; t < 220; t++) {
                rex.xo = rex.x; rex.zo = rex.z; rex.yo = rex.y; rex.yBodyRotO = rex.yBodyRot;
                rex.z += speed;
                rex.tickCount++;
                rex.updateAnimations();
                rex.getAnimState().tick();
                model.setupAnim(rex, 0, 0, rex.tickCount, 0, 0);
                float[] l = world(model.leftFoot);
                float[] r = world(model.rightFoot);
                boolean left = l[1] > r[1];                       // model y grows downwards: lower foot = planted
                double foot = rex.z + (left ? -l[2] : -r[2]) / 16.0 * sc;
                if (t > 120) {
                    if (left == prevLeft && !Double.isNaN(prevFoot)) {
                        slip += foot - prevFoot;
                        n++;
                    } else {
                        steps++;
                    }
                }
                prevFoot = foot;
                prevLeft = left;
            }
            double perTick = slip / Math.max(1, n);
            double pct = perTick / speed * 100.0;
            double cadence = steps / (99.0 / 20.0);
            System.out.printf("speed %.2f b/t: planted foot drifts %+.3f b/t (%+.0f %% of ground speed), %.1f steps/s%n",
                    speed, perTick, pct, cadence);
            if (Math.abs(pct) > 25.0) ok = false;
        }
        System.out.println(ok ? "FEET STAY PLANTED" : "FOOT SLIDING TOO HIGH");
        if (!ok) System.exit(1);
    }

    static void link(ModelPart p) {
        for (ModelPart c : p.children.values()) {
            parent.put(c, p);
            link(c);
        }
    }

    /** Pivot of the part in model space (pixels), composing every ancestor's translate + ZYX rotation + scale. */
    static float[] world(ModelPart part) {
        java.util.List<ModelPart> chain = new java.util.ArrayList<>();
        for (ModelPart p = part; p != null; p = parent.get(p)) chain.add(0, p);
        double[][] m = identity();
        for (ModelPart p : chain) {
            m = mul(m, translate(p.x, p.y, p.z));
            m = mul(m, rotZ(p.zRot));
            m = mul(m, rotY(p.yRot));
            m = mul(m, rotX(p.xRot));
            m = mul(m, scale(p.xScale, p.yScale, p.zScale));
        }
        return new float[] {(float) m[0][3], (float) m[1][3], (float) m[2][3]};
    }

    /** A point given in the part's own space (model px), in model space. */
    static float[] worldAt(ModelPart part, float px, float py, float pz) {
        java.util.List<ModelPart> chain = new java.util.ArrayList<>();
        for (ModelPart p = part; p != null; p = parent.get(p)) chain.add(0, p);
        double[][] m = identity();
        for (ModelPart p : chain) {
            m = mul(m, translate(p.x, p.y, p.z));
            m = mul(m, rotZ(p.zRot));
            m = mul(m, rotY(p.yRot));
            m = mul(m, rotX(p.xRot));
            m = mul(m, scale(p.xScale, p.yScale, p.zScale));
        }
        double[] v = {px, py, pz, 1};
        float[] r = new float[3];
        for (int i = 0; i < 3; i++) r[i] = (float) (m[i][0] * v[0] + m[i][1] * v[1] + m[i][2] * v[2] + m[i][3]);
        return r;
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
