package harness;

import com.prehistoricreborn.client.model.BeelzebufoModel;
import com.prehistoricreborn.client.model.BeelzebufoPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.BeelzebufoHop;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

import java.util.HashMap;
import java.util.Map;

/**
 * The Beelzebufo model (the shared quadruped rig + BeelzebufoPoser: the hop, the frog kick, buried with the lure, puffed
 * up, the tongue, the gulp bite, the leap strike, the scream, the call, the croak, the swallow, lying flat, the tadpole):
 * every shared gait, state and action (the crawl on all fours keeps its feet planted: the shared slide test), then its
 * own poses one after another, checked every frame:
 * <ul>
 *   <li>no part pops (a frame-to-frame turn over {@link #MAX_JUMP} in its own sequences);</li>
 *   <li>FEET STAY PLANTED where they are down: lying flat, puffed up, the idle - each sole on the ground and not
 *       sliding ({@link #MAX_PLANT}); and in the HOP, at its own scale and speeds, the feet down in each touch-down do
 *       not skate over the ground while the body really flies between them;</li>
 *   <li>nothing but the legs goes into the ground - except, on purpose, when it lies BURIED (then its eyes must stay
 *       above the ground).</li>
 * </ul>
 */
public class BeelzebufoHarness {
    static final float MAX_PLANT = 0.4F;
    static final float MAX_SINK = 0.3F;
    /** (the fastest move: the take-off kick at a charge, ~0.66 rad a frame - a real frog kicks off in ~60 ms) */
    static final float MAX_JUMP = 0.7F;
    static final String[] FEET = {"leftFoot", "rightFoot", "leftHand", "rightHand"};
    static int failures;
    static float worstPlant, worstSink = -1000.0F, worstEye = -1000.0F, worstHopSlip, hopAir;
    static String worstPlantWhere = "", worstSinkWhere = "", worstEyeWhere = "";
    static final Map<String, float[]> restFeet = new HashMap<>();
    static float hips0x;
    static final java.util.Set<String> seen = new java.util.HashSet<>();

    /** The frog's own state, as the entity hands it to the poser (the harness sets it). */
    static final BeelzebufoPoser.In IN = new BeelzebufoPoser.In();
    /** The hop cycle (as Beelzebufo keeps it, client side). */
    static com.prehistoricreborn.entity.anim.BeelzebufoHop.State HOP = new com.prehistoricreborn.entity.anim.BeelzebufoHop.State();
    /** A hatchling's stage in the shared run's baby phases. */
    static float babyTad = 1.0F, babyTail = 1.0F;

    /** The generated model with the Beelzebufo's poses on top, as BeelzebufoRenderer draws it. */
    public static final class Posed extends BeelzebufoModel<IndominusRex> {
        private final BeelzebufoPoser poser;
        private final BeelzebufoPoser.In in = new BeelzebufoPoser.In();

        public Posed(ModelPart root) {
            super(root);
            this.poser = new BeelzebufoPoser(this);
        }

        @Override
        public void setupAnim(IndominusRex e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Math.max(0.0F, Math.min(1.0F, ageInTicks - e.tickCount));
            float dead = e.deathTime > 0 ? Math.max(0.0F, Math.min(1.0F, (e.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS)) : 0.0F;
            this.in.hopPhase = HOP.phase(pt);
            this.in.speed = HOP.speed(pt);
            this.in.hop = HOP.blend(pt);
            this.in.buried = IN.buried;
            this.in.lure = IN.lure;
            this.in.inflate = IN.inflate;
            this.in.tadpole = e.isBaby() ? babyTad : IN.tadpole;
            this.in.tail = e.isBaby() ? babyTail : IN.tail;
            this.poser.pose(e.getAnimState(), pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), this.in);
            if (record && Math.abs(pt * 3.0F - Math.round(pt * 3.0F)) < 1.0E-3F) track(this);
        }
    }

    /** Its own sequences' frame-to-frame turns, wrap-aware (a turn of x and of x + 2 pi is the same pose). */
    static boolean record;
    static final Map<ModelPart, float[]> lastRot = new java.util.IdentityHashMap<>();
    static float ownJump;
    static String ownJumpWhere = "";

    static void track(BeelzebufoModel<?> m) {
        m.root().getAllParts().forEach(p -> {
            float[] v = {p.xRot, p.yRot, p.zRot};
            float[] o = lastRot.put(p, v);
            if (o == null) return;
            for (int i = 0; i < 3; i++) {
                float d = Math.abs(v[i] - o[i]) % (2.0F * (float) Math.PI);
                d = Math.min(d, 2.0F * (float) Math.PI - d);
                if (d > ownJump) {
                    ownJump = d;
                    ownJumpWhere = p.name + " in " + QuadHarness.phase;
                }
            }
        });
    }

