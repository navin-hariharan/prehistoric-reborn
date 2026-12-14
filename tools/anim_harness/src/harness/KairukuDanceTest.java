package harness;

import com.prehistoricreborn.client.model.KairukuDance;
import com.prehistoricreborn.client.model.KairukuModel;
import com.prehistoricreborn.client.model.KairukuPoser;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.model.geom.ModelPart;

import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The Kairuku's jukebox dance against its reference (tools/anim_reference/kairuku_dance.py measured the reference
 * video and wrote what the posed bird must show into kairuku_dance_expect.txt). The REAL KairukuModel and KairukuPoser,
 * posed at every key and between them, the flippers followed through the rig's own transforms (translate, then
 * Rz * Ry * Rx, then scale, part by part - as ModelPart#translateAndRotate):
 * <ol>
 *   <li>seen from the front, each flipper's swing and curl at every key are the reference's (within 1 degree) - the
 *       left flipper's half a figure after the right's;</li>
 *   <li>the flipper stays in the plane of its swing (turned on its long axis, its bends must not tip it forward or
 *       back) and shows its flat face to the front;</li>
 *   <li>nothing else moves: the head, neck, bill and feet hold their pose through the whole dance;</li>
 *   <li>fluid: no joint jumps from one moment to the next anywhere round the loop, the seam included, and none moves
 *       faster than MAX_SPEED;</li>
 *   <li>the dance's clock neither drifts nor jumps however old the world, and posing it allocates nothing.</li>
 * </ol>
 */
public class KairukuDanceTest {
    static final float DEG = (float) (180.0 / Math.PI);
    /** The flipper's segments (KairukuModel): upper 17, forearm 15, hand 14.25 px; the reference's middle: 55 % along. */
    static final float UPPER = 17.0F, FORE = 15.0F, HAND = 14.25F, MID = 0.55F * (UPPER + FORE + HAND);
    static final float TOL = 1.0F, MAX_SPEED = 40.0F;      // degrees; degrees per tick
    static int fails;

