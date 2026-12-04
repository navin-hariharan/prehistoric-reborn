package harness;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.marine.MarinePhase;
import com.prehistoricreborn.entity.marine.SwimAnim;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.io.BufferedReader;
import java.io.FileReader;
import java.lang.reflect.Method;
import java.util.*;

/**
 * EYES OPEN: every animal's REAL model, awake, idle / walking / running / swimming for 60 s of game time each (3 render
 * frames per tick, the real IndominusAnimState: its blink clock), and per frame how much of each eye its upper eyelid
 * covers - the eyelid cube's corners carried into the eye cube's frame through the posed part hierarchy (the same
 * translate / rotate ZYX / scale the game applies), the overlap of the lid with the eye's outer face, counted only where
 * the lid is drawn and reaches out over that face. A frame where a lid covers half an eye or more counts as closed.
 * An awake animal blinks (a 0.3 s blink every few seconds: ~5 % of the time) and must not be closed more than LIMIT of
 * any scenario; at rest (no blink) its lids must leave most of each eye open (REST_LIMIT); asleep they must shut
 * (SHUT_MIN of each eye covered: a lid that cannot reach over its eye never blinks either).
 * The eye boxes come from the geometry (out/eyes.txt, written by tools/anim_harness/eye_boxes.py from every
 * tools/model_generator/geometry_*.py: the cubes painted "eye").
 * usage: java -cp out harness.EyeTest [out/eyes.txt] [-v]   (-v: every animal's numbers, not only the failures)
 */
public class EyeTest {
    static final float LIMIT = 0.06F;        // the most of the time an awake animal's eye may be shut (blinks)
    static final float REST_LIMIT = 0.25F;   // the most of an eye its open lid may cover
    static final int TICKS = 1200;           // 60 s
    static final float SHUT_MIN = 0.8F;      // asleep, each eye at least this much covered
    /** The animals with no eyelids to shut (a fish). */
    static final Set<String> NO_LIDS = Set.of("DunkleosteusModel");

    /** The test double plus a swimmer's state (the marine rig reads it; the others ignore it). */
    static final class Stub extends IndominusRex implements SwimAnim.Holder {
        final SwimAnim swim = new SwimAnim();
        public SwimAnim swimAnim() { return this.swim; }
    }

    record Eye(String part, float[] box) { }