    public static void main(String[] a) throws Exception {
        QuadHarness.extra = () -> {
            IndominusRex r = QuadHarness.rex;
            QuadHarness.speed = 0;
            held("ref", 30, -1, false, false);
            record = true;
            rememberFeet();
            held("idle_planted", 40, 30, true, false);
            // the hop, at the harness animal's size (own speed = harness speed / (1.2 / 0.5))
            float[] sp = {0.12F, 0.2F, 0.3F, 0.42F};
            for (float s : sp) {
                QuadHarness.speed = s;
                held("hop_" + s, 60, 50, false, false);
                if (s == 0.3F) for (int i = 0; i < 30; i++) { hopTick(); QuadHarness.snap("hop_c" + i); }
            }
            QuadHarness.turnRate = 8.0F; held("hop_turn", 16, -1, false, false); QuadHarness.turnRate = 0.0F;
            for (int i = 9; i >= 0; i--) { QuadHarness.speed = 0.42F * i / 10.0F; held("hop_stop", 1, -1, false, false); }
            QuadHarness.speed = 0; held("hop_settle", 40, -1, false, false);
            // lying flat
            r.state = IndominusState.REST; held("rest", 60, 50, true, true); r.state = IndominusState.IDLE;
            held("rest_up", 40, -1, false, false);
            r.state = IndominusState.SLEEP; held("sleep", 60, 50, true, true); r.state = IndominusState.IDLE;
            held("sleep_up", 40, -1, false, false);
            // buried, then the lure, then bursting out
            for (int i = 1; i <= 20; i++) { IN.buried = i / 20.0F; held("burying", 1, -1, false, false); }
            held("buried", 40, 30, false, false);
            for (int i = 1; i <= 15; i++) { IN.lure = i / 15.0F; held("lure_up", 1, -1, false, false); }
            held("lure", 60, 40, false, false);
            lureCheck();
            for (int i = 14; i >= 0; i--) { IN.lure = i / 15.0F; held("lure_down", 1, -1, false, false); }
            for (int i = 5; i >= 0; i--) { IN.buried = i / 6.0F; held("burst_out", 1, -1, false, false); }
            act(IndominusAction.BITE, "ambush_bite", false);
            held("after_ambush", 20, -1, false, false);
            // puffed up, the scream
            for (int i = 1; i <= 12; i++) { IN.inflate = i / 12.0F; held("puff_up", 1, -1, true, false); }
            held("inflated", 40, 30, true, false);
            act(IndominusAction.HISS, "scream", true);
            for (int i = 11; i >= 0; i--) { IN.inflate = i / 12.0F; held("deflate", 1, -1, true, false); }
            // its actions
            act(IndominusAction.GRAB, "tongue", true);
            act(IndominusAction.BITE, "gulp_bite", true);
            act(IndominusAction.POUNCE, "leap_strike", false);
            act(IndominusAction.ROAR, "call", true);
            act(IndominusAction.CHIRP, "croak", true);
            act(IndominusAction.SNARL, "snap", true);
            act(IndominusAction.SWALLOW, "swallow", true);
            // the frog kick
            r.water = true; r.fluid = 3.0; r.ground = false; r.style = com.prehistoricreborn.entity.swim.SwimStyle.CROCODILIAN;
            QuadHarness.speed = 0.1F; held("frog_kick", 60, 40, false, true); QuadHarness.speed = 0;
            held("tread", 40, 30, false, true);
            r.water = false; r.fluid = 0; r.ground = true; held("haul_out", 40, -1, false, false);
            // the tadpole growing into a froglet: the legs out, the tail shrinking away (on the adult model's frame)
            IN.tadpole = 1.0F; IN.tail = 1.0F;
            r.water = true; r.fluid = 3.0; r.ground = false;
            QuadHarness.speed = 0.06F; held("tadpole_swim", 50, 40, false, true); QuadHarness.speed = 0;
            for (int i = 1; i <= 40; i++) { IN.tadpole = 1.0F - i / 40.0F; IN.tail = 1.0F - Math.max(0, i - 20) / 20.0F; held("metamorphosis", 1, i == 20 ? 0 : -1, false, true); }
            r.water = false; r.fluid = 0; r.ground = true; IN.tadpole = 0; IN.tail = 0;
            held("froglet_done", 30, -1, false, false);
            record = false;
        };
        QuadHarness.feeds = false;                       // (a meat-eater: no grazing)
        QuadHarness.run(() -> new Posed(BeelzebufoModel.createBodyLayer().bakeRoot()), "poses_beelzebufo.json");
        boolean hopOk = hopSlip();
        System.out.printf("own poses: feet off their rest spot by at most %.2f units (%s); lowest head / body point %.2f units %s the ground (%s);"
                        + " buried: the eyes' lowest point %.2f units above the ground (%s)%n",
                worstPlant, worstPlantWhere, Math.abs(worstSink), worstSink > 0 ? "below" : "above", worstSinkWhere, -worstEye, worstEyeWhere);
        System.out.printf("own sequences: largest frame-to-frame turn %.3f rad (%s)%n", ownJump, ownJumpWhere);
        if (ownJump > MAX_JUMP) {
            System.out.println("POP: " + ownJumpWhere);
            failures++;
        }
        if (failures > 0 || QuadHarness.problems > 0 || !hopOk) {
            System.out.println("BEELZEBUFO POSES: " + failures + " FAILURES");
            System.exit(1);
        }
        System.out.println("BEELZEBUFO POSES OK");
    }

