package harness;

import com.prehistoricreborn.client.model.BipedFeedPoser;
import com.prehistoricreborn.client.model.PlateosaurusModel;
import com.prehistoricreborn.client.model.PlateosaurusPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;

/**
 * Drives the REAL PlateosaurusModel + IndominusAnimState + BipedFeedPoser + PlateosaurusPoser exactly as
 * PlateosaurusRenderer.Posed does, through every behaviour and action of the adult - and its own: the rearing display
 * (up on its hind legs, arms raised, thumb claws out), the thumb-claw swipe and the tail swipe, rearing up to browse
 * high leaves, the herd and the juveniles' cohort bolting - then the HATCHLING on all fours (its hands stepping with
 * the diagonally opposite feet: idle, walk, trot, run, turns, backing up, cropping, resting, sleeping, its actions), its
 * growing up onto two legs (the four-legged pose fading out while it walks), and the two-legged juvenile - 3 render
 * frames per tick, validating every part transform (finite, bounded) and measuring frame-to-frame jumps (pops).
 */
public class PlateosaurusHarness {
    static IndominusRex rex = new IndominusRex();
    static PlateosaurusModel<IndominusRex> model;
    static PlateosaurusPoser poser;
    static BipedFeedPoser feeding;
    static List<ModelPart> parts;
    static Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static StringBuilder json = new StringBuilder("{");
    static final Set<String> SEQ = new HashSet<>(Arrays.asList(System.getProperty("seq", "").split(",")));
    static int frames, problems;
    static float worstJump; static String worstWhere = "";
    static String phase = "";
    static float speed, turnRate, headYaw, ikL, ikR, quad;
    static double rise, climbRate;
    static final Map<String, Float> jumpByPhase = new LinkedHashMap<>();

