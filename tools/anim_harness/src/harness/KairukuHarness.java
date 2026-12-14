package harness;

import com.prehistoricreborn.client.model.KairukuModel;
import com.prehistoricreborn.client.model.KairukuPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;

/**
 * Drives the REAL KairukuModel + IndominusAnimState + KairukuPoser through every behaviour of the shared rig - and its
 * own, at its real scale and speeds: the waddle (walk, trot, flat out), turning, the belly-slide (tobogganing) and its
 * kicks, swimming at the surface, flying under water (cruising, hard, turning, diving and climbing), the porpoising leap
 * out of the water and back in, the ecstatic display (the bray), preening and mutual preening, the huddle, brooding the
 * egg on its feet, dancing to a jukebox, the peck, rest (sitting on its tarsi), sleep (on its belly), the death topple, the chick - 3 render
 * frames per tick, validating every part transform (finite, bounded) and measuring frame-to-frame jumps (pops).
 */
public class KairukuHarness {
    static IndominusRex rex = new IndominusRex();
    static final float SCALE = 0.16F;

    static IndominusRex real(boolean baby) {
        IndominusRex r = new IndominusRex() {
            @Override
            public float sizeScale() {
                return SCALE * (this.baby ? BABY_SCALE : 1.0F);
            }
        };
        r.baby = baby;
        return r;
    }
    static KairukuModel<IndominusRex> model;
    static KairukuPoser poser;
    static List<ModelPart> parts;
    static Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static StringBuilder json = new StringBuilder("{");
    static final Set<String> SEQ = new HashSet<>(Arrays.asList(System.getProperty("seq", "").split(",")));
    static int frames, problems;
    static float worstJump; static String worstWhere = "";
    static String phase = "";
    static float speed, turnRate, headYaw, ikL, ikR, slide, huddle, brood, leap, leapPitch, dead, dance;
    static double rise, climbRate, vy;
    /** The dance's loop phase for a snapshot (null: the world's clock). */
    static Float danceLoop;
    /** Its real land speeds (blocks per tick): the waddle, a hurried waddle, flat out; the belly-slide; swimming. */
    static final float WALK = 0.034F, TROT = 0.044F, RUN = 0.054F, SLIDE = 0.12F, CRUISE = 0.16F, BURST = 0.30F;
    static final Map<String, Float> jumpByPhase = new LinkedHashMap<>();

