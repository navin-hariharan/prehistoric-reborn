package harness;

import com.prehistoricreborn.client.model.SegisaurusModel;
import com.prehistoricreborn.client.model.SegisaurusPoser;
import com.prehistoricreborn.entity.IndominusAction;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.IndominusState;
import net.minecraft.client.model.geom.ModelPart;

import java.io.FileWriter;
import java.util.*;

/**
 * Drives the REAL SegisaurusModel + IndominusAnimState + SegisaurusPoser (the sand bath, digging, the gular flutter)
 * through every behaviour - and its own: the sand bath in the rest crouch and the shake after it, the dune scout
 * digging at a find (the scratch, the snout probing), the midday rest panting, the "sitting hen" hunker, the sprint,
 * the leap at small prey, snapping insects, carrying a find in its jaws to its owner, peering at you - 3 render
 * frames per tick, validating every part transform (finite, bounded) and measuring frame-to-frame jumps (pops).
 */
public class SegisaurusHarness {
    static IndominusRex rex = new IndominusRex();
    static SegisaurusModel<IndominusRex> model;
    static SegisaurusPoser poser;
    static List<ModelPart> parts;
    static Map<ModelPart, float[]> last = new IdentityHashMap<>();
    static StringBuilder json = new StringBuilder("{");
    static final java.util.Set<String> SEQ = new java.util.HashSet<>(java.util.Arrays.asList(System.getProperty("seq", "").split(",")));
    static int frames, problems;
    static float worstJump; static String worstWhere = "";
    static String phase = "";
    static float speed, turnRate, headYaw, ikL, ikR, bath, dig, pant;
    static double rise, climbRate;
    static final Map<String, Float> jumpByPhase = new LinkedHashMap<>();