    public static void main(String[] a) throws Exception {
        model = new PlateosaurusModel<>(PlateosaurusModel.createBodyLayer().bakeRoot());
        poser = new PlateosaurusPoser(model);
        feeding = new BipedFeedPoser(PlateosaurusPoser.FEED_SPEC, model.root(), model.hips, model.body, model.neck1, model.neck2, model.neck3,
                model.head, model.jaw, model.throat, model.tail1, model.leftUpperArm, model.rightUpperArm, model.leftForearm, model.rightForearm);
        parts = model.root().getAllParts().toList();
        System.out.println("parts baked: " + parts.size());

        run("idle", 120, 100);
        speed = 0.13F; run("walk", 80, 70); cycle("walk", 40);
        speed = 0.22F; run("trot", 50, 45); cycle("trot", 30);
        speed = 0.30F; run("run", 60, 50); cycle("run", 30);
        turnRate = 6F; run("run_turn", 16, 12); turnRate = 0;
        for (int i = 0; i < 12; i++) { speed *= 0.7F; tick(); }
        phase = "stop"; speed = 0; run("stop", 6, 3);
        run("settle", 40, -1);
        turnRate = 5F; run("turn_in_place", 30, 20); turnRate = 0;
        run("settle2", 30, -1);
        speed = -0.07F; run("backup", 40, 30); cycle("backup", 40); speed = 0;
        run("settle3", 30, -1);

        rex.alert = 0.8F; state(IndominusState.ALERT); headYaw = 35; run("alert_listen", 60, 50); headYaw = 0;
        rex.alert = 0F; state(IndominusState.IDLE); action(IndominusAction.CALM_SETTLE, "act_CALM_SETTLE");
        rex.peering = 1F; run("peer", 160, 60); rex.peering = 0F; run("peer_off", 40, -1);
        state(IndominusState.THREAT); run("threat", 60, 50);
        state(IndominusState.SUBMIT); speed = -0.06F; run("submit", 60, 50); speed = 0;
        state(IndominusState.FEED); run("feed", 60, 50); action(IndominusAction.TEAR, "act_TEAR"); action(IndominusAction.SWALLOW, "act_SWALLOW");
        state(IndominusState.DRINK); run("drink", 60, 50); action(IndominusAction.LAP, "act_LAP");
        state(IndominusState.REST); run("rest", 80, 70);
        state(IndominusState.NEST); run("nest", 80, 70); action(IndominusAction.EGG_NUDGE, "act_EGG_NUDGE");
        state(IndominusState.IDLE); run("rest_to_idle", 60, -1);
        state(IndominusState.SLEEP); run("sleep", 140, 130); action(IndominusAction.DREAM_TWITCH, "act_DREAM_TWITCH");
        state(IndominusState.IDLE); rex.getAnimState().start(IndominusAction.GET_UP); run("get_up", 50, 10);

        for (IndominusAction act : IndominusAction.values()) {
            if (act == IndominusAction.CALM_SETTLE || act == IndominusAction.TEAR || act == IndominusAction.SWALLOW
                    || act == IndominusAction.LAP || act == IndominusAction.EGG_NUDGE || act == IndominusAction.DREAM_TWITCH) continue;
            action(act, "act_" + act.name());
            run("gap", 12, -1);
        }
        // its own: the rearing display - up on its hind legs, arms raised and spread, thumb claws out, bellowing
        rex.frill = true; action(IndominusAction.FRILL_DISPLAY, "act_FRILL_DISPLAY_rear"); run("rear_display", 40, 20);
        action(IndominusAction.ROAR, "act_ROAR_rear"); run("rear_hold", 20, 10);
        // ... and comes down swiping with the thumb claw
        action(IndominusAction.CLAW_SWIPE, "act_CLAW_SWIPE_from_rear"); rex.frill = false; run("rear_settle", 40, -1);
        // the thumb-claw swipe on its own, the tail swipe at something behind
        action(IndominusAction.CLAW_SWIPE, "act_CLAW_SWIPE_thumb"); run("gap_swipe", 12, -1);
        action(IndominusAction.TAIL_WHIP, "act_TAIL_WHIP_swipe"); run("gap_whip", 12, -1);
        speed = 0.06F; action(IndominusAction.CLAW_SWIPE, "act_CLAW_SWIPE_advancing"); speed = 0; run("gap_swipe2", 12, -1);
        // browsing: the ground, a bush, a low branch, a high one (rearing up on the hind legs, the tail a prop)
        browse("crop_ground", 24.0F, -60F);
        browse("browse_low", -10.0F, -62F);
        browse("browse_mid", -40.0F, -58F);
        browse("rear_browse", -70.0F, -52F);
        browse("rear_browse_top", -84.0F, -46F);
        rex.feedAim = 0F; state(IndominusState.IDLE); run("browse_off", 40, -1);
        // the adults' alarm and standing their ground: the threat stance; then the herd moves off at a trot
        action(IndominusAction.ROAR, "act_ROAR_alarm"); state(IndominusState.THREAT); run("stand_ground", 40, 30);
        state(IndominusState.IDLE); speed = 0.22F; run("herd_trot", 40, 30);
        for (int i = 9; i >= 0; i--) { speed = 0.22F * i / 10F; run("herd_stop", 1, -1); }
        speed = 0; run("herd_settle", 30, -1);
        rex.charging = true; speed = 0.36F; run("charge", 50, 40); rex.charging = false;
        speed = 0.07F; rex.stalking = true; run("stalk", 70, 60); rex.stalking = false;
        speed = 0.22F; run("exhausted_trot", 40, 30);
        speed = 0; run("pant", 60, 40);
        run("idle_again", 60, -1);
        // terrain: walking down / up a slope (body pitches), stepping up a block (body rises over a few ticks)
        speed = 0.13F;
        rex.getAnimState().setTerrain(-1.5F, 1.5F, 7.68F); run("slope_down", 40, 35);
        rex.getAnimState().setTerrain(1.5F, -1.5F, 7.68F); run("slope_up", 40, 35);
        rex.getAnimState().setTerrain(0F, 0F, 7.68F); run("slope_flat", 30, -1);
        for (int i = 0; i < 3; i++) { rise = 1.0; run("step_up", 12, 1); }
        speed = 0;
        // swimming: into deep water, tread water, swim forward and turn, back out onto land
        rex.water = true; rex.fluid = 3.0; rex.ground = false;
        speed = 0; run("swim_tread", 60, 50);
        speed = 0.08F; run("swim", 60, 50); turnRate = 4F; run("swim_turn", 30, 20); turnRate = 0;
        rex.water = false; rex.fluid = 0; rex.ground = true; speed = 0.13F; run("swim_exit", 40, 35); speed = 0;
        ikR = 0.6F; run("ik_step_right_lower", 30, 25); ikR = 0F;
        ikL = 1.0F; run("ik_ledge_left_lower", 30, 25); ikL = 0F;
        run("ik_settle", 30, -1);
        // death
        phase = "death";
        for (int t = 1; t <= IndominusRex.DEATH_TICKS; t++) {
            rex.deathTime = t;
            tick();
            if (t == 12) snap("death_buckle");
            if (t == 30) snap("death_collapse");
            if (t == 60) snap("death_end");
        }

        // ---- the hatchling, on all fours
        rex = new IndominusRex(); rex.baby = true; last.clear(); quad = 1F;
        run("hatchling_idle", 80, 60);
        speed = 0.04F; run("hatchling_walk", 60, 50); cycle("hatchling_walk", 24);
        speed = 0.07F; run("hatchling_trot", 40, 30); cycle("hatchling_trot", 16);
        speed = 0.10F; run("hatchling_run", 40, 30); cycle("hatchling_run", 16);
        turnRate = 6F; run("hatchling_run_turn", 16, 12); turnRate = 0;
        for (int i = 9; i >= 0; i--) { speed = 0.10F * i / 10F; run("hatchling_stop", 1, -1); }
        speed = 0; run("hatchling_settle", 30, -1);
        turnRate = 6F; run("hatchling_turn_in_place", 30, 20); turnRate = 0; run("hatchling_settle2", 20, -1);
        speed = -0.03F; run("hatchling_backup", 30, 20); speed = 0; run("hatchling_settle3", 20, -1);
        rex.alert = 0.8F; state(IndominusState.ALERT); headYaw = 30; run("hatchling_alert", 40, 30); headYaw = 0; rex.alert = 0F;
        state(IndominusState.IDLE); run("hatchling_alert_off", 20, -1);
        browse("hatchling_crop", 24.0F, -66F);
        rex.feedAim = 0F; state(IndominusState.IDLE); run("hatchling_crop_off", 30, -1);
        state(IndominusState.DRINK); run("hatchling_drink", 40, 30); state(IndominusState.IDLE); run("hatchling_drink_off", 30, -1);
        state(IndominusState.REST); run("hatchling_rest", 60, 50);
        state(IndominusState.SLEEP); run("hatchling_sleep", 80, 70);
        state(IndominusState.IDLE); rex.getAnimState().start(IndominusAction.GET_UP); run("hatchling_get_up", 50, 30);
        for (IndominusAction act : new IndominusAction[] {IndominusAction.CHIRP, IndominusAction.STARTLE, IndominusAction.SNIFF,
                IndominusAction.SHAKE, IndominusAction.NUZZLE, IndominusAction.YAWN, IndominusAction.HISS, IndominusAction.STAGGER}) {
            action(act, "hatchling_act_" + act.name());
            run("hatchling_gap", 10, -1);
        }
        // the creche scatters at an alarm, and huddles back
        action(IndominusAction.CHIRP, "hatchling_alarm"); speed = 0.10F; turnRate = 4F; run("hatchling_scatter", 30, 20); turnRate = 0F;
        for (int i = 9; i >= 0; i--) { speed = 0.10F * i / 10F; run("hatchling_scatter_stop", 1, -1); }
        speed = 0; run("hatchling_huddle", 30, -1);
        // growing up: the four-legged pose fades out while it walks - onto its hind legs
        speed = 0.06F;
        for (int i = 0; i <= 60; i++) { quad = 1F - i / 60F; run("grow_up", 1, -1); if (i == 30) snap("grow_up_half"); }
        quad = 0F;
        run("juvenile_walk", 40, 30); cycle("juvenile_walk", 20);
        speed = 0.12F; run("juvenile_run", 40, 30);
        for (int i = 9; i >= 0; i--) { speed = 0.12F * i / 10F; run("juvenile_stop", 1, -1); }
        speed = 0; run("juvenile_idle", 60, 40);
        // death of a hatchling
        rex = new IndominusRex(); rex.baby = true; last.clear(); quad = 1F; run("hatchling_again", 40, -1);
        phase = "hatchling_death";
        for (int t = 1; t <= IndominusRex.DEATH_TICKS; t++) {
            rex.deathTime = t;
            tick();
            if (t == 30) snap("hatchling_death");
        }

        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_plateosaurus.json")) { w.write(json.toString()); }
        System.out.println("frames rendered: " + frames + ", problems: " + problems);
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", worstJump, worstWhere);
        System.out.println("largest jump per phase (rad per 1/3 tick):");
        jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(12)
                .forEach(e -> System.out.printf("  %-26s %.3f%n", e.getKey(), e.getValue()));
        if (problems > 0) System.exit(1);
    }