    public static void main(String[] a) throws Exception {
        model = new KairukuModel<>(KairukuModel.createBodyLayer().bakeRoot());
        poser = new KairukuPoser(model);
        parts = model.root().getAllParts().toList();
        System.out.println("parts baked: " + parts.size());

        // ---- the shared set at the rig's reference scale
        run("ref_idle", 60, 50);
        speed = 0.13F; run("ref_walk", 60, 50); speed = 0.22F; run("ref_trot", 40, 30); speed = 0.33F; run("ref_run", 40, 30);
        speed = 0; run("ref_settle", 30, -1);
        state(IndominusState.ALERT); rex.alert = 0.8F; headYaw = 35; run("alert_listen", 60, 50); headYaw = 0; rex.alert = 0;
        state(IndominusState.THREAT); run("threat", 60, 50);
        state(IndominusState.SUBMIT); speed = -0.04F; run("submit", 60, 50); speed = 0;
        state(IndominusState.FEED); run("feed", 60, 50);
        state(IndominusState.DRINK); run("drink", 60, 50);
        state(IndominusState.REST); run("rest", 80, 70);
        state(IndominusState.NEST); run("nest", 80, 70); action(IndominusAction.EGG_NUDGE, "act_EGG_NUDGE");
        state(IndominusState.IDLE); run("rest_to_idle", 60, -1);
        state(IndominusState.SLEEP); run("sleep", 140, 130); action(IndominusAction.DREAM_TWITCH, "act_DREAM_TWITCH");
        state(IndominusState.IDLE); rex.getAnimState().start(IndominusAction.GET_UP); run("get_up", 50, 10);
        for (IndominusAction act : IndominusAction.values()) {
            if (act == IndominusAction.EGG_NUDGE || act == IndominusAction.DREAM_TWITCH) continue;
            action(act, "act_" + act.name());
            run("gap", 12, -1);
        }
        // ---- its own, at its real scale and speeds
        rex = real(false); last.clear(); run("idle", 60, 40);
        speed = WALK; run("walk", 60, 40); cycle("walk", 24);
        speed = TROT; run("trot", 40, 30); speed = RUN; run("run", 40, 30); cycle("run", 16);
        turnRate = 6F; run("run_turn", 20, 10); turnRate = 0;
        for (int i = 9; i >= 0; i--) { speed = RUN * i / 10F; run("stop", 1, -1); }
        speed = 0; run("settle", 30, -1);
        turnRate = 5F; run("turn_in_place", 30, 20); turnRate = 0; run("settle2", 20, -1);
        // the belly-slide: down onto the belly, tobogganing, kicking, then up again
        speed = RUN; ease("slide_in", () -> slide, v -> slide = v, 1); speed = SLIDE; run("slide", 60, 30); cycle("slide", 12);
        turnRate = 3F; run("slide_turn", 20, 10); turnRate = 0;
        speed = WALK; ease("slide_out", () -> slide, v -> slide = v, 0); speed = 0; run("slide_settle", 30, -1);
        // the ecstatic display (the bray), preening, mutual preening (the NUZZLE), the peck, the contact call, shaking dry
        action(IndominusAction.FRILL_DISPLAY, "act_display"); run("gap2", 10, -1);
        action(IndominusAction.GROOM, "act_preen"); action(IndominusAction.NUZZLE, "act_allopreen");
        action(IndominusAction.BITE, "act_peck"); action(IndominusAction.CHIRP, "act_call"); action(IndominusAction.SHAKE, "act_shake");
        // the huddle
        ease("huddle_in", () -> huddle, v -> huddle = v, 1); run("huddle", 60, 30); speed = WALK * 0.4F; run("huddle_shuffle", 20, 10); speed = 0;
        ease("huddle_out", () -> huddle, v -> huddle = v, 0);
        // dancing to a jukebox: into it, a figure frame by frame (dance_c0..c9: one whole figure), out of it
        ease("dance_in", () -> dance, v -> dance = v, 1); run("dance", 40, 10); cycle("dance", 10);
        // (and the whole loop at 24 moments a figure - dance_p00..p71 - for the previews against the reference)
        for (int i = 0; i < 24 * com.prehistoricreborn.client.model.KairukuDance.LOOP; i++) {
            danceLoop = i / (24.0F * com.prehistoricreborn.client.model.KairukuDance.LOOP); snap(String.format("dance_p%02d", i));
        }
        danceLoop = null;
        ease("dance_out", () -> dance, v -> dance = v, 0); run("dance_settle", 20, -1);
        // brooding the egg on its feet (the NEST state + its brood layer), nudging it
        state(IndominusState.NEST); ease("brood_in", () -> brood, v -> brood = v, 1); run("brood", 60, 40);
        action(IndominusAction.EGG_NUDGE, "act_brood_nudge"); state(IndominusState.IDLE); ease("brood_out", () -> brood, v -> brood = v, 0);
        run("brood_settle", 30, -1);
        // rest on its tarsi, asleep on its belly
        state(IndominusState.REST); run("sit", 70, 60); state(IndominusState.SLEEP); run("sleep_belly", 120, 110);
        state(IndominusState.IDLE); rex.getAnimState().start(IndominusAction.GET_UP); run("wake", 50, -1); run("wake_settle", 30, -1);
        // into the water: wading, swimming at the surface, flying under water, diving, climbing, porpoising
        rex.water = true; rex.depth = 0.6F; speed = WALK; run("wade", 30, 20);
        rex.fluid = 3.0; rex.ground = false; rex.depth = 1.2F; speed = 0.02F; run("swim_tread", 50, 40);
        speed = CRUISE * 0.5F; run("swim_surface", 50, 40); cycle("swim_surface", 12);
        rex.under = true; speed = CRUISE; run("fly_under", 60, 40); cycle("fly_under", 16);
        speed = BURST; run("fly_hard", 40, 30); cycle("fly_hard", 12);
        turnRate = 8F; run("fly_turn", 20, 10); turnRate = 0;
        vy = -0.12; run("dive", 30, 20); vy = 0.12; run("climb", 30, 20); vy = 0; run("level", 20, -1);
        rex.under = false; speed = BURST; run("surface_fast", 20, -1);
        // the porpoising leap: out of the water in an arc, nose up, flat, nose down, back in
        rex.water = false; rex.fluid = 0;
        for (int t = 0; t <= 16; t++) {
            float f = t / 16F;
            leap = Math.min(1F, leap + 0.2F);
            leapPitch = -0.6F + 1.2F * f;
            vy = 0.45 - 0.9 * f;
            phase = "leap"; tick();
            if (t == 3) snap("leap_up"); if (t == 8) snap("leap_top"); if (t == 13) snap("leap_down");
        }
        vy = 0; rex.water = true; rex.fluid = 3.0; rex.under = true; run("leap_splash", 4, 2);
        ease("leap_reentry", () -> leap, v -> leap = v, 0); run("leap_swim_on", 10, -1); rex.under = false;
        // hauling out onto the shore: up on its feet again
        rex.water = false; rex.fluid = 0; rex.ground = true; speed = WALK; run("haul_out", 40, 30); speed = 0;
        action(IndominusAction.SHAKE, "act_shake_dry"); run("dry_settle", 20, -1);
        // terrain: slopes, a step
        speed = WALK;
        rex.getAnimState().setTerrain(-1.0F, 1.0F, 1.0F); run("slope_down", 40, 35);
        rex.getAnimState().setTerrain(1.0F, -1.0F, 1.0F); run("slope_up", 40, 35);
        rex.getAnimState().setTerrain(0F, 0F, 1.0F); run("slope_flat", 30, -1);
        for (int i = 0; i < 3; i++) { rise = 1.0; run("step_up", 12, 1); }
        speed = 0;
        ikR = 0.6F; run("ik_step_right_lower", 30, 25); ikR = 0F; ikL = 1.0F; run("ik_ledge_left_lower", 30, 25); ikL = 0F;
        run("ik_settle", 30, -1);
        // the death: it topples forward onto its belly
        phase = "death";
        for (int t = 1; t <= IndominusRex.DEATH_TICKS; t++) {
            rex.deathTime = t; dead = Math.min(1F, t / 20F);
            tick();
            if (t == 10) snap("death_topple");
            if (t == 40) snap("death_end");
        }
        dead = 0;
        // the chick: a downy chick waddling, huddled in the creche, calling
        rex = real(true); last.clear();
        run("baby_idle", 60, 50); speed = WALK * 0.4F; run("baby_walk", 40, 30); speed = 0;
        ease("baby_huddle_in", () -> huddle, v -> huddle = v, 1); run("baby_huddle", 30, 20); ease("baby_huddle_out", () -> huddle, v -> huddle = v, 0);
        action(IndominusAction.CHIRP, "act_baby_call");
        ease("baby_dance_in", () -> dance, v -> dance = v, 1); run("baby_dance", 20, 12); ease("baby_dance_out", () -> dance, v -> dance = v, 0);

        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_kairuku.json")) { w.write(json.toString()); }
        System.out.println("frames rendered: " + frames + ", problems: " + problems);
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", worstJump, worstWhere);
        System.out.println("largest jump per phase (rad per 1/3 tick):");
        jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(12)
                .forEach(e -> System.out.printf("  %-22s %.3f%n", e.getKey(), e.getValue()));
        if (worstJump > 0.6F) { System.out.println("BAD: a pop"); problems++; }
        if (problems > 0) System.exit(1);
    }