    /** One tick of the shared harness with the hop cycle counted off over the ground covered (as Beelzebufo#tick). */
    static void hopTick() {
        IndominusRex r = QuadHarness.rex;
        float own = r.sizeScale() / 0.5F;
        HOP.tick(Math.abs(QuadHarness.speed) / own);
        QuadHarness.tick();
    }

    /** Runs a phase checking every tick: the feet planted (when standing), the ground, the eyes when buried. */
    static void held(String name, int ticks, int snapAt, boolean feet, boolean noGround) {
        QuadHarness.phase = name;
        for (int t = 0; t < ticks; t++) {
            hopTick();
            if (feet) plant(name + " tick " + t, name.equals("rest") || name.equals("sleep"));
            if (!noGround) sink(name + " tick " + t);
            if (t == snapAt) QuadHarness.snap(name);
        }
    }

    /** An action of its own, every tick checked. */
    static void act(IndominusAction act, String name, boolean feet) {
        QuadHarness.rex.getAnimState().start(act);
        if (act.keyframed) { QuadHarness.rex.setAnimation(act.animation); QuadHarness.rex.setAnimationTick(0); }
        QuadHarness.phase = name;
        for (int t = 0; t < act.duration + 2; t++) {
            hopTick();
            if (feet && act != IndominusAction.BITE) plant(name + " tick " + t);
            sink(name + " tick " + t);
            if (t == Math.round(act.duration * 0.45F)) QuadHarness.snap(name);
        }
        held(name + "_gap", 12, -1, false, false);
    }

    static void rememberFeet() {
        link();
        hips0x = QuadHarness.model.root().getChild("root").getChild("hips").x;
        for (String f : FEET) {
            ModelPart p = HyaenoHarness.find(QuadHarness.model.root(), f);
            float[] w = QuadHarness.world(p);
            restFeet.put(f, new float[] {w[0], VectiHarness.lowest(p), w[2]});
        }
    }

    static void link() {
        IndominusRex r = QuadHarness.rex;
        QuadHarness.model.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        QuadHarness.parent.clear();
        QuadHarness.link(QuadHarness.model.root());
    }

    /**
     * Each foot where it stood at rest: on the ground, not slid. Lying down (REST) the shared rig moves no foot of its own
     * (the poser's flattening must keep them all put); otherwise a foot the shared rig itself lifts that frame (the idle
     * re-planting of a fore foot, the bellow's arms) is excused - the unposed model, same state, shows which.
     */
    static void plant(String where) {
        plant(where, false);
    }

    static void plant(String where, boolean lying) {
        IndominusRex r = QuadHarness.rex;
        if (plain == null) plain = new BeelzebufoModel<>(BeelzebufoModel.createBodyLayer().bakeRoot());
        plain.setupAnim(r, 0, 0, r.tickCount + 0.5F, QuadHarness.headYaw, 0);
        link();
        QuadHarness.link(plain.root());
        float shift = QuadHarness.model.root().getChild("root").getChild("hips").x - hips0x;
        float shiftP = plain.root().getChild("root").getChild("hips").x - hips0x;
        for (String f : FEET) {
            ModelPart p = HyaenoHarness.find(QuadHarness.model.root(), f);
            ModelPart q = HyaenoHarness.find(plain.root(), f);
            float[] r0 = restFeet.get(f);
            float d = off(p, r0, shift);
            if (!lying && off(q, r0, shiftP) > 0.3F) continue;            // the shared rig lifts this foot itself
            if (d > worstPlant) {
                worstPlant = d;
                worstPlantWhere = f + " in " + where;
            }
            if (d > MAX_PLANT && (failures++ < 12 || seen.add(where.split(" ")[0]))) {
                float[] w = QuadHarness.world(p);
                System.out.printf("FEET SLIDE: %s %.2f units in %s (dx %.2f dy %.2f dz %.2f)%n", f, d, where, w[0] - r0[0] - shift,
                        VectiHarness.lowest(p) - r0[1], w[2] - r0[2]);
            }
        }
    }

