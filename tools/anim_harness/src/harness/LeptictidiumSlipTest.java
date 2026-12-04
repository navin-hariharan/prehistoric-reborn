package harness;

import com.prehistoricreborn.client.model.LeptictidiumModel;
import com.prehistoricreborn.client.model.LeptictidiumPoser;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.geom.ModelPart;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Foot-slide check: walks the real model + animation state at each gait speed and measures how far the planted foot
 * moves over the ground in world space. 0 % = perfectly planted; > 100 % = the legs are far too slow for the ground speed
 * (the feet skate forward), negative = too fast (they moonwalk). LeptictidiumPoser runs on top, as in game. First the
 * shared gait speeds (the stand-in at the rig's reference scale), then the Leptictidium at its own scale and real speeds:
 * on all fours (the lower foot is the planted one), and the hop - both feet move together and the body flies between
 * touch-downs, so a foot counts as planted only while it is down on the ground (within half a pixel of the lowest it
 * gets): the planted feet must not skate, and the body must really leave the ground in the hop.
 */
public class LeptictidiumSlipTest {
    static final Map<ModelPart, ModelPart> parent = new IdentityHashMap<>();

    public static void main(String[] args) {
        boolean ok = true;
        for (float speed : new float[] {0.07F, 0.13F, 0.22F, 0.33F, 0.38F}) ok &= run(speed, false, new IndominusRex());
        IndominusRex tiny;
        for (float speed : new float[] {0.04F, 0.063F, 0.106F, 0.158F, 0.2F}) {
            tiny = new IndominusRex() {
                @Override
                public float sizeScale() {
                    return 0.048F;
                }
            };
            ok &= run(speed, true, tiny);
        }
        System.out.println(ok ? "FEET STAY PLANTED" : "FOOT SLIDING TOO HIGH");
        if (!ok) System.exit(1);
    }

    static boolean run(float speed, boolean own, IndominusRex rex) {
        if (!own && speed == 0.07F) rex.stalking = true;
        if (!own && speed == 0.38F) rex.charging = true;
        LeptictidiumModel<IndominusRex> model = new LeptictidiumModel<>(LeptictidiumModel.createBodyLayer().bakeRoot());
        LeptictidiumPoser poser = new LeptictidiumPoser(model);
        parent.clear();
        link(model.root());
        float sc = rex.sizeScale();
        int N = 220, S = 6;                                     // 6 render frames a tick (a hop's touch-down is short)
        int F = N * S;
        float[][] lf = new float[F][], rf = new float[F][];
        float[] hipsY = new float[F];
        double[] zs = new double[F];
        float hopW = 0;
        float hopPhase = 0, hopPhaseO = 0, ground = 0, groundO = 0;
        for (int t = 0; t < N; t++) {
            rex.xo = rex.x; rex.zo = rex.z; rex.yo = rex.y; rex.yBodyRotO = rex.yBodyRot;
            rex.z += speed;
            rex.tickCount++;
            rex.updateAnimations();
            rex.getAnimState().tick();
            groundO = ground;
            ground += (speed - ground) * com.prehistoricreborn.entity.anim.LeptictidiumHop.EASE;
            hopPhaseO = hopPhase;
            hopPhase += speed / com.prehistoricreborn.entity.anim.LeptictidiumHop.length(ground);
            for (int k = 0; k < S; k++) {
                float pt = k / (float) S;
                int i = t * S + k;
                // (as in game: a frame between the last tick and this one, pt = ageInTicks - tickCount)
                model.setupAnim(rex, 0, 0, rex.tickCount + pt, 0, 0);
                poser.pose(rex.getAnimState(), pt, 0.0F, 0.0F, 0.0F, own ? hopPhaseO + (hopPhase - hopPhaseO) * pt : 0.0F,
                        own ? groundO + (ground - groundO) * pt : 0.0F, rex.tickCount + pt);
                lf[i] = world(model.leftFoot);
                rf[i] = world(model.rightFoot);
                hipsY[i] = world(model.hips)[1];
                zs[i] = rex.zo + (rex.z - rex.zo) * pt;
            }
            if (t > 120 && own) hopW = Math.max(hopW, com.prehistoricreborn.entity.anim.LeptictidiumHop.weight(ground));
        }
        boolean hop = hopW > 0.5F;
        int first = 121 * S;
        // the ground: the lowest the feet get (model y grows downwards)
        float groundY = -1e9F;
        for (int i = first; i < F; i++) groundY = Math.max(groundY, Math.max(lf[i][1], rf[i][1]));
        double slip = 0;
        int n = 0, steps = 0, air = 0;
        double prevFoot = Double.NaN;
        boolean prevLeft = true;
        float hipLow = 1e9F, hipHigh = -1e9F;
        for (int i = first; i < F; i++) {
            boolean left = lf[i][1] > rf[i][1];
            float[] f = left ? lf[i] : rf[i];
            boolean down = !hop || f[1] > groundY - 0.5F;
            double foot = zs[i] + (-f[2]) / 16.0 * sc;
            hipLow = Math.min(hipLow, hipsY[i]);
            hipHigh = Math.max(hipHigh, hipsY[i]);
            if (!down) {
                air++;
                if (!Double.isNaN(prevFoot)) steps++;
                prevFoot = Double.NaN;
                continue;
            }
            if (left == prevLeft && !Double.isNaN(prevFoot)) {
                slip += foot - prevFoot;
                n++;
            } else if (!hop) {
                steps++;
            }
            prevFoot = foot;
            prevLeft = left;
        }
        double perTick = slip / Math.max(1, n) * S;
        double pct = perTick / speed * 100.0;
        double cadence = steps / ((N - 121) / 20.0);
        System.out.printf("%s speed %.3f b/t%s: planted foot drifts %+.4f b/t (%+.0f %% of ground speed), %.1f %s/s%s%n",
                own ? "Leptictidium" : "rig", speed, own ? (hop ? " [HOP]" : " [on all fours]") : "", perTick, pct, cadence,
                hop ? "touch-downs" : "steps", hop ? String.format(", feet down %d%% of the time (%d frames), the hips rise %.1f px",
                        100 - air * 100 / (F - first), n, hipHigh - hipLow) : "");
        boolean ok = Math.abs(pct) <= 25.0 && n > 10;
        if (hop && air < (F - first) / 3) {
            System.out.println("  BAD: the hop never leaves the ground");
            ok = false;
        }
        return ok;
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