    interface Get { float get(); }
    interface Set1 { void set(float v); }

    static void ease(String name, Get g, Set1 s, float to) {
        phase = name;
        for (int t = 0; t < 12; t++) { float v = g.get(); s.set(v + Math.signum(to - v) * Math.min(0.12F, Math.abs(to - v))); tick(); }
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
        rex.y += rise + climbRate + vy; rise = 0;
        rex.yBodyRot += turnRate;
        float yaw = rex.yBodyRot * (float) Math.PI / 180F;
        rex.x += -Math.sin(yaw) * speed;
        rex.z += Math.cos(yaw) * speed;
        rex.tickCount++;
        rex.updateAnimations();
        rex.getAnimState().setLegHeights(ikL, ikR);
        rex.getAnimState().tick();
        for (int f = 0; f < 3; f++) render(f / 3.0F);
    }

    static void pose(float pt) {
        poser.pose(rex.getAnimState(), pt, slide, huddle, brood, leap, leapPitch, dead, rex.tickCount + pt, dance,
                danceLoop != null ? danceLoop : com.prehistoricreborn.client.model.KairukuDance.loopPhase(rex.tickCount, pt));
    }

    static void render(float pt) {
        model.setupAnim(rex, 0, 0, rex.tickCount + pt, headYaw, 0);
        pose(pt);
        frames++;
        for (ModelPart p : parts) {
            float[] v = {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale};
            for (int i = 0; i < v.length; i++) {
                boolean bad = !Float.isFinite(v[i]) || (i < 3 && Math.abs(v[i]) > 200) || (i >= 3 && i < 6 && Math.abs(v[i]) > 6.3F)
                        || (i >= 6 && (v[i] < (p.name.startsWith("eyelid") ? 0.04F : 0.5F) || v[i] > (p.name.startsWith("eyelid") ? 3.0F : 2.0F)));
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
        model.setupAnim(rex, 0, 0, rex.tickCount + 0.5F, headYaw, 0);
        pose(0.5F);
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
}