    static BeelzebufoModel<IndominusRex> plain;

    /** The toe lure: buried up to its eyes, the raised hind foot's toes must come up out of the mud. */
    static void lureCheck() {
        link();
        float top = 1000.0F;
        for (int j = 0; j < 4; j++) top = Math.min(top, highest(HyaenoHarness.find(QuadHarness.model.root(), "leftToe" + j)));
        System.out.printf("the toe lure: the raised toes reach %.2f units above the ground (buried up to its eyes)%n", 24.0F - top);
        if (top > 23.0F && failures++ < 100) System.out.println("LURE: the wriggling toes stay under the mud");
    }

    static float highest(ModelPart p) {
        double[][] m = AnkyHarness.matrix(p);
        float hi = 1000.0F;
        for (float[] c : p.cubes) {
            for (int i = 0; i < 8; i++) {
                double x = c[0] + ((i & 1) == 0 ? 0 : c[3]), y = c[1] + ((i & 2) == 0 ? 0 : c[4]), z = c[2] + ((i & 4) == 0 ? 0 : c[5]);
                hi = Math.min(hi, (float) (m[1][0] * x + m[1][1] * y + m[1][2] * z + m[1][3]));
            }
        }
        return hi;
    }

    /** How far a foot (its ankle, and its sole's height) is from where it stood (the sideways weight shift taken out). */
    static float off(ModelPart p, float[] r0, float shift) {
        float[] w = QuadHarness.world(p);
        float low = VectiHarness.lowest(p);
        float dx = w[0] - r0[0] - shift;
        return (float) Math.sqrt(dx * dx + (w[2] - r0[2]) * (w[2] - r0[2]) + (low - r0[1]) * (low - r0[1]));
    }

    /** Head, body (and the tadpole tail) above the ground; buried, only the eyes must be. */
    static void sink(String where) {
        link();
        boolean buried = IN.buried > 0.01F;
        float low = -1000.0F, eye = -1000.0F;
        String lowName = "";
        for (ModelPart p : QuadHarness.parts) {
            if (p.cubes.isEmpty()) continue;
            if (p.name.startsWith("eyelid")) eye = Math.max(eye, VectiHarness.lowest(p));
            if (AnkyHarness.isLeg(p) || p.name.startsWith("left") || p.name.startsWith("right") || p.name.startsWith("tongue")) continue;
            float y = VectiHarness.lowest(p);
            if (y > low) {
                low = y;
                lowName = p.name;
            }
        }
        if (buried) {
            float above = 24.0F - eye;
            if (-above > worstEye) {
                worstEye = -above;
                worstEyeWhere = where;
            }
            if (above < 1.0F && failures++ < 12) System.out.printf("BURIED TOO DEEP: the eyes %.2f units above the ground in %s%n", above, where);
            return;
        }
        float below = low - 24.0F;
        if (below > worstSink) {
            worstSink = below;
            worstSinkWhere = lowName + " in " + where;
        }
        if (below > MAX_SINK && failures++ < 12) System.out.printf("INTO THE GROUND: %s %.2f units in %s%n", lowName, below, where);
    }