    public static void main(String[] a) throws Exception {
        model = new SegisaurusModel<>(SegisaurusModel.createBodyLayer().bakeRoot());
        poser = new SegisaurusPoser(model);
        model.showFeathers(true);
                parts = model.root().getAllParts().toList();
        System.out.println("parts baked: " + parts.size());

        run("idle", 120, 100);
        speed = 0.13F; run("walk", 80, 70); cycle("walk", 40);
        speed = 0.22F; run("trot", 50, 45); cycle("trot", 30);
        speed = 0.33F; run("run", 60, 50); cycle("run", 30);
        turnRate = 7F; run("run_turn", 16, 12); turnRate = 0;
        for (int i = 0; i < 12; i++) { speed *= 0.7F; tick(); }
        phase = "stop"; speed = 0; run("stop", 6, 3);
        run("settle", 40, -1);
        turnRate = 6F; run("turn_in_place", 30, 20); turnRate = 0;
        run("settle2", 30, -1);
        speed = -0.08F; run("backup", 40, 30); cycle("backup", 40); speed = 0;
        run("settle3", 30, -1);

        rex.alert = 0.8F; state(IndominusState.ALERT); headYaw = 35; run("alert_listen", 60, 50); headYaw = 0;
        rex.alert = 0F; state(IndominusState.IDLE); action(IndominusAction.CALM_SETTLE, "act_CALM_SETTLE");
        // a small pet peering at something: the head cocked right over, one side then the other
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
        // its own: the sand bath (in the rest crouch: rolling, arm flicks, the tail sweeping), easing in and out, then
        // getting up and shaking the sand off
        state(IndominusState.REST); run("bath_down", 30, -1);
        ease("bath_in", 1); run("sand_bath", 120, 60); ease("bath_out", 0);
        state(IndominusState.IDLE); run("bath_up", 30, -1); action(IndominusAction.SHAKE, "act_SHAKE_sand");
        // the dune scout at a find: the scratch, then digging (the snout probing, the arms scraping), the find in its jaws
        action(IndominusAction.SNIFF, "act_SNIFF_find");
        easeDig("dig_in", 1); action(IndominusAction.SCRATCH, "act_SCRATCH_dig"); run("dig", 80, 40); easeDig("dig_out", 0);
        rex.jaws = true; rex.holding = true; run("carry_find", 40, 20); speed = 0.22F; run("carry_find_trot", 40, 30); speed = 0;
        rex.holding = false; run("carry_off", 20, -1); rex.jaws = false;
        // the midday rest: the hollow scraped (dig), then the "sitting hen" crouch, panting with its throat fluttering
        easeDig("hollow_in", 1); run("hollow", 40, 20); easeDig("hollow_out", 0);
        state(IndominusState.REST); run("hunker", 60, 50);
        easePant("pant_in", 1); run("gular_flutter", 80, 40); easePant("pant_out", 0);
        state(IndominusState.IDLE); run("hunker_up", 40, -1);
        // panting on its feet and walking (out in the open sun)
        easePant("pant_stand_in", 1); speed = 0.13F; run("pant_walk", 40, 30); speed = 0; easePant("pant_stand_out", 0);
        // the sprint over the sand, a hard turn, the leap at small prey, snapping an insect
        speed = 0.38F; run("sprint", 40, 30); cycle("sprint", 20);
        turnRate = 9F; run("sprint_turn", 12, 8); turnRate = -9F; run("sprint_turn_back", 12, -1); turnRate = 0F;
        for (int i = 9; i >= 0; i--) { speed = 0.38F * i / 10F; run("sprint_stop", 1, -1); }
        speed = 0; run("sprint_settle", 30, -1);
        speed = 0.22F; run("leap_approach", 20, -1); action(IndominusAction.POUNCE, "act_POUNCE_leap"); speed = 0; run("gap_leap", 12, -1);
        action(IndominusAction.BITE, "act_BITE_insect"); action(IndominusAction.CHEW, "act_CHEW_insect");
        // the alarm at a husk / creeper (the sentinel): an alert snap, head turned, then the call
        rex.alert = 0.8F; state(IndominusState.ALERT); headYaw = -40; action(IndominusAction.ALERT_SNAP, "act_ALERT_scout");
        run("scout_watch", 60, 40); action(IndominusAction.CHIRP, "act_CHIRP_alarm"); headYaw = 0; rex.alert = 0F;
        state(IndominusState.IDLE); run("scout_off", 30, -1);
        rex.charging = true; speed = 0.42F; run("charge", 50, 40); rex.charging = false;
        speed = 0.07F; rex.stalking = true; run("stalk", 70, 60);
        // ambush: silent stalk explodes into a charge, overshoots, skids and swings round, then a running chase
        rex.stalking = false; rex.charging = true;
        for (int i = 1; i <= 8; i++) { speed = 0.07F + (0.42F - 0.07F) * i / 8F; run("ambush_burst", 1, -1); }
        run("ambush_charge", 30, 20);
        rex.charging = false;
        for (int i = 9; i >= 0; i--) { speed = 0.42F * i / 10F; turnRate = i < 6 ? 7F : 0F; run("skid", 1, -1); }
        turnRate = 7F; run("skid_swing", 14, 8); turnRate = 0F;
        for (int i = 1; i <= 10; i++) { speed = 0.33F * i / 10F; run("chase_accel", 1, -1); }
        turnRate = 8.5F; run("chase_turn", 24, 16); turnRate = -8.5F; run("chase_turn_back", 24, -1); turnRate = 0F;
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
        // camouflage: fade in, then the slow reveal when seen
        rex.camo = true; run("camo_in", 90, 85); rex.revealing = true; run("camo_reveal", 70, 35);
        rex.camo = false; rex.revealing = false; run("camo_off", 20, -1);
        // swimming: into deep water, tread water, swim forward and turn, back out onto land
        rex.water = true; rex.fluid = 3.0; rex.ground = false;
        speed = 0; run("swim_tread", 60, 50);
        speed = 0.08F; run("swim", 60, 50); turnRate = 4F; run("swim_turn", 30, 20); turnRate = 0;
        rex.water = false; rex.fluid = 0; rex.ground = true; speed = 0.13F; run("swim_exit", 40, 35); speed = 0;
        // climbing (Scorpios): up a trunk, then back onto the ground
        rex.climbing = true; rex.ground = false; climbRate = 0.12; run("climb", 40, 30); climbRate = 0; run("climb_hold", 30, 20);
        rex.climbing = false; rex.ground = true; run("climb_off", 30, -1);
        // holding prey up in the hand (Distortus), then letting go
        rex.holding = true; run("hold", 40, 30); rex.holding = false; run("hold_off", 20, -1);
        // knuckle-walking (Distortus): the big arms walk with the legs
        rex.knuckle = true; speed = 0.13F; run("knuckle_walk", 60, 50); speed = 0.3F; run("knuckle_run", 40, 30); speed = 0; rex.knuckle = false;
        run("knuckle_off", 20, -1);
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
        // baby
        rex = new IndominusRex(); rex.baby = true; last.clear();
        run("baby_idle", 60, 50);
        speed = 0.05F; run("baby_walk", 40, 30);

        json.setLength(json.length() - 1);
        json.append("}");
        try (FileWriter w = new FileWriter("poses_segisaurus.json")) { w.write(json.toString()); }
        System.out.println("frames rendered: " + frames + ", problems: " + problems);
        System.out.printf("largest frame-to-frame rotation jump: %.3f rad (%s)%n", worstJump, worstWhere);
        System.out.println("largest jump per phase (rad per 1/3 tick):");
        jumpByPhase.entrySet().stream().sorted((x, y) -> Float.compare(y.getValue(), x.getValue())).limit(12)
                .forEach(e -> System.out.printf("  %-22s %.3f%n", e.getKey(), e.getValue()));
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
            if (SEQ.contains(name)) snap(name + "_f" + t);   // every frame, for the animated GIFs (-Dseq=act_ROAR,...)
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
        poser.pose(bath, dig, pant, rex.tickCount + pt);
    }

    /** The entity eases its synced flags into blends over ~10 ticks (Segisaurus#tickBlends): the same here. */
    static void ease(String name, float to) {
        phase = name;
        for (int t = 0; t < 14; t++) { bath += Math.signum(to - bath) * Math.min(0.1F, Math.abs(to - bath)); tick(); }
    }

    static void easeDig(String name, float to) {
        phase = name;
        for (int t = 0; t < 14; t++) { dig += Math.signum(to - dig) * Math.min(0.1F, Math.abs(to - dig)); tick(); }
    }

    static void easePant(String name, float to) {
        phase = name;
        for (int t = 0; t < 14; t++) { pant += Math.signum(to - pant) * Math.min(0.1F, Math.abs(to - pant)); tick(); }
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