    public static void main(String[] a) throws Exception {
        KairukuModel<IndominusRex> model = new KairukuModel<>(KairukuModel.createBodyLayer().bakeRoot());
        KairukuPoser poser = new KairukuPoser(model);
        IndominusRex rex = new IndominusRex();
        rex.tickCount = 100;
        List<String> lines = Files.readAllLines(Path.of("../anim_reference/kairuku_dance_expect.txt"));
        float[][] expect = lines.stream().filter(l -> !l.startsWith("#")).map(l -> l.trim().split(" "))
                .map(p -> new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2])}).toArray(float[][]::new);
        int keys = expect.length;
        System.out.println("reference keys: " + keys + " per figure (" + KairukuDance.FIGURE_TICKS + " ticks), loop of "
                + KairukuDance.LOOP + " figures");

        // ---- 1-3: every key, both flippers
        float worst = 0, worstPlane = 0, leastFace = 1;
        float[] still0 = null;
        for (int k = 0; k < keys; k++) {
            float fig = k / (float) keys;
            // (in the figure where the slow squash is least: the reference's angles were taken off its frames as one)
            pose(model, poser, rex, (fig + (fig < 0.5F ? 0 : KairukuDance.LOOP - 1)) / KairukuDance.LOOP);
            for (int s = 0; s < 2; s++) {
                boolean left = s == 0;
                int ek = left ? (k + keys / 2) % keys : k;                   // (the left: half a figure behind)
                float[] m = flipper(model, left);
                float dr = Math.abs(m[0] - expect[ek][0]), dt = Math.abs(m[1] - expect[ek][1]);
                worst = Math.max(worst, Math.max(dr, dt));
                worstPlane = Math.max(worstPlane, Math.abs(m[2]));
                leastFace = Math.min(leastFace, m[3]);
                if ((dr > TOL || dt > TOL) && fails++ < 12)
                    System.out.printf("FAIL key %d %s flipper: swing %.1f (reference %.1f), curl %.1f (reference %.1f)%n",
                            k, left ? "left" : "right", m[0], expect[ek][0], m[1], expect[ek][1]);
            }
            float[] still = still(model);
            if (still0 == null) still0 = still;
            for (int i = 0; i < still.length; i++)
                if (Math.abs(still[i] - still0[i]) > 1e-4F && fails++ < 12)
                    System.out.println("FAIL the head, bill or feet move with the dance (key " + k + ", value " + i + ")");
        }
        System.out.printf("fidelity: every key within %.2f deg of the reference (both flippers)%n", worst);
        System.out.printf("plane: the flippers tip out of their swing's plane by at most %.2f deg; their flat faces show "
                + "to the front at least %.0f %%%n", worstPlane, leastFace * 100);
        if (worstPlane > 3.0F && fails++ < 12) System.out.println("FAIL a bend tips the flipper forward or back");
        if (leastFace < 0.75F && fails++ < 12) System.out.println("FAIL the flipper turns its edge to the front");

        // ---- 4: fluid - 4000 moments round the whole loop, the seam included
        int n = 4000;
        float dtTicks = KairukuDance.FIGURE_TICKS * KairukuDance.LOOP / n;
        float[] prev = null, first = null;
        float maxStep = 0, maxSpeed = 0;
        for (int i = 0; i <= n; i++) {
            pose(model, poser, rex, (i % n) / (float) n);
            float[] j = joints(model);
            if (first == null) first = j;
            if (prev != null) for (int q = 0; q < j.length; q++) {
                float d = Math.abs(j[q] - prev[q]) * DEG;
                maxStep = Math.max(maxStep, d);
                maxSpeed = Math.max(maxSpeed, d / dtTicks);
            }
            prev = j;
        }
        float seam = 0;
        for (int q = 0; q < first.length; q++) seam = Math.max(seam, Math.abs(prev[q] - first[q]) * DEG);
        System.out.printf("fluid: the largest change between moments %.3f ticks apart is %.2f deg (the fastest joint %.1f "
                + "deg/tick); round the loop's seam %.4f deg%n", dtTicks, maxStep, maxSpeed, seam);
        if ((maxSpeed > MAX_SPEED || seam > 1e-3F) && fails++ < 12) System.out.println("FAIL a jolt in the dance");

        // ---- 5: the clock, and no allocation
        float drift = 0;
        for (long t : new long[]{0L, 24000L, 1_000_000L, 72_000_000L, 4_000_000_000L}) {
            float x = KairukuDance.loopPhase(t, 0.999F), y = KairukuDance.loopPhase(t + 1, 0.0F);
            float d = Math.abs(y - x); drift = Math.max(drift, Math.min(d, 1 - d));
        }
        System.out.printf("clock: a 0.001-tick step changes the loop's phase by at most %.6f, at any world age%n", drift);
        if (drift > 1e-4F && fails++ < 12) System.out.println("FAIL the dance's clock jumps in an old world");
        com.sun.management.ThreadMXBean mx = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        float sink = 0;
        for (int i = 0; i < 20000; i++) sink += sampleAll(i / 20000.0F);                    // (warmed up)
        long before = mx.getThreadAllocatedBytes(Thread.currentThread().getId());
        for (int i = 0; i < 200000; i++) sink += sampleAll(i / 200000.0F);
        long bytes = mx.getThreadAllocatedBytes(Thread.currentThread().getId()) - before;
        System.out.println("allocation: " + bytes + " bytes over 200000 samples of the dance" + (sink == 1234.5F ? "" : ""));
        if (bytes > 4096 && fails++ < 12) System.out.println("FAIL sampling the dance allocates");

        System.out.println(fails == 0 ? "DANCE MATCHES ITS REFERENCE" : "DANCE TEST FAILED: " + fails);
        if (fails > 0) System.exit(1);
    }

    static float sampleAll(float loop) {
        float f = KairukuDance.figure(loop);
        return KairukuDance.upper(f) + KairukuDance.forearm(f) + KairukuDance.hand(f) + KairukuDance.lean(f) + KairukuDance.squash(loop);
    }

    static void pose(KairukuModel<IndominusRex> model, KairukuPoser poser, IndominusRex rex, float loop) {
        model.setupAnim(rex, 0, 0, rex.tickCount + 0.5F, 0, 0);
        poser.pose(rex.getAnimState(), 0.5F, 0, 0, 0, 0, 0, 0, rex.tickCount + 0.5F, 1.0F, loop);
    }

    static float[] joints(KairukuModel<IndominusRex> m) {
        ModelPart[] p = {m.leftUpperArm, m.leftForearm, m.leftHand, m.rightUpperArm, m.rightForearm, m.rightHand, m.body};
        float[] v = new float[p.length * 3];
        for (int i = 0; i < p.length; i++) { v[3 * i] = p[i].xRot; v[3 * i + 1] = p[i].yRot; v[3 * i + 2] = p[i].zRot; }
        return v;
    }

    static float[] still(KairukuModel<IndominusRex> m) {
        ModelPart[] p = {m.neck1, m.neck2, m.neck3, m.head, m.jaw, m.leftFoot, m.rightFoot, m.leftThigh, m.rightThigh, m.hips};
        float[] v = new float[p.length * 4];
        for (int i = 0; i < p.length; i++) { v[4 * i] = p[i].xRot; v[4 * i + 1] = p[i].yRot; v[4 * i + 2] = p[i].zRot; v[4 * i + 3] = p[i].y; }
        return v;
    }

    /**
     * One flipper seen from the front: {swing, curl, tip out of plane, face}: the angles (degrees from straight down,
     * + = out from the side) of shoulder -> its middle and middle -> tip, as the reference was measured; how far the
     * tip leaves the plane of the swing (degrees); how squarely the hand's flat face looks to the front (0..1).
     */
    static float[] flipper(KairukuModel<IndominusRex> m, boolean left) {
        ModelPart root = m.root().getChild("root");
        ModelPart[] chain = {root, m.hips, m.body, left ? m.leftUpperArm : m.rightUpperArm, left ? m.leftForearm : m.rightForearm,
                left ? m.leftHand : m.rightHand};
        double[][] w = identity(), atUpper = null, atFore = null, atHand = null;
        for (int i = 0; i < chain.length; i++) {
            w = mul(w, local(chain[i]));
            if (i == 3) atUpper = w; else if (i == 4) atFore = w; else if (i == 5) atHand = w;
        }
        double[] s = point(atUpper, 0, 0, 0), mid = point(atFore, 0, MID - UPPER, 0), tip = point(atHand, 0, HAND, 0);
        double out = left ? 1 : -1;                                          // (out from the side: +x left, -x right)
        float swing = (float) Math.toDegrees(Math.atan2(out * (mid[0] - s[0]), mid[1] - s[1]));
        float curl = (float) Math.toDegrees(Math.atan2(out * (tip[0] - mid[0]), tip[1] - mid[1]));
        double len = Math.hypot(Math.hypot(tip[0] - s[0], tip[1] - s[1]), tip[2] - s[2]);
        float plane = (float) Math.toDegrees(Math.asin((tip[2] - s[2]) / len));
        float face = (float) Math.abs(atHand[2][0]);                         // (the hand's flat-face normal, local x, along z)
        return new float[]{swing, curl, plane, face};
    }

    static double[][] local(ModelPart p) {
        double cx = Math.cos(p.xRot), sx = Math.sin(p.xRot), cy = Math.cos(p.yRot), sy = Math.sin(p.yRot), cz = Math.cos(p.zRot), sz = Math.sin(p.zRot);
        double[][] rz = {{cz, -sz, 0, 0}, {sz, cz, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}};
        double[][] ry = {{cy, 0, sy, 0}, {0, 1, 0, 0}, {-sy, 0, cy, 0}, {0, 0, 0, 1}};
        double[][] rx = {{1, 0, 0, 0}, {0, cx, -sx, 0}, {0, sx, cx, 0}, {0, 0, 0, 1}};
        double[][] t = {{1, 0, 0, p.x}, {0, 1, 0, p.y}, {0, 0, 1, p.z}, {0, 0, 0, 1}};
        double[][] sc = {{p.xScale, 0, 0, 0}, {0, p.yScale, 0, 0}, {0, 0, p.zScale, 0}, {0, 0, 0, 1}};
        return mul(mul(mul(mul(t, rz), ry), rx), sc);
    }

    static double[][] identity() { return new double[][]{{1, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}}; }

    static double[][] mul(double[][] a, double[][] b) {
        double[][] c = new double[4][4];
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) for (int k = 0; k < 4; k++) c[i][j] += a[i][k] * b[k][j];
        return c;
    }

    static double[] point(double[][] m, double x, double y, double z) {
        return new double[]{m[0][0] * x + m[0][1] * y + m[0][2] * z + m[0][3], m[1][0] * x + m[1][1] * y + m[1][2] * z + m[1][3],
                m[2][0] * x + m[2][1] * y + m[2][2] * z + m[2][3]};
    }
}