    /**
     * The hop at the frog's own scale (sizeScale 0.5: an own block is a block) and its real speeds (trot ~0.106, run
     * ~0.158, charge ~0.2): a foot counts as planted while it is down (within half a unit of the lowest it gets); its
     * drift over the ground while down must stay under 20 % of the ground speed - and the hips must really fly.
     */
    static boolean hopSlip() {
        boolean ok = true;
        for (float speed : new float[] {0.106F, 0.158F, 0.2F}) {
            IndominusRex r = new IndominusRex() {
                @Override
                public float sizeScale() {
                    return 0.5F;
                }
            };
            Posed m = new Posed(BeelzebufoModel.createBodyLayer().bakeRoot());
            QuadHarness.parent.clear();
            QuadHarness.link(m.root());
            ModelPart lf = HyaenoHarness.find(m.root(), "leftFoot"), lh = HyaenoHarness.find(m.root(), "leftHand");
            HOP = new com.prehistoricreborn.entity.anim.BeelzebufoHop.State();
            IN.clear();
            int N = 240, S = 6;
            float[] footZ = new float[N * S], footY = new float[N * S], handZ = new float[N * S], handY = new float[N * S], hipsY = new float[N * S];
            double[] zs = new double[N * S];
            boolean[] contact = new boolean[N * S], contactF = new boolean[N * S];
            for (int t = 0; t < N; t++) {
                r.xo = r.x; r.zo = r.z; r.yo = r.y; r.yBodyRotO = r.yBodyRot;
                r.z += speed;
                r.tickCount++;
                r.updateAnimations();
                r.getAnimState().tick();
                HOP.tick(speed);
                for (int s = 0; s < S; s++) {
                    float pt = (float) s / S;
                    m.setupAnim(r, 0, 0, r.tickCount + pt, 0, 0);
                    int i = t * S + s;
                    footZ[i] = QuadHarness.world(lf)[2];
                    footY[i] = VectiHarness.lowest(lf);
                    handZ[i] = QuadHarness.world(lh)[2];
                    handY[i] = VectiHarness.lowest(lh);
                    hipsY[i] = m.hips.y;
                    zs[i] = r.zo + (r.z - r.zo) * pt;
                    float ph = m.in.hopPhase - (float) Math.floor(m.in.hopPhase);
                    contact[i] = ph < BeelzebufoHop.contactShare(m.in.speed);
                    contactF[i] = ph < BeelzebufoHop.contactShare(m.in.speed) * 0.55F;      // (the fore feet lift first)
                    if (System.getProperty("bzdebug") != null && t > 200 && t < 215 && speed < 0.11F)
                        System.out.printf("t %d.%d f %.3f footY %.2f footWz %.3f handY %.2f handWz %.3f hips %.2f thigh %.2f%n", t, s,
                                m.in.hopPhase - (float) Math.floor(m.in.hopPhase), footY[i], zs[i] - footZ[i] / 16.0 * 0.5, handY[i], zs[i] - handZ[i] / 16.0 * 0.5, hipsY[i], m.leftThigh.xRot);
                }
            }
            float sc = r.sizeScale();
            for (int pair = 0; pair < 2; pair++) {
                float[] fz = pair == 0 ? footZ : handZ, fy = pair == 0 ? footY : handY;
                boolean[] down = pair == 0 ? contact : contactF;
                double drift = 0.0D, travel = 0.0D;
                float deep = 0.0F, sinkMax = -100.0F, sinkMin = 100.0F;
                int n = 0, all = 0;
                for (int i = N * S / 2 + 1; i < N * S; i++) {
                    all++;
                    deep = Math.max(deep, fy[i] - 24.0F);
                    if (!down[i] || !down[i - 1]) continue;                   // down: in a touch-down (both frames)
                    double w0 = zs[i - 1] - fz[i - 1] / 16.0D * sc, w1 = zs[i] - fz[i] / 16.0D * sc;
                    drift += Math.abs(w1 - w0);
                    travel += zs[i] - zs[i - 1];
                    sinkMax = Math.max(sinkMax, fy[i]);
                    sinkMin = Math.min(sinkMin, fy[i]);
                    n++;
                }
                double pct = travel > 0 ? drift / travel * 100.0D : 0.0D;
                float rise = 0.0F;
                for (int i = N * S / 2; i < N * S; i++) rise = Math.max(rise, BeelzebufoHarness.restHips(m) - hipsY[i]);
                System.out.printf("hop at %.3f b/t: %s down %d%% of the time, slides %.1f %% of the ground covered meanwhile, sole %.2f..%.2f"
                                + " (ground 24); deepest any time %.2f units into the ground; the hips rise %.1f units%n",
                        speed, pair == 0 ? "hind foot" : "fore foot", 100 * n / Math.max(1, all), pct, sinkMin, sinkMax, deep, rise);
                if (pct > 15.0D || sinkMax - 24.0F > 0.6F || sinkMin - 24.0F < -0.6F || deep > 1.0F) ok = false;
                if (rise < 3.0F) {
                    System.out.println("  BAD: the hop never leaves the ground");
                    ok = false;
                }
                hopAir = Math.max(hopAir, rise);
            }
        }
        System.out.println(ok ? "HOP: FEET STAY PLANTED" : "HOP: FOOT SLIDING TOO HIGH");
        return ok;
    }

    static float restHips(BeelzebufoModel<?> m) {
        return m.hips.getInitialPose().y;
    }
}