    /** A meal at a plant this high (model y, ground 24) this far ahead (model z). */
    static void browse(String name, float plantY, float plantZ) {
        rex.feedAt = new float[] {0F, plantY, plantZ};
        state(IndominusState.FEED);
        for (int i = 1; i <= 10; i++) { rex.feedAim = i / 10F; run(name + "_in", 1, -1); }
        for (int t = 0; t < 60; t++) { rex.meal = t; run(name, 1, t == 30 ? 0 : -1); }
        for (int i = 9; i >= 0; i--) { rex.feedAim = i / 10F; run(name + "_out", 1, -1); }
        state(IndominusState.IDLE);
    }

    /** Lying down (rest, sleep, nest) or swimming: the hands come off the ground (as PlateosaurusRenderer.Posed does). */
    static float down(IndominusAnimState a, float pt) {
        return Math.min(1F, Math.max(Math.max(a.stateWeight(IndominusState.REST, pt), a.stateWeight(IndominusState.SLEEP, pt)),
                Math.max(a.stateWeight(IndominusState.NEST, pt), a.swim.get(pt))));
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
        rex.y += rise + climbRate; rise = 0;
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
        IndominusAnimState a = rex.getAnimState();
        float[] at = new float[3];
        boolean plant = rex.feedTarget(pt, at);
        float q = quad * (rex.deathTime > 0 ? Math.max(0F, 1F - rex.deathTime / 10F) : 1F) * (1F - down(a, pt));
        poser.pre(q, a.frillFlare.get(pt), plant ? rex.feedAim(pt) : 0F, plant ? at[1] : 24F, rex.tickCount + pt);
        feeding.pose(rex, a, pt, rex.tickCount + pt, rex.deathTime > 0);
        poser.post(q);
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