    public static void main(String[] args) throws Exception {
        String file = args.length > 0 && !args[0].startsWith("-") ? args[0] : "out/eyes.txt";
        boolean verbose = Arrays.asList(args).contains("-v");
        Map<String, List<Eye>> eyes = new TreeMap<>();
        try (BufferedReader r = new BufferedReader(new FileReader(file))) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] t = line.trim().split("\\s+");
                if (t.length < 9 || t[0].startsWith("#")) continue;
                float[] b = new float[6];
                for (int i = 0; i < 6; i++) b[i] = Float.parseFloat(t[3 + i]);
                eyes.computeIfAbsent(t[0], k -> new ArrayList<>()).add(new Eye(t[2], b));
            }
        }
        String[] scen = {"idle", "walk", "run", "swim", "alert_walk", "baby_walk"};
        System.out.printf("%-26s %s   (each: %% of frames an eye is shut / mean %% of the eye covered; rest = covered with no blink)%n", "model", String.join("       ", scen));
        int fails = 0, n = 0;
        float worst = 0; String worstWhere = "";
        for (Map.Entry<String, List<Eye>> e : eyes.entrySet()) {
            n++;
            StringBuilder row = new StringBuilder(String.format("%-26s", e.getKey()));
            List<String> bad = new ArrayList<>();
            float restCov = -1;
            for (String s : scen) {
                float[] res = measure(e.getKey(), e.getValue(), s);
                if (res == null) { row.append("     n/a     "); continue; }
                row.append(String.format(" %5.1f/%4.0f%%", res[0] * 100, res[1] * 100));
                if (s.equals("idle")) restCov = res[2];
                if (res[0] > worst) { worst = res[0]; worstWhere = e.getKey() + " " + s; }
                if (res[0] > LIMIT) bad.add(String.format("%s shut %.1f%%", s, res[0] * 100));
            }
            row.append(String.format("  rest %3.0f%%", restCov * 100));
            if (restCov > REST_LIMIT) bad.add(String.format("open lid covers %.0f%% of the eye", restCov * 100));
            float asleep = measure(e.getKey(), e.getValue(), "sleep")[3];
            boolean lidless = NO_LIDS.contains(e.getKey());
            row.append(String.format("  asleep %3.0f%%", asleep * 100)).append(lidless ? " (no eyelids)" : "");
            if (!lidless && asleep < SHUT_MIN) bad.add(String.format("asleep, the lids cover only %.0f%% of an eye", asleep * 100));
            if (!bad.isEmpty()) { fails++; row.append("  FAIL: ").append(String.join(", ", bad)); }
            if (verbose || !bad.isEmpty()) System.out.println(row);
        }
        System.out.printf("eye check: %d models, %d failing (awake: shut <= %.0f%% of the frames, open lid <= %.0f%% of the eye; asleep: >= %.0f%% shut); most shut awake %.1f%% (%s)%n",
                n, fails, LIMIT * 100, REST_LIMIT * 100, SHUT_MIN * 100, worst * 100, worstWhere);
        if (n < 92) { System.out.println("FAIL: expected every animal (92), got " + n); System.exit(1); }
        if (fails > 0) System.exit(1);
    }

    /** {shut fraction, mean coverage, coverage at rest (no blink, first frame), the less covered eye at the end} over both eyes. */
    @SuppressWarnings("unchecked")
    static float[] measure(String cls, List<Eye> eyeList, String scen) throws Exception {
        Class<?> c = Class.forName("com.prehistoricreborn.client.model." + cls);
        Object layer = c.getMethod("createBodyLayer").invoke(null);
        ModelPart root = (ModelPart) layer.getClass().getMethod("bakeRoot").invoke(layer);
        HierarchicalModel<IndominusRex> model = (HierarchicalModel<IndominusRex>) c.getConstructor(ModelPart.class).newInstance(root);
        Method setup = null;
        for (Method m : c.getMethods()) if (m.getName().equals("setupAnim") && m.getParameterCount() == 6) setup = m;
        boolean marine = model instanceof com.prehistoricreborn.client.model.MosasaurusModel
                || cls.equals("DunkleosteusModel") || cls.equals("LivyatanModel") || cls.equals("MosasaurusModel");
        // the parts and their parents
        Map<ModelPart, ModelPart> parent = new IdentityHashMap<>();
        Map<String, ModelPart> byName = new HashMap<>();
        Deque<ModelPart> st = new ArrayDeque<>(); st.push(model.root());
        while (!st.isEmpty()) {
            ModelPart p = st.pop();
            byName.putIfAbsent(p.name, p);
            for (ModelPart ch : p.children.values()) { parent.put(ch, p); st.push(ch); }
        }
        ModelPart lidL = byName.get("eyelidL"), lidR = byName.get("eyelidR"), head = byName.get("head");
        // per side the biggest eye cube (its outer face: area y*z)
        Eye[] side = new Eye[2];
        for (Eye ey : eyeList) {
            ModelPart ep = byName.get(ey.part);
            float[] ctr = apply(rel(head, ep, parent), ey.box[0] + ey.box[3] / 2, ey.box[1] + ey.box[4] / 2, ey.box[2] + ey.box[5] / 2);
            int k = ctr[0] > 0 ? 0 : 1;
            if (side[k] == null || ey.box[4] * ey.box[5] > side[k].box[4] * side[k].box[5]) side[k] = ey;
        }
        // the posers that redraw the lids every frame, as their renderers run them after setupAnim
        com.prehistoricreborn.client.model.LeaellynasauraPoser leaellyn = model instanceof com.prehistoricreborn.client.model.LeaellynasauraModel<?> lm
                ? new com.prehistoricreborn.client.model.LeaellynasauraPoser(lm) : null;
        Stub rex = new Stub();
        float speed = 0; rex.state = IndominusState.IDLE;
        switch (scen) {
            case "idle" -> { }
            case "walk" -> speed = 0.13F;
            case "run" -> speed = 0.33F;
            case "swim" -> { rex.water = true; rex.fluid = 3.0; rex.ground = false; rex.under = true; rex.depth = 1F; speed = 0.08F; }
            case "alert_walk" -> { rex.alert = 0.8F; rex.state = IndominusState.ALERT; speed = 0.13F; }
            case "baby_walk" -> { rex.baby = true; speed = 0.06F; }
            case "sleep" -> rex.state = IndominusState.SLEEP;
        }
        if (marine) { rex.water = true; rex.fluid = 3.0; rex.ground = false; rex.under = true; rex.depth = 1F; }
        int shut = 0, frames = 0; double cov = 0; float rest = -1, asleep = 1;
        int ticks = scen.equals("sleep") ? 200 : TICKS;
        for (int t = 0; t < ticks; t++) {
            rex.xo = rex.x; rex.yo = rex.y; rex.zo = rex.z; rex.yBodyRotO = rex.yBodyRot;
            rex.z += speed;
            rex.tickCount++;
            rex.updateAnimations();
            rex.getAnimState().setLegHeights(0, 0);
            rex.getAnimState().tick();
            if (marine) rex.swim.tick(rex.x - rex.xo, rex.y - rex.yo, rex.z - rex.zo, rex.yBodyRot, 0F, rex.sizeScale(), true, false, true, MarinePhase.NONE);
            for (int f = 0; f < 3; f++) {
                setup.invoke(model, rex, 0F, 0F, rex.tickCount + f / 3.0F, 0F, 0F);
                if (leaellyn != null) leaellyn.pose(rex.getAnimState().stateWeight(IndominusState.REST, f / 3.0F),
                        rex.getAnimState().stateWeight(IndominusState.SLEEP, f / 3.0F), 1.0F);
                if (t < 40) continue;                     // settling into the gait
                float worstEye = 0, leastEye = 1;
                for (int k = 0; k < 2; k++) {
                    if (side[k] == null) continue;
                    ModelPart lid = k == 0 ? lidL : lidR;
                    float cv = coverage(side[k], byName.get(side[k].part), lid, k == 0 ? 1 : -1, parent);
                    cov += cv;
                    worstEye = Math.max(worstEye, cv);
                    leastEye = Math.min(leastEye, cv);
                }
                if (t == ticks - 1) asleep = leastEye;
                if (rest < 0 && rex.getAnimState().blink(f / 3.0F) == 0F) rest = worstEye;
                if (worstEye >= 0.5F) shut++;
                frames++;
            }
        }
        return new float[]{shut / (float) frames, (float) (cov / (frames * 2)), Math.max(rest, 0), asleep};
    }

    /** How much of the eye's outer face the lid covers, 0..1. */
    static float coverage(Eye eye, ModelPart ep, ModelPart lid, int s, Map<ModelPart, ModelPart> parent) {
        if (!drawn(lid, parent)) return 0;
        float[] M = rel(ep, lid, parent);
        float[] b = eye.box;
        float ex0 = b[0], ex1 = b[0] + b[3], ey0 = b[1], ey1 = b[1] + b[4], ez0 = b[2], ez1 = b[2] + b[5];
        float best = 0;
        for (float[] lb : lid.cubes) {
            float x0 = 1e9F, x1 = -1e9F, y0 = 1e9F, y1 = -1e9F, z0 = 1e9F, z1 = -1e9F;
            for (int i = 0; i < 8; i++) {
                float[] v = apply(M, lb[0] + ((i & 1) != 0 ? lb[3] : 0), lb[1] + ((i & 2) != 0 ? lb[4] : 0), lb[2] + ((i & 4) != 0 ? lb[5] : 0));
                x0 = Math.min(x0, v[0]); x1 = Math.max(x1, v[0]); y0 = Math.min(y0, v[1]); y1 = Math.max(y1, v[1]); z0 = Math.min(z0, v[2]); z1 = Math.max(z1, v[2]);
            }
            boolean reaches = s > 0 ? x1 >= ex1 - 0.05F : x0 <= ex0 + 0.05F;
            if (!reaches) continue;
            float oy = Math.max(0, Math.min(y1, ey1) - Math.max(y0, ey0));
            float oz = Math.max(0, Math.min(z1, ez1) - Math.max(z0, ez0));
            best = Math.max(best, oy * oz / ((ey1 - ey0) * (ez1 - ez0)));
        }
        return Math.min(1, best);
    }

    static boolean drawn(ModelPart p, Map<ModelPart, ModelPart> parent) {
        if (p.skipDraw) return false;
        for (ModelPart q = p; q != null; q = parent.get(q)) if (!q.visible) return false;
        return true;
    }

    /** The transform from part b's frame into part a's frame (a, b in the same tree). */
    static float[] rel(ModelPart a, ModelPart b, Map<ModelPart, ModelPart> parent) {
        return mul(inv(world(a, parent)), world(b, parent));
    }

    static float[] world(ModelPart p, Map<ModelPart, ModelPart> parent) {
        float[] m = local(p);
        for (ModelPart q = parent.get(p); q != null; q = parent.get(q)) m = mul(local(q), m);
        return m;
    }

    /** ModelPart#translateAndRotate: translate, rotate Z then Y then X (rotationZYX), scale. Row-major 4x4. */
    static float[] local(ModelPart p) {
        double cx = Math.cos(p.xRot), sx = Math.sin(p.xRot), cy = Math.cos(p.yRot), sy = Math.sin(p.yRot), cz = Math.cos(p.zRot), sz = Math.sin(p.zRot);
        double[][] rx = {{1, 0, 0}, {0, cx, -sx}, {0, sx, cx}}, ry = {{cy, 0, sy}, {0, 1, 0}, {-sy, 0, cy}}, rz = {{cz, -sz, 0}, {sz, cz, 0}, {0, 0, 1}};
        double[][] r = m3(m3(rz, ry), rx);
        float[] sc = {p.xScale, p.yScale, p.zScale};
        float[] m = new float[16];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) m[i * 4 + j] = (float) (r[i][j] * sc[j]);
        m[3] = p.x; m[7] = p.y; m[11] = p.z; m[15] = 1;
        return m;
    }

    static double[][] m3(double[][] a, double[][] b) {
        double[][] c = new double[3][3];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) for (int k = 0; k < 3; k++) c[i][j] += a[i][k] * b[k][j];
        return c;
    }

    static float[] mul(float[] a, float[] b) {
        float[] c = new float[16];
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) { float s = 0; for (int k = 0; k < 4; k++) s += a[i * 4 + k] * b[k * 4 + j]; c[i * 4 + j] = s; }
        return c;
    }

    /** Inverse of an affine 4x4 (3x3 by cofactors). */
    static float[] inv(float[] m) {
        float a = m[0], b = m[1], c = m[2], d = m[4], e = m[5], f = m[6], g = m[8], h = m[9], i = m[10];
        float A = e * i - f * h, B = -(d * i - f * g), C = d * h - e * g;
        float det = a * A + b * B + c * C;
        float[] r = new float[16];
        r[0] = A / det; r[1] = -(b * i - c * h) / det; r[2] = (b * f - c * e) / det;
        r[4] = B / det; r[5] = (a * i - c * g) / det; r[6] = -(a * f - c * d) / det;
        r[8] = C / det; r[9] = -(a * h - b * g) / det; r[10] = (a * e - b * d) / det;
        for (int k = 0; k < 3; k++) r[k * 4 + 3] = -(r[k * 4] * m[3] + r[k * 4 + 1] * m[7] + r[k * 4 + 2] * m[11]);
        r[15] = 1;
        return r;
    }

    static float[] apply(float[] m, float x, float y, float z) {
        return new float[]{m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11]};
    }
}
