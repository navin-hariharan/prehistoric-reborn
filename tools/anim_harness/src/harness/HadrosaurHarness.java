package harness;

import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.herbivore.HadrosaurSentinel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;
import java.util.function.Supplier;

/**
 * Animation harness for every model generated from HadrosaurModel.java.tpl (the shared HADROSAUR rig: the quadruped rig
 * that also runs on two legs, calls with its crest, rears up to browse and to strike). Like QuadHarness it drives the
 * REAL model + IndominusAnimState through every gait, state and action, 3 render frames per tick, validating every
 * part transform (finite, bounded) and measuring frame-to-frame jumps (pops); writes the poses JSON for
 * tools/docs_images/render.py. Then the foot-slide test on all four feet ({@link #slip}).
 * <p>
 * On top of the quadruped sequences: the run on two legs (and back down to a walk), the crest call, browsing up high
 * (FEED looking up) and the rearing strike. The foot-slide test checks the hind feet at every gait and the fore feet
 * only at the walk and the trot (running, it is up on its hind legs: the hands are off the ground).
 * A new hadrosaur needs only a two-line main, e.g. {@code HadrosaurHarness.run(() -> new CorythosaurusModel<>(
 * CorythosaurusModel.createBodyLayer().bakeRoot()), "poses_cory.json");} (see ParaHarness).
 */
public final class HadrosaurHarness {
    private HadrosaurHarness() {
    }

    /** A stand-in duck-bill that can stand sentinel (HadrosaurSentinel): the stand value is set directly. */
    public static final class Stub extends IndominusRex implements HadrosaurSentinel {
        public float stand;
        @Override public float sentinelStand(float pt) { return stand; }
    }

    static Stub rex;
    static HierarchicalModel<IndominusRex> model;
    static List<ModelPart> parts;
    static final Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static StringBuilder json;
    static final Set<String> SEQ = new HashSet<>(Arrays.asList(System.getProperty("seq", "").split(",")));
    static int frames, problems;
    static float worstJump;
    static String worstWhere = "";
    static String phase = "";
    static float speed, turnRate, headYaw, headPitch;
    static double rise;
    static final Map<String, Float> jumpByPhase = new LinkedHashMap<>();

    /** Runs everything; exits with status 1 on bad values or sliding feet. */
    public static void run(Supplier<? extends HierarchicalModel<IndominusRex>> factory, String posesFile) throws Exception {
        rex = new Stub();
        model = factory.get();
        json = new StringBuilder("{");
        parts = model.root().getAllParts().toList();
        System.out.println("parts baked: " + parts.size());

        run("idle", 120, 100);
        speed = 0.13F; run("walk", 80, 70); cycle("walk", 40);
        speed = 0.22F; run("trot", 50, 45); cycle("trot", 30);
        speed = 0.33F; run("run", 60, 50); cycle("run", 30);
        speed = 0.13F; run("run_to_walk", 40, 20); speed = 0.33F; run("walk_to_run", 40, 20);
        turnRate = 7F; run("run_turn", 16, 12); turnRate = 0;
        for (int i = 0; i < 12; i++) { speed *= 0.7F; tick(); }
        phase = "stop"; speed = 0; run("stop", 6, 3);
        run("settle", 40, -1);
        turnRate = 6F; run("turn_in_place", 30, 20); turnRate = 0;
        run("settle2", 30, -1);
        speed = -0.08F; run("backup", 40, 30); speed = 0;
        run("settle3", 30, -1);

        rex.alert = 0.8F; state(IndominusState.ALERT); headYaw = 35; run("alert_listen", 60, 50); headYaw = 0;
        rex.alert = 0F; state(IndominusState.IDLE); action(IndominusAction.CALM_SETTLE, "act_CALM_SETTLE");
        state(IndominusState.THREAT); run("threat", 60, 50);
        rex.frill = true; run("threat_flared", 40, 30); rex.frill = false;
        state(IndominusState.SUBMIT); speed = -0.06F; run("submit", 60, 50); speed = 0;
        state(IndominusState.FEED); run("feed", 60, 50); action(IndominusAction.TEAR, "act_TEAR"); action(IndominusAction.CHEW, "act_CHEW");
        headPitch = -30F; run("browse_high", 60, 50); headPitch = 0F; run("browse_down", 30, -1);
        state(IndominusState.IDLE);
        // standing SENTINEL (HadrosaurSentinel): up on its hind legs over a second, watching (the head turning), back down
        phase = "sentinel_up"; for (int i = 1; i <= 20; i++) { rex.stand = i / 20F; tick(); }
        run("sentinel", 40, 30);
        phase = "sentinel_scan"; for (int i = 0; i <= 40; i++) { headYaw = -40F + 2F * i; tick(); }
        for (int i = 0; i <= 20; i++) { headYaw = 40F - 2F * i; tick(); }
        phase = "sentinel_down"; for (int i = 19; i >= 0; i--) { rex.stand = i / 20F; tick(); }
        state(IndominusState.FEED);
        state(IndominusState.DRINK); run("drink", 60, 50); action(IndominusAction.LAP, "act_LAP");
        state(IndominusState.REST); run("rest", 80, 70);
        state(IndominusState.NEST); run("nest", 80, 70); action(IndominusAction.EGG_NUDGE, "act_EGG_NUDGE");
        state(IndominusState.IDLE); run("rest_to_idle", 60, -1);
        state(IndominusState.SLEEP); run("sleep", 140, 130); action(IndominusAction.DREAM_TWITCH, "act_DREAM_TWITCH");
        state(IndominusState.IDLE); rex.getAnimState().start(IndominusAction.GET_UP); run("get_up", 50, 10);

        for (IndominusAction act : IndominusAction.values()) {
            if (act == IndominusAction.CALM_SETTLE || act == IndominusAction.TEAR || act == IndominusAction.CHEW
                    || act == IndominusAction.LAP || act == IndominusAction.EGG_NUDGE || act == IndominusAction.DREAM_TWITCH) continue;
            action(act, "act_" + act.name());
            run("gap", 12, -1);
        }
        rex.charging = true; speed = 0.42F; run("charge", 50, 40); rex.charging = false;
        for (int i = 9; i >= 0; i--) { speed = 0.42F * i / 10F; run("skid", 1, -1); }
        speed = 0; run("pant", 60, 40);
        speed = 0.13F;
        rex.getAnimState().setTerrain(-1.5F, 1.5F, 7.68F); run("slope_down", 40, 35);
        rex.getAnimState().setTerrain(1.5F, -1.5F, 7.68F); run("slope_up", 40, 35);
        rex.getAnimState().setTerrain(0F, 0F, 7.68F); run("slope_flat", 30, -1);
        for (int i = 0; i < 3; i++) { rise = 1.0; run("step_up", 12, 1); }
        speed = 0;
        rex.water = true; rex.fluid = 3.0; rex.ground = false;
        speed = 0.08F; run("swim", 60, 50); speed = 0;
        rex.water = false; rex.fluid = 0; rex.ground = true; run("swim_exit", 30, -1);
        // the feeding layer's meals (FeedTest): up on its hind legs for the high leaves (the fore feet may leave the ground)
        FeedTest.mouth = FeedTest.mouthOf(model);
        FeedTest.prep = (r, up) -> {
        };
        phase = "feeding";
        boolean fed = FeedTest.run(posesFile, model, rex, HadrosaurHarness::tick, HadrosaurHarness::snap, () -> FeedTest.animatorOf(model),
                FeedTest.QUAD_FEET, true, factory);
        phase = "death";
        for (int t = 1; t <= IndominusRex.DEATH_TICKS; t++) {
            rex.deathTime = t;
            tick();
            if (t == 12) snap("death_buckle");
            if (t == 60) snap("death_end");
        }
        rex = new Stub(); rex.baby = true; last.clear();
        run("baby_idle", 60, 50);
        speed = 0.05F; run("baby_walk", 40, 30); speed = 0;

        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter(posesFile)) { w.write(json.toString()); }
        System.out.println("frames rendered: " + frames + ", problems: " + problems);
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", worstJump, worstWhere);
        jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(8)
                .forEach(e -> System.out.printf("  %-22s %.3f%n", e.getKey(), e.getValue()));
        boolean ok = problems == 0 && fed;
        ok &= slip(factory);
        if (!ok) System.exit(1);
    }

    static void state(IndominusState s) { rex.state = s; }

    static void cycle(String name, int ticks) {
        for (int t = 0; t < ticks; t++) { tick(); snap(name + "_c" + t); }
    }

    static void action(IndominusAction act, String name) {
        rex.getAnimState().start(act);
        if (act.keyframed) { rex.setAnimation(act.animation); rex.setAnimationTick(0); }
        phase = name;
        for (int t = 0; t < act.duration + 2; t++) {
            tick();
            if (t == Math.round(act.duration * 0.45F)) snap(name);
            if (SEQ.contains(name)) snap(name + "_f" + t);
        }
    }

    static void run(String name, int ticks, int snapAt) {
        phase = name;
        for (int t = 0; t < ticks; t++) {
            tick();
            if (t == snapAt) snap(name);
            if (SEQ.contains(name)) snap(name + "_f" + t);
        }
    }

    static void tick() {
        rex.xo = rex.x; rex.yo = rex.y; rex.zo = rex.z; rex.yBodyRotO = rex.yBodyRot;
        rex.y += rise; rise = 0;
        rex.yBodyRot += turnRate;
        float yaw = rex.yBodyRot * (float) Math.PI / 180F;
        rex.x += -Math.sin(yaw) * speed;
        rex.z += Math.cos(yaw) * speed;
        rex.tickCount++;
        rex.updateAnimations();
        rex.getAnimState().tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, headYaw, headPitch);
        frames++;
        for (ModelPart p : parts) {
            float[] v = {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
            for (int i = 0; i < v.length; i++) {
                boolean bad = !Float.isFinite(v[i]) || (i < 3 && Math.abs(v[i]) > 200) || (i >= 3 && i < 6 && Math.abs(v[i]) > 6.3F)
                        || (i >= 6 && (v[i] < (p.name.startsWith("eyelid") ? 0.04F : 0.2F) || v[i] > (p.name.startsWith("eyelid") ? 3.0F : 2.0F)));
                if (bad && problems++ < 20) System.out.println("BAD value " + v[i] + " idx " + i + " part " + p.name + " phase " + phase);
            }
            float[] prev = last.get(p);
            if (prev != null) {
                for (int i = 3; i < 6; i++) {
                    float d = Math.abs(v[i] - prev[i]);
                    jumpByPhase.merge(phase, d, Math::max);
                    if (d > worstJump) { worstJump = d; worstWhere = p.name + " in " + phase; }
                }
            }
            last.put(p, v);
        }
    }

    static void snap(String name) {
        model.setupAnim(rex, 0, 0, rex.tickCount + 0.5F, headYaw, headPitch);
        json.append('"').append(name).append("\":{");
        for (ModelPart p : parts) {
            json.append('"').append(p.name).append("\":[")
                .append(p.x).append(',').append(p.y).append(',').append(p.z).append(',')
                .append(p.xRot).append(',').append(p.yRot).append(',').append(p.zRot).append(',')
                .append(p.xScale).append(',').append(p.yScale).append(',').append(p.zScale).append("],");
        }
        json.setLength(json.length() - 1);
        json.append("},");
    }

    // ---------------------------------------------------------------------------------------------- foot slide

    static final Map<ModelPart, ModelPart> parent = new IdentityHashMap<>();

    /**
     * Walks the model at each gait speed and measures, for the hind pair and the fore pair separately, how far the
     * planted (lowest) foot of the pair moves over the ground: 0 % = planted, > 0 skating forward, < 0 moonwalking.
     */
    static boolean slip(Supplier<? extends HierarchicalModel<IndominusRex>> factory) {
        boolean ok = true;
        for (float speed : new float[] {0.13F, 0.22F, 0.33F, 0.42F}) {
            IndominusRex r = new IndominusRex();
            if (speed == 0.42F) r.charging = true;
            HierarchicalModel<IndominusRex> m = factory.get();
            parent.clear();
            link(m.root());
            Map<String, ModelPart> byName = new HashMap<>();
            m.root().getAllParts().forEach(p -> byName.put(p.name, p));
            float sc = r.sizeScale();
            double[] slip = new double[2];
            int[] n = new int[2];
            double[] prev = {Double.NaN, Double.NaN};
            boolean[] prevLeft = {true, true};
            String[][] feet = {{"leftFoot", "rightFoot"}, {"leftHand", "rightHand"}};
            for (int t = 0; t < 220; t++) {
                r.xo = r.x; r.zo = r.z; r.yo = r.y; r.yBodyRotO = r.yBodyRot;
                r.z += speed;
                r.tickCount++;
                r.updateAnimations();
                r.getAnimState().tick();
                m.setupAnim(r, 0, 0, r.tickCount, 0, 0);
                for (int pair = 0; pair < 2; pair++) {
                    float[] l = world(byName.get(feet[pair][0]));
                    float[] rr = world(byName.get(feet[pair][1]));
                    boolean left = l[1] > rr[1];
                    double foot = r.z + (left ? -l[2] : -rr[2]) / 16.0 * sc;
                    if (t > 120 && left == prevLeft[pair] && !Double.isNaN(prev[pair])) {
                        slip[pair] += foot - prev[pair];
                        n[pair]++;
                    }
                    prev[pair] = foot;
                    prevLeft[pair] = left;
                }
            }
            double h = slip[0] / Math.max(1, n[0]) / speed * 100.0;
            double f = slip[1] / Math.max(1, n[1]) / speed * 100.0;
            System.out.printf("speed %.2f b/t: planted hind foot drifts %+.0f %%, fore foot %+.0f %% of ground speed%n", speed, h, f);
            boolean hands = speed < 0.3F;                  // (running it is up on its hind legs)
            if (!hands) System.out.println("  (on its hind legs: the fore feet are off the ground)");
            if (Math.abs(h) > 25.0 || hands && Math.abs(f) > 25.0) ok = false;
        }
        System.out.println(ok ? "FEET STAY PLANTED" : "FOOT SLIDING TOO HIGH");
        return ok;
    }

    static void link(ModelPart p) {
        for (ModelPart c : p.children.values()) {
            parent.put(c, p);
            link(c);
        }
    }

    static float[] world(ModelPart part) {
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
